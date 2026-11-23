package com.windowmarkers;

import java.awt.Color;

import net.runelite.client.config.RuneLiteConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class OverlayColorsTest
{
	@Test
	public void followsRuneLiteChangesUntilCustomColorsAreEnabled()
	{
		WindowMarkersConfig config = mock(WindowMarkersConfig.class, CALLS_REAL_METHODS);
		RuneLiteConfig runeLite = mock(RuneLiteConfig.class);
		when(runeLite.overlayBackgroundColor()).thenReturn(Color.BLUE, Color.GREEN);
		assertEquals(Color.BLUE, OverlayColors.from(config, runeLite).background);
		assertEquals(Color.GREEN, OverlayColors.from(config, runeLite).background);
		when(config.customOverlayColors()).thenReturn(true);
		when(config.overlayBackgroundColor()).thenReturn(new Color(10, 20, 30, 80));
		when(config.overlayTextColor()).thenReturn(Color.CYAN);
		when(config.overlayHeadingColor()).thenReturn(Color.MAGENTA);
		OverlayColors colors = OverlayColors.from(config, runeLite);
		assertEquals(new Color(10, 20, 30, 80), colors.background);
		assertEquals(Color.CYAN, colors.text);
		assertEquals(Color.MAGENTA, colors.heading);
		assertEquals(80, colors.surface.getAlpha());
		verify(runeLite, times(2)).overlayBackgroundColor();
	}
}
