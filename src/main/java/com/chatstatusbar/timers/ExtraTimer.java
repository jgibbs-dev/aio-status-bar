/*
 * Timer list, durations and detection ported from RuneLite's Timers & Buffs plugin
 * (Copyright (c) 2017, Seth <Sethtroll3@gmail.com> and contributors, BSD 2-Clause).
 */
package com.chatstatusbar.timers;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.SpriteID;

/** Timers beyond potions and spells. Icons are bundled as {@code icons/timer/<NAME>.png}. */
@Getter
@RequiredArgsConstructor
public enum ExtraTimer
{
	// ---- Combat row ----
	GRAVESTONE("Gravestone", true, -1, -1, false),
	CANNON("Cannon", true, ItemID.TWPART3, -1, false),
	CANNON_REPAIR("Broken cannon", true, ItemID.MCANNONTOOLKIT, -1, false),
	FROZEN_ICE("Frozen", true, -1, SpriteID.Magicon2.ICE_BARRAGE, true),
	FROZEN_BIND("Bound", true, -1, SpriteID.Magicon2.ENTANGLE, true),
	TELEBLOCK("Teleblock", true, -1, SpriteID.Magicon2.TELE_BLOCK, false),
	STAFF_OF_THE_DEAD("Staff of the dead", true, ItemID.SOTD, -1, false),
	DRAGONFIRE_SHIELD("Dragonfire shield", true, ItemID.DRAGONFIRE_SHIELD, -1, false),
	LIQUID_ADRENALINE("Liquid adrenaline", true, ItemID.TOA_SUPPLY_ENERGY_2, -1, false),
	SILK_DRESSING("Silk dressing", true, ItemID.TOA_SUPPLY_HEAL_OVERTIME_2, -1, true),
	BLESSED_CRYSTAL_SCARAB("Blessed crystal scarab", true, ItemID.TOA_SUPPLY_PRAYER_OVERTIME_2, -1, true),
	SMOULDERING_HEART("Smouldering heart", true, ItemID.SMOULDERING_HEART, -1, false),
	SMOULDERING_GLAND("Smouldering gland", true, ItemID.SMOULDERING_GLAND, -1, false),
	PRAYER_ENHANCE("Prayer enhance", true, ItemID.RAIDS_VIAL_PRAYER_WEAK_4, -1, true),

	// ---- Skilling row ----
	PICKPOCKET_STUN("Stunned", false, -1, SpriteID.Staticons.THIEVING, true),
	SPELLBOOK_SWAP("Spellbook swap", false, -1, SpriteID.LunarMagicOn.SPELLBOOK_SWAP, false),
	FARMERS_AFFINITY("Farmer's affinity", false, ItemID.GRAIN, -1, false),
	HOME_TELEPORT("Home teleport", false, -1, SpriteID.Magicon2.LUMBRIDGE_HOME_TELEPORT, false),
	MINIGAME_TELEPORT("Minigame teleport", false, -1, SpriteID.SideiconsInterface.MINIGAMES, false);

	private final String label;
	/** Combat row (true) or skilling row (false). */
	private final boolean combat;
	/** Fallback game icon if the bundled one is missing: an item id, or -1. */
	private final int itemId;
	/** Fallback game icon: a sprite id, or -1. */
	private final int spriteId;
	private final boolean removedOnDeath;
}
