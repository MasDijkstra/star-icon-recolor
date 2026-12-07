package com.stariconrecolor;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.awt.Color;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import javax.imageio.ImageIO;
import org.junit.Test;

public class RetroIconTest
{
	@Test
	public void interfaceStylesIconsUseOurStockRetroColors() throws Exception
	{
		int checked = 0;
		for (StarIcon icon : StarIcon.values())
		{
			for (int spriteId : icon.getSpriteIds())
			{
				int[] pixels = loadInterfaceStylesIcon(spriteId);
				if (pixels != null)
				{
					assertTrue(icon + " " + spriteId, IconRecolorer.containsColor(pixels, icon.getStockColor().getRetroColor()));
					checked++;
				}
			}
		}
		assertTrue(checked > 0);
	}

	@Test
	public void replacingOnlyChangesTheMatchingColorAndKeepsAlpha()
	{
		int[] pixels = {0, 0xFF0000F9, 0xFFBEC0C2, 0x0000F9};
		int[] result = IconRecolorer.replaceColor(pixels, new Color(0x0000F9), new Color(0x198F87));
		assertArrayEquals(new int[]{0, 0xFF198F87, 0xFFBEC0C2, 0x198F87}, result);
	}

	@Test
	public void transparentPixelsNeverMatch()
	{
		assertFalse(IconRecolorer.containsColor(new int[]{0, 0xFFBEC0C2}, Color.BLACK));
	}

	private static int[] loadInterfaceStylesIcon(int spriteId) throws Exception
	{
		try (InputStream in = RetroIconTest.class.getResourceAsStream("/net/runelite/client/plugins/interfacestyles/2005/" + spriteId + ".png"))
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
