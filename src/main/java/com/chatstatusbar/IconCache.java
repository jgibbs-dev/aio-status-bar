package com.chatstatusbar;

import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import javax.imageio.ImageIO;
import javax.inject.Inject;
import javax.inject.Singleton;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Skill;
import net.runelite.client.game.ItemManager;
import net.runelite.client.game.SkillIconManager;
import net.runelite.client.game.SpriteManager;
import net.runelite.client.util.AsyncBufferedImage;

/**
 * Bar-sized icons. Every icon is drawn the same way so they line up: trimmed to its visible
 * pixels, fitted to one square, scaled down smoothly and given a 1px black outline so it reads
 * on any backdrop.
 * <p>
 * The source is a bundled HD render ({@code icons/<key>.png}, 128px, fetched from the wiki by
 * {@code scripts/fetch_icons.py}) when one exists, otherwise the game's own sprite.
 */
@Slf4j
@Singleton
public class IconCache
{
	/** Alpha at or above which a pixel counts as part of the icon's shape. */
	private static final int SOLID = 128;
	/** Alpha below which a non-edge pixel is dropped. */
	private static final int FAINT = 96;

	private final ItemManager itemManager;
	private final SkillIconManager skillIconManager;
	private final SpriteManager spriteManager;
	private final ChatStatusBarConfig config;

	/** Bundled source images by key; empty when the key has no bundled file. */
	private final Map<String, Optional<BufferedImage>> bundled = new ConcurrentHashMap<>();
	/** Finished bar icons by "size:key". */
	private final Map<String, BufferedImage> icons = new ConcurrentHashMap<>();

	@Inject
	IconCache(ItemManager itemManager, SkillIconManager skillIconManager, SpriteManager spriteManager, ChatStatusBarConfig config)
	{
		this.spriteManager = spriteManager;
		this.itemManager = itemManager;
		this.skillIconManager = skillIconManager;
		this.config = config;
	}

	/** Icon edge in pixels: row height minus a little breathing room. */
	public int size()
	{
		return Math.max(12, config.rowHeight() - 4);
	}

	/** Item icon; {@code hdKey} names the bundled render (e.g. "potion/STAMINA"). */
	public BufferedImage item(int itemId, String hdKey)
	{
		final int size = size();
		final String key = size + ":" + hdKey;
		BufferedImage cached = icons.get(key);
		if (cached != null)
		{
			return cached;
		}
		BufferedImage hd = bundled(hdKey);
		if (hd != null)
		{
			return icons.computeIfAbsent(key, k -> finish(hd, size));
		}
		AsyncBufferedImage img = itemManager.getImage(itemId);
		img.onLoaded(() -> icons.put(key, finish(img, size)));
		return icons.computeIfAbsent(key, k -> finish(img, size));
	}

	public BufferedImage skill(Skill skill)
	{
		final int size = size();
		final String hdKey = "skill/" + skill.name();
		return icons.computeIfAbsent(size + ":" + hdKey, k ->
		{
			BufferedImage hd = bundled(hdKey);
			return finish(hd != null ? hd : skillIconManager.getSkillImage(skill, false), size);
		});
	}

	/** Game sprite (e.g. a spell icon). Must be called on the client thread; null until loaded. */
	public BufferedImage sprite(int spriteId, String hdKey)
	{
		final int size = size();
		final String key = size + ":" + hdKey;
		BufferedImage cached = icons.get(key);
		if (cached != null)
		{
			return cached;
		}
		BufferedImage src = bundled(hdKey);
		if (src == null)
		{
			src = spriteManager.getSprite(spriteId, 0);
		}
		if (src == null)
		{
			return null;
		}
		BufferedImage done = finish(src, size);
		icons.put(key, done);
		return done;
	}

	public void clear()
	{
		icons.clear();
	}

	private BufferedImage bundled(String hdKey)
	{
		return bundled.computeIfAbsent(hdKey, k ->
		{
			try (InputStream in = IconCache.class.getResourceAsStream("icons/" + k + ".png"))
			{
				if (in == null)
				{
					return Optional.empty();
				}
				synchronized (ImageIO.class)
				{
					return Optional.ofNullable(ImageIO.read(in));
				}
			}
			catch (IOException e)
			{
				log.debug("Could not read bundled icon {}", k, e);
				return Optional.empty();
			}
		}).orElse(null);
	}

	/** Trim, square, scale to {@code size - 2}, then pad 1px and outline so every icon is {@code size} square. */
	static BufferedImage finish(BufferedImage src, int size)
	{
		BufferedImage sq = square(trim(src));
		BufferedImage scaled = downscale(sq, size - 2);
		BufferedImage padded = new BufferedImage(size, size, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = padded.createGraphics();
		g.drawImage(scaled, 1, 1, null);
		g.dispose();
		return outline(padded);
	}

	/**
	 * 1px black outline around the solid part of the icon only. Faint pixels (glows, sparkles, soft
	 * shadows in the HD renders) are dropped rather than traced, which would turn them into black blobs.
	 */
	private static BufferedImage outline(BufferedImage img)
	{
		final int w = img.getWidth(), h = img.getHeight();
		BufferedImage out = new BufferedImage(w, h, BufferedImage.TYPE_INT_ARGB);
		for (int y = 0; y < h; y++)
		{
			for (int x = 0; x < w; x++)
			{
				int argb = img.getRGB(x, y);
				int a = argb >>> 24;
				if (a >= SOLID)
				{
					out.setRGB(x, y, argb);
				}
				else if (solid(img, x - 1, y) || solid(img, x + 1, y) || solid(img, x, y - 1) || solid(img, x, y + 1))
				{
					// the pixel's own colour over black, fully opaque
					int r = ((argb >> 16) & 0xff) * a / 255, g = ((argb >> 8) & 0xff) * a / 255, b = (argb & 0xff) * a / 255;
					out.setRGB(x, y, 0xff000000 | r << 16 | g << 8 | b);
				}
				else if (a >= FAINT)
				{
					out.setRGB(x, y, argb);
				}
			}
		}
		return out;
	}

	private static boolean solid(BufferedImage img, int x, int y)
	{
		return x >= 0 && y >= 0 && x < img.getWidth() && y < img.getHeight() && (img.getRGB(x, y) >>> 24) >= SOLID;
	}

	private static BufferedImage trim(BufferedImage img)
	{
		int w = img.getWidth(), h = img.getHeight();
		int minX = w, minY = h, maxX = -1, maxY = -1;
		for (int y = 0; y < h; y++)
		{
			for (int x = 0; x < w; x++)
			{
				if ((img.getRGB(x, y) >>> 24) >= FAINT)
				{
					minX = Math.min(minX, x);
					maxX = Math.max(maxX, x);
					minY = Math.min(minY, y);
					maxY = Math.max(maxY, y);
				}
			}
		}
		if (maxX < 0)
		{
			return img; // fully transparent (async image not loaded yet)
		}
		return img.getSubimage(minX, minY, maxX - minX + 1, maxY - minY + 1);
	}

	private static BufferedImage square(BufferedImage img)
	{
		int s = Math.max(img.getWidth(), img.getHeight());
		BufferedImage out = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.drawImage(img, (s - img.getWidth()) / 2, (s - img.getHeight()) / 2, null);
		g.dispose();
		return out;
	}

	/** Halve with bilinear filtering until close, then a final step: far cleaner than one big jump. */
	private static BufferedImage downscale(BufferedImage img, int target)
	{
		BufferedImage cur = img;
		int s = img.getWidth();
		while (s / 2 >= target)
		{
			s /= 2;
			cur = draw(cur, s);
		}
		return s == target ? cur : draw(cur, target);
	}

	private static BufferedImage draw(BufferedImage img, int s)
	{
		BufferedImage out = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
		Graphics2D g = out.createGraphics();
		g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
		g.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
		g.drawImage(img, 0, 0, s, s, null);
		g.dispose();
		return out;
	}
}
