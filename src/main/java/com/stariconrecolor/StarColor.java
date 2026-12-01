package com.stariconrecolor;

import lombok.Getter;

@Getter
public enum StarColor
{
	RED("Red", StarStyle.exact(JagexStar.RED)),
	ORANGE("Orange", StarStyle.exact(JagexStar.ORANGE)),
	YELLOW("Yellow", StarStyle.recolor(JagexStar.PURPLE, 0xE1B91F)),
	GREEN("Green", StarStyle.exact(JagexStar.GREEN)),
	TEAL("Teal", StarStyle.recolor(JagexStar.PURPLE, 0x1FA39A)),
	BLUE("Blue", StarStyle.exact(JagexStar.BLUE)),
	PURPLE("Purple", StarStyle.exact(JagexStar.PURPLE)),
	PINK("Pink", StarStyle.recolor(JagexStar.BLUE, 0xD93A78).withFaceTint(0.4)),
	BROWN("Brown", StarStyle.exact(JagexStar.BROWN)),
	GREY("Grey", StarStyle.recolor(JagexStar.PURPLE, 0x7C7D88)),
	BLACK("Black", StarStyle.recolor(JagexStar.BROWN, 0x3C3C3C).withHighlights(2), StarStyle.recolor(JagexStar.PURPLE, 0x343434));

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
