package com.stariconrecolor;

import java.util.function.Function;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.SpriteID;

@Getter
@RequiredArgsConstructor
enum StarIcon
{
	QUEST_LIST(
		SpriteID.SideiconsInterface.QUESTS,
		SpriteID.AchievementDiaryIcons.BLUE_QUESTS,
		StarColor.LIGHT_BLUE,
		StarIconRecolorConfig::questListColor
	);

	private final int tabSpriteId;
	private final int buttonSpriteId;
	private final StarColor stockColor;
	private final Function<StarIconRecolorConfig, StarColor> colorSetting;

	int[] getSpriteIds()
	{
		return new int[]{tabSpriteId, buttonSpriteId};
	}
}
