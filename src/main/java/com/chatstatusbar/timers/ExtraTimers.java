/*
 * Detection ported from RuneLite's Timers & Buffs plugin
 * (Copyright (c) 2017, Seth <Sethtroll3@gmail.com> and contributors, BSD 2-Clause).
 */
package com.chatstatusbar.timers;

import com.chatstatusbar.ChatStatusBarConfig;
import com.chatstatusbar.IconCache;
import com.chatstatusbar.Segment;
import com.chatstatusbar.SegmentProvider;
import com.chatstatusbar.Timefmt;
import com.google.common.collect.ImmutableSet;
import java.awt.Color;
import java.awt.image.BufferedImage;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GraphicChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.SpotanimID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.ItemVariationMapping;
import static com.chatstatusbar.timers.ExtraTimer.*;

/**
 * Gravestone, cannon, freezes, teleblock, gear cooldowns (combat row) and teleport cooldowns,
 * farmer's affinity, pickpocket stun and spellbook swap (skilling row).
 */
@Singleton
public class ExtraTimers
{
	private static final Duration TICK = Duration.ofMillis(600);

	private static final String CANNON_BASE = "You place the cannon base on the ground.";
	private static final String CANNON_STAND = "You add the stand.";
	private static final String CANNON_BARRELS = "You add the barrels.";
	private static final String CANNON_FURNACE = "You add the furnace.";
	private static final String CANNON_PICKUP = "You pick up the cannon. It's really heavy.";
	private static final String CANNON_REPAIRED = "You repair your cannon, restoring it to working order.";
	private static final String CANNON_DESTROYED = "Your cannon has been destroyed!";
	private static final String CANNON_BROKEN = "<col=ef1020>Your cannon has broken!";
	private static final String FROZEN = "You have been frozen!</col>";
	private static final String SOTD_SPEC = "Spirits of deceased evildoers offer you their protection";
	private static final String SOTD_EXPIRED = "Your protection fades away";
	private static final String PRAYER_ENHANCE_EXPIRED = "<col=ff0000>Your prayer enhance effect has worn off.</col>";
	private static final String PICKPOCKET_FAIL = "You fail to pick ";
	private static final String DODGY_NECKLACE = "Your dodgy necklace protects you.";
	private static final String SHADOW_VEIL_PROTECT = "Your attempt to steal goes unnoticed.";
	private static final String SILK_DRESSING_MSG = "You quickly apply the dressing to your wounds.";
	private static final String SCARAB_MSG = "You crack the crystal in your hand.";
	private static final String ADRENALINE_MSG = "You drink some of the potion, reducing the energy cost of your special attacks.</col>";

	private static final Set<Integer> STAVES_OF_THE_DEAD = new ImmutableSet.Builder<Integer>()
		.addAll(ItemVariationMapping.getVariations(ItemID.SOTD))
		.addAll(ItemVariationMapping.getVariations(ItemID.TOXIC_SOTD))
		.add(ItemID.STAFF_OF_LIGHT)
		.add(ItemID.STAFF_OF_BALANCE)
		.build();

	private static final Color WARN = Color.YELLOW;
	private static final Color CRIT = new Color(0xff3030);

	private final Client client;
	private final ChatStatusBarConfig config;
	private final IconCache icons;

	private final Map<ExtraTimer, Instant> ends = new EnumMap<>(ExtraTimer.class);

	/** Freezes end early when you move. */
	private int freezeTick = -1;
	private WorldPoint lastPoint;

	@Inject
	ExtraTimers(Client client, ChatStatusBarConfig config, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.icons = icons;
	}

	public SegmentProvider gravestone()
	{
		return () -> segments(t -> t == GRAVESTONE);
	}

	/** Combat-row timers other than the gravestone (which goes first on its own). */
	public SegmentProvider combat()
	{
		return () -> segments(t -> t.isCombat() && t != GRAVESTONE);
	}

	public SegmentProvider skilling()
	{
		return () -> segments(t -> !t.isCombat());
	}

	public void reset()
	{
		ends.clear();
		freezeTick = -1;
		lastPoint = null;
	}

	/** Re-read var-driven timers (plugin start / login). */
	public void refreshAll()
	{
		onGrave();
		checkTeleport(VarPlayerID.AIDE_TELE_TIMER);
		checkTeleport(VarPlayerID.SLUG2_REGIONUID);
		setTicks(TELEBLOCK, client.getVarbitValue(VarbitID.TELEBLOCK_CYCLES) - 100);
		setTicks(DRAGONFIRE_SHIELD, client.getVarbitValue(VarbitID.DRAGONFIRE_SHIELD_RECHARGE) * 8);
		setTicks(FARMERS_AFFINITY, client.getVarbitValue(VarbitID.II_AFFINITY_TIME_LEFT) * 20);
		setTicks(SMOULDERING_HEART, client.getVarbitValue(VarbitID.WGS_SMOULDERING_HEART_TIMER) * 25);
		setTicks(SMOULDERING_GLAND, client.getVarbitValue(VarbitID.WGS_SMOULDERING_GLAND_TIMER) * 4);
	}

	// ---- events ----

	public void onVarbitChanged(VarbitChanged e)
	{
		final int v = e.getValue();
		switch (e.getVarbitId())
		{
			case VarbitID.GRAVESTONE_DURATION:
			case VarbitID.GRAVESTONE_VISIBLE:
				onGrave();
				break;
			case VarbitID.TELEBLOCK_CYCLES:
				setTicks(TELEBLOCK, v - 100);
				break;
			case VarbitID.DRAGONFIRE_SHIELD_RECHARGE:
				setTicks(DRAGONFIRE_SHIELD, v * 8);
				break;
			case VarbitID.II_AFFINITY_TIME_LEFT:
				setTicks(FARMERS_AFFINITY, v * 20);
				break;
			case VarbitID.WGS_SMOULDERING_HEART_TIMER:
				setTicks(SMOULDERING_HEART, v * 25);
				break;
			case VarbitID.WGS_SMOULDERING_GLAND_TIMER:
				setTicks(SMOULDERING_GLAND, v * 4);
				break;
			case VarbitID.LUNAR_SPELLBOOK_CHANGE:
				if (v == 1)
				{
					start(SPELLBOOK_SWAP, Duration.ofSeconds(120));
				}
				else
				{
					ends.remove(SPELLBOOK_SWAP);
				}
				break;
			case VarbitID.RAIDS_CLIENT_INDUNGEON:
				ends.remove(PRAYER_ENHANCE);
				break;
			case VarbitID.TOA_MIDRAIDLOOT_ENERGY_ACTIVE:
				if (v == 0)
				{
					ends.remove(LIQUID_ADRENALINE);
				}
				break;
		}
		if (e.getVarpId() == VarPlayerID.AIDE_TELE_TIMER || e.getVarpId() == VarPlayerID.SLUG2_REGIONUID)
		{
			checkTeleport(e.getVarpId());
		}
	}

	public void onChatMessage(ChatMessage e)
	{
		if (e.getType() != ChatMessageType.SPAM && e.getType() != ChatMessageType.GAMEMESSAGE)
		{
			return;
		}
		final String m = e.getMessage();

		if (m.contains(DODGY_NECKLACE) || m.contains(SHADOW_VEIL_PROTECT))
		{
			ends.remove(PICKPOCKET_STUN);
		}
		if (m.contains(PICKPOCKET_FAIL) && m.contains("pocket"))
		{
			start(PICKPOCKET_STUN, Duration.ofSeconds(m.contains("hero") || m.contains("elf") ? 6 : 5));
		}

		if (m.equals(CANNON_BASE) || m.equals(CANNON_STAND) || m.equals(CANNON_BARRELS) || m.equals(CANNON_FURNACE)
			|| m.contains(CANNON_REPAIRED))
		{
			ends.remove(CANNON_REPAIR);
			start(CANNON, Duration.ofMinutes(25));
		}
		else if (m.equals(CANNON_BROKEN))
		{
			ends.remove(CANNON);
			start(CANNON_REPAIR, Duration.ofMinutes(10));
		}
		else if (m.equals(CANNON_PICKUP) || m.equals(CANNON_DESTROYED))
		{
			ends.remove(CANNON);
			ends.remove(CANNON_REPAIR);
		}

		if (m.startsWith("You drink some of your") && m.contains("prayer enhance"))
		{
			start(PRAYER_ENHANCE, Duration.ofSeconds(290));
		}
		if (m.equals(PRAYER_ENHANCE_EXPIRED))
		{
			ends.remove(PRAYER_ENHANCE);
		}

		if (m.contains(SOTD_SPEC))
		{
			start(STAFF_OF_THE_DEAD, Duration.ofMinutes(1));
		}
		if (m.contains(SOTD_EXPIRED))
		{
			ends.remove(STAFF_OF_THE_DEAD);
		}

		if (m.endsWith(FROZEN))
		{
			// assume barrage; GraphicChanged on the same tick downgrades it
			freeze(FROZEN_ICE, 32);
		}

		if (m.equals(SILK_DRESSING_MSG))
		{
			start(SILK_DRESSING, TICK.multipliedBy(100));
		}
		if (m.equals(SCARAB_MSG))
		{
			start(BLESSED_CRYSTAL_SCARAB, TICK.multipliedBy(40));
		}
		if (m.equals(ADRENALINE_MSG))
		{
			start(LIQUID_ADRENALINE, Duration.ofSeconds(150));
		}
	}

	public void onGraphicChanged(GraphicChanged e)
	{
		if (e.getActor() != client.getLocalPlayer())
		{
			return;
		}
		final int g = e.getActor().getGraphic();
		if (g == SpotanimID.BIND_IMPACT)
		{
			freeze(FROZEN_BIND, 8);
		}
		else if (g == SpotanimID.SNARE_IMPACT)
		{
			freeze(FROZEN_BIND, 16);
		}
		else if (g == SpotanimID.ENTANGLE_IMPACT)
		{
			freeze(FROZEN_BIND, 24);
		}
		else if (freezeTick == client.getTickCount())
		{
			// same tick as the "frozen" message: the graphic tells us which ice spell it was
			if (g == SpotanimID.ICE_RUSH_IMPACT)
			{
				freeze(FROZEN_ICE, 8);
			}
			else if (g == SpotanimID.ICE_BLITZ_IMPACT)
			{
				freeze(FROZEN_ICE, 16); // burst (ids are swapped in the game data, as in Timers & Buffs)
			}
			else if (g == SpotanimID.ICE_BURST_IMPACT)
			{
				freeze(FROZEN_ICE, 24); // blitz
			}
		}
	}

	public void onGameTick()
	{
		Player p = client.getLocalPlayer();
		if (p == null)
		{
			return;
		}
		WorldPoint here = p.getWorldLocation();
		if (freezeTick != -1 && freezeTick != client.getTickCount() && lastPoint != null && !here.equals(lastPoint))
		{
			// moving means unfrozen
			ends.remove(FROZEN_ICE);
			ends.remove(FROZEN_BIND);
			freezeTick = -1;
		}
		lastPoint = here;
	}

	public void onItemContainerChanged(ItemContainerChanged e)
	{
		if (e.getContainerId() != InventoryID.WORN)
		{
			return;
		}
		ItemContainer worn = e.getItemContainer();
		Item weapon = worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
		if (weapon == null || !STAVES_OF_THE_DEAD.contains(weapon.getId()))
		{
			ends.remove(STAFF_OF_THE_DEAD);
		}
	}

	public void onActorDeath(ActorDeath e)
	{
		if (e.getActor() == client.getLocalPlayer())
		{
			ends.keySet().removeIf(ExtraTimer::isRemovedOnDeath);
		}
	}

	public void onGameStateChanged(GameStateChanged e)
	{
		if (e.getGameState() == GameState.LOGIN_SCREEN || e.getGameState() == GameState.HOPPING)
		{
			ends.remove(TELEBLOCK);
			// the grave only counts down while you're logged in; re-read on login
			ends.remove(GRAVESTONE);
		}
	}

	// ---- state helpers ----

	private void onGrave()
	{
		int ticks = client.getVarbitValue(VarbitID.GRAVESTONE_DURATION);
		boolean visible = client.getVarbitValue(VarbitID.GRAVESTONE_VISIBLE) != 0;
		setTicks(GRAVESTONE, visible ? ticks : 0);
	}

	private void checkTeleport(int varp)
	{
		final ExtraTimer t = varp == VarPlayerID.AIDE_TELE_TIMER ? HOME_TELEPORT : MINIGAME_TELEPORT;
		final Duration cooldown = t == HOME_TELEPORT ? Duration.ofMinutes(30) : Duration.ofMinutes(20);
		// the varp stores the minute (epoch) of the last teleport
		Instant end = Instant.ofEpochSecond((long) client.getVarpValue(varp) * 60).plus(cooldown);
		if (end.isAfter(Instant.now()))
		{
			ends.put(t, end);
		}
		else
		{
			ends.remove(t);
		}
	}

	private void freeze(ExtraTimer t, int ticks)
	{
		ends.remove(FROZEN_ICE);
		ends.remove(FROZEN_BIND);
		start(t, TICK.multipliedBy(ticks));
		freezeTick = client.getTickCount();
	}

	private void setTicks(ExtraTimer t, int ticks)
	{
		if (ticks <= 0)
		{
			ends.remove(t);
		}
		else
		{
			start(t, TICK.multipliedBy(ticks));
		}
	}

	private void start(ExtraTimer t, Duration d)
	{
		ends.put(t, Instant.now().plus(d));
	}

	// ---- drawing ----

	private List<Segment> segments(java.util.function.Predicate<ExtraTimer> which)
	{
		if (ends.isEmpty())
		{
			return java.util.Collections.emptyList();
		}
		final Instant now = Instant.now();
		List<Segment> out = new ArrayList<>();
		for (ExtraTimer t : ExtraTimer.values())
		{
			Instant end = ends.get(t);
			if (end == null || !which.test(t) || !enabled(t))
			{
				continue;
			}
			long secs = Duration.between(now, end).getSeconds();
			if (secs <= 0)
			{
				ends.remove(t);
				continue;
			}
			out.add(Segment.builder()
				.icon(icon(t))
				.text(Timefmt.clock(secs))
				.color(color(t, secs))
				.tooltip(tooltip(t, secs))
				.build());
		}
		return out;
	}

	private BufferedImage icon(ExtraTimer t)
	{
		String key = "timer/" + t.name();
		return t.getSpriteId() != -1 ? icons.sprite(t.getSpriteId(), key) : icons.item(t.getItemId(), key);
	}

	private static Color color(ExtraTimer t, long secs)
	{
		switch (t)
		{
			case GRAVESTONE:
				if (secs < 60)
				{
					return (System.currentTimeMillis() / 500) % 2 == 0 ? CRIT : Color.WHITE; // blink
				}
				return secs < 2 * 60 ? CRIT : secs < 5 * 60 ? WARN : Color.WHITE;
			case CANNON:
				return secs < 60 ? CRIT : secs < 5 * 60 ? WARN : Color.WHITE;
			case CANNON_REPAIR:
				return CRIT;
			case HOME_TELEPORT:
			case MINIGAME_TELEPORT:
			case FARMERS_AFFINITY:
				return Color.WHITE;
			default:
				return secs < 10 ? CRIT : secs < 30 ? WARN : Color.WHITE;
		}
	}

	private static String tooltip(ExtraTimer t, long secs)
	{
		String left = Timefmt.clock(secs);
		switch (t)
		{
			case GRAVESTONE:
				return "Gravestone</br>Your items are lost in <col=ff3030>" + left + "</col></br>Only counts down while logged in";
			case CANNON:
				return "Cannon</br>Decays in " + left;
			case CANNON_REPAIR:
				return "Cannon is <col=ff3030>broken</col></br>Repair it within " + left;
			case HOME_TELEPORT:
			case MINIGAME_TELEPORT:
				return t.getLabel() + "</br>Available in " + left;
			default:
				return t.getLabel() + "</br>" + left + " left";
		}
	}

	private boolean enabled(ExtraTimer t)
	{
		switch (t)
		{
			case GRAVESTONE:
				return config.timerGravestone();
			case CANNON:
			case CANNON_REPAIR:
				return config.timerCannon();
			case FROZEN_ICE:
			case FROZEN_BIND:
				return config.timerFrozen();
			case TELEBLOCK:
				return config.timerTeleblock();
			case STAFF_OF_THE_DEAD:
				return config.timerStaffOfTheDead();
			case DRAGONFIRE_SHIELD:
				return config.timerDragonfireShield();
			case LIQUID_ADRENALINE:
			case SILK_DRESSING:
			case BLESSED_CRYSTAL_SCARAB:
				return config.timerToaSupplies();
			case SMOULDERING_HEART:
			case SMOULDERING_GLAND:
				return config.timerTormentedDemon();
			case PRAYER_ENHANCE:
				return config.timerPrayerEnhance();
			case PICKPOCKET_STUN:
				return config.timerPickpocketStun();
			case SPELLBOOK_SWAP:
				return config.timerSpellbookSwap();
			case FARMERS_AFFINITY:
				return config.timerFarmersAffinity();
			case HOME_TELEPORT:
			case MINIGAME_TELEPORT:
				return config.timerTeleports();
			default:
				return true;
		}
	}
}
