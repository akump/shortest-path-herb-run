package com.shortestpathherbrun;

/** What to do next at a herb patch. */
enum PatchStep
{
	RAKE("Rake weeds"),
	PICK("Pick herbs"),
	CLEAR("Clear dead herbs"),
	/** In either order. */
	COMPOST_AND_PLANT("Compost and plant"),
	COMPOST("Add compost"),
	PLANT("Plant seed"),
	DONE("Done");

	private final String text;

	PatchStep(String text)
	{
		this.text = text;
	}

	/**
	 * @param compost whether there's still compost to add, and some to add
	 * @param seeds whether there may be seeds to plant
	 */
	static PatchStep next(PatchState state, boolean compost, boolean seeds)
	{
		switch (state)
		{
			case READY:
				return PICK;
			case DEAD:
				return CLEAR;
			case PLANTED:
				return compost ? COMPOST : DONE;
			default:
				if (!seeds)
				{
					return DONE;
				}
				return state == PatchState.WEEDS ? RAKE : compost ? COMPOST_AND_PLANT : PLANT;
		}
	}

	/** Whether it's time to use compost. */
	boolean usesCompost()
	{
		return this == COMPOST || this == COMPOST_AND_PLANT;
	}

	/** Whether it's time to use seeds. */
	boolean usesSeeds()
	{
		return this == PLANT || this == COMPOST_AND_PLANT;
	}

	@Override
	public String toString()
	{
		return text;
	}
}
