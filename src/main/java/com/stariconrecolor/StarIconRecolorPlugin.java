package com.stariconrecolor;

import com.google.inject.Provides;
import java.awt.Color;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.SpritePixels;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.config.RuneLiteConfig;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Star Icon Recolor",
	description = "Recolors the Character Summary, Quest List, and Achievement Diaries star icons to colors of your choice",
	tags = {"quest", "diary", "achievement", "character summary", "adventure paths", "tab", "stone", "star", "icon", "recolor", "color", "custom"}
)
public class StarIconRecolorPlugin extends Plugin
{
	private static final String INTERFACE_STYLES_GROUP = "interfaceStyles";
	private static final String INTERFACE_STYLES_ENABLED_KEY = "interfacestylesplugin";
	private static final String GAMEFRAME_KEY = "gameframe";
	private static final Set<String> RETRO_GAMEFRAMES = Set.of("AROUND_2005", "AROUND_2006");
	private static final Set<String> SPRITE_PLUGIN_GROUPS = Set.of(INTERFACE_STYLES_GROUP, "resourcepacks");
	private static final float AFTER_OTHER_PLUGINS = -1;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private ConfigManager configManager;

	@Inject
	private StarIconRecolorConfig config;

	private final Map<Integer, SpritePixels> originalSprites = new HashMap<>();
	private final OverrideLayer<SpritePixels> overrideLayer = new OverrideLayer<>();

	@Override
	protected void startUp() throws Exception
	{
		clientThread.invoke(this::applyOverrides);
	}

	@Override
	protected void shutDown() throws Exception
	{
		clientThread.invoke(this::removeOverrides);
	}

	@Subscribe(priority = AFTER_OTHER_PLUGINS)
	public void onConfigChanged(ConfigChanged event)
	{
		if (StarIconRecolorConfig.GROUP.equals(event.getGroup()))
		{
			clientThread.invoke(this::applyOverrides);
		}
		else if (SPRITE_PLUGIN_GROUPS.contains(event.getGroup()))
		{
			reapplyAfterOtherPlugins();
		}
	}

	@Subscribe(priority = AFTER_OTHER_PLUGINS)
	public void onPluginChanged(PluginChanged event)
	{
		if (event.getPlugin() != this)
		{
			reapplyAfterOtherPlugins();
		}
	}

	@Subscribe(priority = AFTER_OTHER_PLUGINS)
	public void onGameStateChanged(GameStateChanged event)
	{
		GameState state = event.getGameState();
		if (state == GameState.LOGIN_SCREEN || state == GameState.LOGGED_IN)
		{
			reapplyAfterOtherPlugins();
		}
	}

	private void reapplyAfterOtherPlugins()
	{
		// Resource Packs defers its sprite reloads to go last, so we wait for the end of the tick to go after it
		clientThread.invokeLater(() -> clientThread.invokeAtTickEnd(this::reapplyIfChanged));
	}

	private void reapplyIfChanged()
	{
		if (!overrideLayer.isUntouched(client.getSpriteOverrides()))
		{
			applyOverrides();
		}
	}

	private boolean applyOverrides()
	{
		if (client.getGameState().getState() < GameState.LOGIN_SCREEN.getState())
		{
			return false;
		}

		Map<Integer, SpritePixels> overrides = client.getSpriteOverrides();
		for (StarIcon icon : StarIcon.values())
		{
			StarColor color = icon.getColorSetting().apply(config);
			Color customColor = icon.getCustomColorSetting().apply(config);
			if (color == icon.getStockColor() || shouldStepAside(overrides, icon))
			{
				removeIconOverrides(overrides, icon);
			}
			else if (isRetroIcon(overrides, icon))
			{
				applyRetroOverrides(overrides, icon, color.getRetroColor(customColor));
			}
			else
			{
				applyIconOverrides(overrides, icon, color.getStyle(customColor));
			}
		}

		client.getWidgetSpriteCache().reset();
		return true;
	}

	private boolean shouldStepAside(Map<Integer, SpritePixels> overrides, StarIcon icon)
	{
		return isRestyledByAnotherPlugin(overrides, icon)
			&& !config.overridePackIcons()
			&& !(isInterfaceStylesRetro() && isRetroIcon(overrides, icon));
	}

	private boolean isInterfaceStylesRetro()
	{
		String gameframe = configManager.getConfiguration(INTERFACE_STYLES_GROUP, GAMEFRAME_KEY);
		return gameframe != null && RETRO_GAMEFRAMES.contains(gameframe)
			&& Boolean.parseBoolean(configManager.getConfiguration(RuneLiteConfig.GROUP_NAME, INTERFACE_STYLES_ENABLED_KEY));
	}

	private boolean isRetroIcon(Map<Integer, SpritePixels> overrides, StarIcon icon)
	{
		for (int spriteId : icon.getSpriteIds())
		{
			SpritePixels underneath = overrideLayer.getUnderneath(overrides, spriteId);
			if (underneath == null || !RetroStar.matches(underneath.getPixels()))
			{
				return false;
			}
		}
		return true;
	}

	private boolean isRestyledByAnotherPlugin(Map<Integer, SpritePixels> overrides, StarIcon icon)
	{
		for (int spriteId : icon.getSpriteIds())
		{
			if (overrideLayer.getUnderneath(overrides, spriteId) != null)
			{
				return true;
			}
		}
		return false;
	}

	private void applyRetroOverrides(Map<Integer, SpritePixels> overrides, StarIcon icon, Color retroColor)
	{
		for (int spriteId : icon.getSpriteIds())
		{
			SpritePixels retro = overrideLayer.getUnderneath(overrides, spriteId);
			int[] pixels = RetroStar.recolor(retro.getPixels(), retroColor);
			overrideLayer.put(overrides, spriteId, createSprite(retro, pixels));
		}
	}

	private void applyIconOverrides(Map<Integer, SpritePixels> overrides, StarIcon icon, StarStyle tabStyle)
	{
		StarStyle buttonStyle = tabStyle.forSmallButton();
		applyOverride(overrides, icon.getTabSpriteId(), tabStyle.getBase().getTabSpriteId(), tabStyle);
		applyOverride(overrides, icon.getButtonSpriteId(), buttonStyle.getBase().getButtonSpriteId(), buttonStyle);
	}

	private void applyOverride(Map<Integer, SpritePixels> overrides, int spriteId, int baseSpriteId, StarStyle style)
	{
		SpritePixels original = getOriginalSprite(spriteId);
		SpritePixels base = getOriginalSprite(baseSpriteId);
		if (original == null || base == null || base.getWidth() != original.getWidth() || base.getHeight() != original.getHeight())
		{
			log.debug("Sprite {} cannot replace sprite {}", baseSpriteId, spriteId);
			overrideLayer.remove(overrides, spriteId);
			return;
		}

		overrideLayer.put(overrides, spriteId, createSprite(original, style.apply(base.getPixels())));
	}

	private void removeOverrides()
	{
		Map<Integer, SpritePixels> overrides = client.getSpriteOverrides();
		for (StarIcon icon : StarIcon.values())
		{
			removeIconOverrides(overrides, icon);
		}
		client.getWidgetSpriteCache().reset();
		originalSprites.clear();
	}

	private void removeIconOverrides(Map<Integer, SpritePixels> overrides, StarIcon icon)
	{
		for (int spriteId : icon.getSpriteIds())
		{
			overrideLayer.remove(overrides, spriteId);
		}
	}

	private SpritePixels getOriginalSprite(int spriteId)
	{
		SpritePixels cached = originalSprites.get(spriteId);
		if (cached != null)
		{
			return cached;
		}

		SpritePixels[] sprites = client.getSprites(client.getIndexSprites(), spriteId, 0);
		if (sprites == null || sprites.length == 0 || sprites[0] == null)
		{
			return null;
		}

		originalSprites.put(spriteId, sprites[0]);
		return sprites[0];
	}

	private SpritePixels createSprite(SpritePixels template, int[] pixels)
	{
		SpritePixels sprite = client.createSpritePixels(pixels, template.getWidth(), template.getHeight());
		sprite.setOffsetX(template.getOffsetX());
		sprite.setOffsetY(template.getOffsetY());
		sprite.setMaxWidth(template.getMaxWidth());
		sprite.setMaxHeight(template.getMaxHeight());
		return sprite;
	}

	@Provides
	StarIconRecolorConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(StarIconRecolorConfig.class);
	}
}
