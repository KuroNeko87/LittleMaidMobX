package net.blacklab.lmr.util.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;

/** Maids put items into chests with this. Nothing may change on the way. */
class ItemHelperTest {

	@BeforeAll
	static void game() {
		Bootstrap.register();
	}

	private static ItemStack named(int count, String name) {
		return new ItemStack(Items.APPLE, count).setStackDisplayName(name);
	}

	@Test
	void itemsWithOtherDataAreNotMerged() {
		InventoryBasic chest = new InventoryBasic("chest", false, 2);
		chest.setInventorySlotContents(0, new ItemStack(Items.APPLE, 10));
		ItemStack gift = named(5, "for you");
		assertTrue(ItemHelper.store(chest, gift));
		assertTrue(gift.isEmpty());
		assertEquals(10, chest.getStackInSlot(0).getCount());
		assertEquals("for you", chest.getStackInSlot(1).getDisplayName());
		assertEquals(5, chest.getStackInSlot(1).getCount());
	}

	@Test
	void theSameItemFillsUpItsStackFirst() {
		InventoryBasic chest = new InventoryBasic("chest", false, 2);
		chest.setInventorySlotContents(1, named(60, "for you"));
		assertTrue(ItemHelper.store(chest, named(10, "for you")));
		assertEquals(64, chest.getStackInSlot(1).getCount());
		assertEquals(6, chest.getStackInSlot(0).getCount());
	}

	@Test
	void whatDoesNotFitStaysWithHer() {
		InventoryBasic chest = new InventoryBasic("chest", false, 1);
		chest.setInventorySlotContents(0, new ItemStack(Items.APPLE, 60));
		ItemStack apples = new ItemStack(Items.APPLE, 10);
		assertTrue(ItemHelper.store(chest, apples));
		assertEquals(6, apples.getCount());
		assertFalse(ItemHelper.store(chest, apples));
		assertEquals(6, apples.getCount());
	}

	@Test
	void aChestThatRefusesAnItemDoesNotGetIt() {
		InventoryBasic chest = new InventoryBasic("chest", false, 1) {
			@Override
			public boolean isItemValidForSlot(int slot, ItemStack stack) {
				return false;
			}
		};
		ItemStack apples = new ItemStack(Items.APPLE, 10);
		assertFalse(ItemHelper.store(chest, apples));
		assertEquals(10, apples.getCount());
	}
}
