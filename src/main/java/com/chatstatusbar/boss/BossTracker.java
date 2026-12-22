/*
 * Kill detection approach ported from Bossing Info
 * (https://github.com/Mrnice98/BossingInfo), Copyright (c) 2020, MrNice98, BSD 2-Clause.
 */
package com.chatstatusbar.boss;

import com.chatstatusbar.ChatStatusBarConfig;
import com.chatstatusbar.IconCache;
import com.chatstatusbar.Segment;
import com.chatstatusbar.SegmentProvider;
import com.chatstatusbar.Timefmt;
import java.awt.Color;
import java.time.Duration;
import java.time.Instant;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.Getter;
import net.runelite.api.ChatMessageType;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.NPC;
import net.runelite.api.coords.WorldPoint;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.client.util.Text;

@Singleton
public class BossTracker implements SegmentProvider
{
	/** Chat is ignored right after login (the game replays some lines). */
	private static final int LOGIN_GRACE_TICKS = 5;
	/** How far apart (ticks) the KC line and its duration line may be. */
	private static final int PAIR_WINDOW_TICKS = 3;
	private static final Color NAME = new Color(0xff981f);
	private static final Color PAUSED = new Color(0x8a6a55);

	private final Client client;
	private final ChatStatusBarConfig config;
	private final IconCache icons;

	@Getter
	private BossSession session;

	private int loginTick = -100;
	private Instant pausedAt;

	// duration line seen, waiting for its KC line
	private Duration pendingTime;
	private int pendingTimeTick;

	// KC line seen, waiting for its duration line
	private Boss pendingBoss;
	private int pendingKc;
	private int pendingKcTick;

	// fight timing for untimed bosses
	private Boss fightBoss;
	private Instant fightStart;
	private int lastHitTick;

	@Inject
	BossTracker(Client client, ChatStatusBarConfig config, IconCache icons)
	{
		this.client = client;
		this.config = config;
		this.icons = icons;
	}

	public void reset()
	{
		session = null;
		pendingTime = null;
		pendingBoss = null;
		fightBoss = null;
		fightStart = null;
		pausedAt = null;
	}

	public void onGameStateChanged(GameStateChanged e)
	{
		GameState s = e.getGameState();
		if (s == GameState.LOGGED_IN)
		{
			if (pausedAt != null)
			{
				if (session != null)
				{
					session.addPause(Duration.between(pausedAt, Instant.now()));
				}
				pausedAt = null;
				loginTick = client.getTickCount();
			}
		}
		else if (s == GameState.LOGIN_SCREEN || s == GameState.HOPPING)
		{
			if (pausedAt == null)
			{
				pausedAt = Instant.now();
			}
			fightStart = null;
		}
	}

	public void onHitsplatApplied(HitsplatApplied e)
	{
		if (!(e.getActor() instanceof NPC) || !e.getHitsplat().isMine())
		{
			return;
		}
		Boss boss = Boss.byNpcName(e.getActor().getName());
		if (boss == null)
		{
			return;
		}
		lastHitTick = client.getTickCount();
		if (fightStart == null || fightBoss != boss)
		{
			fightBoss = boss;
			fightStart = Instant.now();
		}
	}

	public void onChatMessage(ChatMessage e)
	{
		ChatMessageType t = e.getType();
		if (t != ChatMessageType.GAMEMESSAGE && t != ChatMessageType.SPAM && t != ChatMessageType.FRIENDSCHATNOTIFICATION)
		{
			return;
		}
		int now = client.getTickCount();
		if (now - loginTick < LOGIN_GRACE_TICKS)
		{
			return;
		}

		String msg = Text.removeTags(e.getMessage());

		if (BossChat.isTimeMessage(msg, regionId()))
		{
			Duration d = BossChat.parseDuration(msg);
			if (d == null)
			{
				return;
			}
			if (pendingBoss != null && now - pendingKcTick <= PAIR_WINDOW_TICKS)
			{
				recordKill(pendingBoss, pendingKc, d);
				pendingBoss = null;
			}
			else
			{
				pendingTime = d;
				pendingTimeTick = now;
			}
			return;
		}

		Boss boss = Boss.byKcMessage(msg);
		if (boss == null)
		{
			return;
		}
		int kc = BossChat.parseKc(msg, boss.getKcIdentifier());

		if (boss.isTimed())
		{
			if (pendingTime != null && now - pendingTimeTick <= PAIR_WINDOW_TICKS)
			{
				recordKill(boss, kc, pendingTime);
				pendingTime = null;
			}
			else
			{
				// wait a few ticks for the duration line; see onGameTick
				pendingBoss = boss;
				pendingKc = kc;
				pendingKcTick = now;
			}
		}
		else
		{
			Duration d = fightBoss == boss && fightStart != null ? Duration.between(fightStart, Instant.now()) : null;
			recordKill(boss, kc, d);
		}
	}

	public void onGameTick()
	{
		int now = client.getTickCount();

		if (pendingBoss != null && now - pendingKcTick > PAIR_WINDOW_TICKS)
		{
			// no duration line arrived (e.g. game setting off) – count the kill anyway
			recordKill(pendingBoss, pendingKc, null);
			pendingBoss = null;
		}
		if (pendingTime != null && now - pendingTimeTick > PAIR_WINDOW_TICKS)
		{
			pendingTime = null;
		}
		if (fightStart != null && fightBoss != null && now - lastHitTick > fightBoss.getAttackTimeoutTicks())
		{
			fightStart = null;
		}

		int timeoutMin = config.bossSessionTimeout();
		if (session != null && timeoutMin > 0 && pausedAt == null
			&& Duration.between(session.getLastKill(), Instant.now()).toMinutes() >= timeoutMin)
		{
			session = null;
		}
	}

	private void recordKill(Boss boss, int kc, Duration killTime)
	{
		Instant now = Instant.now();
		if (session == null || session.getBoss() != boss)
		{
			Instant start = killTime != null ? now.minus(killTime) : (fightStart != null ? fightStart : now);
			session = new BossSession(boss, start);
		}
		session.addKill(now, killTime, kc);
		fightStart = null;
	}

	private int regionId()
	{
		if (client.getLocalPlayer() == null)
		{
			return -1;
		}
		WorldPoint wp = WorldPoint.fromLocalInstance(client, client.getLocalPlayer().getLocalLocation());
		return wp == null ? -1 : wp.getRegionID();
	}

	@Override
	public List<Segment> segments()
	{
		if (!config.showBoss() || session == null)
		{
			return Collections.emptyList();
		}
		Instant now = Instant.now();
		BossSession s = session;
		Duration elapsed = s.elapsed(now);
		String kph = elapsed.getSeconds() < 10 && s.getKills() < 2 ? "-" : String.format("%.1f", s.kph(config.kphMode(), now));

		StringBuilder text = new StringBuilder();
		if (config.bossShowKc() && s.getLastKc() > 0)
		{
			text.append(s.getLastKc()).append(" · ");
		}
		text.append(kph).append("/hr · ").append(s.getKills());

		StringBuilder tip = new StringBuilder(s.getBoss().getDisplayName());
		tip.append("</br>Kills/hr: ").append(kph).append(" (").append(config.kphMode()).append(')');
		tip.append("</br>Session kills: ").append(s.getKills());
		if (s.getLastKc() > 0)
		{
			tip.append("</br>Kill count: ").append(s.getLastKc());
		}
		if (s.averageKill() != null)
		{
			tip.append("</br>Average kill: ").append(Timefmt.clock(s.averageKill().getSeconds()));
		}
		if (s.getFastest() != null)
		{
			tip.append("</br>Fastest kill: ").append(Timefmt.clock(s.getFastest().getSeconds()));
		}
		tip.append("</br>Session time: ").append(Timefmt.clock(elapsed.getSeconds()));

		return Collections.singletonList(Segment.builder()
			.icon(icons.item(s.getBoss().getIconItemId(), "boss/" + s.getBoss().name()))
			.plate(true)
			.label(s.getBoss().getDisplayName())
			.labelColor(pausedAt != null ? PAUSED : NAME)
			.text(text.toString())
			.color(Color.WHITE)
			.tooltip(tip.toString())
			.build());
	}
}
