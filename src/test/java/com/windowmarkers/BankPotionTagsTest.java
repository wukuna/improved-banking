package com.windowmarkers;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.atomic.AtomicBoolean;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOptionClicked;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.plugins.banktags.BankTag;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.plugins.banktags.tabs.Layout;
import net.runelite.client.plugins.banktags.tabs.LayoutManager;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BankPotionTagsTest
{
	@Test
	public void coreEditTagsRecognizesTheDrawnStorageItem() throws Exception
	{
		var f = new BankPotionViewsTest.Fixture();
		f.preset();
		f.views.append();
		BankTagsPlugin core = mock(BankTagsPlugin.class, CALLS_REAL_METHODS);
		field(core, BankTagsPlugin.class, "client", f.views.client);
		field(core, BankTagsPlugin.class, "tagManager", mock(TagManager.class));
		MenuEntry menu = f.menu(f.items.children.get(1), 1);
		when(menu.getOption()).thenReturn("Withdraw-All-but-1");
		MenuEntry edit = mock(MenuEntry.class, RETURNS_SELF);
		when(f.views.client.createMenuEntry(-2)).thenReturn(edit);
		core.onMenuEntryAdded(new MenuEntryAdded(menu));
		verify(edit).setOption("Edit-tags");
		verify(edit).setItemId(104);
	}

	@Test
	public void coreDragToTagStillRunsBeforeOurLocalPlacementGuard() throws Exception
	{
		var f = new BankPotionViewsTest.Fixture();
		when(f.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.tab")).thenReturn("0");
		f.views.append();
		var core = mock(net.runelite.client.plugins.banktags.tabs.TabInterface.class, CALLS_REAL_METHODS);
		var manager = mock(TagManager.class);
		var rail = mock(net.runelite.api.widgets.Widget.class);
		var target = mock(net.runelite.api.widgets.Widget.class);
		when(target.getParent()).thenReturn(rail);
		when(target.getIndex()).thenReturn(100);
		when(target.getName()).thenReturn("supplies");
		when(f.views.client.getDraggedWidget()).thenReturn(f.items.children.get(1));
		when(f.views.client.getDraggedOnWidget()).thenReturn(target);
		field(core, net.runelite.client.plugins.banktags.tabs.TabInterface.class, "client", f.views.client);
		field(core, net.runelite.client.plugins.banktags.tabs.TabInterface.class, "tagManager", manager);
		field(core, net.runelite.client.plugins.banktags.tabs.TabInterface.class, "parent", rail);
		field(core, net.runelite.client.plugins.banktags.tabs.TabInterface.class, "enabled", true);
		core.onWidgetDrag(new net.runelite.api.events.WidgetDrag());
		f.views.onWidgetDrag(new net.runelite.api.events.WidgetDrag());
		verify(manager).addTag(104, "supplies", false);
	}

	private static void field(Object target, Class<?> type, String name, Object value) throws Exception
	{
		var field = type.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	@Test
	public void externalReadOnlySearchDoesNotInjectStorageWidgets()
	{
		var f = new BankPotionViewsTest.Fixture();
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(id -> id == 101);
		when(f.views.searchView.bankTags.getActiveTag()).thenReturn("inventory setup");
		f.views.append();
		assertEquals(1, f.items.children.size());
	}

	@Test
	public void oldTagsAloneCannotAddStorageToTheBank()
	{
		var f = new BankPotionViewsTest.Fixture();
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(id -> id == 101);
		when(f.views.searchView.bankTags.getActiveTag()).thenReturn("supplies");
		BankTagsPlugin provider = (BankTagsPlugin) f.views.searchView.plugins.getPlugins().iterator().next();
		when(provider.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
		f.views.append();
		assertEquals(1, f.items.children.size());
		verify(f.views.configs, never()).setRSProfileConfiguration(anyString(), anyString(), any());
	}

	@Test
	public void regularTagTabsIncludeMatchingStoredDosesWithoutWritingBankPositions()
	{
		var f = new BankPotionViewsTest.Fixture();
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(id -> id == 101);
		when(f.views.searchView.bankTags.getActiveTag()).thenReturn("supplies");
		BankTagsPlugin provider = (BankTagsPlugin) f.views.searchView.plugins.getPlugins().iterator().next();
		when(provider.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
		when(f.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.tab")).thenReturn("0");
		assertFalse(f.views.searchView.isActive());
		f.views.append();
		assertEquals(2, f.items.children.size());
		assertEquals(104, f.items.children.get(1).getItemId());
		assertEquals(20, f.items.children.get(1).getItemQuantity());
		MenuEntry menu = f.menu(f.items.children.get(1), 1);
		f.views.onMenuEntryAdded(new MenuEntryAdded(menu));
		var click = new MenuOptionClicked(menu);
		f.views.onMenuOptionClicked(click);
		assertFalse(click.isConsumed());
		verify(menu).setParam1(InterfaceID.Bankmain.POTIONSTORE_ITEMS);
		verify(menu).setParam0(15);
		verify(f.views.configs, never()).setRSProfileConfiguration(anyString(), anyString(), any());
	}

	@Test
	public void removingBankAccessKeepsPresetAccessAndSearchAloneDoesNotGrantTagAccess()
	{
		var f = new BankPotionViewsTest.Fixture();
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(id -> id == 101);
		when(f.views.searchView.bankTags.getActiveTag()).thenReturn("supplies");
		BankTagsPlugin provider = (BankTagsPlugin) f.views.searchView.plugins.getPlugins().iterator().next();
		when(provider.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
		when(f.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.tab")).thenReturn("-1");
		when(f.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.search")).thenReturn("true");
		f.views.append();
		assertEquals(1, f.items.children.size());
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(null);
		when(f.views.searchView.bankTags.getActiveTag()).thenReturn(null);
		f.preset();
		f.views.append();
		assertEquals(2, f.items.children.size());
		assertEquals(104, f.items.children.get(1).getItemId());
		verify(f.views.configs, never()).setRSProfileConfiguration(anyString(), anyString(), any());
	}

	@Test
	public void unrelatedTagsAndVisibleRealStockDoNotProduceExtraIcons()
	{
		var f = new BankPotionViewsTest.Fixture();
		BankTagsPlugin provider = (BankTagsPlugin) f.views.searchView.plugins.getPlugins().iterator().next();
		when(provider.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
		when(f.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.tab")).thenReturn("0");
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(id -> id == 999);
		f.views.append();
		assertEquals(1, f.items.children.size());
		when(f.views.searchView.bankTags.getActiveBankTag()).thenReturn(id -> id == 104);
		f.items.children.get(0).setItemId(104);
		f.items.children.get(0).setItemQuantity(2);
		f.views.append();
		assertEquals(1, f.items.children.size());
	}

	@Test
	public void oldTagsDoNotAutomaticallyPersistUnselectedPotions()
	{
		Fixture f = new Fixture();
		when(f.base.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.tab")).thenReturn(null);
		f.tags.includeInLayout(() -> true, f.rebuild);
		assertTrue(f.pending.isEmpty());
		verifyNoInteractions(f.tags.layouts);
	}

	@Test
	public void nativeLayoutGetsMissingPotionsAfterExistingSlotsOutsideTheScript()
	{
		Fixture f = new Fixture();
		f.tags.includeInLayout(() -> true, f.rebuild);
		f.tags.includeInLayout(() -> true, f.rebuild);
		assertEquals(1, f.pending.size());
		assertEquals(-1, f.layout.getItemAtPos(3));
		verifyNoInteractions(f.tags.layouts);
		f.pending.remove(0).run();
		assertArrayEquals(new int[] { 500, -1, 600, 104 }, f.layout.getLayout());
		verify(f.tags.layouts).saveLayout(f.layout);
		verify(f.rebuild).run();
		f.tags.includeInLayout(() -> true, f.rebuild);
		assertTrue(f.pending.isEmpty());
	}

	@Test
	public void existingDoseVariantsAndRepeatedLayoutSlotsRemainOwnedByBankTags()
	{
		Fixture f = new Fixture();
		f.layout.setItemAtPos(101, 1);
		f.layout.setItemAtPos(101, 3);
		f.tags.includeInLayout(() -> true, f.rebuild);
		assertTrue(f.pending.isEmpty());
		verifyNoInteractions(f.tags.layouts);
		assertArrayEquals(new int[] { 500, 101, 600, 101 }, f.layout.getLayout());
	}

	@Test
	public void readonlyLayoutsAndChangedContextsAreNotModified()
	{
		Fixture f = new Fixture();
		when(f.plugin.getOptions()).thenReturn(0);
		f.tags.includeInLayout(() -> true, f.rebuild);
		assertTrue(f.pending.isEmpty());
		when(f.plugin.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
		AtomicBoolean current = new AtomicBoolean(true);
		f.tags.includeInLayout(current::get, f.rebuild);
		current.set(false);
		f.pending.remove(0).run();
		verifyNoInteractions(f.tags.layouts);
		f.tags.includeInLayout(() -> true, f.rebuild);
		when(f.base.views.searchView.bankTags.getActiveLayout()).thenReturn(new Layout("other"));
		f.pending.remove(0).run();
		verifyNoInteractions(f.tags.layouts);
	}

	@Test
	public void nativeLayoutIsNotOverdrawnByAppendedWidgets()
	{
		Fixture f = new Fixture();
		f.base.views.potionTags = f.tags;
		f.base.views.searchView.client = f.base.views.client;
		f.base.views.append();
		assertEquals(1, f.base.items.children.size());
		assertEquals(1, f.pending.size());
	}

	@Test
	public void addingTagsUsesThePublicServiceAndSupportsAllDoseTags()
	{
		Fixture f = new Fixture();
		f.tags.search.tags = mock(TagManager.class);
		f.tags.addTags(104, Arrays.asList(" supplies ", "raids*", "*", " "));
		verify(f.tags.search.tags).addTag(104, "supplies", false);
		verify(f.tags.search.tags).addTag(104, "raids", true);
		verifyNoMoreInteractions(f.tags.search.tags);
	}

	@Test
	public void fallbackTagMenuOnlySupplementsTheCaseCoreSkips()
	{
		Fixture f = new Fixture();
		f.tags.search.client = f.base.views.client;
		MenuEntry entry = f.base.menu(f.base.items.children.get(0), 0);
		when(entry.getOption()).thenReturn("Withdraw-All-but-1");
		var potion = f.base.views.stock.potions().get(0);
		f.tags.addMenu(entry, potion, () -> true, f.rebuild);
		verify(f.base.views.client, never()).createMenuEntry(anyInt());
		when(f.base.views.client.getItemContainer(InventoryID.BANK).contains(104)).thenReturn(true);
		when(f.base.views.client.getMenuEntries()).thenReturn(new MenuEntry[] { entry });
		MenuEntry added = mock(MenuEntry.class, RETURNS_SELF);
		when(f.base.views.client.createMenuEntry(-2)).thenReturn(added);
		f.tags.addMenu(entry, potion, () -> true, f.rebuild);
		verify(added).setOption("Add-tags (storage)");
		verify(added).setItemId(104);
		verifyNoInteractions(f.tags.layouts);
	}

	private static final class Fixture
	{
		final BankPotionViewsTest.Fixture base = new BankPotionViewsTest.Fixture();
		final BankPotionTags tags = new BankPotionTags();
		final BankTagsPlugin plugin = mock(BankTagsPlugin.class);
		final Layout layout = new Layout("supplies", new int[] { 500, -1, 600 });
		final List<Runnable> pending = new ArrayList<>();
		final Runnable rebuild = mock(Runnable.class);

		Fixture()
		{
			tags.search = base.views.searchView;
			tags.stock = base.views.stock;
			tags.settings = base.views.settings;
			when(base.views.configs.getRSProfileConfiguration("windowmarkers", "storedPotion.1000.tab")).thenReturn("0");
			tags.thread = mock(ClientThread.class);
			tags.layouts = mock(LayoutManager.class);
			when(tags.search.plugins.getPlugins()).thenReturn(Collections.singleton(plugin));
			when(tags.search.plugins.isPluginActive(plugin)).thenReturn(true);
			when(plugin.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
			when(tags.search.bankTags.getActiveTag()).thenReturn("supplies");
			when(tags.search.bankTags.getActiveBankTag()).thenReturn((BankTag) id -> id == 101);
			when(tags.search.bankTags.getActiveLayout()).thenReturn(layout);
			doAnswer(call -> { pending.add(call.getArgument(0)); return null; })
					.when(tags.thread).invokeLater(any(Runnable.class));
		}
	}
}
