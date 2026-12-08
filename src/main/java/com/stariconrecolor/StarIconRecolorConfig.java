package com.stariconrecolor;

import java.awt.Color;
import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;
import net.runelite.client.config.ConfigSection;

@ConfigGroup(StarIconRecolorConfig.GROUP)
public interface StarIconRecolorConfig extends Config
{
	String GROUP = "star-icon-recolor";

	@ConfigSection(
		name = "Custom Colors",
		description = "Your own colors, used by icons set to Custom.",
		position = 3,
		closedByDefault = true
	)
	String CUSTOM_COLORS_SECTION = "customColors";

	@ConfigSection(
		name = "Adventure Paths",
		description = "Only needed if you have Adventure Paths enabled in game.",
		position = 7,
		closedByDefault = true
	)
	String ADVENTURE_PATHS_SECTION = "adventurePaths";

	@ConfigSection(
		name = "Resource Packs",
		description = "Only needed if you use the Resource Packs plugin.",
		position = 10,
		closedByDefault = true
	)
	String RESOURCE_PACKS_SECTION = "resourcePacks";

	@ConfigItem(
		keyName = "characterSummaryColor",
		name = "Character Summary",
		description = "Color of the Character Summary star icon. Choose Custom to pick your own. Default: Brown",
		position = 0
	)
	default StarColor characterSummaryColor()
	{
		return StarColor.BROWN;
	}

	@ConfigItem(
		keyName = "questListColor",
		name = "Quest List",
		description = "Color of the Quest List star icon. Choose Custom to pick your own. Default: Blue",
		position = 1
	)
	default StarColor questListColor()
	{
		return StarColor.BLUE;
	}

	@ConfigItem(
		keyName = "achievementDiariesColor",
		name = "Achievement Diaries",
		description = "Color of the Achievement Diaries star icon. Choose Custom to pick your own. Default: Green",
		position = 2
	)
	default StarColor achievementDiariesColor()
	{
		return StarColor.GREEN;
	}

	@ConfigItem(
		keyName = "characterSummaryCustomColor",
		name = "Character Summary",
		description = "Used when Character Summary is set to Custom.",
		position = 4,
		section = CUSTOM_COLORS_SECTION
	)
	default Color characterSummaryCustomColor()
	{
		return JagexStar.CHARACTER_SUMMARY.getColor();
	}

	@ConfigItem(
		keyName = "questListCustomColor",
		name = "Quest List",
		description = "Used when Quest List is set to Custom.",
		position = 5,
		section = CUSTOM_COLORS_SECTION
	)
	default Color questListCustomColor()
	{
		return JagexStar.QUESTS.getColor();
	}

	@ConfigItem(
		keyName = "achievementDiariesCustomColor",
		name = "Achievement Diaries",
		description = "Used when Achievement Diaries is set to Custom.",
		position = 6,
		section = CUSTOM_COLORS_SECTION
	)
	default Color achievementDiariesCustomColor()
	{
		return JagexStar.ACHIEVEMENT_DIARIES.getColor();
	}

	@ConfigItem(
		keyName = "adventurePathsColor",
		name = "Adventure Paths",
		description = "Color of the Adventure Paths star icon. Choose Custom to pick your own. Default: Orange",
		position = 8,
		section = ADVENTURE_PATHS_SECTION
	)
	default StarColor adventurePathsColor()
	{
		return StarColor.ORANGE;
	}

	@ConfigItem(
		keyName = "adventurePathsCustomColor",
		name = "Custom color",
		description = "Used when Adventure Paths is set to Custom.",
		position = 9,
		section = ADVENTURE_PATHS_SECTION
	)
	default Color adventurePathsCustomColor()
	{
		return JagexStar.ADVENTURE_PATHS.getColor();
	}

	@ConfigItem(
		keyName = "overridePackIcons",
		name = "Override pack icons",
		description = "Show your recolored stars instead of your resource pack's star icons.",
		position = 11,
		section = RESOURCE_PACKS_SECTION
	)
	default boolean overridePackIcons()
	{
		return false;
	}
}
