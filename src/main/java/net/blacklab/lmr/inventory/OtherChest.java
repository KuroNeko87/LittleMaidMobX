package net.blacklab.lmr.inventory;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

import net.blacklab.lmr.rules.Rule;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.ItemStack;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.tileentity.TileEntityChest;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;
import net.minecraftforge.items.ItemHandlerHelper;

/**
 * Where a maid stores things: chests, and with {@link Rule#OTHER_CHESTS} the blocks of other mods named in the settings. Only
 * named ones, because many machines look like a chest to her. An instance is a block without an inventory of the usual
 * kind, such as a drawer: it only gets more of what it already holds.
 */
public final class OtherChest extends InventoryBasic {

	public static final String DEFAULT_BLOCKS = "ironchest:iron_chest, storagedrawers:basicdrawers, storagedrawers:customdrawers";

	/** "mod:block", or "mod:*" for all of a mod. */
	private static final Set<String> BLOCKS = new HashSet<>();

	public final TileEntity tile;
	private final IItemHandler items;

	private OtherChest(TileEntity tile, IItemHandler items) {
		super("", false, 0);
		this.tile = tile;
		this.items = items;
	}

	public static void setBlocks(String names) {
		BLOCKS.clear();
		for (String name : names.split("[,;\\s]+")) {
			if (!name.isEmpty()) {
				BLOCKS.add(name.toLowerCase(Locale.ROOT));
			}
		}
	}

	/** Null if nothing may be stored there. */
	public static IInventory of(TileEntity tile) {
		if (tile instanceof TileEntityChest) {
			return isOneForEachPlayer(tile) ? null : (TileEntityChest) tile;
		}
		if (tile == null || BLOCKS.isEmpty() || !Rule.OTHER_CHESTS.isOn()) {
			return null;
		}
		ResourceLocation name = tile.getBlockType().getRegistryName();
		if (name == null || !BLOCKS.contains(name.toString()) && !BLOCKS.contains(name.getNamespace() + ":*")) {
			return null;
		}
		if (tile instanceof IInventory) {
			return (IInventory) tile;
		}
		IItemHandler items = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
		return items == null ? null : new OtherChest(tile, items);
	}

	public static TileEntity tileOf(IInventory chest) {
		return chest instanceof OtherChest ? ((OtherChest) chest).tile : chest instanceof TileEntity ? (TileEntity) chest : null;
	}

	/** In a chest of the mod Lootr every player finds his own things. What a maid puts into it, nobody would ever see again. */
	private static boolean isOneForEachPlayer(TileEntity tile) {
		return tile.getClass().getName().startsWith("noobanidus.mods.lootr.");
	}

	/** @param stack is reduced by what was stored */
	public boolean store(ItemStack stack) {
		int before = stack.getCount();
		for (int slot = 0; slot < items.getSlots() && !stack.isEmpty(); slot++) {
			if (ItemHandlerHelper.canItemStacksStack(items.getStackInSlot(slot), stack)) {
				stack.setCount(items.insertItem(slot, stack.copy(), false).getCount());
			}
		}
		return stack.getCount() < before;
	}

	// ------------------------------------------------------------------ for looking only

	@Override
	public int getSizeInventory() {
		return items == null ? 0 : items.getSlots();
	}

	@Override
	public ItemStack getStackInSlot(int slot) {
		return items.getStackInSlot(slot);
	}

	@Override
	public void setInventorySlotContents(int slot, ItemStack stack) {
		throw new UnsupportedOperationException();
	}

	@Override
	public void openInventory(EntityPlayer player) {}

	@Override
	public void closeInventory(EntityPlayer player) {}

	@Override
	public boolean equals(Object other) {
		return other instanceof OtherChest && ((OtherChest) other).tile == tile;
	}

	@Override
	public int hashCode() {
		return System.identityHashCode(tile);
	}
}
