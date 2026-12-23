package com.shortestpathherbrun;

/** Reads the herb patch states saved by RuneLite's Time Tracking plugin, and works out growth the way it does. */
final class HerbGrowth
{
	private static final int TICK_MINUTES = 20;
	/** Growth ticks from planting to harvest. */
	private static final int GROWTH_TICKS = 4;

	private HerbGrowth()
	{
	}

	/**
	 * Whether herbs in a patch are still growing.
	 *
	 * @param stored the saved state, "varbit value:unix time", or null when the patch hasn't been seen
	 * @param offsetMinutes the saved offset of the account's growth ticks, or null
	 * @param offsetPrecision the length in minutes of the growth tick that offset was seen on, or null
	 * @param leagues whether crops grow five times as fast
	 */
	static boolean isGrowing(String stored, Integer offsetMinutes, Integer offsetPrecision, boolean leagues, long now)
	{
		if (stored == null)
		{
			return false;
		}
		final String[] parts = stored.split(":");
		if (parts.length != 2)
		{
			return false;
		}
		final int stage;
		final long seen;
		try
		{
			stage = growthStage(Integer.parseInt(parts[0]));
			seen = Long.parseLong(parts[1]);
		}
		catch (NumberFormatException e)
		{
			return false;
		}
		if (stage < 0 || seen <= 0)
		{
			return false;
		}

		final int tickMinutes = leagues ? TICK_MINUTES / 5 : TICK_MINUTES;
		final long tick = tickMinutes * 60L;
		long offset = 0;
		if (offsetMinutes != null && offsetPrecision != null && (offsetPrecision >= tickMinutes || offsetPrecision >= 40))
		{
			offset = offsetMinutes % tickMinutes * 60L;
		}
		final long lastTick = (seen + offset) / tick * tick - offset;
		return now < lastTick + (GROWTH_TICKS - stage) * tick;
	}

	/** How many times healthy herbs have grown, 0 to 3, or -1 if the patch holds anything else. */
	static int growthStage(int varbitValue)
	{
		// Each herb has four values while growing, then three while it can be picked. 67 is an unused gap
		if (varbitValue >= 4 && varbitValue <= 66)
		{
			return stage((varbitValue - 4) % 7);
		}
		if (varbitValue >= 68 && varbitValue <= 109)
		{
			return stage((varbitValue - 68) % 7);
		}
		// Goutweed
		if (varbitValue >= 192 && varbitValue <= 195)
		{
			return varbitValue - 192;
		}
		return -1;
	}

	private static int stage(int index)
	{
		return index < 4 ? index : -1;
	}
}
