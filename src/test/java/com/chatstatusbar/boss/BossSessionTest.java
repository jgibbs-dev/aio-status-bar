package com.chatstatusbar.boss;

import static org.junit.Assert.assertEquals;
import java.time.Duration;
import java.time.Instant;
import org.junit.Test;

public class BossSessionTest
{
	@Test
	public void kphModes()
	{
		Instant t0 = Instant.parse("2026-01-01T00:00:00Z");
		BossSession s = new BossSession(Boss.VORKATH, t0);
		s.addKill(t0.plusSeconds(120), Duration.ofSeconds(100), 10);
		s.addKill(t0.plusSeconds(240), Duration.ofSeconds(80), 11);

		Instant now = t0.plusSeconds(360); // 2 kills in 6 minutes
		assertEquals(20.0, s.kph(KphMode.SESSION_TIME, now), 0.001);
		assertEquals(40.0, s.kph(KphMode.KILL_TIME_ONLY, now), 0.001); // avg 90s
		assertEquals(Duration.ofSeconds(80), s.getFastest());
		assertEquals(11, s.getLastKc());
	}

	@Test
	public void pausesAreExcluded()
	{
		Instant t0 = Instant.parse("2026-01-01T00:00:00Z");
		BossSession s = new BossSession(Boss.ZULRAH, t0);
		s.addKill(t0.plusSeconds(60), Duration.ofSeconds(60), 1);
		s.addPause(Duration.ofSeconds(240));
		assertEquals(Duration.ofSeconds(60), s.elapsed(t0.plusSeconds(300)));
	}
}
