package com.stariconrecolor;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import org.junit.Test;

public class IconRecolorerTest
{
	private static final Color STOCK = JagexStar.QUESTS.getColor();
	private static final Color PINK = StarColor.PINK.getTabStyle().getTargetColor();
	private static final StarStyle TO_PINK = StarStyle.recolor(JagexStar.QUESTS, PINK.getRGB());

	private static final int TRANSPARENT = 0;
	private static final int OUTLINE = 0x000001;
	private static final int SHADOW = 0x1D1D1D;
	private static final int GLINT = 0xF8F2EB;
	private static final int BASE = 0x4444E6;
	private static final int DARK = 0x4040CA;
	private static final int LIGHT = 0x9F9BEA;

	private static final int[] BUTTON = {
		TRANSPARENT, OUTLINE, SHADOW, GLINT, BASE, BASE, BASE, DARK, LIGHT
	};

	private static final int FACE = 0xFAF5C5;
	private static final int FACE_LIGHT = 0xFBECAE;
	private static final int SILVER = 0xABABAE;
	private static final int MEDALLION_BASE = 0x7677F5;
	private static final int MEDALLION_DEEP = 0x3F5BFE;
	private static final int RIM = 0x6762CB;

	private static final int[] MEDALLION = {
		TRANSPARENT, 0x0E0E0E, 0x1C1C1C, SILVER, FACE, FACE_LIGHT,
		MEDALLION_BASE, MEDALLION_DEEP, RIM
	};

	@Test
	public void buttonBaseBecomesTarget()
	{
		int[] result = IconRecolorer.recolor(BUTTON, TO_PINK);
		assertClose(PINK.getRGB() & 0xFFFFFF, result[4]);
	}

	@Test
	public void buttonNonColoredPixelsAreUntouched()
	{
		int[] result = IconRecolorer.recolor(BUTTON, TO_PINK);
		assertEquals(TRANSPARENT, result[0]);
		assertEquals(OUTLINE, result[1]);
		assertEquals(SHADOW, result[2]);
		assertEquals(GLINT, result[3]);
	}

	@Test
	public void buttonShadingIsPreserved()
	{
		int[] result = IconRecolorer.recolor(BUTTON, TO_PINK);
		double base = lightness(result[4]);
		assertTrue(lightness(result[7]) < base);
		assertTrue(lightness(result[8]) > base);
	}

	@Test
	public void lightTargetsKeepHighlightsBelowWhite()
	{
		int[] result = IconRecolorer.recolor(BUTTON, StarStyle.recolor(JagexStar.QUESTS, 0xE8C21C));
		assertTrue(lightness(result[8]) > lightness(result[4]));
		assertTrue(lightness(result[8]) < 0.99);
	}

	@Test
	public void greyTargetsKeepShading()
	{
		int[] result = IconRecolorer.recolor(BUTTON, StarStyle.recolor(JagexStar.QUESTS, 0x303030));
		assertTrue(lightness(result[7]) < lightness(result[4]));
		assertTrue(lightness(result[8]) > lightness(result[4]));
	}

	@Test
	public void medallionFaceAndSilverAreUntouched()
	{
		int[] result = IconRecolorer.recolor(MEDALLION, TO_PINK);
		for (int i = 0; i <= 5; i++)
		{
			assertEquals(MEDALLION[i], result[i]);
		}
	}

	@Test
	public void medallionStarAndRimBecomePink()
	{
		float pinkHue = hsb(PINK.getRGB() & 0xFFFFFF)[0];
		int[] result = IconRecolorer.recolor(MEDALLION, TO_PINK);
		for (int i = 6; i < MEDALLION.length; i++)
		{
			assertTrue(IconRecolorer.hueDistance(hsb(result[i])[0], pinkHue) < 20f / 360f);
		}
	}

	@Test
	public void medallionKeepsItsLighterShadeRelativeToButton()
	{
		int[] medallion = IconRecolorer.recolor(MEDALLION, TO_PINK);
		int[] button = IconRecolorer.recolor(BUTTON, TO_PINK);
		assertTrue(lightness(medallion[6]) > lightness(button[4]));
	}

	@Test
	public void recoloringToStockKeepsIcons()
	{
		int[] button = IconRecolorer.recolor(BUTTON, StarStyle.recolor(JagexStar.QUESTS, STOCK.getRGB()));
		int[] medallion = IconRecolorer.recolor(MEDALLION, StarStyle.recolor(JagexStar.QUESTS, STOCK.getRGB()));
		for (int i = 0; i < BUTTON.length; i++)
		{
			assertClose(BUTTON[i], button[i]);
		}
		for (int i = 0; i < MEDALLION.length; i++)
		{
			assertClose(MEDALLION[i], medallion[i]);
		}
	}

	@Test
	public void raisingHighlightsLightensLightShades()
	{
		int[] normal = IconRecolorer.recolor(BUTTON, TO_PINK);
		int[] raised = IconRecolorer.recolor(BUTTON, TO_PINK.withHighlights(1.5));
		assertTrue(lightness(raised[8]) > lightness(normal[8]));
		assertClose(normal[4], raised[4]);
		assertClose(normal[7], raised[7]);
	}

	@Test
	public void faceTintWhitensTheFace()
	{
		int[] normal = IconRecolorer.recolor(MEDALLION, TO_PINK);
		int[] whitened = IconRecolorer.recolor(MEDALLION, TO_PINK.withFaceTint(0.4));
		assertTrue(chroma(whitened[4]) < chroma(FACE));
		assertEquals(lightness(FACE), lightness(whitened[4]), 0.01);
		for (int i = 6; i < MEDALLION.length; i++)
		{
			assertEquals(normal[i], whitened[i]);
		}
		assertEquals(MEDALLION[1], whitened[1]);
	}

	@Test
	public void warmShadowsTurnShadesTowardOrange()
	{
		StarStyle yellow = StarStyle.recolor(JagexStar.QUESTS, 0xF0C000);
		int[] plain = IconRecolorer.recolor(BUTTON, yellow);
		int[] warm = IconRecolorer.recolor(BUTTON, yellow.withWarmShadows(true));
		assertTrue(hue(warm[7]) < hue(plain[7]));
		assertClose(plain[4], warm[4]);
		assertEquals(plain[8], warm[8]);
	}

	@Test
	public void inputIsNotModified()
	{
		int[] copy = MEDALLION.clone();
		IconRecolorer.recolor(MEDALLION, TO_PINK);
		assertArrayEquals(copy, MEDALLION);
	}

	private static double hue(int rgb)
	{
		return IconRecolorer.toOklch(rgb)[2];
	}

	private static double lightness(int rgb)
	{
		return IconRecolorer.toOklch(rgb)[0];
	}

	private static double chroma(int rgb)
	{
		return IconRecolorer.toOklch(rgb)[1];
	}

	private static float[] hsb(int rgb)
	{
		return Color.RGBtoHSB((rgb >> 16) & 0xFF, (rgb >> 8) & 0xFF, rgb & 0xFF, null);
	}

	private static void assertClose(int expected, int actual)
	{
		for (int shift = 0; shift <= 16; shift += 8)
		{
			int e = (expected >> shift) & 0xFF;
			int a = (actual >> shift) & 0xFF;
			assertTrue(String.format("expected #%06X but was #%06X", expected, actual), Math.abs(e - a) <= 2);
		}
	}
}
