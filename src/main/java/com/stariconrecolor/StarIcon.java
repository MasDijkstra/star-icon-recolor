package com.stariconrecolor;

import java.awt.Color;
import java.util.function.Function;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
enum StarIcon
{
	CHARACTER_SUMMARY(JagexStar.CHARACTER_SUMMARY, StarColor.BROWN,
		StarIconRecolorConfig::characterSummaryColor, StarIconRecolorConfig::characterSummaryCustomColor),
	QUEST_LIST(JagexStar.QUESTS, StarColor.BLUE,
		StarIconRecolorConfig::questListColor, StarIconRecolorConfig::questListCustomColor),
	ACHIEVEMENT_DIARIES(JagexStar.ACHIEVEMENT_DIARIES, StarColor.GREEN,
		StarIconRecolorConfig::achievementDiariesColor, StarIconRecolorConfig::achievementDiariesCustomColor),
	ADVENTURE_PATHS(JagexStar.ADVENTURE_PATHS, StarColor.ORANGE,
		StarIconRecolorConfig::adventurePathsColor, StarIconRecolorConfig::adventurePathsCustomColor);

	private final JagexStar star;
	private final StarColor stockColor;
	private final Function<StarIconRecolorConfig, StarColor> colorSetting;
	private final Function<StarIconRecolorConfig, Color> customColorSetting;

	int getTabSpriteId()
	{
		return star.getTabSpriteId();
	}

	int getButtonSpriteId()
	{
		return star.getButtonSpriteId();
	}

	int[] getSpriteIds()
	{
		return new int[]{getTabSpriteId(), getButtonSpriteId()};
	}
}
