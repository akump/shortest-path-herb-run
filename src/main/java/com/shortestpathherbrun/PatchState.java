package com.shortestpathherbrun;

/** What's in a herb patch. */
enum PatchState
{
	WEEDS,
	EMPTY,
	/** Planted, whether healthy or diseased. */
	PLANTED,
	READY,
	DEAD;

	/** An empty patch without weeds. Lower values have weeds. */
	private static final int WEEDED = 3;

	/** Reads the value of a herb patch's varbit, as RuneLite's Time Tracking plugin does. */
	static PatchState of(int varbitValue)
	{
		if (varbitValue == WEEDED)
		{
			return EMPTY;
		}
		if (HerbGrowth.growthStage(varbitValue) >= 0)
		{
			return PLANTED;
		}
		if (varbitValue >= 8 && varbitValue <= 66 || varbitValue >= 72 && varbitValue <= 109
			|| varbitValue == 196 || varbitValue == 197)
		{
			return READY;
		}
		if (varbitValue >= 170 && varbitValue <= 172 || varbitValue >= 201 && varbitValue <= 203)
		{
			return DEAD;
		}
		if (varbitValue >= 128 && varbitValue <= 175 || varbitValue >= 198 && varbitValue <= 200)
		{
			return PLANTED;
		}
		return WEEDS;
	}
}
