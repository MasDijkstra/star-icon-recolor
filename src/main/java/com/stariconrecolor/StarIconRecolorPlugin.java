package com.stariconrecolor;

import com.google.inject.Provides;
import javax.inject.Inject;
import lombok.extern.slf4j.Slf4j;
import net.runelite.api.Client;
import net.runelite.client.config.ConfigManager;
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
	private StarIconRecolorConfig config;

	@Override
	protected void startUp() throws Exception
	{
		log.debug("Star Icon Recolor started");
	}

	@Override
	protected void shutDown() throws Exception
	{
		log.debug("Star Icon Recolor stopped");
	}

	@Provides
	StarIconRecolorConfig provideConfig(ConfigManager configManager)
	{
		return configManager.getConfig(StarIconRecolorConfig.class);
	}
}
