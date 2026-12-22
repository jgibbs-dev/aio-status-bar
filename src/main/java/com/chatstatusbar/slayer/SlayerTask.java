/*
 * Task lookup ported from RuneLite's Slayer plugin
 * (Copyright (c) 2017, Tyler <https://github.com/tylerthardy> and contributors, BSD 2-Clause).
 */
package com.chatstatusbar.slayer;

import com.chatstatusbar.ChatStatusBarConfig;
import com.chatstatusbar.IconCache;
import com.chatstatusbar.Segment;
import com.chatstatusbar.SegmentProvider;
import java.awt.Color;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.events.VarbitChanged;
import net.runelite.api.gameval.DBTableID;
import net.runelite.api.gameval.ItemID;
import net.runelite.api.gameval.VarPlayerID;
import net.runelite.api.gameval.VarbitID;

/** Current slayer task: icon and kills left, read from the game's own task vars. */
@Singleton
public class SlayerTask implements SegmentProvider
{
	/** SLAYER_TARGET value for boss tasks (from [proc,helper_slayer_current_assignment]). */
	private static final int BOSS_TASK = 98;
	private static final Color NAME = new Color(0xff981f);
	private static final Color ALMOST_DONE = new Color(0x00ff00);

	private static final Set<Integer> VARPS = Set.of(VarPlayerID.SLAYER_COUNT, VarPlayerID.SLAYER_TARGET,
		VarPlayerID.SLAYER_AREA, VarPlayerID.SLAYER_COUNT_ORIGINAL);
	private static final Set<Integer> VARBITS = Set.of(VarbitID.SLAYER_TARGET_BOSSID, VarbitID.SLAYER_MODIFIER_ID,
		VarbitID.SLAYER_MODIFIER_VALUE, VarbitID.SLAYER_MODIFIER_NEGATIVE);

	private final Client client;
	private final ChatStatusBarConfig config;
	private final IconCache icons;

	private String name;
	private Task task;
	private String location;
	private int amount;
	private int initial;

	@Inject
	SlayerTask(Client client, ChatStatusBarConfig config, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.icons = icons;
	}

	public void reset()
	{
		name = null;
		task = null;
		location = null;
		amount = 0;
		initial = 0;
	}

	public void onVarbitChanged(VarbitChanged e)
	{
		if (VARPS.contains(e.getVarpId()) || VARBITS.contains(e.getVarbitId()))
		{
			refresh();
		}
	}

	/** Re-read the task from the game. Client thread only (uses the game's DB tables). */
	public void refresh()
	{
		amount = client.getVarpValue(VarPlayerID.SLAYER_COUNT);
		if (amount <= 0)
		{
			reset();
			return;
		}

		int targetId = client.getVarpValue(VarPlayerID.SLAYER_TARGET);
		Integer row;
		if (targetId == BOSS_TASK)
		{
			List<Integer> bossRows = client.getDBRowsByValue(DBTableID.SlayerTaskSublist.ID,
				DBTableID.SlayerTaskSublist.COL_TASK_SUBTABLE_ID, 0, client.getVarbitValue(VarbitID.SLAYER_TARGET_BOSSID));
			row = bossRows.isEmpty() ? null : (Integer) client.getDBTableField(bossRows.get(0), DBTableID.SlayerTaskSublist.COL_TASK, 0)[0];
		}
		else
		{
			List<Integer> rows = client.getDBRowsByValue(DBTableID.SlayerTask.ID, DBTableID.SlayerTask.COL_ID, 0, targetId);
			row = rows.isEmpty() ? null : rows.get(0);
		}
		if (row == null)
		{
			return;
		}
		name = (String) client.getDBTableField(row, DBTableID.SlayerTask.COL_NAME_UPPERCASE, 0)[0];
		task = Task.getTask(name);

		location = null;
		int areaId = client.getVarpValue(VarPlayerID.SLAYER_AREA);
		if (areaId > 0)
		{
			List<Integer> areaRows = client.getDBRowsByValue(DBTableID.SlayerArea.ID, DBTableID.SlayerArea.COL_AREA_ID, 0, areaId);
			if (!areaRows.isEmpty())
			{
				location = (String) client.getDBTableField(areaRows.get(0), DBTableID.SlayerArea.COL_AREA_NAME_IN_HELPER, 0)[0];
			}
		}

		initial = client.getVarpValue(VarPlayerID.SLAYER_COUNT_ORIGINAL);
		if (client.getVarbitValue(VarbitID.SLAYER_MODIFIER_ID) == 2)
		{
			int mod = client.getVarbitValue(VarbitID.SLAYER_MODIFIER_VALUE);
			initial += client.getVarbitValue(VarbitID.SLAYER_MODIFIER_NEGATIVE) == 1 ? -mod : mod;
		}
	}

	@Override
	public List<Segment> segments()
	{
		if (!config.showSlayerTask() || name == null || amount <= 0)
		{
			return Collections.emptyList();
		}
		String display = task != null ? task.getName() : name.isEmpty() ? name : name.charAt(0) + name.substring(1).toLowerCase();
		int itemId = task != null ? task.getItemSpriteId() : ItemID.SLAYER_GEM;
		String key = "slayer/" + (task != null ? task.name() : "UNKNOWN");

		StringBuilder tip = new StringBuilder("Slayer task</br>").append(display).append(": ")
			.append(amount).append(initial > 0 ? " of " + initial : "").append(" left");
		if (location != null)
		{
			tip.append("</br>Location: ").append(location);
		}

		Segment.SegmentBuilder b = Segment.builder()
			.icon(icons.item(itemId, key))
			.text(String.valueOf(amount))
			.color(initial > 0 && amount <= Math.max(5, initial / 10) ? ALMOST_DONE : Color.WHITE)
			.tooltip(tip.toString());
		if (config.slayerShowName())
		{
			b.label(display).labelColor(NAME);
		}
		return Collections.singletonList(b.build());
	}
}
