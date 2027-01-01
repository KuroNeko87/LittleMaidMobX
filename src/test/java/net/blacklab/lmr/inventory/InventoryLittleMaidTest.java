package net.blacklab.lmr.inventory;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;

/** What a maid carries must be the same after saving and loading, whatever happened to the item's mod. */
class InventoryLittleMaidTest {

	@BeforeAll
	static void game() {
		Bootstrap.register();
	}

	private static NBTTagList save(InventoryLittleMaid inventory) {
		return inventory.writeToNBT(new NBTTagList());
	}

	private static InventoryLittleMaid load(NBTTagList list) {
		InventoryLittleMaid inventory = new InventoryLittleMaid(null);
		inventory.readFromNBT(list);
		return inventory;
	}

	private static NBTTagCompound item(int slot, String id) {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setByte("Slot", (byte) slot);
		tag.setString("id", id);
		tag.setByte("Count", (byte) 1);
		tag.setShort("Damage", (short) 7);
		return tag;
	}

	@Test
	void everySlotSurvives() {
		InventoryLittleMaid inventory = new InventoryLittleMaid(null);
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			inventory.setInventorySlotContents(slot, new ItemStack(Items.APPLE, slot + 1));
		}
		InventoryLittleMaid loaded = load(save(inventory));
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			assertEquals(slot + 1, loaded.getStackInSlot(slot).getCount(), "slot " + slot);
		}
	}

	@Test
	void everySlotCanBeEmptied() {
		InventoryLittleMaid inventory = new InventoryLittleMaid(null);
		for (int slot = 0; slot < inventory.getSizeInventory(); slot++) {
			inventory.setInventorySlotContents(slot, new ItemStack(Items.APPLE, slot + 1));
			assertEquals(slot + 1, inventory.removeStackFromSlot(slot).getCount(), "slot " + slot);
			assertTrue(inventory.getStackInSlot(slot).isEmpty(), "slot " + slot);
		}
	}

	@Test
	void anItemOfAMissingModIsKeptAsItWas() {
		NBTTagList list = new NBTTagList();
		NBTTagCompound missing = item(3, "gone:sword");
		NBTTagCompound extra = new NBTTagCompound();
		extra.setString("owner", "Mirei");
		missing.setTag("tag", extra);
		list.appendTag(missing);
		list.appendTag(item(4, "minecraft:apple"));
		NBTTagList again = save(load(save(load(list))));
		assertEquals(2, again.tagCount());
		assertEquals(missing, again.getCompoundTagAt(1));
	}

	@Test
	void anItemInAnImpossibleSlotGetsAnother() {
		NBTTagList list = new NBTTagList();
		list.appendTag(item(90, "minecraft:apple"));
		list.appendTag(item(0, "minecraft:bread"));
		InventoryLittleMaid inventory = load(list);
		assertEquals(2, save(inventory).tagCount());
	}

	@Test
	void theOrderOfTheSavedItemsDoesNotMatter() {
		NBTTagList list = new NBTTagList();
		for (int slot = 0; slot < 17; slot++) {
			list.appendTag(item(slot, "minecraft:apple"));
		}
		list.appendTag(item(200, "minecraft:coal"));
		list.appendTag(item(17, "minecraft:cooked_beef"));
		InventoryLittleMaid inventory = load(list);
		assertEquals(Items.COOKED_BEEF, inventory.getStackInSlot(17).getItem());
		assertEquals(Items.COAL, inventory.getStackInSlot(InventoryLittleMaid.handInventoryOffset).getItem());
	}

	@Test
	void aSlotThatDoesNotExistIsEmpty() {
		InventoryLittleMaid inventory = new InventoryLittleMaid(null);
		assertTrue(inventory.getStackInSlot(-1).isEmpty());
		assertTrue(inventory.getStackInSlot(inventory.getSizeInventory()).isEmpty());
		assertTrue(inventory.decrStackSize(-1, 1).isEmpty());
	}

	@Test
	void protectedSlotsOnlyTakeMoreOfTheSame() {
		InventoryLittleMaid inventory = new InventoryLittleMaid(null);
		inventory.setProtectedSlots(0b111);
		inventory.setInventorySlotContents(0, new ItemStack(Items.APPLE, 60));
		inventory.addItemStackToInventory(new ItemStack(Items.APPLE, 10));
		assertEquals(60, inventory.getStackInSlot(0).getCount());
		assertEquals(10, inventory.getStackInSlot(3).getCount());
		for (int slot = 4; slot < InventoryLittleMaid.maxInventorySize; slot++) {
			inventory.setInventorySlotContents(slot, new ItemStack(Items.STICK, 64));
		}
		assertEquals(-1, inventory.getFirstEmptyStack());
		ItemStack rest = new ItemStack(Items.APPLE, 62);
		inventory.addItemStackToInventory(rest);
		assertEquals(64, inventory.getStackInSlot(3).getCount());
		assertEquals(64, inventory.getStackInSlot(0).getCount());
		assertEquals(4, rest.getCount());
		assertTrue(inventory.getStackInSlot(1).isEmpty());
	}

	@Test
	void withEverythingProtectedThereIsNothingToStore() {
		InventoryLittleMaid inventory = new InventoryLittleMaid(null);
		inventory.setInventorySlotContents(17, new ItemStack(Items.APPLE));
		assertTrue(inventory.hasSomethingToStore());
		inventory.setProtectedSlots(-1);
		assertEquals(0x3ffff, inventory.getProtectedSlots());
		assertTrue(!inventory.hasSomethingToStore());
		// An item whose place is taken is never lost, even if only protected places are left.
		NBTTagList list = new NBTTagList();
		list.appendTag(item(0, "minecraft:apple"));
		list.appendTag(item(0, "minecraft:stick"));
		inventory.readFromNBT(list);
		assertEquals(Items.STICK, inventory.getStackInSlot(1).getItem());
	}
}
