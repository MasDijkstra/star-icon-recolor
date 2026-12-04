package com.stariconrecolor;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(StarIconRecolorConfig.GROUP)
public interface StarIconRecolorConfig extends Config
{
	String GROUP = "star-icon-recolor";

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
		keyName = "achievementDiaryColor",
		name = "Achievement Diaries",
		description = "Color of the Achievement Diaries star icon. Default: Green",
		position = 2
	)
	default StarColor achievementDiaryColor()
	{
		return StarColor.GREEN;
	}
}
