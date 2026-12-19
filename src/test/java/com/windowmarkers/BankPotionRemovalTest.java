package com.windowmarkers;

import java.util.Collections;
import java.util.function.Consumer;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.events.MenuEntryAdded;
import net.runelite.api.events.MenuOpened;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.eventbus.EventBus;
import net.runelite.client.game.ItemManager;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.TagManager;
import net.runelite.client.plugins.banktags.tabs.Layout;
import net.runelite.client.plugins.banktags.tabs.LayoutManager;
import net.runelite.client.plugins.banktags.tabs.TabInterface;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BankPotionRemovalTest
{
	@Test
	public void oldLayoutWithNoTagsCanRemoveADifferentDisplayedDose() throws Exception
	{
		Fixture f = new Fixture();
		Consumer<MenuEntry> original = f.callback;
		original.accept(f.remove);
		assertEquals(101, f.layout.getItemAtPos(1));
		clearInvocations(f.tags.layouts, f.tags.search.tags);
		f.openMenu();
		assertNotSame(original, f.callback);
		f.callback.accept(f.remove);
		assertArrayEquals(new int[] { 500, -1, 600 }, f.layout.getLayout());
		verify(f.tags.layouts).saveLayout(f.layout);
		verify(f.rebuild).run();
	}

	@Test
	public void removingOneDuplicateKeepsOtherPositionsEvenAfterCoreRemapsTheClick() throws Exception
	{
		Fixture f = new Fixture();
		f.layout.setItemAtPos(101, 3);
		f.openMenu();
		verify(f.remove).setOption("Remove-layout");
		when(f.remove.getParam0()).thenReturn(15);
		when(f.remove.getParam1()).thenReturn(InterfaceID.Bankmain.POTIONSTORE_ITEMS);
		f.callback.accept(f.remove);
		assertArrayEquals(new int[] { 500, -1, 600, 101 }, f.layout.getLayout());
		verifyNoInteractions(f.tags.search.tags);
	}

	@Test
	public void nativeRemoveLayoutDoesNotNeedAnExplicitMenuItemId() throws Exception
	{
		Fixture f = new Fixture();
		when(f.remove.getOption()).thenReturn("Remove-layout");
		when(f.remove.getItemId()).thenReturn(-1);
		f.openMenu();
		f.callback.accept(f.remove);
		assertEquals(-1, f.layout.getItemAtPos(1));
		verifyNoInteractions(f.tags.search.tags);
	}

	@Test
	public void removingTheTagClearsItsDoseTagsSoThePotionIsNotAddedBack() throws Exception
	{
		Fixture f = new Fixture();
		var members = new java.util.HashSet<>(java.util.Arrays.asList(101, 103));
		when(f.tags.search.bankTags.getActiveBankTag()).thenReturn(members::contains);
		doAnswer(call -> members.remove(call.getArgument(0))).when(f.tags.search.tags)
				.removeTag(anyInt(), eq("supplies"));
		f.layout.setItemAtPos(103, 3);
		f.openMenu();
		f.callback.accept(f.remove);
		assertArrayEquals(new int[] { 500, -1, 600, -1 }, f.layout.getLayout());
		assertTrue(members.isEmpty());
		f.tags.includeInLayout(() -> true, f.rebuild);
		verifyNoInteractions(f.tags.thread);
		for (int id = 101; id <= 104; id++)
			verify(f.tags.search.tags).removeTag(id, "supplies");
		verifyNoMoreInteractions(f.tags.search.tags);
	}

	@Test
	public void realBankItemsAndReadOnlyLayoutsKeepTheirOwnHandlers() throws Exception
	{
		Fixture f = new Fixture();
		Consumer<MenuEntry> original = f.callback;
		when(f.base.views.client.getItemContainer(InventoryID.BANK).count(104)).thenReturn(2);
		f.openMenu();
		assertSame(original, f.callback);
		when(f.base.views.client.getItemContainer(InventoryID.BANK).count(104)).thenReturn(0);
		when(f.plugin.getOptions()).thenReturn(0);
		f.openMenu();
		assertSame(original, f.callback);
		when(f.plugin.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
		when(f.tags.search.bankTags.getActiveLayout()).thenReturn(null);
		f.openMenu();
		assertSame(original, f.callback);
	}

	@Test
	public void staleMenusCannotEditAnotherProfileTabOrChangedSlot() throws Exception
	{
		for (int change = 0; change < 4; change++)
		{
			Fixture f = new Fixture();
			f.openMenu();
			if (change == 0)
				when(f.base.views.configs.getRSProfileKey()).thenReturn("other");
			else if (change == 1)
				when(f.tags.search.bankTags.getActiveLayout()).thenReturn(new Layout("other"));
			else if (change == 2)
				f.layout.setItemAtPos(999, 1);
			else
				when(f.plugin.getOptions()).thenReturn(0);
			f.callback.accept(f.remove);
			verifyNoInteractions(f.tags.layouts, f.tags.search.tags, f.rebuild);
		}
	}

	private static void field(Object target, Class<?> type, String name, Object value) throws Exception
	{
		var field = type.getDeclaredField(name);
		field.setAccessible(true);
		field.set(target, value);
	}

	private static final class Fixture
	{
		final BankPotionViewsTest.Fixture base = new BankPotionViewsTest.Fixture();
		final BankPotionTags tags = new BankPotionTags();
		final BankTagsPlugin plugin = mock(BankTagsPlugin.class);
		final Layout layout = new Layout("supplies", new int[] { 500, 101, 600 });
		final MenuEntry remove = mock(MenuEntry.class, RETURNS_SELF);
		final Runnable rebuild = mock(Runnable.class);
		final EventBus bus = new EventBus();
		Consumer<MenuEntry> callback;

		Fixture() throws Exception
		{
			tags.search = base.views.searchView;
			tags.search.client = base.views.client;
			tags.search.tags = mock(TagManager.class);
			tags.stock = base.views.stock;
			tags.settings = base.views.settings;
			tags.layouts = mock(LayoutManager.class);
			tags.thread = mock(net.runelite.client.callback.ClientThread.class);
			when(tags.search.plugins.getPlugins()).thenReturn(Collections.singleton(plugin));
			when(tags.search.plugins.isPluginActive(plugin)).thenReturn(true);
			when(plugin.getOptions()).thenReturn(BankTagsService.OPTION_ALLOW_MODIFICATIONS);
			when(tags.search.bankTags.getActiveTag()).thenReturn("supplies");
			when(tags.search.bankTags.getActiveBankTag()).thenReturn(id -> false);
			when(tags.search.bankTags.getActiveLayout()).thenReturn(layout);
			when(base.views.client.getGameState()).thenReturn(net.runelite.api.GameState.LOGGED_IN);
			when(base.views.client.getWidget(InterfaceID.Bankmain.UNIVERSE))
					.thenReturn(mock(net.runelite.api.widgets.Widget.class));
			var potion = base.items.widget.createChild(-1, net.runelite.api.widgets.WidgetType.GRAPHIC);
			potion.setItemId(104);
			potion.setItemQuantity(20);
			var core = mock(TabInterface.class, CALLS_REAL_METHODS);
			var items = mock(ItemManager.class);
			when(items.canonicalize(anyInt())).thenAnswer(call -> call.getArgument(0));
			field(core, TabInterface.class, "client", base.views.client);
			field(core, TabInterface.class, "tagManager", tags.search.tags);
			field(core, TabInterface.class, "itemManager", items);
			field(core, TabInterface.class, "layoutManager", tags.layouts);
			field(core, TabInterface.class, "bankSearch", mock(net.runelite.client.plugins.bank.BankSearch.class));
			field(core, TabInterface.class, "activeLayout", layout);
			field(core, TabInterface.class, "activeTag", "supplies");
			field(core, TabInterface.class, "activeOptions", BankTagsService.OPTION_ALLOW_MODIFICATIONS);
			when(base.views.client.createMenuEntry(-2)).thenReturn(mock(MenuEntry.class, RETURNS_SELF));
			when(base.views.client.createMenuEntry(-1)).thenReturn(remove);
			doAnswer(call -> { callback = call.getArgument(0); return remove; }).when(remove).onClick(any());
			MenuEntry withdrawal = base.menu(base.items.children.get(1), 1);
			when(withdrawal.getOption()).thenReturn("Withdraw-All-but-1");
			bus.register(core);
			bus.post(new MenuEntryAdded(withdrawal));
			bus.unregister(core);
			assertNotNull(callback);
			when(remove.getType()).thenReturn(MenuAction.RUNELITE);
			when(remove.getOption()).thenReturn("Remove-tag (supplies)");
			when(remove.getParam0()).thenReturn(1);
			when(remove.getParam1()).thenReturn(InterfaceID.Bankmain.ITEMS);
			when(remove.getItemId()).thenReturn(104);
			clearInvocations(tags.layouts, tags.search.tags);
			base.views.potionTags = tags;
			field(base.views, BankPotionViews.class, "active", true);
			field(base.views, BankPotionViews.class, "changed", rebuild);
			bus.register(base.views);
		}

		void openMenu()
		{
			MenuOpened event = new MenuOpened();
			event.setMenuEntries(new MenuEntry[] { remove });
			bus.post(event);
		}
	}
}
