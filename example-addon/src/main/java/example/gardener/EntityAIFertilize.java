package example.gardener;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.block.BlockBush;
import net.minecraft.block.IGrowable;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.item.ItemDye;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

/** Goes to the nearest plant that can still grow, and uses one bone meal. */
public class EntityAIFertilize extends EntityAIBase {

	private static final int RANGE = 8;
	private static final double REACH_SQ = 2.5 * 2.5;

	private final EntityLittleMaid maid;
	private BlockPos plant;
	private int nextSearch;
	private int patience;

	EntityAIFertilize(EntityLittleMaid maid) {
		this.maid = maid;
		setMutexBits(3);
	}

	private int slotWithBoneMeal() {
		for (int slot = 0; slot < maid.maidInventory.getSizeInventory(); slot++) {
			if (GardenerJob.isBoneMeal(maid.maidInventory.getStackInSlot(slot))) {
				return slot;
			}
		}
		return -1;
	}

	private boolean canGrow(BlockPos pos) {
		IBlockState state = maid.world.getBlockState(pos);
		return state.getBlock() instanceof BlockBush && state.getBlock() instanceof IGrowable
				&& ((IGrowable) state.getBlock()).canGrow(maid.world, pos, state, false);
	}

	@Override
	public boolean shouldExecute() {
		if (!maid.mayWork() || maid.ticksExisted < nextSearch || slotWithBoneMeal() < 0) {
			return false;
		}
		// Searching is expensive, so not in every tick.
		nextSearch = maid.ticksExisted + 40;
		plant = null;
		BlockPos here = new BlockPos(maid);
		for (BlockPos.MutableBlockPos pos : BlockPos.getAllInBoxMutable(here.add(-RANGE, -2, -RANGE), here.add(RANGE, 2, RANGE))) {
			if ((plant == null || maid.getDistanceSq(pos) < maid.getDistanceSq(plant)) && maid.world.isBlockLoaded(pos) && canGrow(pos)) {
				plant = pos.toImmutable();
			}
		}
		patience = 200;
		return plant != null;
	}

	@Override
	public boolean shouldContinueExecuting() {
		return plant != null && patience > 0 && maid.mayWork() && canGrow(plant);
	}

	@Override
	public void updateTask() {
		patience--;
		maid.getLookHelper().setLookPosition(plant.getX() + 0.5, plant.getY(), plant.getZ() + 0.5, 30F, 30F);
		if (maid.getDistanceSqToCenter(plant) > REACH_SQ) {
			if (patience % 10 == 0) {
				maid.getNavigator().tryMoveToXYZ(plant.getX() + 0.5, plant.getY(), plant.getZ() + 0.5, 1);
			}
			return;
		}
		int slot = slotWithBoneMeal();
		if (slot >= 0) {
			ItemStack meal = maid.maidInventory.getStackInSlot(slot);
			ItemDye.applyBonemeal(meal, maid.world, plant);
			if (meal.isEmpty()) {
				maid.maidInventory.setInventorySlotContents(slot, ItemStack.EMPTY);
			}
			maid.maidInventory.markDirty();
			maid.addMaidExperience(1F);
		}
		plant = null;
	}

	@Override
	public void resetTask() {
		plant = null;
		maid.getNavigator().clearPath();
	}
}
