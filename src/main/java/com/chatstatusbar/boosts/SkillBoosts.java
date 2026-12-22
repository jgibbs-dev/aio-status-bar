package com.chatstatusbar.boosts;

import com.chatstatusbar.ChatStatusBarConfig;
import com.chatstatusbar.IconCache;
import com.chatstatusbar.Segment;
import com.chatstatusbar.SegmentProvider;
import java.awt.Color;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Skill;

/**
 * Boosted and drained skills, like RuneLite's Boosts Information plugin.
 */
@Singleton
public class SkillBoosts
{
	private static final Set<Skill> COMBAT = EnumSet.of(
		Skill.ATTACK, Skill.STRENGTH, Skill.DEFENCE, Skill.RANGED, Skill.MAGIC, Skill.HITPOINTS, Skill.PRAYER);
	private static final Color BOOSTED = new Color(0x3CDC3C);
	private static final Color DRAINED = new Color(0xFF5050);

	private final Client client;
	private final ChatStatusBarConfig config;
	private final IconCache icons;

	@Inject
	SkillBoosts(Client client, ChatStatusBarConfig config, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.icons = icons;
	}

	/** Boosted combat skills (combat row). */
	public SegmentProvider combat()
	{
		return () -> segments(true);
	}

	/** Boosted non-combat skills (skilling row), unless "combat skills only" is on. */
	public SegmentProvider skilling()
	{
		return () -> config.boostsCombatOnly() ? new ArrayList<>() : segments(false);
	}

	private List<Segment> segments(boolean combat)
	{
		List<Segment> out = new ArrayList<>();
		if (!config.showBoosts())
		{
			return out;
		}
		for (Skill skill : Skill.values())
		{
			if (COMBAT.contains(skill) != combat)
			{
				continue;
			}
			if (!config.boostsShowHpPrayer() && (skill == Skill.HITPOINTS || skill == Skill.PRAYER))
			{
				continue;
			}
			int real = client.getRealSkillLevel(skill);
			int boosted = client.getBoostedSkillLevel(skill);
			if (real == boosted)
			{
				continue;
			}
			int diff = boosted - real;
			String text = config.boostsShowDelta() ? String.format("%+d", diff) : String.valueOf(boosted);
			out.add(Segment.builder()
				.icon(icons.skill(skill))
				.text(text)
				.color(diff > 0 ? BOOSTED : DRAINED)
				.tooltip(skill.getName() + ": " + boosted + "/" + real)
				.build());
		}
		return out;
	}
}
