package com.stariconrecolor;

import java.awt.Color;
import lombok.Value;
import lombok.With;

@Value
@With
class StarStyle
{
	JagexStar base;
	Color targetColor;
	double shadows;
	double highlights;
	double faceTint;

	static StarStyle exact(JagexStar base)
	{
		return new StarStyle(base, null, 1, 1, 1);
	}

	static StarStyle recolor(JagexStar base, int rgb)
	{
		return new StarStyle(base, new Color(rgb), 1, 1, 1);
	}

	boolean isRecolored()
	{
		return targetColor != null;
	}

	int[] apply(int[] basePixels)
	{
		if (!isRecolored())
		{
			return basePixels.clone();
		}
		return IconRecolorer.recolor(basePixels, base.getColor(), targetColor, shadows, highlights, faceTint);
	}
}
