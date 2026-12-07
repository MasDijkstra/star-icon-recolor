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
	double highlights;
	double faceTint;
	boolean warmShadows;

	static StarStyle exact(JagexStar base)
	{
		return new StarStyle(base, null, 1, 1, false);
	}

	static StarStyle recolor(JagexStar base, int rgb)
	{
		return new StarStyle(base, new Color(rgb), 1, 1, false);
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
		return IconRecolorer.recolor(basePixels, this);
	}
}
