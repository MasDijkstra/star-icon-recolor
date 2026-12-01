package com.stariconrecolor;

import java.awt.Color;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum StarColor
{
	LIGHT_BLUE("Light Blue", new Color(67, 68, 230)),
	PINK("Pink", new Color(230, 80, 168));

	private final String name;

	@Getter
	private final Color color;

	@Override
	public String toString()
	{
		return name;
	}
}
