package com.shortestpathherbrun;

import com.google.inject.Provides;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;
import javax.inject.Inject;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.WorldType;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.WidgetClosed;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.Keybind;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginMessage;
import net.runelite.client.events.RuneScapeProfileChanged;
import net.runelite.client.input.KeyManager;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.util.HotkeyListener;

@PluginDescriptor(
	name = "Shortest Path Herb Run",
	description = "Routes you to each of your available herb patches with Shortest Path, nearest first",
	tags = {"herb", "run", "farming", "patch", "shortest", "path", "route", "teleport"}
)
public class ShortestPathHerbRunPlugin extends Plugin
{
	/** Shortest Path's messages: docs/Cross-plugin-communication.md in its repository. */
	private static final String SHORTEST_PATH = "shortestpath";
	private static final String TIME_TRACKING = "timetracking";
	/** How long to wait for Shortest Path to answer. Its first search after starting the client takes the longest. */
	private static final int ANSWER_TIMEOUT_TICKS = 25;
	/** How long to wait after a bank closes, in case it's for another one: a group's shared storage, or back. */
	private static final int BANK_CLOSED_TICKS = 2;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private EventBus eventBus;

	@Inject
	private ConfigManager configManager;

	@Inject
	private ShortestPathHerbRunConfig config;

	@Inject
	private KeyManager keyManager;

	@Inject
	private MouseManager mouseManager;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private HerbRunOverlay overlay;

	@Inject
	private ItemHighlightOverlay itemHighlight;

	@Inject
	private SpellHighlightOverlay spellHighlight;

	@Inject
	private OverlayButtonInput buttonInput;

	@Inject
	private GameTyping gameTyping;

	private final HotkeyListener startListener = new HotkeyListener(() -> config.startHotkey())
	{
		@Override
		public void keyPressed(KeyEvent e)
		{
			if (!typesText(config.startHotkey()) || !gameTyping.isTyping())
			{
				super.keyPressed(e);
			}
		}

		@Override
		public void hotkeyPressed()
		{
			clientThread.invoke(() -> start(false));
		}
	};

	private final HotkeyListener cancelListener = new HotkeyListener(() -> config.cancelHotkey())
	{
		@Override
		public void keyPressed(KeyEvent e)
		{
			// Without a run there is nothing to cancel, so the key is left to the game
			if (run != null && (!typesText(config.cancelHotkey()) || !gameTyping.isTyping()))
			{
				super.keyPressed(e);
			}
		}

		@Override
		public void hotkeyPressed()
		{
			cancel();
		}
	};

	/** The current run, or null. Only changed on the client thread. */
	private volatile HerbRun run;
	// Everything below is for the client thread only
	/** The id of the question Shortest Path has yet to answer, or null. */
	private String queryId;
	private int queryCount;
	private int queryTicks;
	/** What was asked: every place the route could lead, and the patch each is for. */
	private Map<WorldPoint, HerbPatch> queryTargets = Map.of();
	/** Set when Shortest Path dropped the question, to ask again next tick. */
	private boolean askAgain;
	/** Ticks left until what was taken from the bank is looked at, or 0. */
	private int bankClosedTicks;
	/** Whether a run may start by itself. Not again after a run, until its items have been banked. */
	private boolean mayAutoStart = true;

	@Provides
	ShortestPathHerbRunConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ShortestPathHerbRunConfig.class);
	}

	@Override
	protected void startUp()
	{
		overlayManager.add(overlay);
		overlayManager.add(itemHighlight);
		overlayManager.add(spellHighlight);
		mouseManager.registerMouseListener(buttonInput);
		keyManager.registerKeyListener(startListener);
		keyManager.registerKeyListener(cancelListener);
	}

	@Override
	protected void shutDown()
	{
		keyManager.unregisterKeyListener(cancelListener);
		keyManager.unregisterKeyListener(startListener);
		mouseManager.unregisterMouseListener(buttonInput);
		overlayManager.remove(spellHighlight);
		overlayManager.remove(itemHighlight);
		overlayManager.remove(overlay);
		clientThread.invoke(() -> end(null));
	}

	/** Whether pressing a hotkey would also type a character, as Shift+H does. */
	static boolean typesText(Keybind hotkey)
	{
		final int notText = InputEvent.CTRL_DOWN_MASK | InputEvent.ALT_DOWN_MASK | InputEvent.META_DOWN_MASK;
		final int key = hotkey.getKeyCode();
		return key != KeyEvent.VK_UNDEFINED && (hotkey.getModifiers() & notText) == 0
			&& !(key >= KeyEvent.VK_F1 && key <= KeyEvent.VK_F12);
	}

	HerbRun getRun()
	{
		return run;
	}

	/** Whether patches are harvested and replanted before moving on. */
	boolean finishesPatches()
	{
		return config.finishPatch();
	}

	/**
	 * Starts a run, or works out the current run's route again.
	 *
	 * @param detected whether the run was started by itself, in which case nothing is said if there are no patches for it
	 */
	private void start(boolean detected)
	{
		if (client.getGameState() != GameState.LOGGED_IN || client.getLocalPlayer() == null)
		{
			return;
		}
		if (run != null)
		{
			if (run.getCurrent() == null)
			{
				findNext();
			}
			return;
		}

		final Set<HerbPatch> patches = EnumSet.noneOf(HerbPatch.class);
		final List<HerbPatch> growing = new ArrayList<>();
		for (HerbPatch patch : HerbPatch.values())
		{
			if (!patch.isEnabled(config) || !patch.isUnlocked(client))
			{
				continue;
			}
			if (config.skipGrowing() && isGrowing(patch))
			{
				growing.add(patch);
			}
			else
			{
				patches.add(patch);
			}
		}
		final String skipped = growing.isEmpty() ? "" : " Still growing: " + names(growing) + ".";
		if (patches.isEmpty() && detected)
		{
			return;
		}
		if (patches.isEmpty())
		{
			message(growing.isEmpty() ? "No herb patches to visit."
				: "No herb patches are ready." + skipped + " Turn off Skip growing herbs in the settings to visit them anyway.");
			return;
		}
		message((detected ? "Herb run detected: " : "Herb run started: ") + patches.size() + (patches.size() == 1 ? " patch." : " patches.") + skipped);
		run = new HerbRun(patches, patch -> patch.getTravel(config));
		mayAutoStart = false;
		advance();
	}

	@Subscribe
	public void onWidgetClosed(WidgetClosed event)
	{
		if (event.isUnload() && (event.getGroupId() == InterfaceID.BANKMAIN || event.getGroupId() == InterfaceID.SHARED_BANK))
		{
			bankClosedTicks = BANK_CLOSED_TICKS;
		}
	}

	/** Starts a run by itself if the player has just left the bank with what they need for one. */
	private void checkLoadout()
	{
		if (bankClosedTicks == 0 || --bankClosedTicks > 0 || client.getWidget(InterfaceID.Bankmain.UNIVERSE) != null
			|| client.getWidget(InterfaceID.SharedBank.UNIVERSE) != null)
		{
			return;
		}
		if (!HerbRunLoadout.isCarried(client))
		{
			mayAutoStart = true;
		}
		else if (mayAutoStart && run == null && config.autoStart())
		{
			start(true);
		}
	}

	/** Leaves out the patch being travelled to, and goes to the nearest one left. Any thread. */
	void skip()
	{
		clientThread.invoke(() ->
		{
			if (run == null || run.getNext() == null || client.getLocalPlayer() == null)
			{
				return;
			}
			final HerbPatch skipped = run.getNext();
			run.removeIf(patch -> patch == skipped);
			advance();
		});
	}

	/** Cancels the current run, if there is one. Any thread. */
	void cancel()
	{
		clientThread.invoke(() -> end("Herb run cancelled."));
	}

	/** Ends the current run, if there is one, and clears its path. */
	private void end(String message)
	{
		if (run == null)
		{
			return;
		}
		run = null;
		queryId = null;
		askAgain = false;
		overlay.hide();
		clearPath();
		if (message != null)
		{
			message(message);
		}
	}

	private void clearPath()
	{
		eventBus.post(new PluginMessage(SHORTEST_PATH, "clear", new HashMap<>()));
	}

	@Subscribe
	public void onGameTick(GameTick event)
	{
		checkLoadout();
		if (run == null || client.getLocalPlayer() == null)
		{
			return;
		}
		if (run.getCurrent() != null)
		{
			tend();
		}
		else if (reach())
		{
			advance();
		}
		else if (askAgain)
		{
			findNext();
		}
		else if (queryId != null)
		{
			if (++queryTicks > ANSWER_TIMEOUT_TICKS)
			{
				end("Herb run stopped: no answer from Shortest Path. Check that it's installed and turned on.");
			}
		}
		else if (run.landed(location()))
		{
			showPath();
		}
	}

	/** Whether the player has reached a patch. It's then ticked off, or first tended to if that's turned on. */
	private boolean reach()
	{
		return finishesPatches() ? run.arrive(location()) : run.reach(location());
	}

	/** Moves on from the current patch once it's harvested and replanted, or the player has left it. */
	private void tend()
	{
		if (run.leave(location()))
		{
			findNext();
			return;
		}
		final PatchState state = PatchState.of(client.getVarbitValue(run.getCurrent().getVarbit()));
		if (run.tend(state, !Compost.isMissing(client), !HerbSeeds.isMissing(client)))
		{
			advance();
		}
	}

	@Subscribe
	public void onChatMessage(ChatMessage event)
	{
		if (run != null && (event.getType() == ChatMessageType.GAMEMESSAGE || event.getType() == ChatMessageType.SPAM)
			&& Compost.isTreated(event.getMessage()))
		{
			run.compost();
		}
	}

	/** Moves on to the next patch, or ends the run at the last one. */
	private void advance()
	{
		if (run.getCurrent() == null)
		{
			reach();
		}
		if (run.getRemaining().isEmpty())
		{
			end("Herb run finished.");
			return;
		}
		if (run.getCurrent() != null)
		{
			// No path until this patch is finished
			queryId = null;
			askAgain = false;
			clearPath();
			return;
		}
		findNext();
	}

	/** Asks Shortest Path which patch is quickest to get to. */
	private void findNext()
	{
		askAgain = false;
		queryTicks = 0;
		queryId = ShortestPathHerbRunConfig.GROUP + "-" + ++queryCount;
		queryTargets = run.targets(location());
		final Map<String, Object> data = new HashMap<>();
		data.put("id", queryId);
		data.put("target", new HashSet<>(queryTargets.keySet()));
		eventBus.post(new PluginMessage(SHORTEST_PATH, "query", data));
	}

	/** Shows the path for the current leg. */
	private void showPath()
	{
		final Map<String, Object> data = new HashMap<>();
		data.put("target", new HashSet<>(run.legTargets()));
		eventBus.post(new PluginMessage(SHORTEST_PATH, "path", data));
	}

	@Subscribe
	public void onPluginMessage(PluginMessage event)
	{
		if (run == null || queryId == null || !SHORTEST_PATH.equals(event.getNamespace())
			|| !"result".equals(event.getName()) || event.getData() == null
			|| !queryId.equals(event.getData().get("id")) || client.getLocalPlayer() == null)
		{
			return;
		}
		queryId = null;
		final Map<String, Object> data = event.getData();
		if ("CANCELLED".equals(data.get("reason")))
		{
			// It had a new path to show first
			askAgain = true;
			return;
		}

		final Object end = data.get("target");
		if (!Boolean.TRUE.equals(data.get("reached")) || !(end instanceof WorldPoint))
		{
			// Maybe only the travel methods are out of reach
			if (run.dropMethods(location()))
			{
				findNext();
				return;
			}
			end("Herb run stopped: Shortest Path can't find a way to " + names(run.getRemaining()) + ".");
			return;
		}
		final WorldPoint target = HerbRun.closest(queryTargets.keySet(), (WorldPoint) end);
		final HerbPatch patch = queryTargets.get(target);
		if (!run.travelTo(patch, target, landings(data.get("transports"))))
		{
			message("Shortest Path can't use " + patch.getTravel(config) + " for " + patch
				+ " right now, so it will pick the route there.");
			findNext();
			return;
		}
		showPath();
	}

	/** Where each transport in a "result" message lands. */
	private static Set<WorldPoint> landings(Object transports)
	{
		final Set<WorldPoint> landings = new HashSet<>();
		if (transports instanceof Collection)
		{
			for (Object transport : (Collection<?>) transports)
			{
				final Object destination = transport instanceof Map ? ((Map<?, ?>) transport).get("destination") : null;
				if (destination instanceof WorldPoint)
				{
					landings.add((WorldPoint) destination);
				}
			}
		}
		return landings;
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (!ShortestPathHerbRunConfig.GROUP.equals(event.getGroup())
			|| !event.getKey().startsWith(ShortestPathHerbRunConfig.PATCH_PREFIX)
			&& !event.getKey().startsWith(ShortestPathHerbRunConfig.TRAVEL_PREFIX))
		{
			return;
		}
		clientThread.invoke(() ->
		{
			if (run != null && client.getLocalPlayer() != null)
			{
				run.removeIf(patch -> !patch.isEnabled(config));
				advance();
			}
		});
	}

	/** A different account, or the same one on another kind of world, has its own patches. */
	@Subscribe
	public void onRuneScapeProfileChanged(RuneScapeProfileChanged event)
	{
		clientThread.invoke(() ->
		{
			end(null);
			bankClosedTicks = 0;
			mayAutoStart = true;
		});
	}

	private boolean isGrowing(HerbPatch patch)
	{
		final Set<WorldType> world = client.getWorldType();
		return HerbGrowth.isGrowing(
			configManager.getRSProfileConfiguration(TIME_TRACKING, patch.getTimeTrackingKey()),
			configManager.getRSProfileConfiguration(TIME_TRACKING, "farmTickOffset", int.class),
			configManager.getRSProfileConfiguration(TIME_TRACKING, "farmTickOffsetPrecision", int.class),
			world.contains(WorldType.SEASONAL) && !world.contains(WorldType.DEADMAN),
			Instant.now().getEpochSecond());
	}

	private WorldPoint location()
	{
		return client.getLocalPlayer().getWorldLocation();
	}

	private static String names(Collection<HerbPatch> patches)
	{
		return patches.stream().map(HerbPatch::toString).collect(Collectors.joining(", "));
	}

	private void message(String text)
	{
		client.addChatMessage(ChatMessageType.GAMEMESSAGE, "", text, null);
	}
}
