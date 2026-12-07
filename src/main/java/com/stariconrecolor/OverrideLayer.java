package com.stariconrecolor;

import java.util.HashMap;
import java.util.Map;

final class OverrideLayer<T>
{
	private final Map<Integer, T> applied = new HashMap<>();
	private final Map<Integer, T> underneath = new HashMap<>();
	private final Map<Integer, T> expected = new HashMap<>();

	T getUnderneath(Map<Integer, T> overrides, int id)
	{
		T current = overrides.get(id);
		return current == applied.get(id) ? underneath.get(id) : current;
	}

	void put(Map<Integer, T> overrides, int id, T sprite)
	{
		T below = getUnderneath(overrides, id);
		if (below == null)
		{
			underneath.remove(id);
		}
		else
		{
			underneath.put(id, below);
		}
		overrides.put(id, sprite);
		applied.put(id, sprite);
		expected.put(id, sprite);
	}

	boolean isUntouched(Map<Integer, T> overrides)
	{
		for (Map.Entry<Integer, T> entry : expected.entrySet())
		{
			if (overrides.get(entry.getKey()) != entry.getValue())
			{
				return false;
			}
		}
		return true;
	}

	void remove(Map<Integer, T> overrides, int id)
	{
		T ours = applied.remove(id);
		T previous = underneath.remove(id);
		if (ours != null && overrides.get(id) == ours)
		{
			if (previous == null)
			{
				overrides.remove(id);
			}
			else
			{
				overrides.put(id, previous);
			}
		}
		expected.put(id, overrides.get(id));
	}
}
