/*
 * Varbit ids and tick multipliers below are derived from RuneLite's Timers & Buffs plugin.
 * Copyright (c) 2017, Seth <Sethtroll3@gmail.com> and contributors, BSD 2-Clause.
 */
package com.chatstatusbar.boosts;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.ItemID;

@Getter
@RequiredArgsConstructor
public enum PotionTimer
{
	DIVINE_SUPER_COMBAT("Divine super combat", ItemID._4DOSEDIVINECOMBAT, Group.DIVINE),
	DIVINE_SUPER_ATTACK("Divine super attack", ItemID._4DOSEDIVINEATTACK, Group.DIVINE),
	DIVINE_SUPER_STRENGTH("Divine super strength", ItemID._4DOSEDIVINESTRENGTH, Group.DIVINE),
	DIVINE_SUPER_DEFENCE("Divine super defence", ItemID._4DOSEDIVINEDEFENCE, Group.DIVINE),
	DIVINE_RANGING("Divine ranging", ItemID._4DOSEDIVINERANGE, Group.DIVINE),
	DIVINE_MAGIC("Divine magic", ItemID._4DOSEDIVINEMAGIC, Group.DIVINE),
	DIVINE_BASTION("Divine bastion", ItemID._4DOSEDIVINEBASTION, Group.DIVINE),
	DIVINE_BATTLEMAGE("Divine battlemage", ItemID._4DOSEDIVINEBATTLEMAGE, Group.DIVINE),
	MOONLIGHT("Moonlight potion", ItemID._4DOSEMOONLIGHTPOTION, Group.DIVINE),
	OVERLOAD("Overload", ItemID.NZONE4DOSEOVERLOADPOTION, Group.OVERLOAD),
	OVERLOAD_RAID("Overload (raid)", ItemID.RAIDS_VIAL_OVERLOAD_STRONG_4, Group.OVERLOAD),
	BLIGHTED_OVERLOAD("Blighted overload", ItemID.DEADMAN4DOSEOVERLOAD, Group.OVERLOAD),
	SMELLING_SALTS("Smelling salts", ItemID.TOA_SUPPLY_STATS_2, Group.OVERLOAD),
	STAMINA("Stamina", ItemID._4DOSESTAMINA, Group.STAMINA),
	ANTIFIRE("Antifire", ItemID._4DOSE1ANTIDRAGON, Group.ANTIFIRE),
	SUPER_ANTIFIRE("Super antifire", ItemID._4DOSE3ANTIDRAGON, Group.ANTIFIRE),
	ANTIPOISON("Antipoison", ItemID._4DOSEANTIPOISON, Group.ANTIPOISON),
	ANTIVENOM("Anti-venom", ItemID.ANTIVENOM4, Group.ANTIPOISON),
	PRAYER_REGENERATION("Prayer regeneration", ItemID._4DOSE1PRAYER_REGENERATION, Group.OTHER),
	MENAPHITE_REMEDY("Menaphite remedy", ItemID._4DOSESTATRENEWAL, Group.OTHER),
	GOADING("Goading", ItemID._4DOSEGOADING, Group.OTHER),
	SURGE("Surge", ItemID._4DOSESURGE, Group.OTHER),
	IMBUED_HEART("Imbued/Saturated heart", ItemID.IMBUED_HEART, Group.OTHER);

	public enum Group
	{
		DIVINE("Divine & moonlight"),
		OVERLOAD("Overloads & salts"),
		STAMINA("Stamina"),
		ANTIFIRE("Antifires"),
		ANTIPOISON("Antipoison & anti-venom"),
		OTHER("Other (prayer regen, remedy, goading, surge, heart)");

		private final String label;

		Group(String label)
		{
			this.label = label;
		}

		@Override
		public String toString()
		{
			return label;
		}
	}

	private final String label;
	private final int itemId;
	private final Group group;
}
