package com.chatstatusbar;

import com.chatstatusbar.boosts.PotionTimers;
import com.chatstatusbar.boosts.SkillBoosts;
import com.chatstatusbar.boss.BossTracker;
import com.chatstatusbar.farming.FarmingReadiness;
import com.chatstatusbar.spells.SpellReminders;
import com.chatstatusbar.slayer.SlayerTask;
import com.chatstatusbar.timers.ExtraTimers;
import com.google.inject.Provides;
import java.awt.event.MouseEvent;
import java.util.Arrays;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.events.ActorDeath;
import net.runelite.api.events.ChatMessage;
import net.runelite.api.events.GameStateChanged;
import net.runelite.api.events.GameTick;
import net.runelite.api.events.GraphicChanged;
import net.runelite.api.events.ItemContainerChanged;
import net.runelite.api.events.HitsplatApplied;
import net.runelite.api.events.VarbitChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.input.MouseAdapter;
import net.runelite.client.input.MouseManager;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;
import net.runelite.client.plugins.timetracking.TimeTrackingConfig;
import net.runelite.client.ui.overlay.OverlayManager;
import net.runelite.client.ui.overlay.OverlayPosition;

@Slf4j
@PluginDescriptor(
	name = "AIO Status Bar",
	description = "All-in-one status bar above the chatbox: boss kills/hr, slayer task, gravestone, potion and spell timers, boosts, farming and birdhouses",
	tags = {"aio", "status", "boss", "kph", "slayer", "gravestone", "farming", "birdhouse", "boosts", "potion", "timers", "chat", "bar"}
)
public class ChatStatusBarPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private OverlayManager overlayManager;

	@Inject
	private ChatStatusBarOverlay overlay;

	@Inject
	private MouseManager mouseManager;

	/** Keep other plugins' chat-side corner overlays stacked above the bar, not under it. */
	private ChatStatusBarSpacer leftSpacer;
	private ChatStatusBarSpacer rightSpacer;

	/** Clicks on the skilling row's "+N" / "Less" chip toggle it and never reach the game. */
	private final MouseAdapter expanderClicks = new MouseAdapter()
	{
		@Override
		public MouseEvent mousePressed(MouseEvent e)
		{
			if (e.getButton() == MouseEvent.BUTTON1 && overlay.hitsExpander(e.getPoint()))
			{
				overlay.toggleSkillingExpanded();
				e.consume();
			}
			return e;
		}

		@Override
		public MouseEvent mouseReleased(MouseEvent e)
		{
			return swallow(e);
		}

		@Override
		public MouseEvent mouseClicked(MouseEvent e)
		{
			return swallow(e);
		}

		private MouseEvent swallow(MouseEvent e)
		{
			if (overlay.hitsExpander(e.getPoint()))
			{
				e.consume();
			}
			return e;
		}
	};

	@Inject
	private BossTracker bossTracker;

	@Inject
	private FarmingReadiness farming;

	@Inject
	private SkillBoosts skillBoosts;

	@Inject
	private PotionTimers potionTimers;

	@Inject
	private SpellReminders spellReminders;

	@Inject
	private ExtraTimers extraTimers;

	@Inject
	private SlayerTask slayerTask;

	@Inject
	private IconCache iconCache;

	@Provides
	ChatStatusBarConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(ChatStatusBarConfig.class);
	}

	@Inject
	private ConfigManager configManager;

	@Override
	protected void startUp()
	{
		migrateMultiSelects();
		overlay.setRows(
			Arrays.asList(extraTimers.gravestone(), bossTracker, slayerTask, skillBoosts.combat(), potionTimers, spellReminders, extraTimers.combat()),
			Arrays.asList(extraTimers.skilling(), farming, skillBoosts.skilling()));
		farming.start();
		overlayManager.add(overlay);
		leftSpacer = new ChatStatusBarSpacer(overlay, OverlayPosition.BOTTOM_LEFT);
		rightSpacer = new ChatStatusBarSpacer(overlay, OverlayPosition.ABOVE_CHATBOX_RIGHT);
		overlayManager.add(leftSpacer);
		overlayManager.add(rightSpacer);
		mouseManager.registerMouseListener(expanderClicks);
		clientThread.invokeLater(() ->
		{
			if (client.getGameState() == GameState.LOGGED_IN)
			{
				farming.reload();
				potionTimers.refreshAll();
				extraTimers.refreshAll();
				slayerTask.refresh();
			}
		});
	}

	/**
	 * Older versions stored patch types, potion groups and spells as multi-select lists. Copy any
	 * saved list into the per-item checkboxes once, then drop the old key.
	 */
	private void migrateMultiSelects()
	{
		migrate("farmingTypes", "farm_", com.chatstatusbar.farming.FarmType.values());
		migrate("potionGroups", "potion_", com.chatstatusbar.boosts.PotionTimer.Group.values());
		migrate("trackedSpells", "spell_", com.chatstatusbar.spells.Spell.values());
	}

	private void migrate(String oldKey, String prefix, Enum<?>[] values)
	{
		String raw = configManager.getConfiguration(ChatStatusBarConfig.GROUP, oldKey);
		if (raw == null)
		{
			return;
		}
		java.util.Set<String> picked = new java.util.HashSet<>();
		java.util.regex.Matcher m = java.util.regex.Pattern.compile("[A-Z][A-Z_]*").matcher(raw);
		while (m.find())
		{
			picked.add(m.group());
		}
		for (Enum<?> v : values)
		{
			configManager.setConfiguration(ChatStatusBarConfig.GROUP, prefix + v.name(), picked.contains(v.name()));
		}
		configManager.unsetConfiguration(ChatStatusBarConfig.GROUP, oldKey);
		log.debug("Migrated {} to checkboxes: {}", oldKey, picked);
	}

	@Override
	protected void shutDown()
	{
		overlayManager.remove(overlay);
		overlayManager.remove(leftSpacer);
		overlayManager.remove(rightSpacer);
		mouseManager.unregisterMouseListener(expanderClicks);
		farming.stop();
		bossTracker.reset();
		potionTimers.reset();
		spellReminders.reset();
		extraTimers.reset();
		slayerTask.reset();
		iconCache.clear();
	}

	@Subscribe
	public void onGameStateChanged(GameStateChanged e)
	{
		bossTracker.onGameStateChanged(e);
		spellReminders.onGameStateChanged(e);
		extraTimers.onGameStateChanged(e);
		if (e.getGameState() == GameState.LOGGED_IN)
		{
			farming.reload();
			clientThread.invokeLater(extraTimers::refreshAll);
			clientThread.invokeLater(slayerTask::refresh);
		}
		else if (e.getGameState() == GameState.LOGIN_SCREEN)
		{
			potionTimers.reset();
		}
	}

	@Subscribe
	public void onConfigChanged(ConfigChanged e)
	{
		if (TimeTrackingConfig.CONFIG_GROUP.equals(e.getGroup()) || ChatStatusBarConfig.GROUP.equals(e.getGroup()))
		{
			clientThread.invokeLater(farming::reload);
		}
	}

	@Subscribe
	public void onGameTick(GameTick e)
	{
		bossTracker.onGameTick();
		spellReminders.onGameTick();
		farming.onGameTick();
		extraTimers.onGameTick();
	}

	@Subscribe
	public void onChatMessage(ChatMessage e)
	{
		bossTracker.onChatMessage(e);
		spellReminders.onChatMessage(e);
		extraTimers.onChatMessage(e);
	}

	@Subscribe
	public void onHitsplatApplied(HitsplatApplied e)
	{
		bossTracker.onHitsplatApplied(e);
	}

	@Subscribe
	public void onVarbitChanged(VarbitChanged e)
	{
		potionTimers.onVarbitChanged(e);
		spellReminders.onVarbitChanged(e);
		extraTimers.onVarbitChanged(e);
		slayerTask.onVarbitChanged(e);
	}

	@Subscribe
	public void onActorDeath(ActorDeath e)
	{
		spellReminders.onActorDeath(e);
		extraTimers.onActorDeath(e);
	}

	@Subscribe
	public void onGraphicChanged(GraphicChanged e)
	{
		extraTimers.onGraphicChanged(e);
	}

	@Subscribe
	public void onItemContainerChanged(ItemContainerChanged e)
	{
		extraTimers.onItemContainerChanged(e);
	}
}
