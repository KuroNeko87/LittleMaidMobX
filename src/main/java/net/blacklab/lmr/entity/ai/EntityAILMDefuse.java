package net.blacklab.lmr.entity.ai;

import java.util.List;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.util.helper.MaidHelper;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.item.EntityTNTPrimed;
import net.minecraft.item.ItemShears;

/** A maid with shears runs to lit TNT and cuts the fuse. TNT is no living creature, so it cannot be a target like others. */
public class EntityAILMDefuse extends EntityAIBase {

	private static final double REACH_SQ = 2 * 2;

	private final EntityLittleMaid maid;
	private EntityTNTPrimed tnt;
	private int nextPath;

	public EntityAILMDefuse(EntityLittleMaid maid) {
		this.maid = maid;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		if (maid.isMaidWaitEx() || !(maid.getCurrentEquippedItem().getItem() instanceof ItemShears)) {
			return false;
		}
		tnt = null;
		double range = 12D;
		List<EntityTNTPrimed> all = maid.world.getEntitiesWithinAABB(EntityTNTPrimed.class, maid.getEntityBoundingBox().grow(range, 4D, range));
		for (EntityTNTPrimed each : all) {
			if (!each.isDead && MaidHelper.isTargetReachable(maid, each, 0) && maid.getEntitySenses().canSee(each)
					&& (tnt == null || maid.getDistanceSq(each) < maid.getDistanceSq(tnt))) {
				tnt = each;
			}
		}
		return tnt != null;
	}

	@Override
	public boolean shouldContinueExecuting() {
		return tnt != null && !tnt.isDead && !maid.isMaidWaitEx();
	}

	@Override
	public void startExecuting() {
		nextPath = 0;
	}

	@Override
	public void resetTask() {
		tnt = null;
		maid.getNavigator().clearPath();
	}

	@Override
	public void updateTask() {
		maid.getLookHelper().setLookPositionWithEntity(tnt, 30F, 30F);
		if (maid.getDistanceSq(tnt) <= REACH_SQ) {
			maid.attackEntityAsMob(tnt);
		} else if (--nextPath <= 0) {
			nextPath = 5;
			maid.getNavigator().tryMoveToXYZ(tnt.posX, tnt.posY, tnt.posZ, 1.5D);
		}
	}
}
