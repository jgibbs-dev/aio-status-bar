package com.chatstatusbar.boss;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;
import java.time.Duration;
import org.junit.Test;

public class BossChatTest
{
	@Test
	public void parsesFightDuration()
	{
		String msg = "Fight duration: 1:23.40 (new personal best)";
		assertTrue(BossChat.isTimeMessage(msg, 0));
		assertEquals(Duration.ofSeconds(83).plusMillis(400), BossChat.parseDuration(msg));
	}

	@Test
	public void prefersDurationAfterLabel()
	{
		String msg = "Congratulations - your raid is complete! Team size: 3 players Duration: 25:12 Personal best: 21:00";
		assertTrue(BossChat.isTimeMessage(msg, 0));
		// lastIndexOf("uration:") points at "Duration:", so the first match after it wins
		assertEquals(Duration.ofMinutes(25).plusSeconds(12), BossChat.parseDuration(msg));
	}

	@Test
	public void parsesHours()
	{
		assertEquals(Duration.ofSeconds(3600 + 2 * 60 + 3),
			BossChat.parseDuration("Theatre of Blood total completion time: 1:02:03.00"));
	}

	@Test
	public void plainDurationOnlyInCavesAndInferno()
	{
		assertTrue(BossChat.isTimeMessage("Duration: 45:00", 9551));
		assertTrue(BossChat.isTimeMessage("Duration: 45:00", 9043));
		assertFalse(BossChat.isTimeMessage("Duration: 45:00", 12345));
	}

	@Test
	public void noDuration()
	{
		assertNull(BossChat.parseDuration("Fight duration: unknown"));
	}

	@Test
	public void parsesKillCount()
	{
		String msg = "Your Vorkath kill count is: 1,534.";
		Boss boss = Boss.byKcMessage(msg);
		assertSame(Boss.VORKATH, boss);
		assertEquals(1534, BossChat.parseKc(msg, boss.getKcIdentifier()));
	}

	@Test
	public void distinguishesRaidModes()
	{
		assertSame(Boss.CM_CHAMBERS, Boss.byKcMessage("Your completed Chambers of Xeric Challenge Mode count is: 12."));
		assertSame(Boss.CHAMBERS, Boss.byKcMessage("Your completed Chambers of Xeric count is: 200."));
		assertSame(Boss.TOA_EXPERT, Boss.byKcMessage("Your completed Tombs of Amascut: Expert Mode count is: 5."));
		assertSame(Boss.THEATRE_OF_BLOOD_HM, Boss.byKcMessage("Your completed Theatre of Blood: Hard Mode count is: 3."));
	}

	@Test
	public void npcAliases()
	{
		assertSame(Boss.BARROWS, Boss.byNpcName("Dharok the Wretched"));
		assertSame(Boss.KRAKEN, Boss.byNpcName("Enormous Tentacle"));
		assertSame(Boss.VETION, Boss.byNpcName("Vet'ion Reborn"));
		assertSame(Boss.GENERAL_GRAARDOR, Boss.byNpcName("general graardor"));
		assertNull(Boss.byNpcName("Vorkath")); // timed bosses don't use hitsplat timing
	}
}
