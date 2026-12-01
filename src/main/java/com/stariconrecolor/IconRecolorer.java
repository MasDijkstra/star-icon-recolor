package com.stariconrecolor;

import java.awt.Color;

final class IconRecolorer
{
	static final float MIN_SATURATION = 0.1f;
	static final float MIN_BRIGHTNESS = 0.15f;
	static final float MAX_HUE_DISTANCE = 30f / 360f;

	private IconRecolorer()
	{
	}

	static int[] recolor(int[] pixels, Color stock, Color target)
	{
		int[] result = pixels.clone();
		float[] stockHsb = toHsb(stock.getRGB());
		float[] targetHsb = toHsb(target.getRGB());
		float hueShift = targetHsb[0] - stockHsb[0];
		float saturationScale = targetHsb[1] / stockHsb[1];
		float brightnessScale = targetHsb[2] / stockHsb[2];

		for (int i = 0; i < pixels.length; i++)
		{
			int pixel = pixels[i];
			if (pixel == 0)
			{
				continue;
			}

			float[] hsb = toHsb(pixel);
			if (hsb[1] < MIN_SATURATION || hsb[2] < MIN_BRIGHTNESS || hueDistance(hsb[0], stockHsb[0]) > MAX_HUE_DISTANCE)
			{
				continue;
			}

			float hue = hsb[0] + hueShift;
			float saturation = clamp(hsb[1] * saturationScale);
			float brightness = clamp(hsb[2] * brightnessScale);
			int rgb = Color.HSBtoRGB(hue, saturation, brightness) & 0xFFFFFF;
			result[i] = rgb == 0 ? 1 : rgb;
		}

		return result;
	}

	static float hueDistance(float a, float b)
	{
		float distance = Math.abs(a - b) % 1f;
		return Math.min(distance, 1f - distance);
	}

	private static float[] toHsb(int rgb)
	{
		return Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
	}

	private static float clamp(float value)
	{
		return Math.max(0f, Math.min(1f, value));
	}
}
