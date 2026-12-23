package com.shortestpathherbrun;

import java.util.Set;
import net.runelite.api.coords.WorldPoint;

/** A way to travel to a patch, known by where it puts you. */
public interface TravelMethod
{
	/**
	 * The tiles it can land on, exactly as in Shortest Path's transport data, or an empty set to leave the choice to
	 * Shortest Path.
	 */
	Set<WorldPoint> landings();

	static Set<WorldPoint> at(int... xy)
	{
		final WorldPoint[] points = new WorldPoint[xy.length / 2];
		for (int i = 0; i < points.length; i++)
		{
			points[i] = new WorldPoint(xy[2 * i], xy[2 * i + 1], 0);
		}
		return Set.of(points);
	}
}
