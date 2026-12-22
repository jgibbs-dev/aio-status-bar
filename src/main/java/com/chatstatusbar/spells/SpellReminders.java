/*
 * Detection logic ported from Spell Reminder (https://github.com/PortAGuy/thrall-helper),
 * Copyright (c) 2021, PortAGuy, BSD 2-Clause. Durations for charge / magic imbue mirror
 * RuneLite's Timers & Buffs plugin (BSD 2-Clause).
 */
package com.chatstatusbar.spells;

import com.chatstatusbar.ConfigSelection;
import com.chatstatusbar.Badge;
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
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.EquipmentInventorySlot;
import net.runelite.api.GameState;
import net.runelite.api.Item;
import net.runelite.api.ItemContainer;
import net.runelite.api.Player;
import net.runelite.api.Skill;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.util.Text;

/**
 * Tracks self-buff spells. Active spells show their icon (with a timer when the duration is known),
 * spells on cooldown show an orange clock, and spells that have run out show a red cross until recast.
 */
@Singleton
public class SpellReminders implements SegmentProvider
{
	private static final String MARK_PLACED = "you have placed a mark of darkness upon yourself.";
	private static final String MARK_FADED = "your mark of darkness has faded away.";
	private static final String WARD_EXPIRED = "your ward of arceuus has expired.";
	private static final java.util.Set<Integer> RUNE_ALTAR_REGIONS = java.util.Set.of(11339, 10827, 10571, 10315, 8523);
	private static final Color RECAST = new Color(0xff3030);
	private static final Color WARN = Color.YELLOW;

	enum State
	{
		ACTIVE, COOLDOWN, RECAST
	}

	private static final class Tracked
	{
		State state;
		/** Tick the active effect ends, or -1 if unknown. */
		int endTick = -1;
	}

	private final Client client;
	private final ChatStatusBarConfig config;
	private final IconCache icons;
	private final Map<Spell, Tracked> spells = new EnumMap<>(Spell.class);

	@Inject
	SpellReminders(Client client, ChatStatusBarConfig config, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.icons = icons;
	}

	public void reset()
	{
		spells.clear();
	}

	private void active(Spell s, int durationTicks)
	{
		Tracked t = spells.computeIfAbsent(s, k -> new Tracked());
		t.state = State.ACTIVE;
		t.endTick = durationTicks > 0 ? client.getTickCount() + durationTicks : -1;
	}

	private void cooldown(Spell s)
	{
		Tracked t = spells.computeIfAbsent(s, k -> new Tracked());
		t.state = State.COOLDOWN;
		t.endTick = -1;
	}

	/** Effect / cooldown is over: remind to recast, but only if we saw it running. */
	private void ended(Spell s)
	{
		Tracked t = spells.get(s);
		if (t != null && t.state != State.RECAST)
		{
			t.state = State.RECAST;
			t.endTick = -1;
		}
	}

	private void clear(Spell s)
	{
		spells.remove(s);
	}

	private State state(Spell s)
	{
		Tracked t = spells.get(s);
		return t == null ? null : t.state;
	}

	public void onVarbitChanged(VarbitChanged e)
	{
		final int id = e.getVarbitId();
		final int v = e.getValue();

		if (e.getVarpId() == VarPlayerID.MAGEARENA_CHARGE)
		{
			if (v > 0)
			{
				active(Spell.CHARGE, v * 2);
			}
			else
			{
				ended(Spell.CHARGE);
			}
		}
		if (id == -1)
		{
			return;
		}

		switch (id)
		{
			case VarbitID.ARCEUUS_RESURRECTION_COOLDOWN:
				// cooldown flips on when a new thrall is cast – clears the reminder immediately
				if (v == 1)
				{
					int ticks = client.getBoostedSkillLevel(Skill.MAGIC);
					if (client.getVarbitValue(VarbitID.CA_TIER_STATUS_MASTER) == 2)
					{
						ticks *= 2;
					}
					active(Spell.THRALL, ticks + 4); // 4 ticks from summon to active
				}
				break;
			case VarbitID.ARCEUUS_DEATH_CHARGE_ACTIVE:
				if (v == 1)
				{
					active(Spell.DEATH_CHARGE, -1);
				}
				else if (client.getVarbitValue(VarbitID.ARCEUUS_DEATH_CHARGE_COOLDOWN) == 1)
				{
					cooldown(Spell.DEATH_CHARGE);
				}
				break;
			case VarbitID.ARCEUUS_DEATH_CHARGE_COOLDOWN:
				if (v == 1)
				{
					if (state(Spell.DEATH_CHARGE) != State.ACTIVE)
					{
						cooldown(Spell.DEATH_CHARGE);
					}
				}
				else
				{
					ended(Spell.DEATH_CHARGE);
				}
				break;
			case VarbitID.ARCEUUS_SHADOW_VEIL_ACTIVE:
				if (v == 1)
				{
					active(Spell.SHADOW_VEIL, -1);
				}
				else
				{
					ended(Spell.SHADOW_VEIL);
				}
				break;
			case VarbitID.ARCEUUS_WARD_COOLDOWN:
				if (v == 1 && state(Spell.WARD_OF_ARCEUUS) != State.ACTIVE)
				{
					active(Spell.WARD_OF_ARCEUUS, -1);
				}
				break;
			case VarbitID.ARCEUUS_CORRUPTION_COOLDOWN:
				if (v == 1)
				{
					cooldown(Spell.CORRUPTION);
				}
				else
				{
					ended(Spell.CORRUPTION);
				}
				break;
			case VarbitID.ARCEUUS_VILE_VIGOUR_COOLDOWN:
				if (v == 1)
				{
					cooldown(Spell.VILE_VIGOUR);
				}
				else if (client.getEnergy() / 100 < config.vileVigourThreshold())
				{
					ended(Spell.VILE_VIGOUR);
				}
				else
				{
					clear(Spell.VILE_VIGOUR);
				}
				break;
			case VarbitID.VENGEANCE_REBOUND:
			case VarbitID.VENGEANCE_TIMELIMIT:
			{
				int rebound = client.getVarbitValue(VarbitID.VENGEANCE_REBOUND);
				int cooldown = client.getVarbitValue(VarbitID.VENGEANCE_TIMELIMIT);
				if (rebound == 1)
				{
					active(Spell.VENGEANCE, -1);
				}
				else if (cooldown == 1)
				{
					cooldown(Spell.VENGEANCE);
				}
				else
				{
					ended(Spell.VENGEANCE);
				}
				break;
			}
			case VarbitID.MAGIC_IMBUE_ACTIVE:
				if (v > 0)
				{
					active(Spell.MAGIC_IMBUE, v * 10);
				}
				else if (RUNE_ALTAR_REGIONS.contains(regionId()))
				{
					// entering a rune altar resets the varbit – not a real expiry
					clear(Spell.MAGIC_IMBUE);
				}
				else
				{
					ended(Spell.MAGIC_IMBUE);
				}
				break;
			default:
				break;
		}
	}

	public void onChatMessage(ChatMessage e)
	{
		if (e.getType() != ChatMessageType.GAMEMESSAGE && e.getType() != ChatMessageType.SPAM)
		{
			return;
		}
		String msg = Text.standardize(e.getMessage());
		if (msg.endsWith(MARK_PLACED))
		{
			int ticks = client.getRealSkillLevel(Skill.MAGIC) * 3;
			if (isPurgingStaffEquipped())
			{
				ticks *= 5;
			}
			active(Spell.MARK_OF_DARKNESS, ticks);
		}
		else if (msg.endsWith(MARK_FADED))
		{
			ended(Spell.MARK_OF_DARKNESS);
		}
		else if (msg.endsWith(WARD_EXPIRED))
		{
			ended(Spell.WARD_OF_ARCEUUS);
		}
	}

	public void onActorDeath(ActorDeath e)
	{
		Player me = client.getLocalPlayer();
		if (me != null && e.getActor() == me)
		{
			// these effects end on death
			ended(Spell.MARK_OF_DARKNESS);
			ended(Spell.WARD_OF_ARCEUUS);
		}
	}

	public void onGameStateChanged(GameStateChanged e)
	{
		if (e.getGameState() == GameState.LOGIN_SCREEN || e.getGameState() == GameState.HOPPING)
		{
			reset();
		}
	}

	public void onGameTick()
	{
		int now = client.getTickCount();
		for (Tracked t : spells.values())
		{
			// timed effects whose end we computed ourselves (thrall, mark)
			if (t.state == State.ACTIVE && t.endTick > 0 && now >= t.endTick)
			{
				t.state = State.RECAST;
				t.endTick = -1;
			}
		}
	}

	private boolean isPurgingStaffEquipped()
	{
		ItemContainer worn = client.getItemContainer(InventoryID.WORN);
		if (worn == null)
		{
			return false;
		}
		Item weapon = worn.getItem(EquipmentInventorySlot.WEAPON.getSlotIdx());
		return weapon != null && weapon.getId() == ItemID.PURGING_STAFF;
	}

	private int regionId()
	{
		Player p = client.getLocalPlayer();
		if (p == null)
		{
			return -1;
		}
		WorldPoint wp = WorldPoint.fromLocalInstance(client, p.getLocalLocation());
		return wp == null ? -1 : wp.getRegionID();
	}

	@Override
	public List<Segment> segments()
	{
		List<Segment> out = new ArrayList<>();
		if (!config.showSpells() || spells.isEmpty())
		{
			return out;
		}
		Set<Spell> tracked = ConfigSelection.spells(config);
		int book = client.getVarbitValue(VarbitID.SPELLBOOK);
		int now = client.getTickCount();

		for (Spell s : Spell.values())
		{
			Tracked t = spells.get(s);
			if (t == null || !tracked.contains(s))
			{
				continue;
			}
			Segment.SegmentBuilder b = Segment.builder().icon(icons.sprite(s.getSpriteId(), "spell/" + s.name())).text("");
			switch (t.state)
			{
				case ACTIVE:
					if (!config.showActiveSpells())
					{
						continue;
					}
					if (t.endTick > 0)
					{
						long secs = Math.round((t.endTick - now) * 0.6);
						b.text(Timefmt.clock(secs)).color(secs < 30 ? RECAST : secs < 60 ? WARN : Color.WHITE)
							.tooltip(s.getLabel() + ": " + Timefmt.clock(secs) + " left");
					}
					else
					{
						b.tooltip(s.getLabel() + ": active");
					}
					break;
				case COOLDOWN:
					if (!config.showActiveSpells())
					{
						continue;
					}
					b.badge(Badge.CLOCK).tooltip(s.getLabel() + ": <col=ff981f>on cooldown</col>");
					break;
				case RECAST:
					if (config.spellsOnlyOnSpellbook() && s.getSpellbook().ordinal() != book)
					{
						continue;
					}
					b.badge(Badge.CROSS).text("Recast").color(RECAST).tooltip(s.getLabel() + ": <col=ff3030>recast</col>");
					break;
			}
			out.add(b.build());
		}
		return out;
	}
}
