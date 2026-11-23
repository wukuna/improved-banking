package com.windowmarkers;

import java.util.*;
import net.runelite.api.*;
import net.runelite.api.gameval.InventoryID;
import net.runelite.api.gameval.VarbitID;
import net.runelite.client.game.*;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class BankEquipmentDetailsTest
{
	@Test
	public void speedFollowsRapidCastingAndWeaponEffects()
	{
		assertEquals(3, BankEquipmentDetails.adjustedSpeed(4, "Magic shortbow", "Rapid", 1, 0));
		assertEquals(4, BankEquipmentDetails.adjustedSpeed(4, "Magic shortbow", "Accurate", 0, 0));
		assertEquals(5, BankEquipmentDetails.adjustedSpeed(4, "Ancient staff", "Casting", 4, 1));
		assertEquals(4, BankEquipmentDetails.adjustedSpeed(5, "Harmonised nightmare staff", "Casting", 4, 0));
		assertEquals(5, BankEquipmentDetails.adjustedSpeed(5, "Harmonised nightmare staff", "Casting", 4, 1));
		assertEquals(6, BankEquipmentDetails.adjustedSpeed(6, "Twinflame staff", "Casting", 4, 0));
		assertEquals(3, BankEquipmentDetails.adjustedSpeed(6, "Obligator", "Aggressive", 2, 0));
		assertEquals(6, BankEquipmentDetails.adjustedSpeed(6, "Obligator", "Accurate", 0, 0));
		assertEquals(0, BankEquipmentDetails.adjustedSpeed(4, "Bow", null, 0, 0));
		assertEquals(0, BankEquipmentDetails.adjustedSpeed(0, "Unknown", "Rapid", 1, 0));
	}

	@Test
	public void capturesCurrentGameSetAndStyleWithoutOpeningNativeStats()
	{
		Client client = mock(Client.class);
		ItemManager manager = mock(ItemManager.class);
		ItemContainer worn = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.WORN)).thenReturn(worn);
		when(worn.getItems()).thenReturn(new Item[] { null, null, null, new Item(123, 1) });
		ItemComposition definition = mock(ItemComposition.class);
		when(definition.getName()).thenReturn("Magic shortbow");
		when(manager.getItemComposition(123)).thenReturn(definition);
		when(manager.getItemStats(123))
				.thenReturn(new ItemStats(true, 1, 0, ItemEquipmentStats.builder().aspeed(4).build()));
		EnumComposition categories = mock(EnumComposition.class), styles = mock(EnumComposition.class),
				sets = mock(EnumComposition.class);
		when(client.getEnum(EnumID.WEAPON_STYLES)).thenReturn(categories);
		when(categories.getIntValue(anyInt())).thenReturn(987);
		when(client.getEnum(987)).thenReturn(styles);
		when(styles.getIntVals()).thenReturn(new int[] { 100, 101 });
		StructComposition rapid = mock(StructComposition.class);
		when(client.getStructComposition(101)).thenReturn(rapid);
		when(rapid.getStringValue(ParamID.ATTACK_STYLE_NAME)).thenReturn("Ranging");
		when(client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY)).thenReturn(3);
		when(client.getVarpValue(VarPlayer.ATTACK_STYLE)).thenReturn(1);
		when(client.getEnum(3047)).thenReturn(sets);
		when(client.getVarbitValue(VarbitID.WORN_ITEMS_SET_TEXT)).thenReturn(3);
		when(sets.getStringValue(3)).thenReturn("<col=ffffff>Current set</col><br>Its active effect.");
		BankEquipmentDetails data = BankEquipmentDetails.capture(client, manager);
		assertEquals(3, data.speed);
		assertEquals(4, data.baseSpeed);
		assertEquals("Rapid", data.style);
		assertTrue(data.effects.contains("Current set Its active effect."));
		when(client.getVarbitValue(VarbitID.WORN_ITEMS_SET_TEXT)).thenReturn(0);
		assertFalse(BankEquipmentDetails.capture(client, manager).effects.stream().anyMatch(effect -> effect.contains("Current set")));
		verify(client, never()).runScript(any(Object[].class));
		verify(client, never()).openInterface(anyInt(), anyInt(), anyInt());
	}

	@Test
	public void targetBonusesRemainConditionalAndFollowCurrentEquipment()
	{
		Set<String> gear = new HashSet<>(Arrays.asList("salve amulet(ei)", "slayer helmet (i)", "dragon hunter lance"));
		String effects = String.join(" ", BankEquipmentDetails.targetEffects(gear));
		assertTrue(effects.contains("assigned Slayer targets"));
		assertTrue(effects.contains("Does not stack"));
		assertTrue(effects.contains("draconic targets"));
		assertTrue(BankEquipmentDetails.targetEffects(Collections.emptySet()).isEmpty());
	}


	@Test
	public void runeCrossbowSpeedFollowsCombatOptions()
	{
		assertRangedSpeed("Rune crossbow", 5, 6, 0, "Accurate", 6);
		assertRangedSpeed("Rune crossbow", 5, 6, 1, "Rapid", 5);
		assertRangedSpeed("Rune crossbow", 5, 6, 3, "Longrange", 6);
	}

	@Test
	public void rapidAppliesToBowsThrownWeaponsAndChinchompas()
	{
		assertRangedSpeed("Magic shortbow", 3, 4, 1, "Rapid", 3);
		assertRangedSpeed("Rune dart", 19, 3, 1, "Rapid", 2);
		assertRangedSpeed("Red chinchompa", 7, 4, 1, "Rapid", 3);
	}

	@Test
	public void salamanderRangingIsNotRapid()
	{
		assertRangedSpeed("Red salamander", 6, 4, 1, "Ranging", 4);
		assertRangedSpeed("Tecu salamander", 31, 5, 1, "Ranging", 5);
	}

	private static void assertRangedSpeed(String weapon, int category, int base, int selection,
			String expectedStyle, int expectedSpeed)
	{
		Client client = mock(Client.class);
		ItemManager manager = mock(ItemManager.class);
		ItemContainer worn = mock(ItemContainer.class);
		when(client.getItemContainer(InventoryID.WORN)).thenReturn(worn);
		when(worn.getItems()).thenReturn(new Item[] {null, null, null, new Item(9185, 1)});
		ItemComposition definition = mock(ItemComposition.class);
		when(definition.getName()).thenReturn(weapon);
		when(manager.getItemComposition(9185)).thenReturn(definition);
		when(manager.getItemStats(9185))
				.thenReturn(new ItemStats(true, 1, 0, ItemEquipmentStats.builder().aspeed(base).build()));
		when(client.getVarbitValue(VarbitID.COMBAT_WEAPON_CATEGORY)).thenReturn(category);
		when(client.getVarpValue(VarPlayer.ATTACK_STYLE)).thenReturn(selection);
		EnumComposition categories = mock(EnumComposition.class), styles = mock(EnumComposition.class);
		when(client.getEnum(EnumID.WEAPON_STYLES)).thenReturn(categories);
		when(categories.getIntValue(category)).thenReturn(987);
		when(client.getEnum(987)).thenReturn(styles);
		when(styles.getIntVals()).thenReturn(category == 6 || category == 31
				? new int[] {3723, 3726, 3728, 3721, 3721, 3721}
				: new int[] {3726, 3726, 3721, 3727, 3721, 3721});
		StructComposition ranging = mock(StructComposition.class), longrange = mock(StructComposition.class);
		when(client.getStructComposition(3726)).thenReturn(ranging);
		when(ranging.getStringValue(ParamID.ATTACK_STYLE_NAME)).thenReturn("Ranging");
		when(client.getStructComposition(3727)).thenReturn(longrange);
		when(longrange.getStringValue(ParamID.ATTACK_STYLE_NAME)).thenReturn("Longrange");
		BankEquipmentDetails data = BankEquipmentDetails.capture(client, manager);
		assertEquals(weapon, expectedStyle, data.style);
		assertEquals(weapon, expectedSpeed, data.speed);
		assertEquals(weapon, base, data.baseSpeed);
	}

}
