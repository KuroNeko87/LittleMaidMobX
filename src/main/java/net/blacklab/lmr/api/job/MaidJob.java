package net.blacklab.lmr.api.job;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * A job from another mod, for all maids together: keep nothing about a single maid in it. Her work is in the tasks.
 * The name players see is {@code littleMaidMob.mode.<name>} in the language files of your mod.
 */
public abstract class MaidJob {

	private final ResourceLocation name;

	protected MaidJob(ResourceLocation name) {
		this.name = name;
	}

	public final ResourceLocation getName() {
		return name;
	}

	/** In her hand it gives her this job. She also takes one from her inventory by herself. */
	public abstract boolean isTool(ItemStack stack);

	/**
	 * Called once for every maid. Everything she usually does is already there: following, collecting, opening doors. Put your
	 * task at 9, so that it comes before collecting and walking about, and after fleeing and swimming.
	 * It should do nothing unless {@code maid.mayWork()}.
	 */
	public abstract void addTasks(EntityLittleMaid maid, EntityAITasks tasks);

	/** Whether she picks it up from the ground. */
	public boolean collects(ItemStack stack) {
		return isTool(stack);
	}

	/** Whether maids can get this job at present, for example by a setting of your mod. */
	public boolean isAvailable(World world) {
		return true;
	}
}
