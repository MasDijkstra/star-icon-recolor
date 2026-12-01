package com.stariconrecolor;

import net.runelite.client.config.Config;
import net.runelite.client.config.ConfigGroup;
import net.runelite.client.config.ConfigItem;

@ConfigGroup(StarIconRecolorConfig.GROUP)
public interface StarIconRecolorConfig extends Config
{
	String GROUP = "star-icon-recolor";

	@ConfigItem(
		keyName = "questListColor",
		name = "Quest List",
		description = "Color of the Quest List star icon",
		position = 1
	)
	default StarColor questListColor()
	{
		return StarColor.LIGHT_BLUE;
	}
}
