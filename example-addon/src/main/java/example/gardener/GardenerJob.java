package example.gardener;

import net.blacklab.lmr.api.job.MaidJob;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** With bone meal in her hand she helps crops and saplings to grow. */
public class GardenerJob extends MaidJob {

	GardenerJob() {
		super(new ResourceLocation(GardenerMod.ID, "gardener"));
	}

	static boolean isBoneMeal(ItemStack stack) {
		return stack.getItem() == Items.DYE && stack.getMetadata() == 15;
	}

	@Override
	public boolean isTool(ItemStack stack) {
		return isBoneMeal(stack);
	}

	@Override
	public void addTasks(EntityLittleMaid maid, EntityAITasks tasks) {
		tasks.addTask(9, new EntityAIFertilize(maid));
	}
}
