package com.stariconrecolor;

import static com.stariconrecolor.JagexStar.ACHIEVEMENT_DIARIES;
import static com.stariconrecolor.JagexStar.ADVENTURE_PATHS;
import static com.stariconrecolor.JagexStar.CHARACTER_SUMMARY;
import static com.stariconrecolor.JagexStar.KOUREND;
import static com.stariconrecolor.JagexStar.MINIGAMES;
import static com.stariconrecolor.JagexStar.QUESTS;
import static com.stariconrecolor.StarStyle.exact;
import static com.stariconrecolor.StarStyle.recolor;

import java.awt.Color;

public enum StarColor
{
	RED("Red", 0xD81714, exact(MINIGAMES)),
	ORANGE("Orange", 0xD86622, exact(ADVENTURE_PATHS)),
	YELLOW("Yellow", 0xD49B00, recolor(KOUREND, 0xF0C000).withWarmShadows(true)),
	GREEN("Green", 0x47A040, exact(ACHIEVEMENT_DIARIES)),
	TEAL("Teal", 0x198F87, recolor(KOUREND, 0x1FA39A)),
	BLUE("Blue", 0x0000F9, exact(QUESTS)),
	PURPLE("Purple", 0x4C1372, exact(KOUREND)),
	PINK("Pink", 0xD93A78, recolor(QUESTS, 0xD93A78).withFaceTint(0.4)),
	BROWN("Brown", 0x5A512E, exact(CHARACTER_SUMMARY)),
	GREY("Grey", 0x7C7D88, recolor(KOUREND, 0x7C7D88)),
	BLACK("Black", 0x343434, recolor(CHARACTER_SUMMARY, 0x3C3C3C).withHighlights(2).withSmallButton(recolor(KOUREND, 0x343434))),
	CUSTOM("Custom");

	private final String name;
	private final Color retroColor;
	private final StarStyle style;

	StarColor(String name, int retroRgb, StarStyle style)
	{
		this.name = name;
		this.retroColor = new Color(retroRgb);
		this.style = style;
	}

	StarColor(String name)
	{
		this.name = name;
		this.retroColor = null;
		this.style = null;
	}

	StarStyle getStyle(Color customColor)
	{
		return this == CUSTOM ? recolor(KOUREND, customColor.getRGB()) : style;
	}

	Color getRetroColor(Color customColor)
	{
		return this == CUSTOM ? customColor : retroColor;
	}

	@Override
	public String toString()
	{
		return name;
	}
}
