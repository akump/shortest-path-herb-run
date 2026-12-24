package com.shortestpathherbrun;

import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;

/** Whether you have herb seeds with you. */
final class HerbSeeds
{
	private static final Set<Integer> SEEDS = Set.of(
		ItemID.GUAM_SEED, ItemID.MARRENTILL_SEED, ItemID.TARROMIN_SEED, ItemID.HARRALANDER_SEED, ItemID.RANARR_SEED,
		ItemID.TOADFLAX_SEED, ItemID.IRIT_SEED, ItemID.AVANTOE_SEED, ItemID.KWUARM_SEED, ItemID.HUASCA_SEED,
		ItemID.SNAPDRAGON_SEED, ItemID.CADANTINE_SEED, ItemID.LANTADYME_SEED, ItemID.DWARF_WEED_SEED,
		ItemID.TORSTOL_SEED);
	private static final Set<Integer> SEED_BOXES = Set.of(ItemID.SEED_BOX, ItemID.SEED_BOX_OPEN);

	private HerbSeeds()
	{
	}

	/** Client thread only. */
	static boolean isMissing(Client client)
	{
		return isMissing(items(client, InventoryID.INV), items(client, InventoryID.SEED_BOX));
	}

	/**
	 * Whether there are certainly no herb seeds.
	 *
	 * @param inventory the items carried, or null if unknown
	 * @param seedBox what's in the seed box, or null if unknown, in which case a carried box may have some
	 */
	static boolean isMissing(Item[] inventory, Item[] seedBox)
	{
		if (inventory == null || containsAny(inventory, SEEDS))
		{
			return false;
		}
		return !containsAny(inventory, SEED_BOXES) || seedBox != null && !containsAny(seedBox, SEEDS);
	}

	/** Whether there are certainly some: unlike {@link #isMissing}, a seed box with unknown contents doesn't count. */
	static boolean areCarried(Item[] inventory, Item[] seedBox)
	{
		return containsAny(inventory, SEEDS)
			|| seedBox != null && containsAny(inventory, SEED_BOXES) && containsAny(seedBox, SEEDS);
	}

	/** Whether an item is what to plant from: herb seeds, or the seed box when they can only be in there. */
	static boolean isSource(int itemId, Item[] inventory)
	{
		return SEEDS.contains(itemId)
			|| SEED_BOXES.contains(itemId) && inventory != null && !containsAny(inventory, SEEDS);
	}

	static Item[] items(Client client, int container)
	{
		final ItemContainer items = client.getItemContainer(container);
		return items == null ? null : items.getItems();
	}

	static boolean containsAny(Item[] items, Set<Integer> ids)
	{
		for (Item item : items)
		{
			if (ids.contains(item.getId()) && item.getQuantity() > 0)
			{
				return true;
			}
		}
		return false;
	}
}
