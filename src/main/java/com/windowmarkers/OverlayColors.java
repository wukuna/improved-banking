package com.windowmarkers;

import java.awt.Color;

import net.runelite.client.config.RuneLiteConfig;

final class OverlayColors
{
	static final Color DEFAULT_TEXT = new Color(216, 216, 204);
	static final Color DEFAULT_HEADING = new Color(239, 210, 139);
	final Color background;
	final Color text;
	final Color heading;
	final Color muted;
	final Color border;
	final Color divider;
	final Color surface;

	OverlayColors(Color background, Color text, Color heading)
	{
		this.background = background;
		this.text = text;
		this.heading = heading;
		muted = blend(text, background, 0.2, text.getAlpha());
		border = blend(heading, background, 0.4, heading.getAlpha());
		divider = blend(text, background, 0.75, text.getAlpha());
		surface = blend(text, background, 0.9, background.getAlpha());
	}

	static OverlayColors from(WindowMarkersConfig config, RuneLiteConfig runeLite)
	{
		return config.customOverlayColors()
				? new OverlayColors(config.overlayBackgroundColor(), config.overlayTextColor(), config.overlayHeadingColor())
				: new OverlayColors(runeLite.overlayBackgroundColor(), DEFAULT_TEXT, DEFAULT_HEADING);
	}

	private static Color blend(Color foreground, Color background, double amount, int alpha)
	{
		return new Color((int) (foreground.getRed() * (1 - amount) + background.getRed() * amount),
				(int) (foreground.getGreen() * (1 - amount) + background.getGreen() * amount),
				(int) (foreground.getBlue() * (1 - amount) + background.getBlue() * amount), alpha);
	}
}
