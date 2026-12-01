package com.stariconrecolor;

import com.google.inject.Provides;
import java.awt.Color;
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
import net.runelite.client.plugins.Plugin;
import net.runelite.client.plugins.PluginDescriptor;

@Slf4j
@PluginDescriptor(
	name = "Star Icon Recolor",
	description = "Recolors the Character Summary, Quest List and Achievement Diary star icons to colors of your choice",
	tags = {"quest", "diary", "achievement", "character summary", "tab", "stone", "icon", "recolor", "color"}
)
public class StarIconRecolorPlugin extends Plugin
{
	@Inject
	private Client client;

	@Inject
	private ClientThread clientThread;

	@Inject
	private StarIconRecolorConfig config;

	private final Map<Integer, SpritePixels> originalSprites = new HashMap<>();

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

	@Subscribe
	public void onConfigChanged(ConfigChanged event)
	{
		if (StarIconRecolorConfig.GROUP.equals(event.getGroup()))
		{
			clientThread.invoke(this::applyOverrides);
		}
	}

	@Subscribe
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
			for (int spriteId : icon.getSpriteIds())
			{
				if (color == icon.getStockColor())
				{
					overrides.remove(spriteId);
					continue;
				}

				SpritePixels original = getOriginalSprite(spriteId);
				if (original == null)
				{
					log.debug("Sprite {} is not available", spriteId);
					continue;
				}
				overrides.put(spriteId, recolorSprite(original, icon.getStockColor().getColor(), color.getColor()));
			}
		}

		client.getWidgetSpriteCache().reset();
		return true;
	}

	private void removeOverrides()
	{
		Map<Integer, SpritePixels> overrides = client.getSpriteOverrides();
		for (StarIcon icon : StarIcon.values())
		{
			for (int spriteId : icon.getSpriteIds())
			{
				overrides.remove(spriteId);
			}
		}
		client.getWidgetSpriteCache().reset();
		originalSprites.clear();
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

	private SpritePixels recolorSprite(SpritePixels original, Color stock, Color target)
	{
		int[] pixels = IconRecolorer.recolor(original.getPixels(), stock, target);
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
