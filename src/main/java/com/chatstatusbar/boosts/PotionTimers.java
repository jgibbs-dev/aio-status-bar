/*
 * Timer arithmetic mirrors RuneLite's Timers & Buffs plugin
 * (Copyright (c) 2017, Seth <Sethtroll3@gmail.com> and contributors, BSD 2-Clause).
 */
package com.chatstatusbar.boosts;

import com.chatstatusbar.ConfigSelection;
import com.chatstatusbar.ChatStatusBarConfig;
import com.chatstatusbar.IconCache;
import com.chatstatusbar.Segment;
import com.chatstatusbar.SegmentProvider;
import com.chatstatusbar.Timefmt;
import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import static com.chatstatusbar.boosts.PotionTimer.*;

@Singleton
public class PotionTimers implements SegmentProvider
{
	private static final int VENOM_VALUE_CUTOFF = -38; // Antivenom < -38 <= Antipoison < 0
	private static final int POISON_TICK_LENGTH = 30;
	private static final int OVERLOAD_TICK_LENGTH = 25;
	private static final int ANTIFIRE_TICK_LENGTH = 30;
	private static final int SUPERANTIFIRE_TICK_LENGTH = 20;
	private static final int WARN_SECONDS = 60;
	private static final int CRIT_SECONDS = 30;
	private static final Color CRIT = new Color(0xff3030);

	private final Client client;
	private final ChatStatusBarConfig config;
	private final IconCache icons;

	/** Game tick on which each active timer expires. */
	private final Map<PotionTimer, Integer> endTick = new EnumMap<>(PotionTimer.class);

	private int nextPoisonTick = -1;
	private int nextOverloadTick = -1;
	private int nextAntifireTick = -1;
	private int nextSuperAntifireTick = -1;

	@Inject
	PotionTimers(Client client, ChatStatusBarConfig config, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.icons = icons;
	}

	public void reset()
	{
		endTick.clear();
		nextPoisonTick = nextOverloadTick = nextAntifireTick = nextSuperAntifireTick = -1;
	}

	/** Re-read every timer from current var values (plugin start / login). */
	public void refreshAll()
	{
		reset();
		onVarPoison(client.getVarpValue(VarPlayerID.POISON));
		for (int id : new int[]{
			VarbitID.NZONE_OVERLOAD_POTION_EFFECTS, VarbitID.RAIDS_OVERLOAD_TIMER, VarbitID.DEADMAN_OVERLOAD_POTION_EFFECTS,
			VarbitID.STAMINA_DURATION, VarbitID.ANTIFIRE_POTION, VarbitID.SUPER_ANTIFIRE_POTION,
			VarbitID.DIVINECOMBAT_POTION_TIME, VarbitID.DIVINEATTACK_POTION_TIME, VarbitID.DIVINESTRENGTH_POTION_TIME,
			VarbitID.DIVINEDEFENCE_POTION_TIME, VarbitID.DIVINERANGE_POTION_TIME, VarbitID.DIVINEMAGIC_POTION_TIME,
			VarbitID.DIVINEBASTION_POTION_TIME, VarbitID.DIVINEBATTLEMAGE_POTION_TIME, VarbitID.MOONLIGHT_POTION_TIME,
			VarbitID.TOA_MIDRAIDLOOT_STATS_TIMER, VarbitID.STATRENEWAL_POTION_TIMER, VarbitID.GOADING_POTION_TIMER,
			VarbitID.PRAYER_REGENERATION_POTION_TIMER, VarbitID.SURGE_POTION_TIMER, VarbitID.IMBUED_HEART_TIMER})
		{
			onVarbit(id, client.getVarbitValue(id));
		}
	}

	public void onVarbitChanged(VarbitChanged e)
	{
		if (e.getVarpId() == VarPlayerID.POISON)
		{
			onVarPoison(e.getValue());
		}
		if (e.getVarbitId() != -1)
		{
			onVarbit(e.getVarbitId(), e.getValue());
		}
	}

	private void onVarPoison(int v)
	{
		final int now = client.getTickCount();
		if (v == 0)
		{
			nextPoisonTick = -1;
		}
		else if (nextPoisonTick - now <= 0)
		{
			nextPoisonTick = now + POISON_TICK_LENGTH;
		}

		if (v < 0 && v >= VENOM_VALUE_CUTOFF)
		{
			set(ANTIPOISON, nextPoisonTick - now + Math.abs((v + 1) * POISON_TICK_LENGTH));
		}
		else
		{
			endTick.remove(ANTIPOISON);
		}

		if (v < VENOM_VALUE_CUTOFF)
		{
			set(ANTIVENOM, nextPoisonTick - now + Math.abs((v + 1 - VENOM_VALUE_CUTOFF) * POISON_TICK_LENGTH));
		}
		else
		{
			endTick.remove(ANTIVENOM);
		}
	}

	private void onVarbit(int id, int v)
	{
		final int now = client.getTickCount();
		switch (id)
		{
			case VarbitID.NZONE_OVERLOAD_POTION_EFFECTS:
			case VarbitID.RAIDS_OVERLOAD_TIMER:
			case VarbitID.DEADMAN_OVERLOAD_POTION_EFFECTS:
			{
				if (v <= 0)
				{
					nextOverloadTick = -1;
				}
				else if (nextOverloadTick - now <= 0)
				{
					nextOverloadTick = now + OVERLOAD_TICK_LENGTH;
				}
				PotionTimer t = id == VarbitID.DEADMAN_OVERLOAD_POTION_EFFECTS ? BLIGHTED_OVERLOAD
					: client.getVarbitValue(VarbitID.RAIDS_CLIENT_INDUNGEON) == 1 ? OVERLOAD_RAID : OVERLOAD;
				setOrClear(t, v > 0, nextOverloadTick - now + (v - 1) * OVERLOAD_TICK_LENGTH);
				break;
			}
			case VarbitID.STAMINA_ACTIVE:
			case VarbitID.STAMINA_DURATION:
			{
				int active = client.getVarbitValue(VarbitID.STAMINA_ACTIVE);
				int dur = client.getVarbitValue(VarbitID.STAMINA_DURATION);
				setOrClear(STAMINA, active == 1 && dur > 0, dur * 10);
				break;
			}
			case VarbitID.ANTIFIRE_POTION:
				if (v == 0)
				{
					nextAntifireTick = -1;
				}
				else if (nextAntifireTick - now <= 0)
				{
					nextAntifireTick = now + ANTIFIRE_TICK_LENGTH;
				}
				setOrClear(ANTIFIRE, v > 0, nextAntifireTick - now + (v - 1) * ANTIFIRE_TICK_LENGTH);
				break;
			case VarbitID.SUPER_ANTIFIRE_POTION:
				if (v == 0)
				{
					nextSuperAntifireTick = -1;
				}
				else if (nextSuperAntifireTick - now <= 0)
				{
					nextSuperAntifireTick = now + SUPERANTIFIRE_TICK_LENGTH;
				}
				setOrClear(SUPER_ANTIFIRE, v > 0, nextSuperAntifireTick - now + (v - 1) * SUPERANTIFIRE_TICK_LENGTH);
				break;
			case VarbitID.DIVINECOMBAT_POTION_TIME:
				setOrClear(DIVINE_SUPER_COMBAT, v > 0, v);
				break;
			case VarbitID.DIVINEATTACK_POTION_TIME:
				setOrClear(DIVINE_SUPER_ATTACK, v > 0, v);
				break;
			case VarbitID.DIVINESTRENGTH_POTION_TIME:
				setOrClear(DIVINE_SUPER_STRENGTH, v > 0, v);
				break;
			case VarbitID.DIVINEDEFENCE_POTION_TIME:
				setOrClear(DIVINE_SUPER_DEFENCE, v > 0, v);
				break;
			case VarbitID.DIVINERANGE_POTION_TIME:
				setOrClear(DIVINE_RANGING, v > 0, v);
				break;
			case VarbitID.DIVINEMAGIC_POTION_TIME:
				setOrClear(DIVINE_MAGIC, v > 0, v);
				break;
			case VarbitID.DIVINEBASTION_POTION_TIME:
				setOrClear(DIVINE_BASTION, v > 0, v);
				break;
			case VarbitID.DIVINEBATTLEMAGE_POTION_TIME:
				setOrClear(DIVINE_BATTLEMAGE, v > 0, v);
				break;
			case VarbitID.MOONLIGHT_POTION_TIME:
				setOrClear(MOONLIGHT, v > 0, v);
				break;
			case VarbitID.TOA_MIDRAIDLOOT_STATS_TIMER:
				setOrClear(SMELLING_SALTS, v > 0, v * 25);
				break;
			case VarbitID.STATRENEWAL_POTION_TIMER:
				setOrClear(MENAPHITE_REMEDY, v > 0, v * 25);
				break;
			case VarbitID.GOADING_POTION_TIMER:
				setOrClear(GOADING, v > 0, v * 6);
				break;
			case VarbitID.PRAYER_REGENERATION_POTION_TIMER:
				setOrClear(PRAYER_REGENERATION, v > 0, v * 12);
				break;
			case VarbitID.SURGE_POTION_TIMER:
				setOrClear(SURGE, v > 0, v * 10);
				break;
			case VarbitID.IMBUED_HEART_TIMER:
				setOrClear(IMBUED_HEART, v > 0, v * 10);
				break;
			default:
				break;
		}
	}

	private void setOrClear(PotionTimer t, boolean active, int ticks)
	{
		if (active)
		{
			set(t, ticks);
		}
		else
		{
			endTick.remove(t);
		}
	}

	private void set(PotionTimer t, int ticks)
	{
		endTick.put(t, client.getTickCount() + Math.max(0, ticks));
	}

	private int remainingTicks(PotionTimer t)
	{
		Integer end = endTick.get(t);
		return end == null ? 0 : end - client.getTickCount();
	}

	/**
	 * A combined divine (e.g. super combat, bastion) or moonlight sets the per-stat divine varbits too;
	 * hide the per-stat timers that are covered by a combined one, like Timers & Buffs does.
	 */
	private boolean coveredByCombined(PotionTimer t)
	{
		int r = remainingTicks(t);
		switch (t)
		{
			case DIVINE_SUPER_ATTACK:
			case DIVINE_SUPER_STRENGTH:
				return remainingTicks(DIVINE_SUPER_COMBAT) >= r;
			case DIVINE_SUPER_DEFENCE:
				return remainingTicks(DIVINE_SUPER_COMBAT) >= r
					|| remainingTicks(DIVINE_BASTION) >= r
					|| remainingTicks(DIVINE_BATTLEMAGE) >= r
					|| remainingTicks(MOONLIGHT) + 1 >= r;
			case DIVINE_RANGING:
				return remainingTicks(DIVINE_BASTION) >= r;
			case DIVINE_MAGIC:
				return remainingTicks(DIVINE_BATTLEMAGE) >= r;
			default:
				return false;
		}
	}

	@Override
	public List<Segment> segments()
	{
		List<Segment> out = new ArrayList<>();
		if (!config.showPotionTimers() || endTick.isEmpty())
		{
			return out;
		}
		Set<PotionTimer.Group> groups = ConfigSelection.potionGroups(config);
		for (PotionTimer t : PotionTimer.values())
		{
			int ticks = remainingTicks(t);
			if (ticks <= 0 || !groups.contains(t.getGroup()) || coveredByCombined(t))
			{
				continue;
			}
			long seconds = Math.round(ticks * 0.6);
			out.add(Segment.builder()
				.icon(icons.item(t.getItemId(), "potion/" + t.name()))
				.text(Timefmt.clock(seconds))
				.color(seconds < CRIT_SECONDS ? CRIT : seconds < WARN_SECONDS ? Color.YELLOW : Color.WHITE)
				.tooltip(t.getLabel() + ": " + Timefmt.clock(seconds))
				.build());
		}
		return out;
	}
}
