package com.stariconrecolor;

import static com.stariconrecolor.JagexStar.ACHIEVEMENT_DIARIES;
import static com.stariconrecolor.JagexStar.ADVENTURE_PATHS;
import static com.stariconrecolor.JagexStar.CHARACTER_SUMMARY;
import static com.stariconrecolor.JagexStar.KOUREND;
import static com.stariconrecolor.JagexStar.MINIGAMES;
import static com.stariconrecolor.JagexStar.QUESTS;
import static com.stariconrecolor.StarStyle.exact;
import static com.stariconrecolor.StarStyle.recolor;

import lombok.Getter;

@Getter
public enum StarColor
{
	RED("Red", exact(MINIGAMES)),
	ORANGE("Orange", exact(ADVENTURE_PATHS)),
	YELLOW("Yellow", recolor(KOUREND, 0xE1B91F)),
	GREEN("Green", exact(ACHIEVEMENT_DIARIES)),
	TEAL("Teal", recolor(KOUREND, 0x1FA39A)),
	BLUE("Blue", exact(QUESTS)),
	PURPLE("Purple", exact(KOUREND)),
	PINK("Pink", recolor(QUESTS, 0xD93A78).withFaceTint(0.4)),
	BROWN("Brown", exact(CHARACTER_SUMMARY)),
	GREY("Grey", recolor(KOUREND, 0x7C7D88)),
	BLACK("Black", recolor(CHARACTER_SUMMARY, 0x3C3C3C).withHighlights(2), recolor(KOUREND, 0x343434));

	private final String name;
	private final StarStyle tabStyle;
	private final StarStyle buttonStyle;

	StarColor(String name, StarStyle style)
	{
		this(name, style, style);
	}

	StarColor(String name, StarStyle tabStyle, StarStyle buttonStyle)
	{
		this.name = name;
		this.tabStyle = tabStyle;
		this.buttonStyle = buttonStyle;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
