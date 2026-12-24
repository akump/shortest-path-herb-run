package com.shortestpathherbrun;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPanel;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.components.LineComponent;
import net.runelite.client.ui.overlay.components.TitleComponent;

/**
 * Shows how the run is going, with buttons to skip a patch and to cancel. One
 * instance, shared with {@link OverlayButtonInput}.
 */
@Singleton
class HerbRunOverlay extends OverlayPanel
{
	private static final Color WARNING = new Color(255, 80, 70);

	private final Client client;
	private final ShortestPathHerbRunPlugin plugin;
	private final List<OverlayButton> buttons;

	@Inject
	HerbRunOverlay(Client client, ShortestPathHerbRunPlugin plugin)
	{
		super(plugin);
		this.client = client;
		this.plugin = plugin;
		buttons = List.of(
			new OverlayButton("Next patch", new Color(62, 62, 56), new Color(92, 92, 82), plugin::skip),
			new OverlayButton("Cancel run", new Color(120, 40, 32), new Color(165, 55, 44), plugin::cancel));
		setPosition(OverlayPosition.TOP_LEFT);
		// Above interfaces, so that the buttons are never hidden behind one while they can be clicked
		setLayer(OverlayLayer.ABOVE_WIDGETS);
	}

	@Override
	public Dimension render(Graphics2D graphics)
	{
		final HerbRun run = plugin.getRun();
		if (run == null)
		{
			hide();
			return null;
		}

		panelComponent.getChildren().add(TitleComponent.builder().text("Herb run").build());
		final HerbPatch next = run.getNext();
		if (run.getCurrent() != null)
		{
			addLine("At", run.getCurrent().toString());
			if (run.getStep() != null)
			{
				addLine("Now", run.getStep().toString());
			}
		}
		else
		{
			addLine("Next", next == null ? "Finding..." : next.toString());
		}
		if (run.getVia() != null)
		{
			addLine("Using", run.getVia().toString());
		}
		addLine("Patches left", String.valueOf(run.getRemaining().size()));
		if (run.needsSeeds() && HerbSeeds.isMissing(client))
		{
			addWarning("No herb seeds!");
		}
		if (plugin.finishesPatches() && run.needsCompost() && Compost.isMissing(client))
		{
			addWarning("No compost!");
		}

		final net.runelite.api.Point mouse = client.getMouseCanvasPosition();
		final OverlayButton hovered = mouse == null ? null : buttonAt(new Point(mouse.getX(), mouse.getY()));
		for (OverlayButton button : buttons)
		{
			button.setHovered(button == hovered);
			panelComponent.getChildren().add(button);
		}
		return super.render(graphics);
	}

	private void addWarning(String text)
	{
		panelComponent.getChildren().add(LineComponent.builder().left(text).leftColor(WARNING).build());
	}

	private void addLine(String left, String right)
	{
		panelComponent.getChildren().add(LineComponent.builder().left(left).right(right).build());
	}

	/** The button at a point on the canvas, or null. */
	OverlayButton buttonAt(Point point)
	{
		final Rectangle overlay = getBounds();
		for (OverlayButton button : buttons)
		{
			if (button.contains(point.x - overlay.x, point.y - overlay.y))
			{
				return button;
			}
		}
		return null;
	}

	void hide()
	{
		buttons.forEach(OverlayButton::hide);
	}
}
