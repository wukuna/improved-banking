package com.windowmarkers;

import java.awt.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
import javax.imageio.ImageIO;
import net.runelite.client.config.ConfigManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BankSidebarSettingsTest
{
	@Test
	public void navigationAndRefreshDoNotWriteAndEachEditOnlyWritesItsOwnKey() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			WindowMarkersPlugin actions = mock(WindowMarkersPlugin.class);
			actions.config = mock(WindowMarkersConfig.class, CALLS_REAL_METHODS);
			actions.configs = mock(ConfigManager.class);
			when(actions.isActive()).thenReturn(true);
			BankSidebarSettings settings = new BankSidebarSettings(actions);
			JPanel view = settings.view();
			settings.refresh();
			settings.refresh();
			verifyNoInteractions(actions.configs);
			((JCheckBox) find(view, "bankEquipmentPreview")).doClick();
			verify(actions.configs).setConfiguration("windowmarkers", "bankEquipmentPreview", !actions.config.bankEquipmentPreview());
			verifyNoMoreInteractions(actions.configs);
			clearInvocations(actions.configs);
			when(actions.config.bankEquipmentPreview()).thenReturn(true);
			settings.refresh();
			assertTrue(((JCheckBox) find(view, "bankEquipmentPreview")).isSelected());
			verifyNoInteractions(actions.configs);
			when(actions.isActive()).thenReturn(false);
			((JCheckBox) find(view, "bankEquipmentPreview")).doClick();
			verifyNoInteractions(actions.configs);
		});
	}

	@Test
	public void previewSizeRefreshPreservesSettingsAndOnlyAnEditWritesTheSize() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			WindowMarkersPlugin actions = mock(WindowMarkersPlugin.class);
			actions.config = mock(WindowMarkersConfig.class, CALLS_REAL_METHODS);
			actions.configs = mock(ConfigManager.class);
			when(actions.isActive()).thenReturn(true);
			BankSidebarSettings settings = new BankSidebarSettings(actions);
			JPanel view = settings.view();
			JSpinner size = (JSpinner) find(view, "bankEquipmentPreviewScale");
			settings.refresh();
			assertEquals(100, size.getValue());
			assertFalse(size.getParent().getParent().isVisible());
			when(actions.config.bankEquipmentPreview()).thenReturn(true);
			when(actions.config.bankEquipmentPreviewScale()).thenReturn(75);
			settings.refresh();
			assertTrue(size.getParent().getParent().isVisible());
			assertEquals(75, size.getValue());
			verifyNoInteractions(actions.configs);
			size.setValue(150);
			verify(actions.configs).setConfiguration("windowmarkers", "bankEquipmentPreviewScale", 150);
			verifyNoMoreInteractions(actions.configs);
			clearInvocations(actions.configs);
			when(actions.config.bankEquipmentPreviewScale()).thenReturn(200);
			settings.refresh();
			assertEquals(200, size.getValue());
			verifyNoInteractions(actions.configs);
		});
	}

	@Test
	public void featureTabsFitAndPreserveBankTools() throws Exception
	{
		SwingUtilities.invokeAndWait(() ->
		{
			try
			{
				UIManager.setLookAndFeel(new net.runelite.client.ui.laf.RuneLiteLAF());
				WindowMarkersPlugin actions = mock(WindowMarkersPlugin.class);
				actions.config = new WindowMarkersConfig()
				{
					@Override
					public boolean bankEquipmentPreview() { return true; }
				};
				actions.configs = mock(ConfigManager.class);
				MarkerLegend legend = new MarkerLegend(m -> {}, m -> {});
				BankSidebar panel = new BankSidebar(actions, legend);
				panel.setSize(263, 720);
				layout(panel);
				layout(panel);
				JTabbedPane tabs = (JTabbedPane) panel.getComponent(1);
				assertEquals(5, tabs.getTabCount());
				assertEquals("View", tabs.getTitleAt(0));
				assertEquals("Potions", tabs.getTitleAt(2));
				BufferedImage image = new BufferedImage(263, 720, BufferedImage.TYPE_INT_RGB);
				Graphics2D g = image.createGraphics();
				panel.printAll(g);
				g.dispose();
				ImageIO.write(image, "png", new java.io.File("build/sidebar-preview.png"));
				verify(actions.configs, never()).setConfiguration(anyString(), anyString(), any());
				legend.close();
			}
			catch (Exception e)
			{
				throw new AssertionError(e);
			}
		});
	}

	private static Component find(Container parent, String key)
	{
		for (Component child : parent.getComponents())
		{
			if (key.equals(child.getName())) return child;
			if (child instanceof Container)
			{
				Component found = find((Container) child, key);
				if (found != null) return found;
			}
		}
		return null;
	}

	private static void layout(Container parent)
	{
		parent.doLayout();
		for (Component child : parent.getComponents())
			if (child instanceof Container) layout((Container) child);
	}
}
