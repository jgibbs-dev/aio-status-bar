package com.chatstatusbar;

import com.chatstatusbar.boosts.PotionTimer;
import com.chatstatusbar.farming.FarmType;
import com.chatstatusbar.spells.Spell;
import java.util.EnumSet;
import java.util.Set;

/** Turns the per-item checkboxes in {@link ChatStatusBarConfig} back into sets. */
public final class ConfigSelection
{
	private ConfigSelection()
	{
	}

	public static Set<FarmType> farmTypes(ChatStatusBarConfig c)
	{
		Set<FarmType> out = EnumSet.noneOf(FarmType.class);
		for (FarmType t : FarmType.values())
		{
			if (enabled(c, t))
			{
				out.add(t);
			}
		}
		return out;
	}

	public static Set<PotionTimer.Group> potionGroups(ChatStatusBarConfig c)
	{
		Set<PotionTimer.Group> out = EnumSet.noneOf(PotionTimer.Group.class);
		for (PotionTimer.Group g : PotionTimer.Group.values())
		{
			if (enabled(c, g))
			{
				out.add(g);
			}
		}
		return out;
	}

	public static Set<Spell> spells(ChatStatusBarConfig c)
	{
		Set<Spell> out = EnumSet.noneOf(Spell.class);
		for (Spell s : Spell.values())
		{
			if (enabled(c, s))
			{
				out.add(s);
			}
		}
		return out;
	}

	private static boolean enabled(ChatStatusBarConfig c, FarmType t)
	{
		switch (t)
		{
			case BIRD_HOUSE:
				return c.farmBirdHouse();
			case FARMING_CONTRACT:
				return c.farmFarmingContract();
			case HERB:
				return c.farmHerb();
			case TREE:
				return c.farmTree();
			case FRUIT_TREE:
				return c.farmFruitTree();
			case ALLOTMENT:
				return c.farmAllotment();
			case FLOWER:
				return c.farmFlower();
			case BUSH:
				return c.farmBush();
			case HOPS:
				return c.farmHops();
			case GRAPE:
				return c.farmGrape();
			case HARDWOOD:
				return c.farmHardwood();
			case REDWOOD:
				return c.farmRedwood();
			case CALQUAT:
				return c.farmCalquat();
			case CELASTRUS:
				return c.farmCelastrus();
			case CACTUS:
				return c.farmCactus();
			case SEAWEED:
				return c.farmSeaweed();
			case CORAL:
				return c.farmCoral();
			case MUSHROOM:
				return c.farmMushroom();
			case BELLADONNA:
				return c.farmBelladonna();
			case CRYSTAL:
				return c.farmCrystal();
			case HESPORI:
				return c.farmHespori();
			case ANIMA:
				return c.farmAnima();
			case GIANT_COMPOST:
				return c.farmGiantCompost();
			default:
				return false;
		}
	}

	private static boolean enabled(ChatStatusBarConfig c, PotionTimer.Group g)
	{
		switch (g)
		{
			case DIVINE:
				return c.potionDivine();
			case OVERLOAD:
				return c.potionOverload();
			case STAMINA:
				return c.potionStamina();
			case ANTIFIRE:
				return c.potionAntifire();
			case ANTIPOISON:
				return c.potionAntipoison();
			case OTHER:
				return c.potionOther();
			default:
				return false;
		}
	}

	private static boolean enabled(ChatStatusBarConfig c, Spell s)
	{
		switch (s)
		{
			case THRALL:
				return c.spellThrall();
			case DEATH_CHARGE:
				return c.spellDeathCharge();
			case MARK_OF_DARKNESS:
				return c.spellMarkOfDarkness();
			case SHADOW_VEIL:
				return c.spellShadowVeil();
			case WARD_OF_ARCEUUS:
				return c.spellWardOfArceuus();
			case CORRUPTION:
				return c.spellCorruption();
			case VILE_VIGOUR:
				return c.spellVileVigour();
			case VENGEANCE:
				return c.spellVengeance();
			case MAGIC_IMBUE:
				return c.spellMagicImbue();
			case CHARGE:
				return c.spellCharge();
			default:
				return false;
		}
	}
}
