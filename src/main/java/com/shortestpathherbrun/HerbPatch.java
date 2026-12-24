package com.shortestpathherbrun;

import java.util.function.Function;
import java.util.function.Predicate;
import net.runelite.api.Client;
import net.runelite.api.Quest;
import net.runelite.api.QuestState;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.VarbitID;

/** Every herb patch in the game. */
public enum HerbPatch
{
	ARDOUGNE("Ardougne", 2670, 3374, 10548, VarbitID.FARMING_TRANSMIT_D, client -> true,
		ShortestPathHerbRunConfig::ardougne, ShortestPathHerbRunConfig::ardougneTravel),
	CATHERBY("Catherby", 2813, 3463, 11062, VarbitID.FARMING_TRANSMIT_D, client -> true,
		ShortestPathHerbRunConfig::catherby, ShortestPathHerbRunConfig::catherbyTravel),
	FALADOR("Falador", 3058, 3311, 12083, VarbitID.FARMING_TRANSMIT_D, client -> true,
		ShortestPathHerbRunConfig::falador, ShortestPathHerbRunConfig::faladorTravel),
	FARMING_GUILD("Farming Guild", 1238, 3726, 4922, VarbitID.FARMING_TRANSMIT_E,
		client -> client.getRealSkillLevel(Skill.FARMING) >= 65,
		ShortestPathHerbRunConfig::farmingGuild, ShortestPathHerbRunConfig::farmingGuildTravel),
	FORTIS("Civitas illa Fortis", 1582, 3094, 6192, VarbitID.FARMING_TRANSMIT_D, finished(Quest.CHILDREN_OF_THE_SUN),
		ShortestPathHerbRunConfig::fortis, ShortestPathHerbRunConfig::fortisTravel),
	HARMONY("Harmony Island", 3789, 2837, 15148, VarbitID.FARMING_TRANSMIT_B,
		client -> client.getVarbitValue(VarbitID.MORYTANIA_DIARY_ELITE_COMPLETE) == 1,
		ShortestPathHerbRunConfig::harmony, ShortestPathHerbRunConfig::harmonyTravel),
	HOSIDIUS("Hosidius", 1738, 3550, 6967, VarbitID.FARMING_TRANSMIT_D, client -> true,
		ShortestPathHerbRunConfig::hosidius, ShortestPathHerbRunConfig::hosidiusTravel),
	MORYTANIA("Morytania", 3605, 3529, 14391, VarbitID.FARMING_TRANSMIT_D, finished(Quest.PRIEST_IN_PERIL),
		ShortestPathHerbRunConfig::morytania, ShortestPathHerbRunConfig::morytaniaTravel),
	TROLL_STRONGHOLD("Troll Stronghold", 2826, 3694, 11321, VarbitID.FARMING_TRANSMIT_A,
		finished(Quest.MY_ARMS_BIG_ADVENTURE),
		ShortestPathHerbRunConfig::trollStronghold, ShortestPathHerbRunConfig::trollStrongholdTravel),
	WEISS("Weiss", 2848, 3934, 11325, VarbitID.FARMING_TRANSMIT_A, finished(Quest.MAKING_FRIENDS_WITH_MY_ARM),
		ShortestPathHerbRunConfig::weiss, ShortestPathHerbRunConfig::weissTravel);

	private final String name;
	private final WorldPoint tile;
	private final int varbit;
	private final String timeTrackingKey;
	private final Predicate<Client> unlocked;
	private final Predicate<ShortestPathHerbRunConfig> enabled;
	private final Function<ShortestPathHerbRunConfig, TravelMethod> travel;

	HerbPatch(String name, int x, int y, int region, int varbit, Predicate<Client> unlocked,
		Predicate<ShortestPathHerbRunConfig> enabled, Function<ShortestPathHerbRunConfig, TravelMethod> travel)
	{
		this.name = name;
		this.tile = new WorldPoint(x, y, 0);
		this.varbit = varbit;
		this.timeTrackingKey = region + "." + varbit;
		this.unlocked = unlocked;
		this.enabled = enabled;
		this.travel = travel;
	}

	private static Predicate<Client> finished(Quest quest)
	{
		return client -> quest.getState(client) == QuestState.FINISHED;
	}

	WorldPoint getTile()
	{
		return tile;
	}

	/** The varbit with the patch's state. Patches share them, so it's only this patch's while the player is near it. */
	int getVarbit()
	{
		return varbit;
	}

	/** The key the Time Tracking plugin saves the patch's state under. */
	String getTimeTrackingKey()
	{
		return timeTrackingKey;
	}

	/** Whether the player has done what the patch needs. Client thread only. */
	boolean isUnlocked(Client client)
	{
		return unlocked.test(client);
	}

	boolean isEnabled(ShortestPathHerbRunConfig config)
	{
		return enabled.test(config);
	}

	TravelMethod getTravel(ShortestPathHerbRunConfig config)
	{
		return travel.apply(config);
	}

	@Override
	public String toString()
	{
		return name;
	}
}
