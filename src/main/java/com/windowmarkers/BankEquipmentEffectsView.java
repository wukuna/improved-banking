package com.windowmarkers;

import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.List;

final class BankEquipmentEffectsView
{

	private final List<Row> rows = new ArrayList<>();
	BankEquipmentEffectsView(BankEquipmentDetails details, FontMetrics metrics, int width)
	{
		rows.add(new Row("Attack speed", details.style == null ? "Style unavailable" : details.style,
				BankEquipmentDetails.interval(details.speed) + "\nBase: " + BankEquipmentDetails.interval(details.baseSpeed),
				false, metrics, width));
		addGroup("Set & equipment effects", details.effects, "", metrics, width);
		addGroup("Additional bonuses", details.conditions, "Conditional", metrics, width);
	}

	private void addGroup(String title, List<String> effects, String badge, FontMetrics metrics, int width)
	{
		rows.add(new Row(title, "", "", true, metrics, width));
		if (effects.isEmpty())
			rows.add(new Row("", "", "No additional bonuses", false, metrics, width));
		for (String effect : effects)
		{
			int colon = effect.indexOf(':');
			rows.add(new Row(colon < 0 ? "" : effect.substring(0, colon), colon < 0 ? "" : badge,
					colon < 0 ? effect : effect.substring(colon + 1).trim(), false, metrics, width));
		}
	}

	int height()
	{
		return rows.stream().mapToInt(row -> row.height).sum();
	}

	void draw(Graphics2D graphics, Rectangle bounds, OverlayColors colors)
	{
		Graphics2D g = (Graphics2D) graphics.create();
		try
		{
			g.clip(bounds);
			FontMetrics metrics = g.getFontMetrics();
			int y = bounds.y;
			for (int i = 0; i < rows.size(); i++)
			{
				Row row = rows.get(i);
				int remaining = bounds.y + bounds.height - y;
				int reserve = i + 1 < rows.size() ? metrics.getHeight() + 3 : 0;
				if (row.height + reserve > remaining
						|| row.heading && i + 1 < rows.size() && row.height + rows.get(i + 1).height
								+ (i + 2 < rows.size() ? reserve : 0) > remaining)
				{
					g.setColor(colors.muted);
					g.drawString("+" + (rows.size() - i) + " more rows", bounds.x, y + metrics.getAscent());
					break;
				}
				if (row.heading)
				{
					g.setColor(colors.divider);
					g.drawLine(bounds.x, y + 2, bounds.x + bounds.width - 1, y + 2);
				}
				int baseline = y + metrics.getAscent() + (row.heading ? 8 : 3);
				g.setColor(colors.heading);
				for (String line : row.title)
				{
					g.drawString(line, bounds.x, baseline);
					baseline += metrics.getHeight();
				}
				if (!row.badge.isEmpty())
				{
					int badgeWidth = metrics.stringWidth(row.badge) + 10;
					int x = bounds.x + bounds.width - badgeWidth;
					g.setColor(colors.surface);
					g.fillRoundRect(x, y + 1, badgeWidth, metrics.getHeight() + 2, 5, 5);
					g.setColor(colors.heading);
					g.drawString(row.badge, x + 5, y + metrics.getAscent() + 3);
				}
				g.setColor(colors.text);
				for (String line : row.body)
				{
					g.drawString(line, bounds.x, baseline);
					baseline += metrics.getHeight();
				}
				y += row.height;
			}
		}
		finally
		{
			g.dispose();
		}
	}

	static List<String> wrap(String text, FontMetrics metrics, int width)
	{
		List<String> lines = new ArrayList<>();
		for (String paragraph : text.split("\n"))
		{
			String remaining = paragraph.trim();
			while (!remaining.isEmpty())
			{
				int end = remaining.length();
				while (end > 1 && metrics.stringWidth(remaining.substring(0, end)) > width)
					end--;
				if (end < remaining.length())
				{
					int space = remaining.lastIndexOf(' ', end);
					if (space > 0)
						end = space;
				}
				lines.add(remaining.substring(0, end));
				remaining = remaining.substring(end).trim();
			}
		}
		return lines;
	}

	private static final class Row
	{
		final List<String> title;
		final List<String> body;
		final String badge;
		final boolean heading;
		final int height;

		Row(String title, String badge, String body, boolean heading, FontMetrics metrics, int width)
		{
			this.badge = badge;
			this.heading = heading;
			this.title = wrap(title, metrics, Math.max(1, width - (badge.isEmpty() ? 0 : metrics.stringWidth(badge) + 18)));
			this.body = wrap(body, metrics, width);
			height = (this.title.size() + this.body.size()) * metrics.getHeight() + (heading ? 12 : 8);
		}
	}
}
