package com.shortestpathherbrun;

import java.util.Set;
import java.util.regex.Pattern;
import net.runelite.api.Client;
import net.runelite.api.Item;
import net.runelite.api.Skill;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarbitID;

/** The ways to treat a patch with compost. */
final class Compost
{
	static final Set<Integer> ITEMS = Set.of(ItemID.BUCKET_COMPOST, ItemID.BUCKET_SUPERCOMPOST,
		ItemID.BUCKET_ULTRACOMPOST, ItemID.BOTTOMLESS_COMPOST_BUCKET_FILLED);

	private static final int LUNAR_SPELLBOOK = 2;
	private static final int FERTILE_SOIL_LEVEL = 83;
	/** Using compost, casting Fertile Soil, doing either again, and inspecting a treated patch. */
	private static final Pattern TREATED = Pattern.compile(
		"You treat the herb patch with (ultra|super)?compost"
			+ "|herb patch has (already )?been (treated|fertilised) with (ultra|super)?compost"
			+ "|herb patch\\. The soil has been treated with (ultra|super)?compost");

	private Compost()
	{
	}

	/** Whether a chat message says that the herb patch the player is at has compost on it. */
	static boolean isTreated(String message)
	{
		return TREATED.matcher(message).find();
	}

	/** Client thread only. */
	static boolean isCarried(Client client)
	{
		final Item[] inventory = HerbSeeds.items(client, InventoryID.INV);
		return inventory != null && HerbSeeds.containsAny(inventory, ITEMS);
	}

	/** Whether Fertile Soil can be cast. Client thread only. */
	static boolean isSpellReady(Client client)
	{
		return client.getVarbitValue(VarbitID.SPELLBOOK) == LUNAR_SPELLBOOK
			&& client.getBoostedSkillLevel(Skill.MAGIC) >= FERTILE_SOIL_LEVEL
			&& FertileSoilRunes.areCarried(client);
	}

	/** Whether there's certainly no way to add compost. Client thread only. */
	static boolean isMissing(Client client)
	{
		return client.getItemContainer(InventoryID.INV) != null && !isCarried(client) && !isSpellReady(client);
	}
}
