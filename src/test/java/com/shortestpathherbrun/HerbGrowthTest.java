package com.shortestpathherbrun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import org.junit.Test;

public class HerbGrowthTest
{
	private static final long MINUTE = 60;
	/** On a 20 minute growth tick. */
	private static final long TICK = 1_800_000_000L / 1200 * 1200;

	@Test
	public void stages()
	{
		assertEquals("weeds", -1, HerbGrowth.growthStage(3));
		assertEquals("guam seed", 0, HerbGrowth.growthStage(4));
		assertEquals("guam, last stage", 3, HerbGrowth.growthStage(7));
		assertEquals("guam ready", -1, HerbGrowth.growthStage(8));
		assertEquals("ranarr", 2, HerbGrowth.growthStage(34));
		assertEquals("huasca ready", -1, HerbGrowth.growthStage(66));
		assertEquals("unused", -1, HerbGrowth.growthStage(67));
		assertEquals("kwuarm seed", 0, HerbGrowth.growthStage(68));
		assertEquals("torstol, last stage", 3, HerbGrowth.growthStage(106));
		assertEquals("torstol ready", -1, HerbGrowth.growthStage(109));
		assertEquals("diseased", -1, HerbGrowth.growthStage(140));
		assertEquals("dead", -1, HerbGrowth.growthStage(170));
	}

	@Test
	public void growsForFourTicks()
	{
		final String planted = "32:" + (TICK + 5 * MINUTE);
		assertTrue(HerbGrowth.isGrowing(planted, null, null, false, TICK + 79 * MINUTE));
		assertFalse(HerbGrowth.isGrowing(planted, null, null, false, TICK + 80 * MINUTE));
		assertFalse("leagues", HerbGrowth.isGrowing("32:" + TICK, null, null, true, TICK + 16 * MINUTE));
	}

	@Test
	public void usesTheAccountsTickOffset()
	{
		// Ticks are 5 minutes early, so one has just passed
		final String planted = "32:" + (TICK + 16 * MINUTE);
		assertTrue(HerbGrowth.isGrowing(planted, 5, 20, false, TICK + 94 * MINUTE));
		assertFalse(HerbGrowth.isGrowing(planted, 5, 20, false, TICK + 95 * MINUTE));
		assertFalse("not precise enough", HerbGrowth.isGrowing(planted, 5, 10, false, TICK + 80 * MINUTE));
	}

	@Test
	public void unknownPatchesAreNotGrowing()
	{
		assertFalse(HerbGrowth.isGrowing(null, null, null, false, TICK));
		assertFalse(HerbGrowth.isGrowing("nonsense", null, null, false, TICK));
		assertFalse(HerbGrowth.isGrowing("a:b", null, null, false, TICK));
	}
}
