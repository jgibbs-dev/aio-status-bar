package com.chatstatusbar.boss;

public enum KphMode
{
	/** Kills divided by session time, including banking and idle time. */
	SESSION_TIME("Session time (incl. banking)"),
	/** 3600 / average kill time – your pace while fighting. */
	KILL_TIME_ONLY("Kill time only");

	private final String label;

	KphMode(String label)
	{
		this.label = label;
	}

	@Override
	public String toString()
	{
		return label;
	}
}
