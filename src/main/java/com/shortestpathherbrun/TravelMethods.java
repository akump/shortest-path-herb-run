package com.shortestpathherbrun;

import java.util.Set;
import net.runelite.api.coords.WorldPoint;

/**
 * The travel methods offered for each patch. A method covers everything that lands on its tiles: "Catherby teleport" is
 * the spell, the tablet and the house portal.
 *
 * <p>The tiles come from Shortest Path's src/main/resources/transports.
 */
public final class TravelMethods
{
	static final String SHORTEST_PATH = "Shortest Path decides";

	private TravelMethods()
	{
	}

	public enum Ardougne implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		ARDOUGNE_CLOAK("Ardougne cloak", 2665, 3374),
		ARDOUGNE_TELEPORT("Ardougne teleport", 2662, 3305),
		FISHING_GUILD_TELEPORT("Fishing Guild teleport", 2613, 3391),
		SKILLS_NECKLACE("Skills necklace", 2611, 3390),
		FAIRY_RING("Fairy ring (BLR)", 2740, 3351),
		TRINKET_OF_FAIRIES("Trinket of fairies", 2671, 3368);

		private final String name;
		private final Set<WorldPoint> landings;

		Ardougne(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Catherby implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		CATHERBY_TELEPORT("Catherby teleport", 2801, 3449),
		CAMELOT_TELEPORT("Camelot teleport", 2757, 3479),
		CHARTER_SHIP("Charter ship", 2792, 3414),
		TRINKET_OF_FAIRIES("Trinket of fairies", 2815, 3467);

		private final String name;
		private final Set<WorldPoint> landings;

		Catherby(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Falador implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		EXPLORERS_RING("Explorer's ring", 3052, 3291),
		DRAYNOR_MANOR_TELEPORT("Draynor Manor teleport", 3109, 3351),
		FALADOR_TELEPORT("Falador teleport", 2964, 3378),
		AMULET_OF_GLORY("Amulet of glory", 3105, 3251),
		RING_OF_WEALTH("Ring of wealth", 2995, 3375),
		SPIRIT_TREE("Spirit tree (Port Sarim)", 3058, 3257),
		TRINKET_OF_FAIRIES("Trinket of fairies", 3053, 3305);

		private final String name;
		private final Set<WorldPoint> landings;

		Falador(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum FarmingGuild implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		SKILLS_NECKLACE("Skills necklace / cape", 1248, 3719, 1248, 3725),
		SPIRIT_TREE("Spirit tree", 1251, 3750),
		FAIRY_RING("Fairy ring (CIR)", 1302, 3762),
		MINECART("Minecart", 1218, 3737),
		BATTLEFRONT_TELEPORT("Battlefront teleport", 1347, 3740),
		TRINKET_OF_FAIRIES("Trinket of fairies", 1236, 3732);

		private final String name;
		private final Set<WorldPoint> landings;

		FarmingGuild(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Fortis implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		HUNTER_CAPE("Hunter cape", 1558, 3046),
		QUETZAL("Quetzal (Hunter Guild)", 1585, 3053),
		FORTIS_TELEPORT("Civitas illa Fortis teleport", 1681, 3133),
		FAIRY_RING("Fairy ring (AJP)", 1651, 3010),
		TRINKET_OF_FAIRIES("Trinket of fairies", 1593, 3099);

		private final String name;
		private final Set<WorldPoint> landings;

		Fortis(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Harmony implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		HARMONY_TELEPORT("Harmony Island teleport", 3797, 2866),
		TRINKET_OF_FAIRIES("Trinket of fairies", 3792, 2840);

		private final String name;
		private final Set<WorldPoint> landings;

		Harmony(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Hosidius implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		XERICS_TALISMAN("Xeric's talisman", 1752, 3566),
		HOUSE_TELEPORT("House teleport (Hosidius)", 1743, 3517, 1744, 3517),
		SPIRIT_TREE("Spirit tree", 1693, 3540),
		TITHE_FARM("Tithe Farm teleport", 1792, 3501),
		KHAREDSTS_MEMOIRS("Kharedst's memoirs", 1714, 3611),
		FAIRY_RING("Fairy ring (AKR)", 1826, 3540),
		TRINKET_OF_FAIRIES("Trinket of fairies", 1741, 3552);

		private final String name;
		private final Set<WorldPoint> landings;

		Hosidius(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Morytania implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		ECTOPHIAL("Ectophial", 3660, 3522),
		FAIRY_RING("Fairy ring (ALQ)", 3597, 3495),
		FENKENSTRAINS_TELEPORT("Fenkenstrain's teleport", 3548, 3529),
		TRINKET_OF_FAIRIES("Trinket of fairies", 3596, 3524);

		private final String name;
		private final Set<WorldPoint> landings;

		Morytania(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum TrollStronghold implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		STONY_BASALT("Stony basalt", 2845, 3694, 2837, 3695),
		TROLLHEIM_TELEPORT("Trollheim teleport", 2890, 3679),
		TRINKET_OF_FAIRIES("Trinket of fairies", 2825, 3684);

		private final String name;
		private final Set<WorldPoint> landings;

		TrollStronghold(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}

	public enum Weiss implements TravelMethod
	{
		SHORTEST_PATH(TravelMethods.SHORTEST_PATH),
		ICY_BASALT("Icy basalt", 2846, 3938),
		TRINKET_OF_FAIRIES("Trinket of fairies", 2848, 3930);

		private final String name;
		private final Set<WorldPoint> landings;

		Weiss(String name, int... landings)
		{
			this.name = name;
			this.landings = TravelMethod.at(landings);
		}

		@Override
		public Set<WorldPoint> landings()
		{
			return landings;
		}

		@Override
		public String toString()
		{
			return name;
		}
	}
}
