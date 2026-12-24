package com.shortestpathherbrun;

import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Keybind;

@ConfigGroup(ShortestPathHerbRunConfig.GROUP)
public interface ShortestPathHerbRunConfig extends Config
{
	String GROUP = "shortestpathherbrun";
	/** What the keys of the patch and travel settings start with. */
	String PATCH_PREFIX = "patch_";
	String TRAVEL_PREFIX = "travel_";

	@ConfigSection(
		name = "Patches",
		description = "Which herb patches to visit",
		position = 10
	)
	String patchesSection = "patches";

	@ConfigSection(
		name = "Travel method",
		description = "How to get to each patch",
		position = 20
	)
	String travelSection = "travel";

	@ConfigItem(
		keyName = "startHotkey",
		name = "Start run",
		description = "Starts a herb run. During a run, works out the route again from where you are",
		position = 1
	)
	default Keybind startHotkey()
	{
		return new Keybind(KeyEvent.VK_H, InputEvent.SHIFT_DOWN_MASK);
	}

	@ConfigItem(
		keyName = "cancelHotkey",
		name = "Cancel run",
		description = "Cancels the current run and clears its path. The Cancel run button on screen does the same",
		position = 2
	)
	default Keybind cancelHotkey()
	{
		return new Keybind(KeyEvent.VK_X, InputEvent.SHIFT_DOWN_MASK);
	}

	@ConfigItem(
		keyName = "skipGrowing",
		name = "Skip growing herbs",
		description = "Leave out patches where herbs are still growing, as last seen by the Time Tracking plugin."
			+ " Turn off to visit every patch, ready or not",
		position = 3
	)
	default boolean skipGrowing()
	{
		return true;
	}

	@ConfigItem(
		keyName = "autoStart",
		name = "Start automatically",
		description = "Starts a run when you close the bank with herb seeds, a spade or seed dibber, and a teleport to a patch."
			+ " Only if a patch is ready, and once per trip: after a run, bank those items before the next one",
		position = 4
	)
	default boolean autoStart()
	{
		return false;
	}

	@ConfigItem(
		keyName = "finishPatch",
		name = "Finish patch first",
		description = "Shows the way to the next patch only once you've picked the herbs, added compost and planted a seed."
			+ " Highlights the compost and seeds to use. Skips compost or seeds you don't have",
		position = 5
	)
	default boolean finishPatch()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "ardougne",
		name = "Ardougne",
		description = "The herb patch north of East Ardougne",
		position = 1,
		section = patchesSection
	)
	default boolean ardougne()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "catherby",
		name = "Catherby",
		description = "The herb patch north of Catherby",
		position = 2,
		section = patchesSection
	)
	default boolean catherby()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "falador",
		name = "Falador",
		description = "The herb patch south of Falador",
		position = 3,
		section = patchesSection
	)
	default boolean falador()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "farmingGuild",
		name = "Farming Guild",
		description = "The herb patch in the Farming Guild. Needs 65 Farming",
		position = 4,
		section = patchesSection
	)
	default boolean farmingGuild()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "fortis",
		name = "Civitas illa Fortis",
		description = "The herb patch at Ortus Farm in Varlamore. Needs Children of the Sun",
		position = 5,
		section = patchesSection
	)
	default boolean fortis()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "harmony",
		name = "Harmony Island",
		description = "The herb patch on Harmony Island. Needs the elite Morytania diary",
		position = 6,
		section = patchesSection
	)
	default boolean harmony()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "hosidius",
		name = "Hosidius",
		description = "The herb patch in Hosidius",
		position = 7,
		section = patchesSection
	)
	default boolean hosidius()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "morytania",
		name = "Morytania",
		description = "The herb patch west of Port Phasmatys. Needs Priest in Peril",
		position = 8,
		section = patchesSection
	)
	default boolean morytania()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "trollStronghold",
		name = "Troll Stronghold",
		description = "The herb patch on the Troll Stronghold's roof. Needs My Arm's Big Adventure",
		position = 9,
		section = patchesSection
	)
	default boolean trollStronghold()
	{
		return true;
	}

	@ConfigItem(
		keyName = PATCH_PREFIX + "weiss",
		name = "Weiss",
		description = "The herb patch in Weiss. Needs Making Friends with My Arm",
		position = 10,
		section = patchesSection
	)
	default boolean weiss()
	{
		return true;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "ardougne",
		name = "Ardougne",
		description = "How to get to the Ardougne patch. If Shortest Path can't use it, its own route is taken instead",
		position = 1,
		section = travelSection
	)
	default TravelMethods.Ardougne ardougneTravel()
	{
		return TravelMethods.Ardougne.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "catherby",
		name = "Catherby",
		description = "How to get to the Catherby patch. If Shortest Path can't use it, its own route is taken instead",
		position = 2,
		section = travelSection
	)
	default TravelMethods.Catherby catherbyTravel()
	{
		return TravelMethods.Catherby.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "falador",
		name = "Falador",
		description = "How to get to the Falador patch. If Shortest Path can't use it, its own route is taken instead",
		position = 3,
		section = travelSection
	)
	default TravelMethods.Falador faladorTravel()
	{
		return TravelMethods.Falador.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "farmingGuild",
		name = "Farming Guild",
		description = "How to get to the Farming Guild patch. If Shortest Path can't use it, its own route is taken instead",
		position = 4,
		section = travelSection
	)
	default TravelMethods.FarmingGuild farmingGuildTravel()
	{
		return TravelMethods.FarmingGuild.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "fortis",
		name = "Civitas illa Fortis",
		description = "How to get to the Civitas illa Fortis patch. If Shortest Path can't use it, its own route is taken instead",
		position = 5,
		section = travelSection
	)
	default TravelMethods.Fortis fortisTravel()
	{
		return TravelMethods.Fortis.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "harmony",
		name = "Harmony Island",
		description = "How to get to the Harmony Island patch. If Shortest Path can't use it, its own route is taken instead",
		position = 6,
		section = travelSection
	)
	default TravelMethods.Harmony harmonyTravel()
	{
		return TravelMethods.Harmony.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "hosidius",
		name = "Hosidius",
		description = "How to get to the Hosidius patch. If Shortest Path can't use it, its own route is taken instead",
		position = 7,
		section = travelSection
	)
	default TravelMethods.Hosidius hosidiusTravel()
	{
		return TravelMethods.Hosidius.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "morytania",
		name = "Morytania",
		description = "How to get to the Morytania patch. If Shortest Path can't use it, its own route is taken instead",
		position = 8,
		section = travelSection
	)
	default TravelMethods.Morytania morytaniaTravel()
	{
		return TravelMethods.Morytania.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "trollStronghold",
		name = "Troll Stronghold",
		description = "How to get to the Troll Stronghold patch. If Shortest Path can't use it, its own route is taken instead",
		position = 9,
		section = travelSection
	)
	default TravelMethods.TrollStronghold trollStrongholdTravel()
	{
		return TravelMethods.TrollStronghold.SHORTEST_PATH;
	}

	@ConfigItem(
		keyName = TRAVEL_PREFIX + "weiss",
		name = "Weiss",
		description = "How to get to the Weiss patch. If Shortest Path can't use it, its own route is taken instead",
		position = 10,
		section = travelSection
	)
	default TravelMethods.Weiss weissTravel()
	{
		return TravelMethods.Weiss.SHORTEST_PATH;
	}
}
