package com.stariconrecolor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import java.awt.Color;
import org.junit.Test;

public class StarColorTest
{
	private static final Color CUSTOM_COLOR = new Color(0x3FA0FF);

	@Test
	public void customUsesTheChosenColor()
	{
		StarStyle style = StarColor.CUSTOM.getStyle(CUSTOM_COLOR);
		assertSame(JagexStar.KOUREND, style.getBase());
		assertEquals(CUSTOM_COLOR, style.getTargetColor());
		assertEquals(CUSTOM_COLOR, StarColor.CUSTOM.getRetroColor(CUSTOM_COLOR));
	}

	@Test
	public void presetsIgnoreTheCustomColor()
	{
		for (StarColor color : StarColor.values())
		{
			if (color != StarColor.CUSTOM)
			{
				assertSame(color.getStyle(null), color.getStyle(CUSTOM_COLOR));
				assertSame(color.getRetroColor(null), color.getRetroColor(CUSTOM_COLOR));
			}
		}
	}
}
