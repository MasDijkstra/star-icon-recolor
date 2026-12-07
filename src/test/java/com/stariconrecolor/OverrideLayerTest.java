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
	public void underneathIsTheSpriteWeCoveredWhileOursIsInPlace()
	{
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		assertSame(theirs, layer.getUnderneath(overrides, ID));
	}

	@Test
	public void underneathIsTheNewSpriteAfterOursWasReplaced()
	{
		Object newer = new Object();
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		overrides.put(ID, newer);
		assertSame(newer, layer.getUnderneath(overrides, ID));
	}

	@Test
	public void underneathIsEmptyAfterOursWasRemovedByAnotherPlugin()
	{
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		overrides.remove(ID);
		assertNull(layer.getUnderneath(overrides, ID));
	}

	@Test
	public void puttingOverANewSpriteRestoresTheNewSpriteOnRemove()
	{
		Object newer = new Object();
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		overrides.put(ID, newer);
		layer.put(overrides, ID, ours);
		layer.remove(overrides, ID);
		assertSame(newer, overrides.get(ID));
	}

	@Test
	public void replacingOurSpriteKeepsWhatWasUnderneath()
	{
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		layer.put(overrides, ID, new Object());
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
	}

	@Test
	public void untouchedWhileOursIsShowing()
	{
		layer.put(overrides, ID, ours);
		assertTrue(layer.isUntouched(overrides));
	}

	@Test
	public void touchedAfterAnotherPluginReplacedOurs()
	{
		layer.put(overrides, ID, ours);
		overrides.put(ID, theirs);
		assertFalse(layer.isUntouched(overrides));
	}

	@Test
	public void touchedAfterAnotherPluginRemovedOurs()
	{
		layer.put(overrides, ID, ours);
		overrides.remove(ID);
		assertFalse(layer.isUntouched(overrides));
	}

	@Test
	public void untouchedWhileTheSpriteWeSteppedAsideForIsShowing()
	{
		overrides.put(ID, theirs);
		layer.put(overrides, ID, ours);
		layer.remove(overrides, ID);
		assertTrue(layer.isUntouched(overrides));
	}

	@Test
	public void touchedAfterTheSpriteWeSteppedAsideForWasRemoved()
	{
		overrides.put(ID, theirs);
		layer.remove(overrides, ID);
		overrides.remove(ID);
		assertFalse(layer.isUntouched(overrides));
	}
}
