package com.shortestpathherbrun;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;
import java.util.Map;
import java.util.Set;
import net.runelite.api.Item;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.gameval.ItemID;
import org.junit.Test;

public class PatchStepTest
{
	private static final HerbPatch PATCH = HerbPatch.WEISS;

	/** A run at a patch whose state can be trusted. */
	private static HerbRun arrived(PatchState state)
	{
		final HerbRun run = new HerbRun(Set.of(PATCH, HerbPatch.FALADOR), patch -> TravelMethods.Morytania.ECTOPHIAL);
		assertTrue(run.arrive(PATCH.getTile().dx(3)));
		for (int i = 0; i < HerbRun.SETTLE_TICKS; i++)
		{
			assertFalse(run.tend(state, true, true));
			assertNull(run.getStep());
		}
		return run;
	}

	private static void assertStep(PatchStep step, HerbRun run, PatchState state)
	{
		assertFalse(run.tend(state, true, true));
		assertEquals(step, run.getStep());
		assertEquals(PATCH, run.getNext());
	}

	@Test
	public void states()
	{
		assertEquals(PatchState.WEEDS, PatchState.of(0));
		assertEquals(PatchState.EMPTY, PatchState.of(3));
		assertEquals(PatchState.PLANTED, PatchState.of(4));
		assertEquals(PatchState.READY, PatchState.of(8));
		assertEquals(PatchState.READY, PatchState.of(66));
		assertEquals(PatchState.WEEDS, PatchState.of(67));
		assertEquals(PatchState.PLANTED, PatchState.of(68));
		assertEquals(PatchState.READY, PatchState.of(109));
		assertEquals("diseased", PatchState.PLANTED, PatchState.of(140));
		assertEquals(PatchState.DEAD, PatchState.of(170));
		assertEquals("diseased huasca", PatchState.PLANTED, PatchState.of(173));
		assertEquals(PatchState.WEEDS, PatchState.of(176));
	}

	@Test
	public void patchIsFinishedOncePickedCompostedAndPlanted()
	{
		final HerbRun run = arrived(PatchState.READY);
		assertStep(PatchStep.PICK, run, PatchState.READY);
		assertStep(PatchStep.COMPOST_AND_PLANT, run, PatchState.EMPTY);
		run.compost();
		assertStep(PatchStep.PLANT, run, PatchState.EMPTY);
		assertTrue(run.tend(PatchState.PLANTED, true, true));
		assertEquals(Set.of(HerbPatch.FALADOR), run.getRemaining());
		assertNull(run.getCurrent());
		assertNull(run.getStep());
	}

	@Test
	public void compostCanComeAfterTheSeed()
	{
		final HerbRun run = arrived(PatchState.EMPTY);
		assertStep(PatchStep.COMPOST_AND_PLANT, run, PatchState.EMPTY);
		assertStep(PatchStep.COMPOST, run, PatchState.PLANTED);
		run.compost();
		assertTrue(run.tend(PatchState.PLANTED, true, false));
	}

	@Test
	public void herbsThatWereAlreadyGrowingAreLeftAlone()
	{
		assertTrue(arrived(PatchState.PLANTED).tend(PatchState.PLANTED, true, true));
	}

	@Test
	public void previousPatchesStateIsIgnoredOnArrival()
	{
		assertStep(PatchStep.PICK, arrived(PatchState.PLANTED), PatchState.READY);
	}

	@Test
	public void missingItemsDoNotHoldUpTheRun()
	{
		final HerbRun run = arrived(PatchState.READY);
		assertFalse(run.tend(PatchState.READY, false, false));
		assertFalse("no compost", run.tend(PatchState.EMPTY, false, true));
		assertEquals(PatchStep.PLANT, run.getStep());
		assertTrue("no seeds", run.tend(PatchState.EMPTY, true, false));
	}

	@Test
	public void leavingKeepsThePatchAndItsCompost()
	{
		final HerbRun run = arrived(PatchState.EMPTY);
		assertStep(PatchStep.COMPOST_AND_PLANT, run, PatchState.EMPTY);
		run.compost();
		assertFalse("tool leprechaun", run.leave(PATCH.getTile().dx(15)));
		assertTrue(run.leave(new WorldPoint(3222, 3218, 0)));
		assertNull(run.getCurrent());
		assertTrue(run.getRemaining().contains(PATCH));

		assertTrue(run.arrive(PATCH.getTile()));
		for (int i = 0; i < HerbRun.SETTLE_TICKS; i++)
		{
			run.tend(PatchState.EMPTY, true, true);
		}
		assertStep(PatchStep.PLANT, run, PatchState.EMPTY);
	}

	@Test
	public void compostAndSeedsAreHighlightedUntilUsed()
	{
		assertTrue(PatchStep.COMPOST_AND_PLANT.usesCompost());
		assertTrue(PatchStep.COMPOST_AND_PLANT.usesSeeds());
		assertTrue(PatchStep.COMPOST.usesCompost());
		assertFalse("already planted", PatchStep.COMPOST.usesSeeds());
		assertTrue(PatchStep.PLANT.usesSeeds());
		assertFalse("already composted", PatchStep.PLANT.usesCompost());
	}

	@Test
	public void warningsStopOnceNothingLeftNeedsTheItem()
	{
		final HerbRun run = arrived(PatchState.EMPTY);
		assertStep(PatchStep.COMPOST_AND_PLANT, run, PatchState.EMPTY);
		run.compost();
		assertTrue("Falador", run.needsCompost());
		run.removeIf(patch -> patch == HerbPatch.FALADOR);
		assertFalse(run.needsCompost());
		assertTrue(run.needsSeeds());
	}

	@Test
	public void fertileSoilRunes()
	{
		final Item astral = new Item(ItemID.ASTRALRUNE, 3);
		final Item nature = new Item(ItemID.NATURERUNE, 2);
		final Item[] none = {};
		assertTrue(FertileSoilRunes.areEnough(new Item[]{astral, nature, new Item(ItemID.EARTHRUNE, 15)}, null, Map.of()));
		assertFalse(FertileSoilRunes.areEnough(new Item[]{astral, nature, new Item(ItemID.EARTHRUNE, 14)}, null, Map.of()));
		assertFalse(FertileSoilRunes.areEnough(none, none, Map.of()));
		assertTrue("staff", FertileSoilRunes.areEnough(new Item[]{astral, nature},
			new Item[]{new Item(ItemID.STAFF_OF_EARTH, 1)}, Map.of()));
		assertTrue("all in the pouch", FertileSoilRunes.areEnough(none, none,
			Map.of(ItemID.ASTRALRUNE, 50, ItemID.NATURERUNE, 50, ItemID.DUSTRUNE, 50)));
		assertTrue("split", FertileSoilRunes.areEnough(new Item[]{astral, new Item(ItemID.EARTHRUNE, 10)}, none,
			Map.of(ItemID.NATURERUNE, 2, ItemID.EARTHRUNE, 5)));
		assertFalse("no astral runes", FertileSoilRunes.areEnough(none, none,
			Map.of(ItemID.NATURERUNE, 50, ItemID.EARTHRUNE, 50)));
	}

	@Test
	public void compostMessages()
	{
		assertTrue(Compost.isTreated("You treat the herb patch with ultracompost."));
		assertTrue(Compost.isTreated("You treat the herb patch with compost."));
		assertTrue(Compost.isTreated("The herb patch has been treated with supercompost."));
		assertTrue(Compost.isTreated("This herb patch has already been treated with ultracompost."));
		assertTrue(Compost.isTreated(
			"This is a herb patch. The soil has been treated with ultracompost. The patch is empty and weeded."));
		assertFalse(Compost.isTreated(
			"This is a very special herb patch. The soil has not been treated. The patch is empty and weeded."));
		assertFalse(Compost.isTreated("You treat the allotment with ultracompost."));
	}

	@Test
	public void seedBoxIsOnlyHighlightedWithoutLooseSeeds()
	{
		final Item box = new Item(ItemID.SEED_BOX, 1);
		final Item seed = new Item(ItemID.RANARR_SEED, 2);
		assertTrue(HerbSeeds.isSource(ItemID.RANARR_SEED, new Item[]{box, seed}));
		assertFalse(HerbSeeds.isSource(ItemID.SEED_BOX, new Item[]{box, seed}));
		assertTrue(HerbSeeds.isSource(ItemID.SEED_BOX, new Item[]{box}));
	}
}
