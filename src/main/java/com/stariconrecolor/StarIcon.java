package com.stariconrecolor;

import java.util.function.Function;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import net.runelite.api.gameval.SpriteID;

@Getter
@RequiredArgsConstructor
enum StarIcon
{
	CHARACTER_SUMMARY(
		SpriteID.SideiconsInterface.CHARACTER_SUMMARY,
		SpriteID.AchievementDiaryIcons.BROWN_CHARACTER_SUMMARY,
		StarColor.BROWN,
		StarIconRecolorConfig::characterSummaryColor
	),
	QUEST_LIST(
		SpriteID.SideiconsInterface.QUESTS,
		SpriteID.AchievementDiaryIcons.BLUE_QUESTS,
		StarColor.BLUE,
		StarIconRecolorConfig::questListColor
	),
	ACHIEVEMENT_DIARY(
		SpriteID.SideiconsInterface.ACHIEVEMENT_DIARIES,
		SpriteID.AchievementDiaryIcons.GREEN_ACHIEVEMENT_DIARIES,
		StarColor.GREEN,
		StarIconRecolorConfig::achievementDiaryColor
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
