package com.chatstatusbar;

import java.awt.Dimension;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayPosition;

/**
 * Invisible overlay that sits first in a snap corner next to the chatbox (bottom-left, above-chatbox
 * right) and is as tall as the status bar, so RuneLite stacks other plugins' corner overlays above
 * the bar instead of underneath it.
 * <p>
 * Bottom corners grow upward from a fixed bottom edge, so the spacer's last bounds tell us where
 * the corner is. It only takes space when that corner is actually beside the bar.
 */
class ChatStatusBarSpacer extends Overlay
{
	/** Gap between the top of the bar and the next overlay. */
	private static final int GAP = 2;
	/** How far from the chat top a corner can sit and still count as "beside the bar". */
	private static final int NEAR = 24;

	private final ChatStatusBarOverlay bar;

	ChatStatusBarSpacer(ChatStatusBarOverlay bar, OverlayPosition position)
	{
		super();
		this.bar = bar;
		setPosition(position);
		setPriority(PRIORITY_HIGHEST); // first in the corner, nearest the chat
		setMovable(false);
		setResizable(false);
		setDragTargetable(false);
	}

	@Override
	public String getName()
	{
		return "AIO Status Bar spacer (" + getPosition() + ")";
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		int barTop = bar.getBarTop();
		int chatTop = bar.getChatTop();
		if (barTop < 0 || chatTop < 0 || barTop >= chatTop)
		{
			return new Dimension(1, 0);
		}
		Rectangle b = getBounds();
		int cornerBottom = b != null && b.width > 0 ? b.y + b.height : chatTop;
		if (Math.abs(cornerBottom - chatTop) > NEAR)
		{
			return new Dimension(1, 0); // corner was moved away from the chatbox: nothing to clear
		}
		return new Dimension(1, Math.max(0, cornerBottom - barTop + GAP));
	}
}
