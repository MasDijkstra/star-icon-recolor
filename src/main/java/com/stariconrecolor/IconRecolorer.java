package com.stariconrecolor;

import java.awt.Color;

final class IconRecolorer
{
	private static final float MIN_SATURATION = 0.1f;
	private static final float MIN_BRIGHTNESS = 0.15f;
	private static final float MAX_HUE_DISTANCE = 30f / 360f;
	private static final float MIN_FACE_BRIGHTNESS = 0.85f;
	private static final float MAX_FACE_SATURATION = 0.4f;
	private static final int GAMUT_STEPS = 16;

	private IconRecolorer()
	{
	}

	static int[] recolor(int[] pixels, Color stock, Color target)
	{
		return recolor(pixels, stock, target, 1, 1);
	}

	static int[] recolor(int[] pixels, Color stock, Color target, double highlights, double faceTint)
	{
		int[] result = pixels.clone();
		float stockHue = toHsb(stock.getRGB())[0];
		double[] stockLch = toOklch(stock.getRGB());
		double[] targetLch = toOklch(target.getRGB());

		for (int i = 0; i < pixels.length; i++)
		{
			int pixel = pixels[i];
			if (pixel == 0)
			{
				continue;
			}

			float[] hsb = toHsb(pixel);
			if (matchesStock(hsb, stockHue))
			{
				result[i] = recolorPixel(pixel, stockLch, targetLch, highlights);
			}
			else if (faceTint != 1 && isFace(hsb))
			{
				result[i] = tintFace(pixel, faceTint);
			}
		}

		return result;
	}

	static boolean containsColor(int[] pixels, Color color)
	{
		int rgb = color.getRGB() & 0xFFFFFF;
		for (int pixel : pixels)
		{
			if (hasColor(pixel, rgb))
			{
				return true;
			}
		}
		return false;
	}

	static int[] replaceColor(int[] pixels, Color from, Color to)
	{
		int[] result = pixels.clone();
		int fromRgb = from.getRGB() & 0xFFFFFF;
		int toRgb = to.getRGB() & 0xFFFFFF;
		for (int i = 0; i < result.length; i++)
		{
			if (hasColor(result[i], fromRgb))
			{
				result[i] = (result[i] & 0xFF000000) | toRgb;
			}
		}
		return result;
	}

	private static boolean hasColor(int pixel, int rgb)
	{
		return pixel != 0 && (pixel & 0xFFFFFF) == rgb;
	}

	private static boolean matchesStock(float[] hsb, float stockHue)
	{
		return hsb[1] >= MIN_SATURATION && hsb[2] >= MIN_BRIGHTNESS && hueDistance(hsb[0], stockHue) <= MAX_HUE_DISTANCE;
	}

	private static boolean isFace(float[] hsb)
	{
		return hsb[2] >= MIN_FACE_BRIGHTNESS && hsb[1] < MAX_FACE_SATURATION;
	}

	private static int recolorPixel(int pixel, double[] stockLch, double[] targetLch, double highlights)
	{
		double[] lch = toOklch(pixel);
		double lightness = raiseHighlights(remapLightness(lch[0], stockLch[0], targetLch[0]), targetLch[0], highlights);
		double chroma = stockLch[1] == 0 ? 0 : targetLch[1] * lch[1] / stockLch[1];
		double hue = targetLch[2] + lch[2] - stockLch[2];
		return toSpritePixel(lightness, chroma, hue);
	}

	private static int tintFace(int pixel, double faceTint)
	{
		double[] lch = toOklch(pixel);
		return toSpritePixel(lch[0], lch[1] * faceTint, lch[2]);
	}

	private static double remapLightness(double lightness, double stock, double target)
	{
		if (lightness >= stock)
		{
			return clamp(target + (lightness - stock) * (1 - target) / (1 - stock));
		}
		return clamp(lightness * target / stock);
	}

	private static double raiseHighlights(double lightness, double target, double highlights)
	{
		if (lightness <= target)
		{
			return lightness;
		}
		return clamp(target + (lightness - target) * highlights);
	}

	static float hueDistance(float a, float b)
	{
		float distance = Math.abs(a - b) % 1f;
		return Math.min(distance, 1f - distance);
	}

	static double[] toOklch(int rgb)
	{
		double r = toLinear((rgb >> 16) & 0xFF);
		double g = toLinear((rgb >> 8) & 0xFF);
		double b = toLinear(rgb & 0xFF);

		double l = Math.cbrt(0.4122214708 * r + 0.5363325363 * g + 0.0514459929 * b);
		double m = Math.cbrt(0.2119034982 * r + 0.6806995451 * g + 0.1073969566 * b);
		double s = Math.cbrt(0.0883024619 * r + 0.2817188376 * g + 0.6299787005 * b);

		double lightness = 0.2104542553 * l + 0.7936177850 * m - 0.0040720468 * s;
		double labA = 1.9779984951 * l - 2.4285922050 * m + 0.4505937099 * s;
		double labB = 0.0259040371 * l + 0.7827717662 * m - 0.8086757660 * s;
		return new double[]{lightness, Math.hypot(labA, labB), Math.atan2(labB, labA)};
	}

	private static int toSpritePixel(double lightness, double chroma, double hue)
	{
		double low = 0;
		double high = 1;
		double[] linear = toLinearRgb(lightness, chroma, hue);
		if (!inGamut(linear))
		{
			for (int step = 0; step < GAMUT_STEPS; step++)
			{
				double mid = (low + high) / 2;
				if (inGamut(toLinearRgb(lightness, chroma * mid, hue)))
				{
					low = mid;
				}
				else
				{
					high = mid;
				}
			}
			linear = toLinearRgb(lightness, chroma * low, hue);
		}
		int rgb = (toSrgb(linear[0]) << 16) | (toSrgb(linear[1]) << 8) | toSrgb(linear[2]);
		return rgb == 0 ? 1 : rgb;
	}

	private static double[] toLinearRgb(double lightness, double chroma, double hue)
	{
		double labA = chroma * Math.cos(hue);
		double labB = chroma * Math.sin(hue);

		double l = Math.pow(lightness + 0.3963377774 * labA + 0.2158037573 * labB, 3);
		double m = Math.pow(lightness - 0.1055613458 * labA - 0.0638541728 * labB, 3);
		double s = Math.pow(lightness - 0.0894841775 * labA - 1.2914855480 * labB, 3);

		return new double[]{
			4.0767416621 * l - 3.3077115913 * m + 0.2309699292 * s,
			-1.2684380046 * l + 2.6097574011 * m - 0.3413193965 * s,
			-0.0041960863 * l - 0.7034186147 * m + 1.7076147010 * s
		};
	}

	private static boolean inGamut(double[] linear)
	{
		for (double channel : linear)
		{
			if (channel < -0.0001 || channel > 1.0001)
			{
				return false;
			}
		}
		return true;
	}

	private static double toLinear(int channel)
	{
		double c = channel / 255.0;
		return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
	}

	private static int toSrgb(double linear)
	{
		double c = clamp(linear);
		double srgb = c <= 0.0031308 ? 12.92 * c : 1.055 * Math.pow(c, 1 / 2.4) - 0.055;
		return (int) Math.round(clamp(srgb) * 255);
	}

	private static float[] toHsb(int rgb)
	{
		return Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
	}

	private static double clamp(double value)
	{
		return Math.max(0, Math.min(1, value));
	}
}
