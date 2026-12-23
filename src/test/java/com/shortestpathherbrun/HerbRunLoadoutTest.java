package com.shortestpathherbrun;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.util.stream.IntStream;
import net.runelite.api.Item;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class HerbRunLoadoutTest
{
	private static Item[] items(int... ids)
	{
		return IntStream.of(ids).mapToObj(id -> new Item(id, 1)).toArray(Item[]::new);
	}

	@Test
	public void needsSeedsAToolAndATeleport()
	{
		assertTrue(HerbRunLoadout.isCarried(items(ItemID.RANARR_SEED, ItemID.SPADE, ItemID.ECTOPHIAL), null, null));
		assertTrue("dibber", HerbRunLoadout.isCarried(items(ItemID.RANARR_SEED, ItemID.DIBBER, ItemID.ECTOPHIAL), null, null));
		assertFalse("no seeds", HerbRunLoadout.isCarried(items(ItemID.SPADE, ItemID.ECTOPHIAL), null, null));
		assertFalse("no tool", HerbRunLoadout.isCarried(items(ItemID.RANARR_SEED, ItemID.ECTOPHIAL), null, null));
		assertFalse("no teleport", HerbRunLoadout.isCarried(items(ItemID.RANARR_SEED, ItemID.SPADE), items(), null));
		assertFalse("unknown", HerbRunLoadout.isCarried(null, null, null));
	}

	@Test
	public void teleportsCanBeWorn()
	{
		assertTrue(HerbRunLoadout.isCarried(items(ItemID.RANARR_SEED, ItemID.SPADE), items(ItemID.ARDY_CAPE_HARD), null));
	}

	@Test
	public void seedBoxOnlyCountsWithHerbSeedsInIt()
	{
		final Item[] inventory = items(ItemID.SEED_BOX, ItemID.SPADE, ItemID.ECTOPHIAL);
		assertFalse(HerbRunLoadout.isCarried(inventory, null, null));
		assertFalse(HerbRunLoadout.isCarried(inventory, null, items(ItemID.POTATO_SEED)));
		assertTrue(HerbRunLoadout.isCarried(inventory, null, items(ItemID.RANARR_SEED)));
	}
}
