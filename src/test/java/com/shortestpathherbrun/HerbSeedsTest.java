package com.shortestpathherbrun;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import net.runelite.api.Item;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class HerbSeedsTest
{
	private static final Item SPADE = new Item(ItemID.SPADE, 1);
	private static final Item RANARR = new Item(ItemID.RANARR_SEED, 9);
	private static final Item BOX = new Item(ItemID.SEED_BOX, 1);

	private static Item[] items(Item... items)
	{
		return items;
	}

	@Test
	public void inventory()
	{
		assertTrue(HerbSeeds.isMissing(items(SPADE), null));
		assertFalse(HerbSeeds.isMissing(items(SPADE, RANARR), null));
		assertFalse("not known yet", HerbSeeds.isMissing(null, null));
	}

	@Test
	public void seedBox()
	{
		assertFalse("might have some", HerbSeeds.isMissing(items(BOX), null));
		assertFalse(HerbSeeds.isMissing(items(BOX), items(RANARR)));
		assertTrue(HerbSeeds.isMissing(items(BOX), items(SPADE)));
		assertTrue("left in the bank", HerbSeeds.isMissing(items(SPADE), items(RANARR)));
	}
}
