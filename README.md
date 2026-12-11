# Improved Banking

Find bank items by name, category or activity. Preview gear and inventory setups, save your own views, and organize items with named, colored groups. Adjust the bank layout, move its controls and capture full-tab screenshots.

**Beta:** categories and activity setups are still being refined. The Wiki-based catalogue is bundled with the plugin and updated through plugin releases; it is not fetched live while you play.

![Barrows activity view with equipment, inventory and suggested runes](docs/media/barrows-activity-view.png)

An example Barrows view. Equipment and inventory sections retain item quantities and distinguish missing items from owned alternatives.

To hide the sidebar icon while keeping the plugin running, enable **Hide side panel** in RuneLite’s regular plugin settings. Turn it off there to restore the panel.

## Side panel

Use **View, Presets, Potions, Markers and Tools** for focused controls. Bank controls apply immediately under **View**. Browse activities and restore hidden sections under **Presets**, and choose stored potions under **Potions**. The worn-equipment hover preview groups attack speed, set effects and additional bonuses beneath gear stats. Overlay colors use RuneLite's background by default, with optional custom background, text and accent colors.

## What you can do

- **Find items:** search categories, activities, item uses and saved groups. Optionally add those matches to the bank’s native search.
- **Plan an activity:** open equipment and inventory views with guide context and owned alternatives.
- **Save a personal view:** copy a preset, edit its items and groups, and drag its displayed items into place, including spare space on the right. Right-click a moved item to return it to its preset position. Your stored bank order stays unchanged.
- **Mark and label groups:** link markers to items or draw an area, then customize borders, backgrounds and labels.
- **Customize the bank:** drag to move and resize it, adjust column spacing, and Alt-drag compact controls into the side or bottom racks. Optional switches use compact search in the regular bank or restore the original worn-equipment button position.
- **Organize stored potions:** reorder potion-storage rows, use stored potions in presets, and choose which potion types appear in normal bank tabs and searches. Arrange added potions among bank items; a chest beside the favorite heart marks those added to the bank window.
- **Capture a bank view:** save the complete current tab or search results with item icons, quantities and a legend.
- **Explore optional GE tools:** search categories and activities, with supported guide tiers, prices, owned-item and requirement information.

## Getting started

1. Install **Improved Banking** from RuneLite’s Plugin Hub.
2. Enable the built-in **Bank Tags** plugin before using preset views. **Bank Tag Layouts** is optional.
3. Open your bank and the chest Improved Banking sidebar icon.
4. In **Legend**, search an activity or category and choose **Show in bank**. **Add to Legend** saves its group; **Clear bank filter** returns to ordinary bank contents.
5. Use **Legend → Saved views → Save as custom view** to make an editable copy. Commit editor changes with **Save changes**.

Use **Custom** to create groups and markers. **Tools** contains bank sizing, screenshots and marker layouts. The camera button beside the bank’s X also saves a bank capture.

## Move the bank with an anchor

With **Customize bank view** enabled, the bank can join Interface Layout's built-in **Anchors** feature when available. Enable **Edit anchors** in Interface Layout and attach the bank using the configured RuneLite drag hotkey. It follows the anchor while open and retains the assignment when closed. Drag it outside the anchors to return to independent placement. Moving the bank and scrolling its item list are separate controls.

## Controls and saving

**Alt-drag** moves bank buttons when **Customize bank view** is enabled. **Tools → Reset bank buttons** restores their default arrangement. Ctrl+Alt remains available for RuneLite’s overlay controls.

Enable **Customize bank view** in the plugin’s **Bank layout** settings, then drag the bank title to move the window or its lower-right grip to resize it. Columns fit the available width automatically; item icons keep their normal size. These controls work in resizable game modes and save separately for each profile. **Tools → Customize bank view → Reset bank window position** returns the window to its native position while keeping your chosen size.

Customizing the bank moves native controls into the scrollbar area; use the mouse wheel over items to scroll. Alt-drag controls along the right, left or bottom strip. Vertical strips allow up/down sliding; horizontal strips allow left/right sliding. Buttons stay centered on that axis and retain your chosen gaps when space permits. Overlapping drops resolve in order. **Share bank tag strip** places scrollable tags above a divider and bank controls below it. Shrinking the bank moves buttons along their strip, then fits overflow into the nearest available strip in order. Expanding restores preferred strip positions; the temporary fit does not overwrite them. **Preview worn equipment** is a separate option that adds a gear-and-bonuses card when hovering the worn-equipment button; clicking still opens the native equipment screen. Under **View → Worn equipment → Preview size (%)** in the sidebar, scale the whole preview from **50–200%**. The default remains **100%**; the preview shrinks to fit the game canvas when necessary. RuneLite’s plugin settings also expose this as **Bank layout → Worn equipment preview size (%)**.

Drag the left-strip divider directly to give Bank Tags more space. Its highest position is the original halfway split. Its lower limit reserves room for every button below it, including gaps you have left between buttons. The divider position is saved with your button arrangement; a smaller bank temporarily limits it without losing the saved position. Turn off **Adjustable Bank Tags divider** to remove its bar and drag handle while retaining the saved split. The remaining side borders match the right rack.

Markers and custom views are stored separately by character and RuneLite profile. Preset item positions belong to the displayed view; they do not move the real bank contents. Items that no longer fit after shrinking the bank move below the preset and return to their preferred positions when expanded. **Return to preset position** restores one moved item to its generated slot, swapping an occupying item into the vacated position. Marker Undo/Redo is session history, while saved groups and views persist.

Bank screenshots are saved locally under RuneLite’s `screenshots/<character>/bank-markers` folder. They are not automatically uploaded.

## Compatibility

Bank Tags is required for preset views. Bank Tag Layouts can remain enabled; its layouts and Improved Banking’s view positions are separate.

Use **Tools → Stored potions** in the sidebar to choose bank tabs and search visibility per potion. You can also right-click a potion in storage and select **Add potion to bank window**. Potion Storage retains control of normal bank entries while enabled; Potion Storage Customizer retains control of storage-row ordering. Disable the corresponding plugin to use Improved Banking's version of that feature.

Stored potions also appear in matching **Bank Tags** tabs. Right-click a drawn potion and choose **Edit-tags**; if the same potion also exists in the regular bank, **Add-tags (storage)** supplies the missing tagging action. Use comma-separated names and append `*` for all-dose variation tags. Dragging a drawn potion onto a tag tab uses Bank Tags' normal tagging behavior. Saved tag layouts retain their positions and native potion controls; newly tagged storage potions join after the existing items. Withdrawals still follow the selected storage dose and quantity.

**Flexible Bank** and **Bank Screenshot** are declared conflicts because their features overlap the integrated bank layout and capture controls. Existing settings are retained. Inventory Setups remains a separate personal-setup workflow.

Category membership is organizational information, not a guarantee of a complete or best-in-slot setup. Junk and sell-candidate review covers documented items and explains their uses; the plugin does not automatically sell, discard, equip or withdraw items.

## Detailed guide and support

See the [full guide](docs/guide.md) for search syntax, activity setups, custom views, marker controls, saving and compatibility.

[Report an issue or suggest a feature](https://github.com/wukuna/improved-banking/issues). Include the item/activity or affected bank control, other bank plugins and a screenshot when useful.

## License and attribution

Original Java code uses [BSD 2-Clause](LICENSE). Adapted Flexible Bank code retains its license and credit. Bundled Wiki-derived data uses **CC BY-NC-SA 3.0**; see [Wiki attribution](src/main/resources/com/windowmarkers/WIKI_DATA_ATTRIBUTION.md). Resource-pack artwork is not redistributed. Additional credits are retained in the [full guide](docs/guide.md#inspiration-and-recipe).
