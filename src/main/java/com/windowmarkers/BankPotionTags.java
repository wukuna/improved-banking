package com.windowmarkers;

import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import javax.inject.Inject;
import javax.inject.Singleton;
import net.runelite.api.MenuAction;
import net.runelite.api.MenuEntry;
import net.runelite.api.gameval.InterfaceID;
import net.runelite.api.gameval.InventoryID;
import net.runelite.client.callback.ClientThread;
import net.runelite.client.game.chatbox.ChatboxPanelManager;
import net.runelite.client.plugins.banktags.BankTag;
import net.runelite.client.plugins.banktags.BankTagsPlugin;
import net.runelite.client.plugins.banktags.BankTagsService;
import net.runelite.client.plugins.banktags.tabs.Layout;
import net.runelite.client.plugins.banktags.tabs.LayoutManager;
import net.runelite.client.util.Text;

@Singleton
final class BankPotionTags
{
	@Inject
	BankSearchView search;
	@Inject
	BankPotionStock stock;
	@Inject
	ClientThread thread;
	@Inject
	LayoutManager layouts;
	@Inject
	ChatboxPanelManager chatbox;
	@Inject
	BankPotionSettings settings;
	private Layout queued;

	private boolean shouldAdd(BankTag tag, Layout layout, BankPotionStock.Potion potion)
	{
		return settings.bankTab(potion.enumId) >= 0 && matches(tag, potion) && !listed(layout, potion);
	}

	static boolean matches(BankTag tag, BankPotionStock.Potion potion)
	{
		return tag != null && potion.variants.stream().anyMatch(tag::contains);
	}

	static boolean listed(Layout layout, BankPotionStock.Potion potion)
	{
		return Arrays.stream(layout.getLayout()).anyMatch(potion.variants::contains);
	}

	static boolean editable(BankSearchView search)
	{
		return search.plugins.getPlugins().stream().anyMatch(plugin -> plugin instanceof BankTagsPlugin
				&& search.plugins.isPluginActive(plugin)
				&& (((BankTagsPlugin) plugin).getOptions() & BankTagsService.OPTION_ALLOW_MODIFICATIONS) != 0);
	}

	void includeInLayout(BooleanSupplier current, Runnable rebuild)
	{
		Layout layout = search.bankTags.getActiveLayout();
		BankTag tag = search.bankTags.getActiveBankTag();
		if (layout == null || queued == layout || !editable(search)
				|| stock.potions().stream().noneMatch(p -> shouldAdd(tag, layout, p)))
			return;
		queued = layout;
		thread.invokeLater(() ->
		{
			if (queued == layout)
				queued = null;
			if (!current.getAsBoolean() || search.bankTags.getActiveLayout() != layout
					|| search.bankTags.getActiveBankTag() != tag || !editable(search))
				return;
			boolean modified = false;
			for (BankPotionStock.Potion potion : stock.potions())
			{
				if (shouldAdd(tag, layout, potion))
				{
					int[] slots = layout.getLayout();
					int end = slots.length;
					while (end > 0 && slots[end - 1] < 0)
						end--;
					layout.addItemAfter(potion.itemId, end);
					modified = true;
				}
			}
			if (modified)
			{
				layouts.saveLayout(layout);
				rebuild.run();
			}
		});
	}

	void addMenu(MenuEntry entry, BankPotionStock.Potion potion, BooleanSupplier current, Runnable rebuild)
	{
		if (!search.available() || !"Withdraw-All-but-1".equals(entry.getOption()))
			return;
		// Core Edit-tags already handles storage-only items. It skips a storage
		// icon when the same item also exists in the real bank container.
		var bank = search.client.getItemContainer(net.runelite.api.gameval.InventoryID.BANK);
		if (bank == null || !bank.contains(potion.itemId))
			return;
		for (MenuEntry existing : search.client.getMenuEntries())
			if ("Add-tags (storage)".equals(existing.getOption()) && existing.getParam0() == entry.getParam0()
					&& existing.getParam1() == entry.getParam1())
				return;
		search.client.createMenuEntry(-2).setOption("Add-tags (storage)").setTarget(entry.getTarget())
				.setType(MenuAction.RUNELITE).setParam0(entry.getParam0()).setParam1(entry.getParam1())
				.setItemId(potion.itemId).onClick(clicked ->
				{
					if (!current.getAsBoolean() || !search.available())
						return;
					chatbox.openTextInput("Add potion tags (comma-separated; * for all doses)")
							.addCharValidator(c -> c != '<' && c != '>' && c != ':' && c != '/')
							.onDone((Consumer<String>) value -> thread.invokeLater(() ->
							{
								if (!current.getAsBoolean() || !search.available() || value == null)
									return;
								addTags(potion.itemId, Text.fromCSV(value.toLowerCase(Locale.ROOT)));
								rebuild.run();
							})).build();
				});
	}

	void repairRemovalMenus(MenuEntry[] entries, BooleanSupplier current, Runnable rebuild)
	{
		Layout layout = search.bankTags.getActiveLayout();
		var items = search.client.getWidget(InterfaceID.Bankmain.ITEMS);
		var bank = search.client.getItemContainer(InventoryID.BANK);
		if (layout == null || items == null || items.isHidden() || bank == null || !editable(search))
			return;
		String tag = search.bankTags.getActiveTag();
		var viewCurrent = search.unchangedContext();
		for (MenuEntry entry : entries)
		{
			if (entry.getParam1() != InterfaceID.Bankmain.ITEMS
					|| entry.getType() != MenuAction.RUNELITE && entry.getType() != MenuAction.RUNELITE_LOW_PRIORITY
					|| !"Remove-layout".equals(entry.getOption()) && !"Remove-tag".equals(entry.getOption())
							&& !("Remove-tag (" + tag + ")").equals(entry.getOption()))
				continue;
			int slot = entry.getParam0();
			int savedItem = layout.getItemAtPos(slot);
			var widget = items.getChild(slot);
			if (widget == null || widget.isSelfHidden() || widget.getItemQuantity() <= 0
					|| bank.count(widget.getItemId()) > 0)
				continue;
			var potion = stock.potions().stream().filter(p -> p.itemId == widget.getItemId()
					&& p.variants.contains(savedItem)).findFirst().orElse(null);
			if (potion == null)
				continue;
			boolean removeSlot = "Remove-layout".equals(entry.getOption()) || layout.count(savedItem) > 1;
			if (removeSlot)
				entry.setOption("Remove-layout");
			entry.onClick(clicked ->
			{
				if (!current.getAsBoolean() || !viewCurrent.getAsBoolean() || !editable(search)
						|| search.bankTags.getActiveLayout() != layout || layout.getItemAtPos(slot) != savedItem
						|| search.client.getWidget(InterfaceID.Bankmain.ITEMS) != items || items.getChild(slot) != widget)
					return;
				if (removeSlot)
					layout.removeItemAtPos(slot);
				else
					for (int id : potion.variants)
					{
						layout.removeItem(id);
						search.tags.removeTag(id, tag);
					}
				layouts.saveLayout(layout);
				rebuild.run();
			});
		}
	}

	void addTags(int itemId, List<String> names)
	{
		for (String name : names)
		{
			String tag = name.trim();
			boolean variation = tag.endsWith("*");
			if (variation)
				tag = tag.substring(0, tag.length() - 1).trim();
			if (!tag.isEmpty())
				search.tags.addTag(itemId, tag, variation);
		}
	}
}
