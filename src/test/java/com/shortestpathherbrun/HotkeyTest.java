package com.shortestpathherbrun;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;
import java.awt.Canvas;
import java.awt.event.InputEvent;
import java.awt.event.KeyEvent;
import net.runelite.client.config.Keybind;
import org.junit.Test;

public class HotkeyTest
{
	private static final ShortestPathHerbRunConfig DEFAULTS = new ShortestPathHerbRunConfig()
	{
	};

	private static KeyEvent press(int modifiers, int keyCode, char character)
	{
		return new KeyEvent(new Canvas(), KeyEvent.KEY_PRESSED, 0, modifiers, keyCode, character)
		{
			// Only set on events from a real keyboard
			@Override
			public int getExtendedKeyCode()
			{
				return keyCode;
			}
		};
	}

	@Test
	public void defaults()
	{
		assertTrue(DEFAULTS.startHotkey().matches(press(InputEvent.SHIFT_DOWN_MASK, KeyEvent.VK_H, 'H')));
		assertFalse(DEFAULTS.startHotkey().matches(press(0, KeyEvent.VK_H, 'h')));
		assertTrue(DEFAULTS.cancelHotkey().matches(press(InputEvent.SHIFT_DOWN_MASK, KeyEvent.VK_X, 'X')));
		assertFalse(DEFAULTS.cancelHotkey().matches(press(0, KeyEvent.VK_X, 'x')));
	}

	@Test
	public void onlyHotkeysThatTypeSomethingWaitForTyping()
	{
		assertTrue(ShortestPathHerbRunPlugin.typesText(DEFAULTS.startHotkey()));
		assertTrue(ShortestPathHerbRunPlugin.typesText(DEFAULTS.cancelHotkey()));
		assertFalse(ShortestPathHerbRunPlugin.typesText(new Keybind(KeyEvent.VK_H, InputEvent.CTRL_DOWN_MASK)));
		assertFalse(ShortestPathHerbRunPlugin.typesText(new Keybind(KeyEvent.VK_F5, 0)));
		assertFalse(ShortestPathHerbRunPlugin.typesText(Keybind.NOT_SET));
	}
}
