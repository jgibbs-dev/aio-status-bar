package com.chatstatusbar;

import java.awt.Color;
import java.awt.image.BufferedImage;
import lombok.Builder;
import lombok.Value;

/**
 * One item drawn on the bar: optional icon (with optional status badge), an optional coloured
 * label, then coloured text.
 */
@Value
@Builder
public class Segment
{
	BufferedImage icon;
	/** Optional status mark over the icon. */
	Badge badge;
	/** Optional leading text in its own colour (e.g. the boss name). */
	String label;
	@Builder.Default
	Color labelColor = Color.WHITE;
	String text;
	@Builder.Default
	Color color = Color.WHITE;
	/** Draw on the red-brown boss plate. */
	boolean plate;
	/** Tooltip shown on hover. May contain {@code </br>} line breaks. */
	String tooltip;
}
