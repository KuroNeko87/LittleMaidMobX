package net.blacklab.lmr.entity.mode;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.ai.EntityAILMBreed;
import net.blacklab.lmr.rules.Rule;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

/** With wheat or seeds in her hand she breeds animals, with whatever food she has for them. */
public class EntityMode_Breeder extends EntityModeBase {

	public static final int mmode_Breeder = 0x0025;

	public EntityMode_Breeder(EntityLittleMaid maid) {
		super(maid);
	}

	@Override
	public int priority() {
		return 6500;
	}

	@Override
	public void addEntityMode(EntityAITasks move, EntityAITasks target) {
		EntityAITasks[] tasks = {new EntityAITasks(owner.aiProfiler), new EntityAITasks(owner.aiProfiler)};
		// Everything she usually does, and the animals before walking about.
		move.taskEntries.forEach(entry -> tasks[0].addTask(entry.priority, entry.action));
		tasks[0].addTask(9, new EntityAILMBreed(owner));
		owner.addMaidMode(tasks, "Breeder", mmode_Breeder);
	}

	private static boolean isFeed(ItemStack stack) {
		Item item = stack.getItem();
		return item == Items.WHEAT || item == Items.WHEAT_SEEDS || item == Items.BEETROOT_SEEDS || item == Items.MELON_SEEDS || item == Items.PUMPKIN_SEEDS;
	}

	@Override
	protected boolean isTriggerItem(int mode, ItemStack stack) {
		return !stack.isEmpty() && isFeed(stack);
	}

	@Override
	public boolean changeMode(EntityPlayer player) {
		if (Rule.BREED.isOn(owner.world) && isTriggerItem(mmode_Breeder, owner.getHandSlotForModeChange())) {
			owner.setMaidMode("Breeder");
			return true;
		}
		return false;
	}

	@Override
	public boolean setMode(int mode) {
		if (mode == mmode_Breeder) {
			owner.setBloodsuck(false);
			return true;
		}
		return false;
	}

	@Override
	public int getNextEquipItem(int mode) {
		int hand = super.getNextEquipItem(mode);
		if (hand >= 0) {
			return hand;
		}
		for (int slot = 0; slot < owner.maidInventory.getSizeInventory(); slot++) {
			if (isTriggerItem(mode, owner.maidInventory.getStackInSlot(slot))) {
				return slot;
			}
		}
		return -1;
	}

	@Override
	public boolean checkItemStack(ItemStack stack) {
		return isFeed(stack);
	}
}
