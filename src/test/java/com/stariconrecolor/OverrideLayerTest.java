package com.stariconrecolor;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;
import static org.junit.Assert.assertTrue;

import java.util.HashMap;
import java.util.Map;
import org.junit.Test;

public class OverrideLayerTest
{
	private static final int ID = 776;

	private final Map<Integer, Object> overrides = new HashMap<>();
	private final OverrideLayer<Object> layer = new OverrideLayer<>();
	private final Object ours = new Object();
	private final Object theirs = new Object();

	@Test
	public void removingClearsAnEmptySlot()
	{
		layer.put(overrides, ID, ours);
		layer.remove(overrides, ID);
		assertNull(overrides.get(ID));
	}

	@Test
	public void removingRestoresTheSpriteUnderneath()
	{
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		assertSame(ours, overrides.get(ID));
		layer.remove(overrides, ID);
		assertSame(theirs, overrides.get(ID));
	}

	@Test
	public void reapplyingPutsOursBackOverANewSprite()
	{
		layer.put(overrides, ID, ours);
		overrides.put(ID, theirs);
		assertTrue(layer.reapply(overrides));
		assertSame(ours, overrides.get(ID));
		layer.remove(overrides, ID);
		assertSame(theirs, overrides.get(ID));
	}

	@Test
	public void reapplyingPutsOursBackAfterItWasRemoved()
	{
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		overrides.remove(ID);
		assertTrue(layer.reapply(overrides));
		assertSame(ours, overrides.get(ID));
		layer.remove(overrides, ID);
		assertNull(overrides.get(ID));
	}

	@Test
	public void reapplyingDoesNothingWhenOursIsInPlace()
	{
		layer.put(overrides, ID, ours);
		assertFalse(layer.reapply(overrides));
	}

	@Test
	public void replacingOurSpriteKeepsWhatWasUnderneath()
	{
		Object newer = new Object();
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		layer.put(overrides, ID, newer);
		layer.remove(overrides, ID);
		assertSame(theirs, overrides.get(ID));
	}

	@Test
	public void removingLeavesAnotherPluginsSpriteAlone()
	{
		layer.put(overrides, ID, ours);
		overrides.put(ID, theirs);
		layer.remove(overrides, ID);
		assertSame(theirs, overrides.get(ID));
		assertFalse(layer.reapply(overrides));
	}
}
