package com.shortestpathherbrun;

import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.function.Predicate;
import net.runelite.api.coords.WorldPoint;

/**
 * The state of one herb run: the patches left and the one being travelled to.
 *
 * <p>A patch with a travel method is routed to in two legs: first to where the method lands, which makes Shortest Path
 * use it, then on to the patch.
 *
 * <p>Client thread only.
 */
class HerbRun
{
	/** How close to a patch counts as reaching it. Shortest Path ends its own path within 5 tiles by default. */
	static final int REACHED_DISTANCE = 6;
	/** Teleports land up to a few tiles off. */
	private static final int LANDING_MARGIN = 10;

	private final Set<HerbPatch> remaining;
	private final Function<HerbPatch, TravelMethod> travel;
	/** Patches whose travel method Shortest Path couldn't use on this run. */
	private final Set<HerbPatch> unusable = EnumSet.noneOf(HerbPatch.class);
	private HerbPatch next;
	/** The travel method of the current leg, or null when it leads to the patch itself. */
	private TravelMethod via;

	HerbRun(Collection<HerbPatch> patches, Function<HerbPatch, TravelMethod> travel)
	{
		remaining = EnumSet.noneOf(HerbPatch.class);
		remaining.addAll(patches);
		this.travel = travel;
	}

	/** Everywhere the next leg could lead from {@code player}, and the patch each place is for. */
	Map<WorldPoint, HerbPatch> targets(WorldPoint player)
	{
		final Map<WorldPoint, HerbPatch> targets = new HashMap<>();
		for (HerbPatch patch : remaining)
		{
			final TravelMethod method = method(patch, player);
			for (WorldPoint tile : method == null ? Set.of(patch.getTile()) : method.landings())
			{
				targets.put(tile, patch);
			}
		}
		return targets;
	}

	/**
	 * Which of {@code targets} a route that ends at {@code end} is for. A patch can't be stood on, so routes to one end
	 * beside it.
	 */
	static WorldPoint closest(Collection<WorldPoint> targets, WorldPoint end)
	{
		return Collections.min(targets, Comparator.comparingInt(end::distanceTo2D));
	}

	/**
	 * Takes the route Shortest Path found for {@code patch}.
	 *
	 * @param target where it leads: the patch, or where its travel method lands
	 * @param landings where each transport on the route lands
	 * @return false if the patch's travel method isn't on the route. It's then dropped for this run, and the route has
	 * to be worked out again.
	 */
	boolean travelTo(HerbPatch patch, WorldPoint target, Collection<WorldPoint> landings)
	{
		final TravelMethod method = target.equals(patch.getTile()) ? null : travel.apply(patch);
		if (method != null && Collections.disjoint(method.landings(), landings))
		{
			unusable.add(patch);
			return false;
		}
		next = patch;
		via = method;
		return true;
	}

	/** Gives up on travel methods for this run. Returns false if none were in use. */
	boolean dropMethods(WorldPoint player)
	{
		boolean dropped = false;
		for (HerbPatch patch : remaining)
		{
			if (method(patch, player) != null)
			{
				unusable.add(patch);
				dropped = true;
			}
		}
		return dropped;
	}

	/** Ticks off every patch the player is at, in case they went to another one. Returns whether there were any. */
	boolean reach(WorldPoint player)
	{
		return removeIf(patch -> patch.getTile().distanceTo(player) <= REACHED_DISTANCE);
	}

	boolean removeIf(Predicate<HerbPatch> filter)
	{
		final boolean removed = remaining.removeIf(filter);
		if (next != null && !remaining.contains(next))
		{
			next = null;
			via = null;
		}
		return removed;
	}

	/** Whether the player has just finished the leg to where the travel method lands. */
	boolean landed(WorldPoint player)
	{
		if (via == null || !isPast(next, via, player))
		{
			return false;
		}
		via = null;
		return true;
	}

	/** Where the current leg leads. */
	Set<WorldPoint> legTargets()
	{
		return via == null ? Set.of(next.getTile()) : via.landings();
	}

	/** The travel method to use from here, or null to route straight to the patch. */
	private TravelMethod method(HerbPatch patch, WorldPoint player)
	{
		final TravelMethod method = travel.apply(patch);
		return method.landings().isEmpty() || unusable.contains(patch) || isPast(patch, method, player) ? null : method;
	}

	/** Whether the player is already as close to the patch as the method would bring them. */
	private static boolean isPast(HerbPatch patch, TravelMethod method, WorldPoint player)
	{
		int distance = 0;
		for (WorldPoint landing : method.landings())
		{
			distance = Math.max(distance, landing.distanceTo2D(patch.getTile()));
		}
		return player.distanceTo2D(patch.getTile()) <= distance + LANDING_MARGIN;
	}

	/** The patch being travelled to, or null while that's being worked out. */
	HerbPatch getNext()
	{
		return next;
	}

	TravelMethod getVia()
	{
		return via;
	}

	Set<HerbPatch> getRemaining()
	{
		return Collections.unmodifiableSet(remaining);
	}
}
