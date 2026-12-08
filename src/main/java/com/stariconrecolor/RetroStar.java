package com.stariconrecolor;

import java.awt.Color;
import java.util.HashMap;
import java.util.Map;

final class RetroStar
{
	private static final int DISC_COLOR = 0xBEC0C2;
	private static final int MAX_OUTLINE_CHANNEL = 0x40;

	private RetroStar()
	{
	}

	static boolean matches(int[] pixels)
	{
		Map<Integer, Integer> counts = new HashMap<>();
		for (int pixel : pixels)
		{
			if (pixel != 0)
			{
				counts.merge(pixel & 0xFFFFFF, 1, Integer::sum);
			}
		}

		int discPixels = counts.getOrDefault(DISC_COLOR, 0);
		return discPixels > 0 && counts.values().stream().allMatch(count -> count <= discPixels);
	}

	static int[] recolor(int[] pixels, Color target)
	{
		int[] result = pixels.clone();
		int rgb = target.getRGB() & 0xFFFFFF;
		for (int i = 0; i < result.length; i++)
		{
			if (isStar(result[i]))
			{
				result[i] = (result[i] & 0xFF000000) | rgb;
			}
		}
		return result;
	}

	private static boolean isStar(int pixel)
	{
		int rgb = pixel & 0xFFFFFF;
		return pixel != 0 && rgb != DISC_COLOR && !isOutline(rgb);
	}

	private static boolean isOutline(int rgb)
	{
		return ((rgb >> 16) & 0xFF) < MAX_OUTLINE_CHANNEL && ((rgb >> 8) & 0xFF) < MAX_OUTLINE_CHANNEL && (rgb & 0xFF) < MAX_OUTLINE_CHANNEL;
	}
}
