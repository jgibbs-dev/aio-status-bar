/*
 * Tracker wiring ported from Time Tracking Reminder
 * (https://github.com/queicherius/runelite-time-tracking-reminder), Copyright (c) 2022, David Reess, BSD 2-Clause.
 */
package com.chatstatusbar.farming;

import com.chatstatusbar.ConfigSelection;
import com.chatstatusbar.Badge;
import com.chatstatusbar.ChatStatusBarConfig;
import com.chatstatusbar.IconCache;
import com.chatstatusbar.Segment;
import com.chatstatusbar.SegmentProvider;
import com.chatstatusbar.Timefmt;
import com.chatstatusbar.farming.runelite.farming.CompostTracker;
import com.chatstatusbar.farming.runelite.farming.FarmingContractManager;
import com.chatstatusbar.farming.runelite.farming.FarmingTracker;
import com.chatstatusbar.farming.runelite.farming.FarmingWorld;
import com.chatstatusbar.farming.runelite.farming.PaymentTracker;
import com.chatstatusbar.farming.runelite.hunter.BirdHouseTracker;
import java.awt.Color;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.ItemID;
import net.runelite.client.Notifier;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.timetracking.SummaryState;
import net.runelite.client.plugins.timetracking.TimeTrackingConfig;

/**
 * Reads (never writes) the data RuneLite's built-in Time Tracking plugin stores, and reports
 * which patch types are ready and when the next one will be.
 */
@Singleton
public class FarmingReadiness implements SegmentProvider
{
	private static final Color GROWING = new Color(0xFF9A1F);
	private static final int UPDATE_EVERY_TICKS = 5;

	private final Client client;
	private final ChatStatusBarConfig config;
	private final ConfigManager configManager;
	private final ItemManager itemManager;
	private final Notifier notifier;
	private final IconCache icons;

	private BirdHouseTracker birdHouseTracker;
	private FarmingTracker farmingTracker;
	private FarmingContractManager contractManager;
	private int ticks;

	@Inject
	FarmingReadiness(Client client, ChatStatusBarConfig config, ConfigManager configManager,
		ItemManager itemManager, Notifier notifier, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.configManager = configManager;
		this.itemManager = itemManager;
		this.notifier = notifier;
		this.icons = icons;
	}

	public void start()
	{
		TimeTrackingConfig ttConfig = configManager.getConfig(TimeTrackingConfig.class);
		FarmingWorld world = new FarmingWorld();
		CompostTracker compost = new CompostTracker(client, world, configManager);
		PaymentTracker payment = new PaymentTracker(client, configManager, world);
		birdHouseTracker = new BirdHouseTracker(client, itemManager, configManager, ttConfig, notifier);
		farmingTracker = new FarmingTracker(client, itemManager, configManager, ttConfig, world, notifier, compost, payment);
		contractManager = new FarmingContractManager(client, itemManager, configManager, ttConfig, world, farmingTracker);
		farmingTracker.setIgnoreFarmingGuild(config.ignoreFarmingGuild());
	}

	public void stop()
	{
		birdHouseTracker = null;
		farmingTracker = null;
		contractManager = null;
	}

	/** Re-read stored data (login, or Time Tracking / our config changed). */
	public void reload()
	{
		if (farmingTracker == null || client.getGameState() != GameState.LOGGED_IN)
		{
			return;
		}
		farmingTracker.setIgnoreFarmingGuild(config.ignoreFarmingGuild());
		birdHouseTracker.loadFromConfig();
		farmingTracker.loadCompletionTimes();
		contractManager.loadContractFromConfig();
		ticks = 0;
	}

	public void onGameTick()
	{
		if (farmingTracker == null || ticks++ % UPDATE_EVERY_TICKS != 0)
		{
			return;
		}
		birdHouseTracker.updateCompletionTime();
		farmingTracker.updateCompletionTime();
		contractManager.handleContractState();
	}

	enum Status
	{
		READY,
		GROWING,
		EMPTY,
		/** No data recorded yet – not shown. */
		UNKNOWN
	}

	private static Status fromSummary(SummaryState s)
	{
		if (s == null)
		{
			return Status.UNKNOWN;
		}
		switch (s)
		{
			case COMPLETED:
				return Status.READY;
			case IN_PROGRESS:
				return Status.GROWING;
			case EMPTY:
				return Status.EMPTY;
			default:
				return Status.UNKNOWN;
		}
	}

	/**
	 * Unlike Time Tracking Reminder, empty or unknown patches are never reported as ready.
	 */
	Status status(FarmType type)
	{
		switch (type)
		{
			case BIRD_HOUSE:
				return fromSummary(birdHouseTracker.getSummary());
			case FARMING_CONTRACT:
			{
				if (!contractManager.hasContract())
				{
					return Status.UNKNOWN;
				}
				SummaryState s = contractManager.getSummary();
				// contract crop not planted yet, or the patch holds something else
				return s == SummaryState.OCCUPIED ? Status.EMPTY : fromSummary(s);
			}
			default:
			{
				Status st = fromSummary(farmingTracker.getSummary(type.getTab()));
				if (st == Status.READY && config.onlyHarvestable() && type != FarmType.ANIMA
					&& !farmingTracker.getHarvestable(type.getTab()))
				{
					return Status.EMPTY; // finished but dead / already cleared
				}
				return st;
			}
		}
	}

	/** Epoch second the type completes, or -1 if not growing. */
	long completionTime(FarmType type)
	{
		switch (type)
		{
			case BIRD_HOUSE:
				return birdHouseTracker.getSummary() == SummaryState.IN_PROGRESS ? birdHouseTracker.getCompletionTime() : -1;
			case FARMING_CONTRACT:
				return contractManager.getContractTab() == null ? -1
					: farmingTracker.getCompletionTime(contractManager.getContractTab());
			default:
				return farmingTracker.getSummary(type.getTab()) == SummaryState.IN_PROGRESS
					? farmingTracker.getCompletionTime(type.getTab()) : -1;
		}
	}

	private int iconFor(FarmType type)
	{
		return type.getTab() != null ? type.getTab().getItemID() : ItemID.SEED_PACK;
	}

	@Override
	public List<Segment> segments()
	{
		List<Segment> out = new ArrayList<>();
		if (farmingTracker == null || !config.showFarmingStatus())
		{
			return out;
		}
		if (!config.farmingInInstances() && client.isInInstancedRegion())
		{
			return out;
		}

		Set<FarmType> enabled = ConfigSelection.farmTypes(config);
		long nowSec = Instant.now().getEpochSecond();
		List<Segment> ready = new ArrayList<>();
		List<long[]> growingOrder = new ArrayList<>();
		List<Segment> growing = new ArrayList<>();
		List<Segment> empty = new ArrayList<>();

		for (FarmType type : FarmType.values())
		{
			if (!enabled.contains(type))
			{
				continue;
			}
			Status st = status(type);
			Segment.SegmentBuilder b = Segment.builder().icon(icons.item(iconFor(type), "farm/" + type.name())).text("");
			switch (st)
			{
				case READY:
					ready.add(b.badge(Badge.TICK).tooltip(type.getLabel() + ": <col=3cdc3c>ready</col>").build());
					break;
				case GROWING:
				{
					long t = completionTime(type);
					String left = t > nowSec ? Timefmt.coarse(t - nowSec) : "soon";
					if (config.farmingShowTimes())
					{
						b.text(left).color(GROWING);
					}
					growing.add(b.badge(Badge.CLOCK).tooltip(type.getLabel() + ": ready in <col=ff9a1f>" + left + "</col>").build());
					growingOrder.add(new long[]{t, growing.size() - 1});
					break;
				}
				case EMPTY:
					if (config.farmingShowEmpty())
					{
						empty.add(b.badge(Badge.CROSS).tooltip(type.getLabel() + ": <col=ff5050>not planted</col>").build());
					}
					break;
				default:
					break;
			}
		}

		out.addAll(ready);
		// soonest first
		growingOrder.sort((a, c) -> Long.compare(a[0], c[0]));
		for (long[] o : growingOrder)
		{
			out.add(growing.get((int) o[1]));
		}
		out.addAll(empty);
		return out;
	}
}
