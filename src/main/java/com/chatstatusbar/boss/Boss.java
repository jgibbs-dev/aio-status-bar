/*
 * Boss list, icons, attack timeouts and kill-count chat strings ported from Bossing Info
 * (https://github.com/Mrnice98/BossingInfo), Copyright (c) 2020, MrNice98, BSD 2-Clause.
 */
package com.chatstatusbar.boss;

import com.google.common.collect.ImmutableMap;
import java.util.Map;
import lombok.Getter;
import net.runelite.api.ItemID;

@Getter
public enum Boss
{
	// Bosses where the game prints a kill / completion time. timeFirst = the time line arrives before the KC line.
	PHANTOM_MUSPAH("Phantom Muspah", ItemID.MUPHIN, true, false, "Your Phantom Muspah kill count is:"),
	ZULRAH("Zulrah", ItemID.PET_SNAKELING_12940, true, false, "Your Zulrah kill count is:"),
	AMOXLIATL("Amoxliatl", ItemID.MOXI, true, false, "Your Amoxliatl kill count is:"),
	HUEYCOATL("Hueycoatl", ItemID.HUBERTE, true, false, "Your Hueycoatl kill count is:"),
	ARAXXOR("Araxxor", ItemID.NID, true, false, "Your Araxxor kill count is:"),
	ROYAL_TITANS("Royal Titans", ItemID.BRAN, true, false, "Your Royal Titans kill count is:"),
	YAMA("Yama", ItemID.YAMI, true, false, "Your Yama success count is:"),
	SHELLBANE_GRYPHON("Shellbane Gryphon", ItemID.GULLIVER, true, false, "Your Shellbane Gryphon kill count is:"),
	MAGGOT_KING("Maggot King", ItemID.MAGGOT_MARQUESS, true, false, "Your Maggot King kill count is:"),
	BRUTUS("Brutus", ItemID.BEEF, true, false, "Your Brutus kill count is:"),
	MAD_ANGEL("Mad Angel", ItemID.AGGY, true, false, "Your Mad Angel kill count is:"),
	DUKE_SUCELLUS("Duke Sucellus", ItemID.BARON, true, false, "Your Duke Sucellus kill count is:"),
	VARDORVIS("Vardorvis", ItemID.BUTCH, true, false, "Your Vardorvis kill count is:"),
	THE_WHISPERER("The Whisperer", ItemID.WISP, true, false, "Your Whisperer kill count is:"),
	THE_LEVIATHAN("The Leviathan", ItemID.LILVIATHAN, true, false, "Your Leviathan kill count is:"),
	CHAMBERS("Chambers", ItemID.OLMLET, true, true, "Your completed Chambers of Xeric count is:"),
	CM_CHAMBERS("CM Chambers", ItemID.TEKTINY, true, true, "Your completed Chambers of Xeric Challenge Mode count is:"),
	TOA_NORMAL("ToA", ItemID.TUMEKENS_GUARDIAN, true, true, "Your completed Tombs of Amascut count is:"),
	TOA_EXPERT("ToA Expert", ItemID.AKKHITO, true, true, "Your completed Tombs of Amascut: Expert Mode count is:"),
	COLOSSEUM("Colosseum", ItemID.SMOL_HEREDIT, true, true, "Your Sol Heredit kill count is:"),
	GAUNTLET("Gauntlet", ItemID.YOUNGLLEF, true, true, "Your Gauntlet completion count is:"),
	CORRUPTED_GAUNTLET("Corrupted Gauntlet", ItemID.CORRUPTED_YOUNGLLEF, true, true, "Your Corrupted Gauntlet completion count is:"),
	THEATRE_OF_BLOOD("Theatre of Blood", ItemID.LIL_ZIK, true, true, "Your completed Theatre of Blood count is:"),
	THEATRE_OF_BLOOD_HM("Theatre of Blood HM", ItemID.LIL_SOT, true, true, "Your completed Theatre of Blood: Hard Mode count is:"),
	VORKATH("Vorkath", ItemID.VORKI, true, false, "Your Vorkath kill count is:"),
	HYDRA("Alchemical Hydra", ItemID.IKKLE_HYDRA_22748, true, false, "Your Alchemical Hydra kill count is:"),
	GROTESQUE_GUARDIANS("Grotesque Guardians", ItemID.NOON, true, true, "Your Grotesque Guardians kill count is:"),
	NIGHTMARE("Nightmare", ItemID.LITTLE_NIGHTMARE, true, false, "Your Nightmare kill count is:"),
	PHOSANIS_NIGHTMARE("Phosani's Nightmare", ItemID.PARASITIC_EGG, true, false, "Your Phosani's Nightmare kill count is:"),
	TZTOK_JAD("TzTok-Jad", ItemID.TZREKJAD, true, false, "Your TzTok-Jad kill count is:"),
	TZKAL_ZUK("TzKal-Zuk", ItemID.TZREKZUK, true, false, "Your TzKal-Zuk kill count is:"),
	NEX("Nex", ItemID.NEXLING, true, false, "Your Nex kill count is:"),

	// Bosses timed from your first hitsplat; attack timeout in game ticks resets the fight timer.
	GIANT_MOLE("Giant Mole", ItemID.BABY_MOLE, 220, "Your Giant Mole kill count is:"),
	SARACHNIS("Sarachnis", ItemID.SRARACHA, 220, "Your Sarachnis kill count is:"),
	ABYSSAL_SIRE("Abyssal Sire", ItemID.ABYSSAL_ORPHAN, 300, "Your Abyssal Sire kill count is:"),
	COMMANDER_ZILYANA("Commander Zilyana", ItemID.PET_ZILYANA, 120, "Your Commander Zilyana kill count is:"),
	GENERAL_GRAARDOR("General Graardor", ItemID.PET_GENERAL_GRAARDOR, 120, "Your General Graardor kill count is:"),
	KREEARRA("Kree'arra", ItemID.PET_KREEARRA, 120, "Your Kree'arra kill count is:"),
	KRIL_TSUTSAROTH("K'ril Tsutsaroth", ItemID.PET_KRIL_TSUTSAROTH, 120, "Your K'ril Tsutsaroth kill count is:"),
	KRAKEN("Kraken", ItemID.PET_KRAKEN, 220, "Your Kraken kill count is:", "Enormous Tentacle"),
	THERMY("Thermonuclear smoke devil", ItemID.PET_SMOKE_DEVIL, 220, "Your Thermonuclear Smoke Devil kill count is:"),
	CERBERUS("Cerberus", ItemID.HELLPUPPY, 150, "Your Cerberus kill count is:"),
	KING_BLACK_DRAGON("King Black Dragon", ItemID.PRINCE_BLACK_DRAGON, 120, "Your King Black Dragon kill count is:"),
	SCORPIA("Scorpia", ItemID.SCORPIAS_OFFSPRING, 250, "Your Scorpia kill count is:"),
	CHAOS_FANATIC("Chaos Fanatic", ItemID.ANCIENT_STAFF, 250, "Your Chaos Fanatic kill count is:"),
	CRAZY_ARCHAEOLOGIST("Crazy archaeologist", ItemID.FEDORA, 250, "Your Crazy Archaeologist kill count is:"),
	CHAOS_ELEMENTAL("Chaos Elemental", ItemID.PET_CHAOS_ELEMENTAL, 250, "Your Chaos Elemental kill count is:"),
	CALLISTO("Callisto", ItemID.CALLISTO_CUB, 250, "Your Callisto kill count is:"),
	ARTIO("Artio", ItemID.CALLISTO_CUB_27649, 250, "Your Artio kill count is:"),
	VETION("Vet'ion", ItemID.VETION_JR_13180, 350, "Your Vet'ion kill count is:", "Vet'ion Reborn"),
	CALVARION("Calvar'ion", ItemID.VETION_JR_27650, 350, "Your Calvar'ion kill count is:"),
	VENENATIS("Venenatis", ItemID.VENENATIS_SPIDERLING, 250, "Your Venenatis kill count is:"),
	SPINDEL("Spindel", ItemID.VENENATIS_SPIDERLING_27648, 250, "Your Spindel kill count is:"),
	SCURRIUS("Scurrius", ItemID.SCURRY, 250, "Your Scurrius kill count is:"),
	BARROWS("Barrows", ItemID.BARROWS_TELEPORT, 1500, "Your Barrows chest count is:",
		"Verac the Defiled", "Torag the Corrupted", "Karil the Tainted", "Guthan the Infested",
		"Dharok the Wretched", "Ahrim the Blighted"),
	DERANGED_ARCHAEOLOGIST("Deranged archaeologist", ItemID.UNIDENTIFIED_RARE_FOSSIL, 120, "Your Deranged Archaeologist kill count is:"),
	KALPHITE_QUEEN("Kalphite Queen", ItemID.KALPHITE_PRINCESS, 400, "Your Kalphite Queen kill count is:"),
	CORPOREAL_BEAST("Corporeal Beast", ItemID.PET_CORPOREAL_CRITTER, 400, "Your Corporeal Beast kill count is:"),
	DAGANNOTH_PRIME("Dagannoth Prime", ItemID.PET_DAGANNOTH_PRIME, 15, "Your Dagannoth Prime kill count is:"),
	DAGANNOTH_REX("Dagannoth Rex", ItemID.PET_DAGANNOTH_REX, 15, "Your Dagannoth Rex kill count is:"),
	DAGANNOTH_SUPREME("Dagannoth Supreme", ItemID.PET_DAGANNOTH_SUPREME, 15, "Your Dagannoth Supreme kill count is:");

	private final String displayName;
	private final int iconItemId;
	/** The game prints a duration for this boss. */
	private final boolean timed;
	/** The duration line arrives before the kill-count line (raids, Gauntlet, etc.). */
	private final boolean timeFirst;
	/** Ticks without a hitsplat before an untimed fight is considered abandoned. */
	private final int attackTimeoutTicks;
	private final String kcIdentifier;
	private final String[] npcAliases;

	Boss(String displayName, int iconItemId, boolean timed, boolean timeFirst, String kcIdentifier)
	{
		this.displayName = displayName;
		this.iconItemId = iconItemId;
		this.timed = timed;
		this.timeFirst = timeFirst;
		this.attackTimeoutTicks = -1;
		this.kcIdentifier = kcIdentifier;
		this.npcAliases = new String[0];
	}

	Boss(String displayName, int iconItemId, int attackTimeoutTicks, String kcIdentifier, String... npcAliases)
	{
		this.displayName = displayName;
		this.iconItemId = iconItemId;
		this.timed = false;
		this.timeFirst = false;
		this.attackTimeoutTicks = attackTimeoutTicks;
		this.kcIdentifier = kcIdentifier;
		this.npcAliases = npcAliases;
	}

	private static final Map<String, Boss> BY_NPC_NAME;

	static
	{
		ImmutableMap.Builder<String, Boss> b = ImmutableMap.builder();
		for (Boss boss : values())
		{
			if (boss.timed)
			{
				continue;
			}
			b.put(boss.displayName.toLowerCase(), boss);
			for (String alias : boss.npcAliases)
			{
				b.put(alias.toLowerCase(), boss);
			}
		}
		BY_NPC_NAME = b.build();
	}

	/** Untimed boss whose NPC has this name, or null. */
	public static Boss byNpcName(String npcName)
	{
		return npcName == null ? null : BY_NPC_NAME.get(npcName.toLowerCase());
	}

	/** Boss whose kill-count line this is, or null. */
	public static Boss byKcMessage(String message)
	{
		for (Boss boss : values())
		{
			if (message.contains(boss.kcIdentifier))
			{
				return boss;
			}
		}
		return null;
	}
}
