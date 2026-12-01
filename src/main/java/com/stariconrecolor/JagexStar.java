package com.stariconrecolor;

import java.awt.Color;
import lombok.Getter;
import net.runelite.api.gameval.SpriteID;

@Getter
enum JagexStar
{
	BLUE(SpriteID.SideiconsInterface.QUESTS, SpriteID.AchievementDiaryIcons.BLUE_QUESTS, 0x4444E6),
	GREEN(SpriteID.SideiconsInterface.ACHIEVEMENT_DIARIES, SpriteID.AchievementDiaryIcons.GREEN_ACHIEVEMENT_DIARIES, 0x3CAB3C),
	RED(SpriteID.SideiconsInterface.MINIGAMES, SpriteID.AchievementDiaryIcons.RED_MINIGAMES, 0xD03C3C),
	ORANGE(SpriteID.SideiconsInterface.ADVENTURE_PATHS, SpriteID.AchievementDiaryIcons.ORANGE_ADVENTURE_PATHS, 0xE99424),
	BROWN(SpriteID.SideiconsInterface.CHARACTER_SUMMARY, SpriteID.AchievementDiaryIcons.BROWN_CHARACTER_SUMMARY, 0x686352),
	PURPLE(SpriteID.SideiconsInterface.KOUREND, SpriteID.AchievementDiaryIcons.PURPLE_KOUREND, 0x842DD5);

	private final int tabSpriteId;
	private final int buttonSpriteId;
	private final Color color;

	JagexStar(int tabSpriteId, int buttonSpriteId, int rgb)
	{
		this.tabSpriteId = tabSpriteId;
		this.buttonSpriteId = buttonSpriteId;
		this.color = new Color(rgb);
	}
}
