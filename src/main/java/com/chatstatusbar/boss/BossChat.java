package com.chatstatusbar.boss;

import java.time.Duration;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Pure chat-line parsing, kept separate so it can be unit tested.
 * Message strings come from Bossing Info (Copyright (c) 2020, MrNice98, BSD 2-Clause).
 */
public final class BossChat
{
	private static final int FIGHT_CAVES_REGION = 9551;
	private static final int INFERNO_REGION = 9043;

	private static final String[] TIME_PREFIXES = {
		"Fight duration:",
		"Congratulations - your raid is complete!",
		"Corrupted challenge duration:",
		"Challenge duration:",
		"Theatre of Blood total completion time:",
		"Tombs of Amascut: Expert Mode total completion time:",
		"Tombs of Amascut total completion time:",
		"Colosseum duration:",
	};

	// h:mm:ss(.xx) or m:ss(.xx)
	private static final Pattern DURATION = Pattern.compile("(?:(\\d+):)?(\\d{1,2}):(\\d{2})(?:\\.(\\d{1,2}))?");
	private static final Pattern NUMBER = Pattern.compile("([\\d,]+)");

	private BossChat()
	{
	}

	/** True if this (tag-stripped) line carries a boss/raid duration. */
	public static boolean isTimeMessage(String msg, int regionId)
	{
		for (String p : TIME_PREFIXES)
		{
			if (msg.contains(p))
			{
				return true;
			}
		}
		// Jad / Zuk print a plain "Duration:" line
		return msg.startsWith("Duration:") && (regionId == FIGHT_CAVES_REGION || regionId == INFERNO_REGION);
	}

	/** First duration found in the line, or null. */
	public static Duration parseDuration(String msg)
	{
		// the raid line contains "Team size: 3 players Duration: 25:12" – prefer text after "uration:" / "time:"
		int idx = Math.max(msg.lastIndexOf("uration:"), msg.lastIndexOf("time:"));
		String tail = idx >= 0 ? msg.substring(idx) : msg;
		Matcher m = DURATION.matcher(tail);
		if (!m.find())
		{
			return null;
		}
		long h = m.group(1) == null ? 0 : Long.parseLong(m.group(1));
		long min = Long.parseLong(m.group(2));
		long s = Long.parseLong(m.group(3));
		long centis = 0;
		if (m.group(4) != null)
		{
			String frac = m.group(4);
			centis = Long.parseLong(frac.length() == 1 ? frac + "0" : frac);
		}
		return Duration.ofSeconds(h * 3600 + min * 60 + s).plusMillis(centis * 10);
	}

	/** Kill count following the identifier, or -1. */
	public static int parseKc(String msg, String identifier)
	{
		int idx = msg.indexOf(identifier);
		if (idx < 0)
		{
			return -1;
		}
		Matcher m = NUMBER.matcher(msg.substring(idx + identifier.length()));
		if (!m.find())
		{
			return -1;
		}
		try
		{
			return Integer.parseInt(m.group(1).replace(",", ""));
		}
		catch (NumberFormatException e)
		{
			return -1;
		}
	}
}
