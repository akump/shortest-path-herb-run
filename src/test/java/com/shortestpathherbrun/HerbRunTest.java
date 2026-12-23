package com.shortestpathherbrun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import net.runelite.api.coords.WorldPoint;
import org.junit.Test;

public class HerbRunTest
{
	private static final WorldPoint LUMBRIDGE = new WorldPoint(3222, 3218, 0);
	private static final WorldPoint ECTOFUNTUS = new WorldPoint(3660, 3522, 0);
	private static final ShortestPathHerbRunConfig DEFAULTS = new ShortestPathHerbRunConfig()
	{
	};

	private static HerbRun run(HerbPatch... patches)
	{
		return new HerbRun(Set.of(patches), patch -> patch == HerbPatch.MORYTANIA
			? TravelMethods.Morytania.ECTOPHIAL : patch.getTravel(DEFAULTS));
	}

	@Test
	public void everyPatchStartsOnWithShortestPathDeciding()
	{
		for (HerbPatch patch : HerbPatch.values())
		{
			assertTrue(patch.isEnabled(DEFAULTS));
			assertTrue(patch.getTravel(DEFAULTS).landings().isEmpty());
		}
		final HerbRun run = new HerbRun(EnumSet.allOf(HerbPatch.class), patch -> patch.getTravel(DEFAULTS));
		assertEquals(HerbPatch.values().length, run.targets(LUMBRIDGE).size());
	}

	@Test
	public void travelMethodIsUsedThenThePatchIsWalkedTo()
	{
		final HerbRun run = run(HerbPatch.MORYTANIA, HerbPatch.FALADOR);
		assertEquals(Map.of(ECTOFUNTUS, HerbPatch.MORYTANIA, HerbPatch.FALADOR.getTile(), HerbPatch.FALADOR),
			run.targets(LUMBRIDGE));

		assertTrue(run.travelTo(HerbPatch.MORYTANIA, ECTOFUNTUS, Set.of(ECTOFUNTUS)));
		assertEquals(Set.of(ECTOFUNTUS), run.legTargets());
		assertFalse(run.landed(LUMBRIDGE));
		assertTrue(run.landed(ECTOFUNTUS.dx(2)));
		assertEquals(Set.of(HerbPatch.MORYTANIA.getTile()), run.legTargets());
		assertFalse("only once", run.landed(ECTOFUNTUS));
		// Working out the route again from here must not go back to the Ectofuntus
		assertTrue(run.targets(ECTOFUNTUS).containsKey(HerbPatch.MORYTANIA.getTile()));
	}

	@Test
	public void travelMethodThatIsNotOnTheRouteIsDropped()
	{
		final HerbRun run = run(HerbPatch.MORYTANIA);
		assertFalse(run.travelTo(HerbPatch.MORYTANIA, ECTOFUNTUS, Set.of(new WorldPoint(3597, 3495, 0))));
		assertEquals(Set.of(HerbPatch.MORYTANIA.getTile()), run.targets(LUMBRIDGE).keySet());
		assertTrue(run.travelTo(HerbPatch.MORYTANIA, HerbPatch.MORYTANIA.getTile(), Set.of()));
		assertNull(run.getVia());
	}

	@Test
	public void routesThatEndBesideAPatchAreForThatPatch()
	{
		final Set<WorldPoint> asked = new HerbRun(EnumSet.allOf(HerbPatch.class), patch -> patch.getTravel(DEFAULTS))
			.targets(LUMBRIDGE).keySet();
		for (HerbPatch patch : HerbPatch.values())
		{
			assertEquals(patch.getTile(), HerbRun.closest(asked, patch.getTile().dy(-1)));
		}
	}

	@Test
	public void unreachableTravelMethodsAreDroppedOnce()
	{
		final HerbRun run = run(HerbPatch.MORYTANIA);
		assertTrue(run.dropMethods(LUMBRIDGE));
		assertFalse(run.dropMethods(LUMBRIDGE));
	}

	@Test
	public void patchesAreTickedOffInAnyOrder()
	{
		final HerbRun run = run(HerbPatch.MORYTANIA, HerbPatch.FALADOR);
		run.travelTo(HerbPatch.MORYTANIA, ECTOFUNTUS, Set.of(ECTOFUNTUS));
		assertFalse(run.reach(LUMBRIDGE));
		assertTrue(run.reach(HerbPatch.FALADOR.getTile().dx(4)));
		assertEquals(HerbPatch.MORYTANIA, run.getNext());
		assertFalse("wrong floor", run.reach(HerbPatch.MORYTANIA.getTile().dz(1)));
		assertTrue(run.reach(HerbPatch.MORYTANIA.getTile()));
		assertNull(run.getNext());
		assertTrue(run.getRemaining().isEmpty());
	}
}
