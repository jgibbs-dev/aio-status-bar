package com.chatstatusbar;

import java.util.List;

/**
 * A group of segments on the bar. Groups are separated visually.
 */
public interface SegmentProvider
{
	/** Called on the client thread from the overlay; must be cheap. */
	List<Segment> segments();
}
