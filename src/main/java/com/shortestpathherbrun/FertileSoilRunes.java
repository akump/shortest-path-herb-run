package com.shortestpathherbrun;

import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.EnumComposition;
import net.runelite.api.EnumID;
import net.runelite.api.Item;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

/** Whether you have the runes for Fertile Soil, in the inventory or the rune pouch. */
final class FertileSoilRunes
{
	private static final int ASTRAL = 3;
	private static final int NATURE = 2;
	private static final int EARTH = 15;

	private static final Set<Integer> EARTH_RUNES = Set.of(ItemID.EARTHRUNE, ItemID.DUSTRUNE, ItemID.MUDRUNE,
		ItemID.LAVARUNE);
	/** What gives unlimited earth runes while worn. */
	private static final Set<Integer> EARTH_SOURCES = Set.of(ItemID.STAFF_OF_EARTH, ItemID.EARTH_BATTLESTAFF,
		ItemID.MYSTIC_EARTH_STAFF, ItemID.LAVA_BATTLESTAFF, ItemID.MYSTIC_LAVA_STAFF, ItemID.LAVA_BATTLESTAFF_PRETTY,
		ItemID.MYSTIC_LAVA_STAFF_PRETTY, ItemID.MUD_BATTLESTAFF, ItemID.MYSTIC_MUD_STAFF, ItemID.DUST_BATTLESTAFF,
		ItemID.MYSTIC_DUST_BATTLESTAFF, ItemID.TOME_OF_EARTH);

	private static final Set<Integer> POUCHES = Set.of(ItemID.BH_RUNE_POUCH, ItemID.BH_RUNE_POUCH_TROUVER,
		ItemID.DIVINE_RUNE_POUCH, ItemID.DIVINE_RUNE_POUCH_TROUVER);
	private static final int[] POUCH_TYPES = {
		VarbitID.RUNE_POUCH_TYPE_1, VarbitID.RUNE_POUCH_TYPE_2, VarbitID.RUNE_POUCH_TYPE_3,
		VarbitID.RUNE_POUCH_TYPE_4, VarbitID.RUNE_POUCH_TYPE_5, VarbitID.RUNE_POUCH_TYPE_6
	};
	private static final int[] POUCH_QUANTITIES = {
		VarbitID.RUNE_POUCH_QUANTITY_1, VarbitID.RUNE_POUCH_QUANTITY_2, VarbitID.RUNE_POUCH_QUANTITY_3,
		VarbitID.RUNE_POUCH_QUANTITY_4, VarbitID.RUNE_POUCH_QUANTITY_5, VarbitID.RUNE_POUCH_QUANTITY_6
	};

	private FertileSoilRunes()
	{
	}

	/** Client thread only. */
	static boolean areCarried(Client client)
	{
		final Item[] inventory = HerbSeeds.items(client, InventoryID.INV);
		return inventory != null && areEnough(inventory, HerbSeeds.items(client, InventoryID.WORN),
			HerbSeeds.containsAny(inventory, POUCHES) ? pouch(client) : Map.of());
	}

	/**
	 * @param worn the items worn, or null if unknown
	 * @param pouch how many of each rune are in the rune pouch
	 */
	static boolean areEnough(Item[] inventory, Item[] worn, Map<Integer, Integer> pouch)
	{
		final Map<Integer, Integer> runes = new HashMap<>(pouch);
		for (Item item : inventory)
		{
			runes.merge(item.getId(), item.getQuantity(), Integer::sum);
		}
		return runes.getOrDefault(ItemID.ASTRALRUNE, 0) >= ASTRAL
			&& runes.getOrDefault(ItemID.NATURERUNE, 0) >= NATURE
			&& (worn != null && HerbSeeds.containsAny(worn, EARTH_SOURCES)
			|| EARTH_RUNES.stream().mapToInt(rune -> runes.getOrDefault(rune, 0)).sum() >= EARTH);
	}

	private static Map<Integer, Integer> pouch(Client client)
	{
		final EnumComposition runeIds = client.getEnum(EnumID.RUNEPOUCH_RUNE);
		final Map<Integer, Integer> runes = new HashMap<>();
		for (int i = 0; i < POUCH_TYPES.length; i++)
		{
			final int type = client.getVarbitValue(POUCH_TYPES[i]);
			if (type != 0)
			{
				runes.merge(runeIds.getIntValue(type), client.getVarbitValue(POUCH_QUANTITIES[i]), Integer::sum);
			}
		}
		return runes;
	}
}
