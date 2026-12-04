package com.stariconrecolor;

import com.google.inject.Provides;
import java.util.HashMap;
import java.util.Map;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.api.GameState;
import net.runelite.api.SpritePixels;
import net.runelite.api.events.GameStateChanged;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.config.ConfigManager;
import net.runelite.client.eventbus.Subscribe;
import net.runelite.client.events.ConfigChanged;
import net.runelite.client.events.PluginChanged;
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Star Icon Recolor",
	description = "Recolors the Character Summary, Quest List and Achievement Diaries star icons to colors of your choice",
	tags = {"quest", "diary", "achievement", "character summary", "tab", "stone", "icon", "recolor", "color"}
)
public class StarIconRecolorPlugin extends Plugin
{
	private static final String INTERFACE_STYLES_GROUP = "interfaceStyles";
	private static final float AFTER_OTHER_PLUGINS = -1;

	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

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
		else if (INTERFACE_STYLES_GROUP.equals(event.getGroup()))
		{
			clientThread.invokeLater(this::reapplyOverrides);
		}
	}

	@Subscribe
	public void onPluginChanged(PluginChanged event)
	{
		if (event.getPlugin() != this)
		{
			clientThread.invokeLater(this::reapplyOverrides);
		}
	}

	@Subscribe(priority = AFTER_OTHER_PLUGINS)
	public void onGameStateChanged(GameStateChanged event)
	{
		if (event.getGameState() == GameState.STARTING)
		{
			clientThread.invoke(this::applyOverrides);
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
			if (color == icon.getStockColor())
			{
				removeIconOverrides(overrides, icon);
				continue;
			}

			StarStyle tabStyle = color.getTabStyle();
			StarStyle buttonStyle = color.getButtonStyle();
			applyOverride(overrides, icon.getTabSpriteId(), tabStyle.getBase().getTabSpriteId(), tabStyle);
			applyOverride(overrides, icon.getButtonSpriteId(), buttonStyle.getBase().getButtonSpriteId(), buttonStyle);
		}

		client.getWidgetSpriteCache().reset();
		return true;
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

	private void reapplyOverrides()
	{
		if (overrideLayer.reapply(client.getSpriteOverrides()))
		{
			client.getWidgetSpriteCache().reset();
		}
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

	private SpritePixels createSprite(SpritePixels original, int[] pixels)
	{
		SpritePixels sprite = client.createSpritePixels(pixels, original.getWidth(), original.getHeight());
		sprite.setOffsetX(original.getOffsetX());
		sprite.setOffsetY(original.getOffsetY());
		sprite.setMaxWidth(original.getMaxWidth());
		sprite.setMaxHeight(original.getMaxHeight());
		return sprite;
	}

	@Provides
	StarIconRecolorConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(StarIconRecolorConfig.class);
	}
}
