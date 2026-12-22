/*
 * Spell list and spellbooks from Spell Reminder (https://github.com/PortAGuy/thrall-helper),
 * Copyright (c) 2021, PortAGuy, BSD 2-Clause.
 */
package com.chatstatusbar.spells;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.SpriteID;

@Getter
@RequiredArgsConstructor
public enum Spell
{
	THRALL("Thrall", SpriteID.MagicNecroOn.RESURRECT_SUPERIOR_SKELETON, Spellbook.ARCEUUS),
	DEATH_CHARGE("Death Charge", SpriteID.MagicNecroOn.DEATH_CHARGE, Spellbook.ARCEUUS),
	MARK_OF_DARKNESS("Mark of Darkness", SpriteID.MagicNecroOn.MARK_OF_DARKNESS, Spellbook.ARCEUUS),
	SHADOW_VEIL("Shadow Veil", SpriteID.MagicNecroOn.SHADOW_VEIL, Spellbook.ARCEUUS),
	WARD_OF_ARCEUUS("Ward of Arceuus", SpriteID.MagicNecroOn.WARD_OF_ARCEUUS, Spellbook.ARCEUUS),
	CORRUPTION("Corruption", SpriteID.MagicNecroOn.GREATER_CORRUPTION, Spellbook.ARCEUUS),
	VILE_VIGOUR("Vile Vigour", SpriteID.MagicNecroOn.VILE_VIGOUR, Spellbook.ARCEUUS),
	VENGEANCE("Vengeance", SpriteID.LunarMagicOn.VENGEANCE, Spellbook.LUNAR),
	MAGIC_IMBUE("Magic Imbue", SpriteID.LunarMagicOn.MAGIC_IMBUE, Spellbook.LUNAR),
	CHARGE("Charge", SpriteID.Magicon2.CHARGE, Spellbook.STANDARD);

	/** Values of VarbitID.SPELLBOOK. */
	public enum Spellbook
	{
		STANDARD, ANCIENT, LUNAR, ARCEUUS
	}

	private final String label;
	private final int spriteId;
	private final Spellbook spellbook;

	@Override
	public String toString()
	{
		return label;
	}
}
