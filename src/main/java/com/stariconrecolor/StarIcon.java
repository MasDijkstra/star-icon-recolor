package com.stariconrecolor;

import java.util.function.Function;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
enum StarIcon
{
	CHARACTER_SUMMARY(JagexStar.CHARACTER_SUMMARY, StarColor.BROWN, StarIconRecolorConfig::characterSummaryColor),
	QUEST_LIST(JagexStar.QUESTS, StarColor.BLUE, StarIconRecolorConfig::questListColor),
	ACHIEVEMENT_DIARY(JagexStar.ACHIEVEMENT_DIARIES, StarColor.GREEN, StarIconRecolorConfig::achievementDiaryColor);

	private final JagexStar sprites;
	private final StarColor stockColor;
	private final Function<StarIconRecolorConfig, StarColor> colorSetting;

	int getTabSpriteId()
	{
		return sprites.getTabSpriteId();
	}

	int getButtonSpriteId()
	{
		return sprites.getButtonSpriteId();
	}

	int[] getSpriteIds()
	{
		return new int[]{getTabSpriteId(), getButtonSpriteId()};
	}
}
