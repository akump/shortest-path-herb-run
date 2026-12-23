package com.shortestpathherbrun;

import java.util.Set;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;

/** Recognises what people take on a herb run: herb seeds, a farming tool and a teleport to one of the patches. */
final class HerbRunLoadout
{
	/** To dig up dead herbs, and to plant with. Barbarian training does away with the dibber. */
	private static final Set<Integer> TOOLS = Set.of(ItemID.SPADE, ItemID.DIBBER);

	/** Everything Shortest Path can use to get near a herb patch, and the means for fairy rings and spells. */
	private static final Set<Integer> TELEPORTS = Set.of(
		// Ardougne
		ItemID.ARDY_CAPE_MEDIUM, ItemID.ARDY_CAPE_HARD, ItemID.ARDY_CAPE_ELITE, ItemID.SKILLCAPE_MAX_ARDY,
		ItemID.POH_TABLET_ARDOUGNETELEPORT, ItemID.LUNAR_TABLET_FISHING_GUILD_TELEPORT,
		// Catherby
		ItemID.LUNAR_TABLET_CATHERBY_TELEPORT, ItemID.POH_TABLET_CAMELOTTELEPORT,
		// Falador
		ItemID.LUMBRIDGE_RING_MEDIUM, ItemID.LUMBRIDGE_RING_HARD, ItemID.LUMBRIDGE_RING_ELITE,
		ItemID.POH_TABLET_FALADORTELEPORT, ItemID.TELETAB_DRAYNOR,
		// Farming Guild
		ItemID.JEWL_NECKLACE_OF_SKILLS_1, ItemID.JEWL_NECKLACE_OF_SKILLS_2, ItemID.JEWL_NECKLACE_OF_SKILLS_3,
		ItemID.JEWL_NECKLACE_OF_SKILLS_4, ItemID.JEWL_NECKLACE_OF_SKILLS_5, ItemID.JEWL_NECKLACE_OF_SKILLS_6,
		ItemID.SKILLCAPE_FARMING, ItemID.SKILLCAPE_FARMING_TRIMMED, ItemID.TELETAB_BATTLEFRONT,
		// Civitas illa Fortis
		ItemID.HG_QUETZALWHISTLE_BASIC, ItemID.HG_QUETZALWHISTLE_ENHANCED, ItemID.HG_QUETZALWHISTLE_PERFECTED,
		ItemID.HG_QUETZALWHISTLE_PERFECTED_INFINITE, ItemID.SKILLCAPE_HUNTING, ItemID.SKILLCAPE_HUNTING_TRIMMED,
		ItemID.POH_TABLET_FORTISTELEPORT,
		// Harmony Island
		ItemID.TELETAB_HARMONY,
		// Hosidius
		ItemID.XERIC_TALISMAN, ItemID.VEOS_KHAREDSTS_MEMOIRS, ItemID.BOOK_OF_THE_DEAD, ItemID.NZONE_TELETAB_KOUREND,
		// Morytania
		ItemID.ECTOPHIAL, ItemID.ECTOPHIAL_EMPTY, ItemID.TELETAB_FENK,
		// Troll Stronghold and Weiss
		ItemID.STRONGHOLD_TELEPORT_BASALT, ItemID.NZONE_TELETAB_TROLLHEIM, ItemID.WEISS_TELEPORT_BASALT,
		// More than one of them
		ItemID.SKILLCAPE_MAX, ItemID.SKILLCAPE_MAX_WORN, ItemID.SKILLCAPE_CONSTRUCTION,
		ItemID.SKILLCAPE_CONSTRUCTION_TRIMMED, ItemID.POH_TABLET_TELEPORTTOHOUSE, ItemID.MAGIC_ROCK_OF_FAIRIES,
		ItemID.DRAMEN_STAFF, ItemID.LUNAR_MOONCLAN_LIMINAL_STAFF, ItemID.LAWRUNE, ItemID.BH_RUNE_POUCH,
		ItemID.BH_RUNE_POUCH_TROUVER, ItemID.DIVINE_RUNE_POUCH, ItemID.DIVINE_RUNE_POUCH_TROUVER);

	private HerbRunLoadout()
	{
	}

	/** Client thread only. */
	static boolean isCarried(Client client)
	{
		return isCarried(HerbSeeds.items(client, InventoryID.INV), HerbSeeds.items(client, InventoryID.WORN),
			HerbSeeds.items(client, InventoryID.SEED_BOX));
	}

	/** Any of these can be null if unknown. A seed box only counts when it's known to have herb seeds in it. */
	static boolean isCarried(Item[] inventory, Item[] worn, Item[] seedBox)
	{
		return inventory != null
			&& HerbSeeds.areCarried(inventory, seedBox)
			&& HerbSeeds.containsAny(inventory, TOOLS)
			&& (HerbSeeds.containsAny(inventory, TELEPORTS) || worn != null && HerbSeeds.containsAny(worn, TELEPORTS));
	}
}
