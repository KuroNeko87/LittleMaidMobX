package net.blacklab.lmr.entity.ai;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.util.IFF;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.ai.RandomPositionGenerator;
import net.minecraft.util.math.Vec3d;

/** Steps back from creatures her master wants her to stay away from. */
public class EntityAILMKeepAway extends EntityAIBase {

	private static final double NEAR = 6D;
	private static final double ENOUGH_SQ = 9D * 9D;

	private final EntityLittleMaid maid;
	private EntityLivingBase danger;
	private Vec3d refuge;

	public EntityAILMKeepAway(EntityLittleMaid maid) {
		this.maid = maid;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		if (!maid.isContractEX() || maid.isMaidWaitEx() || maid.isRiding() || maid.getLeashed() || !IFF.keepsAway(maid.getMaidMasterUUID(), maid.world)) {
			return false;
		}
		danger = null;
		double nearest = Double.MAX_VALUE;
		for (EntityLivingBase other : maid.world.getEntitiesWithinAABB(EntityLivingBase.class, maid.getEntityBoundingBox().grow(NEAR, 3D, NEAR))) {
			double distance = maid.getDistanceSq(other);
			if (other != maid && distance < nearest && other.isEntityAlive()
					&& (IFF.getRule(maid.getMaidMasterUUID(), other) & IFF.KEEP_AWAY) != 0 && maid.getEntitySenses().canSee(other)) {
				danger = other;
				nearest = distance;
			}
		}
		if (danger == null) {
			return false;
		}
		refuge = RandomPositionGenerator.findRandomTargetBlockAwayFrom(maid, 10, 5, new Vec3d(danger.posX, danger.posY, danger.posZ));
		return refuge != null && danger.getDistanceSq(refuge.x, refuge.y, refuge.z) > nearest
				&& maid.getNavigator().tryMoveToXYZ(refuge.x, refuge.y, refuge.z, 1D);
	}

	@Override
	public boolean shouldContinueExecuting() {
		return !maid.getNavigator().noPath() && !maid.isMaidWaitEx() && danger.isEntityAlive() && maid.getDistanceSq(danger) < ENOUGH_SQ;
	}

	@Override
	public void resetTask() {
		danger = null;
		maid.getNavigator().clearPath();
	}
}
