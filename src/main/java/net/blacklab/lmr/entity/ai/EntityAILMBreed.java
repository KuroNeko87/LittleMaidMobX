package net.blacklab.lmr.entity.ai;

import java.util.List;
import java.util.UUID;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.rules.Rule;
import net.blacklab.lmr.util.EnumSound;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.BlockPos;

/** She feeds two animals of a kind, if there are not too many of them already. */
public class EntityAILMBreed extends EntityAIBase {

	private static final int RANGE = 12;
	private static final double PARTNER_SQ = 8D * 8D;
	private static final double REACH_SQ = 2.5D * 2.5D;
	private static final int PATIENCE = 200;

	private final EntityLittleMaid maid;
	private EntityAnimal animal;
	private int nextSearch;
	private int since;
	/** Could not be reached. Others first. */
	private UUID unreachable;

	public EntityAILMBreed(EntityLittleMaid maid) {
		this.maid = maid;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		if (!Rule.BREED.isOn() || !maid.isContractEX() || maid.isMaidWaitEx() || maid.ticksExisted < nextSearch) {
			return false;
		}
		nextSearch = maid.ticksExisted + 40;
		List<EntityAnimal> near = maid.world.getEntitiesWithinAABB(EntityAnimal.class, maid.getEntityBoundingBox().grow(RANGE, 4, RANGE),
				found -> !(found instanceof EntityLittleMaid) && found.isEntityAlive());
		animal = null;
		for (EntityAnimal found : near) {
			if (mayFeed(found) && !found.getUniqueID().equals(unreachable) && (animal == null || maid.getDistanceSq(found) < maid.getDistanceSq(animal)) && isUseful(found, near)) {
				animal = found;
			}
		}
		if (animal == null) {
			unreachable = null;
		}
		return animal != null;
	}

	private boolean mayFeed(EntityAnimal found) {
		if (found.getGrowingAge() != 0 || found.isInLove() || maid.isFreedom() && !maid.isWithinHomeDistanceFromPosition(new BlockPos(found))) {
			return false;
		}
		UUID owner = found instanceof IEntityOwnable ? ((IEntityOwnable) found).getOwnerId() : null;
		return owner == null || owner.equals(maid.getMaidMasterUUID());
	}

	/** There is food for both, a partner, and room for a young one. */
	private boolean isUseful(EntityAnimal found, List<EntityAnimal> near) {
		int food = 0;
		for (int slot = 0; slot < maid.maidInventory.getSizeInventory(); slot++) {
			ItemStack stack = maid.maidInventory.getStackInSlot(slot);
			if (!stack.isEmpty() && found.isBreedingItem(stack)) {
				food += stack.getCount();
			}
		}
		int all = 0;
		boolean waiting = false;
		boolean partner = false;
		for (EntityAnimal other : near) {
			if (other.getClass() != found.getClass()) {
				continue;
			}
			all++;
			if (other != found && other.getDistanceSq(found) <= PARTNER_SQ) {
				waiting |= other.isInLove();
				partner |= mayFeed(other);
			}
		}
		return all < LittleMaidReengaged.cfg_breedLimit && (waiting ? food >= 1 : partner && food >= 2);
	}

	@Override
	public void startExecuting() {
		since = maid.ticksExisted;
	}

	@Override
	public boolean shouldContinueExecuting() {
		if (animal == null || !animal.isEntityAlive() || !mayFeed(animal) || maid.isMaidWaitEx()) {
			return false;
		}
		if (maid.ticksExisted - since > PATIENCE) {
			unreachable = animal.getUniqueID();
			return false;
		}
		return true;
	}

	@Override
	public void updateTask() {
		maid.getLookHelper().setLookPositionWithEntity(animal, 30F, 30F);
		if (maid.getDistanceSq(animal) > REACH_SQ) {
			if ((maid.ticksExisted - since) % 10 == 0) {
				maid.getNavigator().tryMoveToEntityLiving(animal, 1D);
			}
			return;
		}
		maid.getNavigator().clearPath();
		for (int slot = 0; slot < maid.maidInventory.getSizeInventory(); slot++) {
			ItemStack stack = maid.maidInventory.getStackInSlot(slot);
			if (!stack.isEmpty() && animal.isBreedingItem(stack)) {
				maid.maidInventory.decrStackSize(slot, 1);
				animal.setInLove(maid.getMaidMasterEntity());
				maid.setSwing(10, EnumSound.Null, false);
				maid.addMaidExperience(1F);
				nextSearch = maid.ticksExisted + 10;
				break;
			}
		}
		animal = null;
	}

	@Override
	public void resetTask() {
		animal = null;
		maid.getNavigator().clearPath();
	}
}
