package com.windowmarkers;

import java.awt.Color;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import javax.swing.*;
import net.runelite.client.ui.components.ColorJButton;

final class BankSidebarSettings
{
	private final WindowMarkersPlugin actions;
	private final List<Runnable> updates = new ArrayList<>();
	private boolean refreshing;

	BankSidebarSettings(WindowMarkersPlugin actions)
	{
		this.actions = actions;
	}

	void refresh()
	{
		refreshing = true;
		try
		{
			updates.forEach(Runnable::run);
		}
		finally
		{
			refreshing = false;
		}
	}

	JPanel view()
	{
		WindowMarkersConfig config = actions.config;
		JPanel page = SidebarStyle.column();
		JPanel window = SidebarStyle.section(page, "Bank window", true);
		toggle(window, "bankActionRail", "Customize bank view", config::bankActionRail)
				.setToolTipText("Drag the title to move, the corner to resize, or Alt-drag buttons along their strips.");
		toggle(window, "compactBankSearch", "Compact search button", config::compactBankSearch);
		JPanel equipment = SidebarStyle.section(page, "Worn equipment", true);
		toggle(equipment, "bankEquipmentPreview", "Hover preview", config::bankEquipmentPreview);
		JPanel previewSize = SidebarStyle.column();
		equipment.add(previewSize);
		number(previewSize, "bankEquipmentPreviewScale", "Preview size (%)", config::bankEquipmentPreviewScale, 50, 200);
		updates.add(() -> previewSize.setVisible(config.bankEquipmentPreview()));
		toggle(equipment, "restoreOriginalWornEquipmentButton", "Use original button position", config::restoreOriginalWornEquipmentButton);
		JPanel strips = SidebarStyle.section(page, "Button strips", false);
		toggle(strips, "bankActionTagSpace", "Share Bank Tags strip", config::bankActionTagSpace);
		JPanel divider = SidebarStyle.column();
		strips.add(divider);
		toggle(divider, "bankTagDividerResizable", "Adjustable divider", config::bankTagDividerResizable);
		updates.add(() -> divider.setVisible(config.bankActionTagSpace()));
		JPanel spacing = SidebarStyle.section(page, "Item and tab spacing", false);
		number(spacing, "bankColumnSpacing", "Column gap (px)", config::bankColumnSpacing, 4, 24);
		choice(spacing, "tabAlignment", "Top tab alignment", WindowMarkersConfig.TabAlignment.values(), config::tabAlignment);
		number(spacing, "tabGap", "Space below tabs (px)", config::tabGap, 0, 40);
		JPanel palette = SidebarStyle.section(page, "Preview colors", false);
		toggle(palette, "customOverlayColors", "Custom overlay colors", config::customOverlayColors)
				.setToolTipText("Off uses RuneLite's overlay background and the default text colors.");
		JPanel colors = SidebarStyle.column();
		palette.add(colors);
		color(colors, "overlayBackgroundColor", "Background", config::overlayBackgroundColor);
		color(colors, "overlayTextColor", "Text", config::overlayTextColor);
		color(colors, "overlayHeadingColor", "Headings and accents", config::overlayHeadingColor);
		updates.add(() -> colors.setVisible(config.customOverlayColors()));
		return page;
	}

	void presets(JPanel page)
	{
		WindowMarkersConfig config = actions.config;
		JPanel display = SidebarStyle.section(page, "Preset appearance", false);
		toggle(display, "hidePresetItemOutlines", "Hide item outlines", config::hidePresetItemOutlines);
		toggle(display, "hidePresetItemLabels", "Hide rank labels", config::hidePresetItemLabels);
		toggle(display, "hidePresetNameTags", "Hide name tags", config::hidePresetNameTags);
		toggle(display, "hidePresetSectionHeadings", "Hide section headings", config::hidePresetSectionHeadings);
		toggle(display, "geTierColours", "Show Wiki gear tiers", config::geTierColours);
	}

	JCheckBox toggle(JPanel parent, String key, String label, BooleanSupplier value)
	{
		JCheckBox control = new JCheckBox(label);
		control.setName(key);
		SidebarStyle.control(control);
		parent.add(control);
		updates.add(() -> control.setSelected(value.getAsBoolean()));
		control.addActionListener(event -> set(key, control.isSelected()));
		return control;
	}

	private void number(JPanel parent, String key, String label, IntSupplier value, int min, int max)
	{
		JSpinner control = new JSpinner(new SpinnerNumberModel(min, min, max, 1));
		control.setName(key);
		SidebarStyle.row(parent, label, control);
		updates.add(() -> { if (!control.isFocusOwner() && !((JSpinner.DefaultEditor) control.getEditor()).getTextField().isFocusOwner())
			control.setValue(Math.max(min, Math.min(max, value.getAsInt()))); });
		control.addChangeListener(event -> set(key, control.getValue()));
	}

	private <T> void choice(JPanel parent, String key, String label, T[] values, Supplier<T> value)
	{
		JComboBox<T> control = new JComboBox<>(values);
		control.setName(key);
		SidebarStyle.row(parent, label, control);
		updates.add(() -> control.setSelectedItem(value.get()));
		control.addActionListener(event -> set(key, control.getSelectedItem()));
	}

	private void color(JPanel parent, String key, String label, Supplier<Color> value)
	{
		ColorJButton control = new ColorJButton("Choose…", value.get());
		SidebarStyle.row(parent, label, control);
		updates.add(() -> control.setColor(value.get()));
		control.addActionListener(event ->
		{
			long profile = actions.configs.getProfile().getId();
			Color before = value.get();
			Color chosen = JColorChooser.showDialog(parent, label, before);
			if (chosen != null && actions.isActive() && profile == actions.configs.getProfile().getId()
					&& Objects.equals(before, value.get()))
				set(key, new Color(chosen.getRed(), chosen.getGreen(), chosen.getBlue(), before.getAlpha()));
		});
	}

	private void set(String key, Object value)
	{
		if (!refreshing && actions.isActive())
		{
			actions.configs.setConfiguration("windowmarkers", key, value);
			refresh();
		}
	}
}
