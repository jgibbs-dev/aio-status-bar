package com.chatstatusbar;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics2D;
import java.awt.Paint;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.Stroke;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Line2D;
import java.awt.geom.Path2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.Client;
import net.runelite.api.Point;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.widgets.Widget;
import net.runelite.client.ui.FontManager;
import net.runelite.client.ui.overlay.Overlay;
import net.runelite.client.ui.overlay.OverlayLayer;
import net.runelite.client.ui.overlay.OverlayPosition;
import net.runelite.client.ui.overlay.OverlayPriority;
import net.runelite.client.ui.overlay.tooltip.Tooltip;
import net.runelite.client.ui.overlay.tooltip.TooltipManager;

/**
 * Status rows drawn flush against the top of the chatbox (or the chat tab buttons when chat is
 * collapsed). Combat (boss + boosts + potions + spells) sits nearest the chat and wraps upward onto
 * extra rows rather than dropping anything. Skilling reminders (farming, birdhouses, skill boosts)
 * sit above it on a single row; what doesn't fit is hidden behind a "+N" chip that expands the row.
 * With opacity 0 no background is drawn: icons and text are outlined so they read on the game.
 */
@Singleton
public class ChatStatusBarOverlay extends Overlay
{
	private static final int ROW_PAD = 3;
	private static final int ITEM_PAD_L = 4;
	private static final int ITEM_PAD_R = 6;
	private static final int ICON_GAP = 3;
	private static final int SIDE = 3;
	/** Space between the chat and the bottom row, and above the top row. */
	private static final int BAR_PAD = 3;

	// Stone ribbon palette (from the A+ mockup)
	private static final Color SKILL_TOP = new Color(0x4d4335);
	private static final Color SKILL_BOTTOM = new Color(0x352d22);
	private static final Color COMBAT_TOP = new Color(0x463c30);
	private static final Color COMBAT_BOTTOM = new Color(0x2f281e);
	private static final Color PLATE_TOP = new Color(0x5a2a1e);
	private static final Color PLATE_BOTTOM = new Color(0x3d1a12);
	private static final Color PLATE_HIGHLIGHT = new Color(0x7a4030);
	private static final Color PLATE_EDGE = new Color(0x120a06);
	private static final Color EDGE_TOP = new Color(0x6b5d47);
	private static final Color EDGE_BOTTOM = Color.BLACK;
	private static final Color EDGE_SIDE = new Color(0x3e3529);
	private static final Color SEP_DARK = new Color(0x241d15);
	private static final Color SEP_LIGHT = new Color(0x5e5140);
	private static final Color HOVER = new Color(255, 255, 255, 18);
	private static final Color SHADOW = Color.BLACK;
	private static final Color CHIP_TEXT = new Color(0xff981f);
	private static final Color CHIP_BG = new Color(0, 0, 0, 150);
	private static final Color CHIP_BG_HOVER = new Color(40, 30, 18, 200);
	private static final Color CHIP_EDGE = new Color(0x6b5d47);

	private static final Color TICK = new Color(0x00ff00);
	private static final Color CLOCK = new Color(0xff981f);
	private static final Color CROSS = new Color(0xff3030);

	private final Client client;
	private final ChatStatusBarConfig config;
	private final TooltipManager tooltipManager;

	/** Bottom row (next to the chat): combat. */
	private List<SegmentProvider> combatRow = Collections.emptyList();
	/** Top row: skilling reminders. */
	private List<SegmentProvider> skillingRow = Collections.emptyList();

	@Inject
	ChatStatusBarOverlay(Client client, ChatStatusBarConfig config, TooltipManager tooltipManager)
	{
		this.client = client;
		this.config = config;
		this.tooltipManager = tooltipManager;
		setPosition(OverlayPosition.DYNAMIC);
		setLayer(OverlayLayer.ABOVE_WIDGETS);
		setPriority(OverlayPriority.HIGH);
		setMovable(false);
		setResizable(false);
		setSnappable(false);
	}

	void setRows(List<SegmentProvider> combat, List<SegmentProvider> skilling)
	{
		this.combatRow = combat;
		this.skillingRow = skilling;
	}

	/**
	 * What the bar sits on: the chat area when chat is open, or the row of chat tab buttons when
	 * chat is collapsed.
	 */
	private Rectangle chatBounds()
	{
		Rectangle b = visibleBounds(client.getWidget(InterfaceID.Chatbox.CHATAREA));
		if (b == null)
		{
			b = visibleBounds(client.getWidget(InterfaceID.Chatbox.CONTROLS));
		}
		return b;
	}

	private static Rectangle visibleBounds(Widget w)
	{
		if (w == null || w.isHidden())
		{
			return null;
		}
		Rectangle b = w.getBounds();
		return b == null || b.width <= 0 || b.height <= 0 ? null : b;
	}

	private static List<Segment> collect(List<SegmentProvider> providers)
	{
		List<Segment> out = new ArrayList<>();
		for (SegmentProvider p : providers)
		{
			out.addAll(p.segments());
		}
		return out;
	}

	/** Where the skilling row's expand / collapse chip was last drawn, in canvas coordinates. */
	private volatile Rectangle expandBounds;
	/** Skilling row shows everything (wrapping upward) instead of dropping what doesn't fit. */
	private volatile boolean skillingExpanded;

	/**
	 * Handle a click at canvas point {@code p}.
	 *
	 * @return true if it hit the expand chip (the click should not reach the game)
	 */
	boolean hitsExpander(java.awt.Point p)
	{
		Rectangle b = expandBounds;
		return b != null && b.contains(p);
	}

	/** Top of the bar and of the chat it sits on, in canvas y; -1 when not drawn. Read by {@link ChatStatusBarSpacer}. */
	private volatile int barTop = -1;
	private volatile int chatTop = -1;

	int getBarTop()
	{
		return barTop;
	}

	int getChatTop()
	{
		return chatTop;
	}

	void toggleSkillingExpanded()
	{
		skillingExpanded = !skillingExpanded;
	}

	@Override
	public Dimension render(Graphics2D g)
	{
		expandBounds = null;
		barTop = -1;
		chatTop = -1;
		Rectangle chat = chatBounds();
		if (chat == null)
		{
			return null;
		}

		List<Segment> combat = collect(combatRow);
		List<Segment> skilling = collect(skillingRow);
		boolean showEmpty = !config.hideWhenEmpty();
		if (combat.isEmpty() && skilling.isEmpty() && !showEmpty)
		{
			return null;
		}

		final int h = config.rowHeight();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setFont(FontManager.getRunescapeSmallFont());
		FontMetrics fm = g.getFontMetrics();
		final int maxW = chat.width - 2 * (SIDE + ROW_PAD);

		Point mouse = client.getMouseCanvasPosition();
		String[] hoverTip = new String[1];

		// Combat: never drop anything, wrap upward instead.
		List<List<Segment>> combatRows = wrap(combat, maxW, fm);
		// Skilling: drop what doesn't fit behind a "+N" chip; the chip expands the row.
		Segment[] chip = new Segment[1];
		List<List<Segment>> skillingRows = skillingRows(skilling, maxW, fm, chip);

		final int start = chat.y - BAR_PAD;
		int y = start;
		if (combatRows.isEmpty() && showEmpty)
		{
			combatRows.add(Collections.emptyList());
		}
		for (List<Segment> row : combatRows)
		{
			y -= h;
			drawRow(g, new Rectangle(chat.x, y, chat.width, h), row, COMBAT_TOP, COMBAT_BOTTOM, mouse, hoverTip, null);
		}
		if (skillingRows.isEmpty() && showEmpty)
		{
			skillingRows.add(Collections.emptyList());
		}
		for (List<Segment> row : skillingRows)
		{
			y -= h;
			drawRow(g, new Rectangle(chat.x, y, chat.width, h), row, SKILL_TOP, SKILL_BOTTOM, mouse, hoverTip, chip[0]);
		}

		if (y < start)
		{
			barTop = y - BAR_PAD;
			chatTop = chat.y;
		}
		if (hoverTip[0] != null)
		{
			tooltipManager.add(new Tooltip(hoverTip[0]));
		}
		return null;
	}

	/** Greedy line-break into rows no wider than {@code maxW}; an item wider than a row gets one to itself. */
	private List<List<Segment>> wrap(List<Segment> segs, int maxW, FontMetrics fm)
	{
		List<List<Segment>> rows = new ArrayList<>();
		List<Segment> cur = new ArrayList<>();
		int x = 0;
		for (Segment s : segs)
		{
			int w = itemWidth(s, fm);
			if (!cur.isEmpty() && x + w > maxW)
			{
				rows.add(cur);
				cur = new ArrayList<>();
				x = 0;
			}
			cur.add(s);
			x += w;
		}
		if (!cur.isEmpty())
		{
			rows.add(cur);
		}
		return rows;
	}

	private List<List<Segment>> skillingRows(List<Segment> segs, int maxW, FontMetrics fm, Segment[] chipOut)
	{
		int total = 0;
		for (Segment s : segs)
		{
			total += itemWidth(s, fm);
		}
		if (total <= maxW)
		{
			return wrap(segs, maxW, fm); // everything fits: no chip
		}

		if (skillingExpanded)
		{
			Segment less = chip("Less", "Show fewer");
			chipOut[0] = less;
			List<Segment> all = new ArrayList<>(segs);
			all.add(less);
			return wrap(all, maxW, fm);
		}

		// Reserve room for the widest possible chip, then fill.
		int room = maxW - itemWidth(chip("+" + segs.size(), null), fm);
		List<Segment> row = new ArrayList<>();
		int x = 0;
		for (Segment s : segs)
		{
			int w = itemWidth(s, fm);
			if (x + w > room)
			{
				break;
			}
			row.add(s);
			x += w;
		}
		int hidden = segs.size() - row.size();
		Segment more = chip("+" + hidden, "Show " + hidden + " more");
		chipOut[0] = more;
		row.add(more);
		List<List<Segment>> rows = new ArrayList<>();
		rows.add(row);
		return rows;
	}

	private static Segment chip(String text, String tooltip)
	{
		return Segment.builder().text(text).color(CHIP_TEXT).tooltip(tooltip).build();
	}

	private static int itemWidth(Segment s, FontMetrics fm)
	{
		boolean hasText = s.getText() != null && !s.getText().isEmpty();
		boolean hasLabel = s.getLabel() != null && !s.getLabel().isEmpty();
		int iconW = s.getIcon() != null ? s.getIcon().getWidth() : 0;
		int contentW = iconW
			+ (hasLabel ? (iconW > 0 ? ICON_GAP : 0) + fm.stringWidth(s.getLabel()) : 0)
			+ (hasText ? ((iconW > 0 || hasLabel) ? ICON_GAP + (hasLabel ? 2 : 0) : 0) + fm.stringWidth(s.getText()) : 0);
		return ITEM_PAD_L + contentW + ITEM_PAD_R + 1; // +1: separator / breathing room
	}

	private void drawRow(Graphics2D g, Rectangle row, List<Segment> segs, Color top, Color bottom,
		Point mouse, String[] hoverTip, Segment chip)
	{
		if (row.y < 0)
		{
			return;
		}
		final int alpha = config.opacity() * 255 / 100;
		final boolean solid = alpha > 0;
		Paint oldPaint = g.getPaint();
		if (solid)
		{
			g.setPaint(new GradientPaint(0, row.y, withAlpha(top, alpha), 0, row.y + row.height, withAlpha(bottom, alpha)));
			g.fillRect(row.x, row.y, row.width, row.height);
			g.setPaint(oldPaint);
			g.setColor(withAlpha(EDGE_SIDE, alpha));
			g.fillRect(row.x, row.y, SIDE, row.height);
			g.fillRect(row.x + row.width - SIDE, row.y, SIDE, row.height);
			g.setColor(withAlpha(EDGE_TOP, alpha));
			g.drawLine(row.x, row.y, row.x + row.width - 1, row.y);
			g.setColor(withAlpha(EDGE_BOTTOM, alpha));
			g.drawLine(row.x, row.y + row.height - 1, row.x + row.width - 1, row.y + row.height - 1);
		}

		FontMetrics fm = g.getFontMetrics();
		final int textY = row.y + (row.height + fm.getAscent() - fm.getDescent()) / 2;
		final int innerTop = row.y + 1;
		final int innerH = row.height - 2;
		int x = row.x + SIDE + ROW_PAD;

		for (int i = 0; i < segs.size(); i++)
		{
			Segment s = segs.get(i);
			boolean hasText = s.getText() != null && !s.getText().isEmpty();
			boolean hasLabel = s.getLabel() != null && !s.getLabel().isEmpty();
			int iconW = s.getIcon() != null ? s.getIcon().getWidth() : 0;
			int itemW = itemWidth(s, fm) - 1;

			int itemX = x;
			boolean hovered = mouse != null && mouse.getX() >= itemX && mouse.getX() < itemX + itemW
				&& mouse.getY() >= row.y && mouse.getY() < row.y + row.height;

			if (s == chip)
			{
				// expand / collapse button: dark pill so it reads as clickable on any backdrop
				Rectangle b = new Rectangle(itemX + 1, row.y + 2, itemW - 2, row.height - 4);
				expandBounds = b;
				Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
				g.setColor(hovered ? CHIP_BG_HOVER : CHIP_BG);
				g.fillRoundRect(b.x, b.y, b.width, b.height, 6, 6);
				g.setColor(CHIP_EDGE);
				g.drawRoundRect(b.x, b.y, b.width - 1, b.height - 1, 6, 6);
				g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa);
			}
			else if (s.isPlate() && solid)
			{
				// boss plate: its own red-brown block, pinned at the row start
				int px = row.x + SIDE;
				int pw = itemX + itemW - px;
				g.setPaint(new GradientPaint(0, innerTop, PLATE_TOP, 0, innerTop + innerH, PLATE_BOTTOM));
				g.fillRect(px, innerTop, pw, innerH);
				g.setPaint(oldPaint);
				g.setColor(PLATE_HIGHLIGHT);
				g.drawLine(px, innerTop, px + pw - 1, innerTop);
				g.setColor(PLATE_EDGE);
				g.fillRect(px + pw - 2, innerTop, 2, innerH);
			}
			if (hovered)
			{
				if (s != chip)
				{
					g.setColor(HOVER);
					g.fillRect(itemX, innerTop, itemW, innerH);
				}
				if (s.getTooltip() != null)
				{
					hoverTip[0] = s.getTooltip();
				}
			}

			int cx = itemX + ITEM_PAD_L;
			if (s.getIcon() != null)
			{
				int iy = row.y + (row.height - s.getIcon().getHeight()) / 2;
				g.drawImage(s.getIcon(), cx, iy, null);
				if (s.getBadge() != null)
				{
					int b = Math.max(8, Math.round(s.getIcon().getHeight() * 0.55f));
					drawBadge(g, s.getBadge(), cx + iconW - b + 3, iy + s.getIcon().getHeight() - b + 2, b);
				}
				cx += iconW;
			}
			if (hasLabel)
			{
				cx += iconW > 0 ? ICON_GAP : 0;
				cx = drawText(g, s.getLabel(), s.getLabelColor(), cx, textY);
			}
			if (hasText)
			{
				cx += (iconW > 0 || hasLabel) ? ICON_GAP + (hasLabel ? 2 : 0) : 0;
				drawText(g, s.getText(), s.getColor(), cx, textY);
			}

			x += itemW;
			boolean last = i == segs.size() - 1;
			if (solid && config.showSeparators() && !last && !s.isPlate() && segs.get(i + 1) != chip)
			{
				g.setColor(SEP_DARK);
				g.drawLine(x - 1, innerTop, x - 1, innerTop + innerH - 1);
				g.setColor(SEP_LIGHT);
				g.drawLine(x, innerTop, x, innerTop + innerH - 1);
			}
			x += 1;
		}
	}

	/** Text with a full 1px black outline, so it stays readable with no background behind it. */
	private static int drawText(Graphics2D g, String text, Color color, int x, int y)
	{
		g.setColor(SHADOW);
		g.drawString(text, x + 1, y + 1);
		g.drawString(text, x - 1, y);
		g.drawString(text, x + 1, y);
		g.drawString(text, x, y - 1);
		g.drawString(text, x, y + 1);
		g.setColor(color);
		g.drawString(text, x, y);
		return x + g.getFontMetrics().stringWidth(text);
	}

	private static Color withAlpha(Color c, int alpha)
	{
		return new Color(c.getRed(), c.getGreen(), c.getBlue(), alpha);
	}

	/**
	 * Tick / clock / cross over the icon's bottom-right corner. No backing disc: a thin black
	 * outline under the coloured stroke keeps it readable on any icon.
	 */
	private static void drawBadge(Graphics2D g, Badge badge, int x, int y, int size)
	{
		Object aa = g.getRenderingHint(RenderingHints.KEY_ANTIALIASING);
		Stroke oldStroke = g.getStroke();
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

		float s = size;
		float w = Math.max(1.8f, s / 5f);
		List<Shape> shapes = new ArrayList<>();
		Color color;
		switch (badge)
		{
			case TICK:
			{
				Path2D p = new Path2D.Float();
				p.moveTo(x + s * 0.12f, y + s * 0.55f);
				p.lineTo(x + s * 0.40f, y + s * 0.82f);
				p.lineTo(x + s * 0.90f, y + s * 0.18f);
				shapes.add(p);
				color = TICK;
				break;
			}
			case CROSS:
				shapes.add(new Line2D.Float(x + s * 0.18f, y + s * 0.18f, x + s * 0.82f, y + s * 0.82f));
				shapes.add(new Line2D.Float(x + s * 0.82f, y + s * 0.18f, x + s * 0.18f, y + s * 0.82f));
				color = CROSS;
				break;
			case CLOCK:
			default:
				w = Math.max(1.4f, s / 7f);
				shapes.add(new Ellipse2D.Float(x + w / 2, y + w / 2, s - w, s - w));
				shapes.add(new Line2D.Float(x + s / 2, y + s / 2, x + s / 2, y + s * 0.22f));
				shapes.add(new Line2D.Float(x + s / 2, y + s / 2, x + s * 0.74f, y + s / 2));
				color = CLOCK;
				break;
		}

		g.setColor(Color.BLACK);
		g.setStroke(new BasicStroke(w + 2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (Shape sh : shapes)
		{
			g.draw(sh);
		}
		g.setColor(color);
		g.setStroke(new BasicStroke(w, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
		for (Shape sh : shapes)
		{
			g.draw(sh);
		}

		g.setStroke(oldStroke);
		g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, aa);
	}
}
