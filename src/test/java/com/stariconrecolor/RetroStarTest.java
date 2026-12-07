package com.stariconrecolor;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.Test;

public class RetroStarTest
{
	private static final int DISC = 0xFFBEC0C2;
	private static final int OUTLINE = 0xFF000101;
	private static final int SHADOW = 0xFF2E2A24;
	private static final Color TEAL = new Color(0x198F87);

	@Test
	public void interfaceStylesIconsAreRetroStars() throws Exception
	{
		int checked = 0;
		for (StarIcon icon : StarIcon.values())
		{
			for (int spriteId : icon.getSpriteIds())
			{
				int[] pixels = loadInterfaceStylesIcon(spriteId);
				if (pixels != null)
				{
					assertTrue(icon + " " + spriteId, RetroStar.matches(pixels));
					checked++;
				}
			}
		}
		assertTrue(checked > 0);
	}

	@Test
	public void recoloringChangesOnlyTheStar() throws Exception
	{
		int[] pixels = loadInterfaceStylesIcon(StarIcon.QUEST_LIST.getButtonSpriteId());
		int[] result = RetroStar.recolor(pixels, TEAL);
		int recolored = 0;
		for (int i = 0; i < pixels.length; i++)
		{
			if (pixels[i] != result[i])
			{
				assertEquals(0xFF198F87, result[i]);
				recolored++;
			}
		}
		assertEquals(32, recolored);
	}

	@Test
	public void shadedStarsBecomeOneFlatColor()
	{
		int[] pixels = {0, DISC, DISC, DISC, OUTLINE, SHADOW, 0xFFE3661F, 0xFFCC5A1C, 0xFFAF3401};
		int[] expected = {0, DISC, DISC, DISC, OUTLINE, SHADOW, 0xFF198F87, 0xFF198F87, 0xFF198F87};
		assertArrayEquals(expected, RetroStar.recolor(pixels, TEAL));
	}

	@Test
	public void iconsWithoutTheDiscAreNotRetroStars()
	{
		assertFalse(RetroStar.matches(new int[]{0, OUTLINE, 0xFF4444E6, 0xFF4444E6}));
	}

	@Test
	public void iconsWhereTheDiscIsNotTheMainColorAreNotRetroStars()
	{
		assertFalse(RetroStar.matches(new int[]{DISC, 0xFF4444E6, 0xFF4444E6}));
	}

	private static int[] loadInterfaceStylesIcon(int spriteId) throws Exception
	{
		try (InputStream in = RetroStarTest.class.getResourceAsStream("/net/runelite/client/plugins/interfacestyles/2005/" + spriteId + ".png"))
		{
			if (in == null)
			{
				return null;
			}
			BufferedImage image = ImageIO.read(in);
			int[] pixels = image.getRGB(0, 0, image.getWidth(), image.getHeight(), null, 0, image.getWidth());
			for (int i = 0; i < pixels.length; i++)
			{
				if ((pixels[i] & 0xFF000000) == 0)
				{
					pixels[i] = 0;
				}
			}
			return pixels;
		}
	}
}
