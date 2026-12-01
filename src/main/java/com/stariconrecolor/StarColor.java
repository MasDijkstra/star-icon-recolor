package com.stariconrecolor;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public enum StarColor
{
	LIGHT_BLUE("Light Blue"),
	PINK("Pink");

	private final String name;

	@Override
	public String toString()
	{
		return name;
	}
}
