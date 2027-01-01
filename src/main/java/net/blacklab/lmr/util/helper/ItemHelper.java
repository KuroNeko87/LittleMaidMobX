package net.blacklab.lmr.util.helper;

import net.blacklab.lmr.api.item.IItemSpecialSugar;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemBlock;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.FurnaceRecipes;
import net.minecraft.tileentity.TileEntityFurnace;
import net.minecraftforge.items.ItemHandlerHelper;

public class ItemHelper {
	public static boolean isSugar(Item item){
		if(item==null) return false;
		return item==Items.SUGAR || item instanceof IItemSpecialSugar;
	}

	public static boolean isHelmet(ItemStack stack) {
		return stack.getItem() instanceof ItemArmor && ((ItemArmor) stack.getItem()).armorType == EntityEquipmentSlot.HEAD;
	}

	/**
	 * Moves as much of the stack as fits: first onto stacks of exactly the same item, then into empty slots.
	 *
	 * @param stack is reduced by what was stored
	 * @return true if anything was stored
	 */
	public static boolean store(IInventory target, ItemStack stack) {
		int before = stack.getCount();
		for (int slot = 0; slot < target.getSizeInventory() && !stack.isEmpty(); slot++) {
			ItemStack there = target.getStackInSlot(slot);
			if (!there.isEmpty() && ItemHandlerHelper.canItemStacksStack(there, stack)) {
				int move = Math.min(stack.getCount(), Math.min(there.getMaxStackSize(), target.getInventoryStackLimit()) - there.getCount());
				if (move > 0) {
					there.grow(move);
					stack.shrink(move);
				}
			}
		}
		for (int slot = 0; slot < target.getSizeInventory() && !stack.isEmpty(); slot++) {
			if (target.getStackInSlot(slot).isEmpty() && target.isItemValidForSlot(slot, stack)) {
				target.setInventorySlotContents(slot, stack.splitStack(Math.min(stack.getMaxStackSize(), target.getInventoryStackLimit())));
			}
		}
		if (stack.getCount() == before) {
			return false;
		}
		target.markDirty();
		return true;
	}

	public static boolean hasSugar(EntityLittleMaid maid){
		boolean flag = false;
		for(ItemStack stack: maid.maidInventory.mainInventory){
			if(stack.isEmpty()) continue;
			if(isSugar(stack.getItem())){
				flag = false;
				break;
			}
		}
		return flag;
	}

	public static boolean isItemBurned(ItemStack pItemstack) {
		return (!pItemstack.isEmpty() &&
				TileEntityFurnace.getItemBurnTime(pItemstack) > 0);
	}

	public static boolean isItemSmelting(ItemStack pItemstack) {
		return (!pItemstack.isEmpty() && !FurnaceRecipes.instance().getSmeltingResult(pItemstack).isEmpty());
	}

	public static boolean isItemExplord(ItemStack pItemstack) {
		if (pItemstack.isEmpty())
			return false;
		Item li = pItemstack.getItem();
		return (li instanceof ItemBlock && Block.getBlockFromItem(li).getMaterial(Block.getBlockFromItem(li).getDefaultState()) == Material.TNT);
	}

	/** Is something of this kind in it? */
	public static boolean holds(IInventory chest, ItemStack stack) {
		for (int slot = 0; slot < chest.getSizeInventory(); slot++) {
			if (ItemStack.areItemsEqual(chest.getStackInSlot(slot), stack)) {
				return true;
			}
		}
		return false;
	}
}
