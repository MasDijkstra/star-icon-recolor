package com.stariconrecolor;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(StarIconRecolorConfig.GROUP)
public interface StarIconRecolorConfig extends Config
{
	String GROUP = "star-icon-recolor";

	@ConfigSection(
		name = "Adventure Paths",
		description = "Only needed if you have Adventure Paths enabled in game.",
		position = 3,
		closedByDefault = true
	)
	String ADVENTURE_PATHS_SECTION = "adventurePaths";

	@ConfigSection(
		name = "Resource Packs",
		description = "Only needed if you use the Resource Packs plugin.",
		position = 5,
		closedByDefault = true
	)
	String RESOURCE_PACKS_SECTION = "resourcePacks";

	@ConfigItem(
		keyName = "characterSummaryColor",
		name = "Character Summary",
		description = "Color of the Character Summary star icon. Default: Brown",
		position = 0
	)
	default StarColor characterSummaryColor()
	{
		return StarColor.BROWN;
	}

	@ConfigItem(
		keyName = "questListColor",
		name = "Quest List",
		description = "Color of the Quest List star icon. Default: Blue",
		position = 1
	)
	default StarColor questListColor()
	{
		return StarColor.BLUE;
	}

	@ConfigItem(
		keyName = "achievementDiariesColor",
		name = "Achievement Diaries",
		description = "Color of the Achievement Diaries star icon. Default: Green",
		position = 2
	)
	default StarColor achievementDiariesColor()
	{
		return StarColor.GREEN;
	}

	@ConfigItem(
		keyName = "adventurePathsColor",
		name = "Adventure Paths",
		description = "Color of the Adventure Paths star icon. Default: Orange",
		position = 4,
		section = ADVENTURE_PATHS_SECTION
	)
	default StarColor adventurePathsColor()
	{
		return StarColor.ORANGE;
	}

	@ConfigItem(
		keyName = "overridePackIcons",
		name = "Override pack icons",
		description = "Show your recolored stars instead of your resource pack's star icons.",
		position = 6,
		section = RESOURCE_PACKS_SECTION
	)
	default boolean overridePackIcons()
	{
		return false;
	}
}
