package com.chatstatusbar.boss;

import java.time.Duration;
import java.time.Instant;
import lombok.Getter;

/** Kills of one boss since the session started. */
@Getter
public class BossSession
{
	private final Boss boss;
	private final Instant start;
	private int kills;
	private int timedKills;
	private Duration totalKillTime = Duration.ZERO;
	private Duration fastest;
	private int lastKc = -1;
	private Instant lastKill;
	private Duration paused = Duration.ZERO;

	BossSession(Boss boss, Instant start)
	{
		this.boss = boss;
		this.start = start;
	}

	void addKill(Instant at, Duration killTime, int kc)
	{
		kills++;
		lastKill = at;
		if (kc > 0)
		{
			lastKc = kc;
		}
		if (killTime != null && !killTime.isNegative() && !killTime.isZero())
		{
			timedKills++;
			totalKillTime = totalKillTime.plus(killTime);
			if (fastest == null || killTime.compareTo(fastest) < 0)
			{
				fastest = killTime;
			}
		}
	}

	void addPause(Duration d)
	{
		paused = paused.plus(d);
	}

	public Duration elapsed(Instant now)
	{
		Duration d = Duration.between(start, now).minus(paused);
		return d.isNegative() ? Duration.ZERO : d;
	}

	public Duration averageKill()
	{
		return timedKills == 0 ? null : totalKillTime.dividedBy(timedKills);
	}

	/** Kills per hour. */
	public double kph(KphMode mode, Instant now)
	{
		if (mode == KphMode.KILL_TIME_ONLY)
		{
			Duration avg = averageKill();
			return avg == null || avg.isZero() ? 0 : 3600_000d / avg.toMillis();
		}
		long ms = elapsed(now).toMillis();
		return ms <= 0 ? 0 : kills * 3600_000d / ms;
	}
}
