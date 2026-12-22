package com.chatstatusbar;

import com.chatstatusbar.boss.KphMode;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;
import net.runelite.client.config.Range;
import net.runelite.client.config.Units;

@ConfigGroup(ChatStatusBarConfig.GROUP)
public interface ChatStatusBarConfig extends Config
{
	String GROUP = "chatstatusbar";

	@ConfigSection(name = "Bar", description = "Appearance of the bar", position = 0)
	String barSection = "bar";

	@ConfigSection(name = "Bossing", description = "Kills per hour", position = 1)
	String bossSection = "boss";

	@ConfigSection(name = "Slayer", description = "Your current slayer task", position = 1)
	String slayerSection = "slayer";

	@ConfigSection(name = "Farming & birdhouses", description = "Reads data from RuneLite's Time Tracking plugin", position = 2)
	String farmingSection = "farming";

	@ConfigSection(name = "Farming: patches to track", description = "Tick each patch type you want on the bar", position = 3, closedByDefault = true)
	String farmingPatchesSection = "farmingPatches";

	@ConfigSection(name = "Boosts & potions", description = "Boosted skills and potion timers", position = 4)
	String boostsSection = "boosts";

	@ConfigSection(name = "Potion timers", description = "Tick each kind of potion timer you want on the bar", position = 5, closedByDefault = true)
	String potionsSection = "potions";

	@ConfigSection(name = "Spell reminders", description = "Thralls, vengeance, death charge and other self-buff spells. Tick each spell to track.", position = 6)
	String spellsSection = "spells";

	@ConfigSection(name = "Other timers", description = "Gravestone, cannon, freezes, gear cooldowns and more, from RuneLite's Timers & Buffs", position = 7)
	String timersSection = "timers";

	// ---- Bar ----

	@Range(min = 18, max = 40)
	@Units(Units.PIXELS)
	@ConfigItem(keyName = "rowHeightV2", name = "Row height", description = "Height of each row; icons scale with it", section = barSection, position = 0)
	default int rowHeight()
	{
		return 20;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(keyName = "backgroundOpacity", name = "Background opacity", description = "0 draws no background: icons and text sit straight on the game, outlined so they stay readable", section = barSection, position = 1)
	default int opacity()
	{
		return 0;
	}

	@ConfigItem(keyName = "showSeparators", name = "Separators", description = "Draw dividers between items (only when the background is visible)", section = barSection, position = 2)
	default boolean showSeparators()
	{
		return true;
	}

	@ConfigItem(keyName = "hideWhenEmpty", name = "Hide empty rows", description = "Collapse a row when it has nothing to show (combat row while skilling, etc.)", section = barSection, position = 3)
	default boolean hideWhenEmpty()
	{
		return true;
	}

	// ---- Bossing ----

	@ConfigItem(keyName = "showBoss", name = "Show kills/hr", description = "Show the current boss session", section = bossSection, position = 0)
	default boolean showBoss()
	{
		return true;
	}

	@ConfigItem(keyName = "kphMode", name = "Kills/hr based on", description = "Session time counts banking and idle time; kill time only measures your fighting pace", section = bossSection, position = 1)
	default KphMode kphMode()
	{
		return KphMode.SESSION_TIME;
	}

	@Range(max = 60)
	@Units(Units.MINUTES)
	@ConfigItem(keyName = "bossSessionTimeout", name = "Session timeout", description = "End the session after this long without a kill (0 = never)", section = bossSection, position = 2)
	default int bossSessionTimeout()
	{
		return 10;
	}

	@ConfigItem(keyName = "bossShowKc", name = "Show kill count", description = "Show your total kill count", section = bossSection, position = 3)
	default boolean bossShowKc()
	{
		return true;
	}

	// ---- Slayer ----

	@ConfigItem(keyName = "showSlayerTask", name = "Show slayer task", description = "Task icon and kills left, next to the boss on the combat row. Turns green when you're nearly done.", section = slayerSection, position = 0)
	default boolean showSlayerTask()
	{
		return true;
	}

	@ConfigItem(keyName = "slayerShowName", name = "Show task name", description = "Show the monster name as well as the count (takes more room)", section = slayerSection, position = 1)
	default boolean slayerShowName()
	{
		return false;
	}

	// ---- Farming ----

	@ConfigItem(keyName = "showFarmingStatus", name = "Show patch status", description = "One icon per tracked type: green tick = ready, orange clock = growing, red cross = not planted", section = farmingSection, position = 0)
	default boolean showFarmingStatus()
	{
		return true;
	}

	@ConfigItem(keyName = "farmingShowTimes", name = "Show time left", description = "Show the time left next to growing patches (otherwise only in the tooltip)", section = farmingSection, position = 1)
	default boolean farmingShowTimes()
	{
		return false;
	}

	@ConfigItem(keyName = "farmingShowEmpty", name = "Show not planted", description = "Show a red cross for tracked types with nothing planted", section = farmingSection, position = 2)
	default boolean farmingShowEmpty()
	{
		return true;
	}

	@ConfigItem(keyName = "onlyHarvestable", name = "Only harvestable", description = "Only count patches with produce to harvest (not dead or cleared)", section = farmingSection, position = 4)
	default boolean onlyHarvestable()
	{
		return false;
	}

	@ConfigItem(keyName = "ignoreFarmingGuild", name = "Ignore Farming Guild", description = "Ignore Farming Guild patches", section = farmingSection, position = 5)
	default boolean ignoreFarmingGuild()
	{
		return false;
	}

	@ConfigItem(keyName = "farmingInInstances", name = "Show in instances", description = "Show farming info while in instances (raids, bosses)", section = farmingSection, position = 6)
	default boolean farmingInInstances()
	{
		return false;
	}

	// ---- Boosts ----

	@ConfigItem(keyName = "showBoosts", name = "Show boosted skills", description = "Show skills whose level differs from the real level", section = boostsSection, position = 0)
	default boolean showBoosts()
	{
		return true;
	}

	@ConfigItem(keyName = "boostsCombatOnly", name = "Combat skills only", description = "Only show combat skills", section = boostsSection, position = 1)
	default boolean boostsCombatOnly()
	{
		return true;
	}

	@ConfigItem(keyName = "boostsShowHpPrayer", name = "Include HP & Prayer", description = "Show Hitpoints and Prayer when below / above their real level", section = boostsSection, position = 2)
	default boolean boostsShowHpPrayer()
	{
		return false;
	}

	@ConfigItem(keyName = "boostsShowDelta", name = "Show difference", description = "Show +13 instead of 112", section = boostsSection, position = 3)
	default boolean boostsShowDelta()
	{
		return false;
	}

	@ConfigItem(keyName = "showPotionTimers", name = "Show potion timers", description = "Show remaining potion durations", section = boostsSection, position = 4)
	default boolean showPotionTimers()
	{
		return true;
	}

	// ---- Potion timers (one checkbox per group) ----

	@ConfigItem(keyName = "potion_DIVINE", name = "Divine & moonlight", description = "Divine potions and moonlight potions", section = potionsSection, position = 0)
	default boolean potionDivine()
	{
		return true;
	}

	@ConfigItem(keyName = "potion_OVERLOAD", name = "Overloads & salts", description = "Overloads (NMZ, raids, blighted) and smelling salts", section = potionsSection, position = 1)
	default boolean potionOverload()
	{
		return true;
	}

	@ConfigItem(keyName = "potion_STAMINA", name = "Stamina", description = "Stamina potions", section = potionsSection, position = 2)
	default boolean potionStamina()
	{
		return true;
	}

	@ConfigItem(keyName = "potion_ANTIFIRE", name = "Antifires", description = "Antifire and super antifire", section = potionsSection, position = 3)
	default boolean potionAntifire()
	{
		return true;
	}

	@ConfigItem(keyName = "potion_ANTIPOISON", name = "Antipoison & anti-venom", description = "Antipoison and anti-venom", section = potionsSection, position = 4)
	default boolean potionAntipoison()
	{
		return true;
	}

	@ConfigItem(keyName = "potion_OTHER", name = "Other potions", description = "Prayer regeneration, Menaphite remedy, goading, surge and imbued/saturated heart", section = potionsSection, position = 5)
	default boolean potionOther()
	{
		return true;
	}

	// ---- Spells ----

	@ConfigItem(keyName = "showSpells", name = "Show spell reminders", description = "Show a red cross and 'Recast' when a tracked spell runs out", section = spellsSection, position = 0)
	default boolean showSpells()
	{
		return true;
	}

	@ConfigItem(keyName = "showActiveSpells", name = "Show active spells", description = "Also show spells while active (with a timer where known) or on cooldown", section = spellsSection, position = 1)
	default boolean showActiveSpells()
	{
		return true;
	}

	@ConfigItem(keyName = "spellsOnlyOnSpellbook", name = "Only on matching spellbook", description = "Only remind about a spell while you are on its spellbook", section = spellsSection, position = 3)
	default boolean spellsOnlyOnSpellbook()
	{
		return true;
	}

	@Range(max = 100)
	@Units(Units.PERCENT)
	@ConfigItem(keyName = "vileVigourThreshold", name = "Vile Vigour below", description = "Only remind about Vile Vigour when run energy is below this", section = spellsSection, position = 4)
	default int vileVigourThreshold()
	{
		return 25;
	}

	// ---- Spells to track (one checkbox each) ----

	@ConfigItem(keyName = "spell_THRALL", name = "Thrall", description = "Track Thrall", section = spellsSection, position = 10)
	default boolean spellThrall()
	{
		return true;
	}

	@ConfigItem(keyName = "spell_DEATH_CHARGE", name = "Death Charge", description = "Track Death Charge", section = spellsSection, position = 11)
	default boolean spellDeathCharge()
	{
		return true;
	}

	@ConfigItem(keyName = "spell_MARK_OF_DARKNESS", name = "Mark of Darkness", description = "Track Mark of Darkness", section = spellsSection, position = 12)
	default boolean spellMarkOfDarkness()
	{
		return true;
	}

	@ConfigItem(keyName = "spell_SHADOW_VEIL", name = "Shadow Veil", description = "Track Shadow Veil", section = spellsSection, position = 13)
	default boolean spellShadowVeil()
	{
		return false;
	}

	@ConfigItem(keyName = "spell_WARD_OF_ARCEUUS", name = "Ward of Arceuus", description = "Track Ward of Arceuus", section = spellsSection, position = 14)
	default boolean spellWardOfArceuus()
	{
		return false;
	}

	@ConfigItem(keyName = "spell_CORRUPTION", name = "Corruption", description = "Track Corruption", section = spellsSection, position = 15)
	default boolean spellCorruption()
	{
		return false;
	}

	@ConfigItem(keyName = "spell_VILE_VIGOUR", name = "Vile Vigour", description = "Track Vile Vigour", section = spellsSection, position = 16)
	default boolean spellVileVigour()
	{
		return false;
	}

	@ConfigItem(keyName = "spell_VENGEANCE", name = "Vengeance", description = "Track Vengeance", section = spellsSection, position = 17)
	default boolean spellVengeance()
	{
		return true;
	}

	@ConfigItem(keyName = "spell_MAGIC_IMBUE", name = "Magic Imbue", description = "Track Magic Imbue", section = spellsSection, position = 18)
	default boolean spellMagicImbue()
	{
		return false;
	}

	@ConfigItem(keyName = "spell_CHARGE", name = "Charge", description = "Track Charge", section = spellsSection, position = 19)
	default boolean spellCharge()
	{
		return false;
	}

	// ---- Farming patches (one checkbox each) ----

	@ConfigItem(keyName = "farm_BIRD_HOUSE", name = "Birdhouses", description = "Track birdhouses", section = farmingPatchesSection, position = 0)
	default boolean farmBirdHouse()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_FARMING_CONTRACT", name = "Farming contract", description = "Track farming contract", section = farmingPatchesSection, position = 1)
	default boolean farmFarmingContract()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_HERB", name = "Herbs", description = "Track herbs", section = farmingPatchesSection, position = 2)
	default boolean farmHerb()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_TREE", name = "Trees", description = "Track trees", section = farmingPatchesSection, position = 3)
	default boolean farmTree()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_FRUIT_TREE", name = "Fruit trees", description = "Track fruit trees", section = farmingPatchesSection, position = 4)
	default boolean farmFruitTree()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_ALLOTMENT", name = "Allotments", description = "Track allotments", section = farmingPatchesSection, position = 5)
	default boolean farmAllotment()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_FLOWER", name = "Flowers", description = "Track flowers", section = farmingPatchesSection, position = 6)
	default boolean farmFlower()
	{
		return false;
	}

	@ConfigItem(keyName = "farm_BUSH", name = "Bushes", description = "Track bushes", section = farmingPatchesSection, position = 7)
	default boolean farmBush()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_HOPS", name = "Hops", description = "Track hops", section = farmingPatchesSection, position = 8)
	default boolean farmHops()
	{
		return false;
	}

	@ConfigItem(keyName = "farm_GRAPE", name = "Grapes", description = "Track grapes", section = farmingPatchesSection, position = 9)
	default boolean farmGrape()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_HARDWOOD", name = "Hardwood trees", description = "Track hardwood trees", section = farmingPatchesSection, position = 10)
	default boolean farmHardwood()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_REDWOOD", name = "Redwood tree", description = "Track redwood tree", section = farmingPatchesSection, position = 11)
	default boolean farmRedwood()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_CALQUAT", name = "Calquat", description = "Track calquat", section = farmingPatchesSection, position = 12)
	default boolean farmCalquat()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_CELASTRUS", name = "Celastrus", description = "Track celastrus", section = farmingPatchesSection, position = 13)
	default boolean farmCelastrus()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_CACTUS", name = "Cactus", description = "Track cactus", section = farmingPatchesSection, position = 14)
	default boolean farmCactus()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_SEAWEED", name = "Seaweed", description = "Track seaweed", section = farmingPatchesSection, position = 15)
	default boolean farmSeaweed()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_CORAL", name = "Coral", description = "Track coral", section = farmingPatchesSection, position = 16)
	default boolean farmCoral()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_MUSHROOM", name = "Mushroom", description = "Track mushroom", section = farmingPatchesSection, position = 17)
	default boolean farmMushroom()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_BELLADONNA", name = "Belladonna", description = "Track belladonna", section = farmingPatchesSection, position = 18)
	default boolean farmBelladonna()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_CRYSTAL", name = "Crystal tree", description = "Track crystal tree", section = farmingPatchesSection, position = 19)
	default boolean farmCrystal()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_HESPORI", name = "Hespori", description = "Track hespori", section = farmingPatchesSection, position = 20)
	default boolean farmHespori()
	{
		return true;
	}

	@ConfigItem(keyName = "farm_ANIMA", name = "Anima", description = "Track anima", section = farmingPatchesSection, position = 21)
	default boolean farmAnima()
	{
		return false;
	}

	@ConfigItem(keyName = "farm_GIANT_COMPOST", name = "Giant compost bin", description = "Track giant compost bin", section = farmingPatchesSection, position = 22)
	default boolean farmGiantCompost()
	{
		return false;
	}

	// ---- Other timers ----

	@ConfigItem(keyName = "timerGravestone", name = "Gravestone", description = "Time until your grave expires after you die. Flashes red in the last minute.", section = timersSection, position = 0)
	default boolean timerGravestone()
	{
		return true;
	}

	@ConfigItem(keyName = "timerCannon", name = "Cannon", description = "Time until your cannon decays, and a repair countdown when it breaks", section = timersSection, position = 1)
	default boolean timerCannon()
	{
		return true;
	}

	@ConfigItem(keyName = "timerFrozen", name = "Frozen", description = "Bind, snare, entangle and ice spell freezes on you", section = timersSection, position = 2)
	default boolean timerFrozen()
	{
		return true;
	}

	@ConfigItem(keyName = "timerTeleblock", name = "Teleblock", description = "Time left on a teleblock", section = timersSection, position = 3)
	default boolean timerTeleblock()
	{
		return true;
	}

	@ConfigItem(keyName = "timerStaffOfTheDead", name = "Staff of the dead", description = "Staff of the dead special attack protection", section = timersSection, position = 4)
	default boolean timerStaffOfTheDead()
	{
		return true;
	}

	@ConfigItem(keyName = "timerDragonfireShield", name = "Dragonfire shield", description = "Dragonfire shield special attack cooldown", section = timersSection, position = 5)
	default boolean timerDragonfireShield()
	{
		return true;
	}

	@ConfigItem(keyName = "timerToaSupplies", name = "ToA supplies", description = "Liquid adrenaline, silk dressing and blessed crystal scarab", section = timersSection, position = 6)
	default boolean timerToaSupplies()
	{
		return true;
	}

	@ConfigItem(keyName = "timerTormentedDemon", name = "Smouldering heart & gland", description = "Tormented demon buffs", section = timersSection, position = 7)
	default boolean timerTormentedDemon()
	{
		return true;
	}

	@ConfigItem(keyName = "timerPrayerEnhance", name = "Prayer enhance", description = "Chambers of Xeric prayer enhance", section = timersSection, position = 8)
	default boolean timerPrayerEnhance()
	{
		return true;
	}

	@ConfigItem(keyName = "timerPickpocketStun", name = "Pickpocket stun", description = "Stun after a failed pickpocket (skilling row)", section = timersSection, position = 9)
	default boolean timerPickpocketStun()
	{
		return true;
	}

	@ConfigItem(keyName = "timerSpellbookSwap", name = "Spellbook swap", description = "Time until a Lunar spellbook swap ends (skilling row)", section = timersSection, position = 10)
	default boolean timerSpellbookSwap()
	{
		return true;
	}

	@ConfigItem(keyName = "timerFarmersAffinity", name = "Farmer's affinity", description = "Farmer's affinity buff (skilling row)", section = timersSection, position = 11)
	default boolean timerFarmersAffinity()
	{
		return true;
	}

	@ConfigItem(keyName = "timerTeleports", name = "Teleport cooldowns", description = "Home and minigame teleport cooldowns (skilling row)", section = timersSection, position = 12)
	default boolean timerTeleports()
	{
		return true;
	}
}
