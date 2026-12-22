package com.chatstatusbar;

public final class Timefmt
{
	private Timefmt()
	{
	}

	/** m:ss or h:mm:ss */
	public static String clock(long seconds)
	{
		if (seconds < 0)
		{
			seconds = 0;
		}
		long h = seconds / 3600;
		long m = (seconds % 3600) / 60;
		long s = seconds % 60;
		return h > 0 ? String.format("%d:%02d:%02d", h, m, s) : String.format("%d:%02d", m, s);
	}

	/** Coarse duration: 2h 05m, 14m, 45s */
	public static String coarse(long seconds)
	{
		if (seconds < 0)
		{
			seconds = 0;
		}
		long d = seconds / 86400;
		long h = (seconds % 86400) / 3600;
		long m = (seconds % 3600) / 60;
		if (d > 0)
		{
			return String.format("%dd %dh", d, h);
		}
		if (h > 0)
		{
			return String.format("%dh %02dm", h, m);
		}
		if (m > 0)
		{
			return m + "m";
		}
		return seconds + "s";
	}
}
