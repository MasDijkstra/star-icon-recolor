package com.stariconrecolor;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertSame;

import org.junit.Test;

public class StarIconTest
{
	@Test
	public void defaultsMatchStockColors()
	{
		StarIconRecolorConfig defaults = new StarIconRecolorConfig()
		{
		};
		for (StarIcon icon : StarIcon.values())
		{
			assertSame(icon.getStockColor(), icon.getColorSetting().apply(defaults));
			assertEquals(icon.getStar().getColor(), icon.getCustomColorSetting().apply(defaults));
		}
	}
}
