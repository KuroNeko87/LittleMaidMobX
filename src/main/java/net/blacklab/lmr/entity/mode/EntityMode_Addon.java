package net.blacklab.lmr.entity.mode;

import java.util.List;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.api.job.MaidJob;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.inventory.InventoryLittleMaid;
import net.blacklab.lmr.registry.Addons;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/** All jobs of other mods. */
public class EntityMode_Addon extends EntityModeBase {

	/** Far above the numbers of the jobs here and of old addons. */
	private static final int FIRST = 0x100000;

	private MaidJob current;

	public EntityMode_Addon(EntityLittleMaid maid) {
		super(maid);
	}

	/** After all other jobs, before the one without work. */
	@Override
	public int priority() {
		return 8900;
	}

	@Override
	public void addEntityMode(EntityAITasks move, EntityAITasks target) {
		List<MaidJob> jobs = Addons.jobs();
		for (int i = 0; i < jobs.size(); i++) {
			EntityAITasks[] tasks = {new EntityAITasks(owner.aiProfiler), new EntityAITasks(owner.aiProfiler)};
			move.taskEntries.forEach(entry -> tasks[0].addTask(entry.priority, entry.action));
			try {
				jobs.get(i).addTasks(owner, tasks[0]);
			} catch (RuntimeException | LinkageError e) {
				LittleMaidReengaged.LOGGER.error("Job {} of another mod failed", jobs.get(i).getName(), e);
			}
			owner.addMaidMode(tasks, jobs.get(i).getName().toString(), FIRST + i);
		}
	}

	private static MaidJob job(int mode) {
		int place = mode - FIRST;
		return place >= 0 && place < Addons.jobs().size() ? Addons.jobs().get(place) : null;
	}

	@Override
	protected boolean isTriggerItem(int mode, ItemStack stack) {
		MaidJob job = job(mode);
		return job != null && !stack.isEmpty() && job.isTool(stack);
	}

	@Override
	public boolean changeMode(EntityPlayer player) {
		ItemStack hand = owner.getHandSlotForModeChange();
		if (hand.isEmpty()) {
			return false;
		}
		for (MaidJob job : Addons.jobs()) {
			if (job.isAvailable(owner.world) && job.isTool(hand)) {
				owner.setMaidMode(job.getName().toString());
				return true;
			}
		}
		return false;
	}

	@Override
	public boolean setMode(int mode) {
		current = job(mode);
		if (current == null) {
			return false;
		}
		owner.setBloodsuck(false);
		return true;
	}

	@Override
	public int getNextEquipItem(int mode) {
		int hand = super.getNextEquipItem(mode);
		if (hand >= 0) {
			return hand;
		}
		for (int slot = 0; slot < InventoryLittleMaid.maxInventorySize; slot++) {
			if (isTriggerItem(mode, owner.maidInventory.getStackInSlot(slot))) {
				return slot;
			}
		}
		return -1;
	}

	@Override
	public boolean checkItemStack(ItemStack stack) {
		return current != null && !stack.isEmpty() && current.collects(stack);
	}
}
