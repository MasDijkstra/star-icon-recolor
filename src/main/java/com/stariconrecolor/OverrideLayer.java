package com.stariconrecolor;

import java.util.HashMap;
import java.util.Map;

final class OverrideLayer<T>
{
	private final Map<Integer, T> applied = new HashMap<>();
	private final Map<Integer, T> underneath = new HashMap<>();

	void put(Map<Integer, T> overrides, int id, T sprite)
	{
		T current = overrides.get(id);
		if (current != applied.get(id))
		{
			if (current == null)
			{
				underneath.remove(id);
			}
			else
			{
				underneath.put(id, current);
			}
		}
		overrides.put(id, sprite);
		applied.put(id, sprite);
	}

	void remove(Map<Integer, T> overrides, int id)
	{
		T ours = applied.remove(id);
		T previous = underneath.remove(id);
		if (ours == null || overrides.get(id) != ours)
		{
			return;
		}

		if (previous == null)
		{
			overrides.remove(id);
		}
		else
		{
			overrides.put(id, previous);
		}
	}

	boolean reapply(Map<Integer, T> overrides)
	{
		boolean changed = false;
		for (Map.Entry<Integer, T> entry : applied.entrySet())
		{
			if (overrides.get(entry.getKey()) != entry.getValue())
			{
				put(overrides, entry.getKey(), entry.getValue());
				changed = true;
			}
		}
		return changed;
	}
}
