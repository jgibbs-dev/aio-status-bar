package com.chatstatusbar.farming;

import com.chatstatusbar.farming.runelite.farming.Tab;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Things the bar can report as ready. Mirrors the per-type toggles of Time Tracking Reminder.
 */
@Getter
@RequiredArgsConstructor
public enum FarmType
{
	BIRD_HOUSE("Birdhouses", Tab.BIRD_HOUSE),
	FARMING_CONTRACT("Contract", null),
	HERB("Herbs", Tab.HERB),
	TREE("Trees", Tab.TREE),
	FRUIT_TREE("Fruit trees", Tab.FRUIT_TREE),
	ALLOTMENT("Allotments", Tab.ALLOTMENT),
	FLOWER("Flowers", Tab.FLOWER),
	BUSH("Bushes", Tab.BUSH),
	HOPS("Hops", Tab.HOPS),
	GRAPE("Grapes", Tab.GRAPE),
	HARDWOOD("Hardwood", Tab.HARDWOOD),
	REDWOOD("Redwood", Tab.REDWOOD),
	CALQUAT("Calquat", Tab.CALQUAT),
	CELASTRUS("Celastrus", Tab.CELASTRUS),
	CACTUS("Cactus", Tab.CACTUS),
	SEAWEED("Seaweed", Tab.SEAWEED),
	CORAL("Coral", Tab.CORAL),
	MUSHROOM("Mushroom", Tab.MUSHROOM),
	BELLADONNA("Belladonna", Tab.BELLADONNA),
	CRYSTAL("Crystal", Tab.CRYSTAL),
	HESPORI("Hespori", Tab.HESPORI),
	ANIMA("Anima", Tab.ANIMA),
	GIANT_COMPOST("Giant compost", Tab.BIG_COMPOST);

	private final String label;
	/** Time tracking tab, or null for the farming contract. */
	private final Tab tab;

	@Override
	public String toString()
	{
		return label;
	}
}
