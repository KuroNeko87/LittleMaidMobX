package net.blacklab.lmr.entity.ai;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.util.math.BlockPos;

/** A maid on guard goes back to her post and stays there. */
public class EntityAILMGuardPost extends EntityAIBase {

	private final EntityLittleMaid maid;
	private int nextPath;

	public EntityAILMGuardPost(EntityLittleMaid maid) {
		this.maid = maid;
		setMutexBits(1);
	}

	private double distanceSq() {
		BlockPos post = maid.getHomePosition();
		return maid.getDistanceSq(post.getX() + 0.5D, post.getY(), post.getZ() + 0.5D);
	}

	@Override
	public boolean shouldExecute() {
		return maid.isGuarding() && !maid.isMaidWaitEx() && maid.getAttackTarget() == null && distanceSq() > 2D;
	}

	@Override
	public boolean shouldContinueExecuting() {
		return maid.isGuarding() && !maid.isMaidWaitEx() && maid.getAttackTarget() == null && distanceSq() > 0.5D
				&& (!maid.getNavigator().noPath() || distanceSq() > 2D);
	}

	@Override
	public void startExecuting() {
		nextPath = 0;
	}

	@Override
	public void updateTask() {
		if (--nextPath <= 0) {
			nextPath = 20;
			BlockPos post = maid.getHomePosition();
			maid.getNavigator().tryMoveToXYZ(post.getX() + 0.5D, post.getY(), post.getZ() + 0.5D, 1D);
		}
	}

	@Override
	public void resetTask() {
		maid.getNavigator().clearPath();
	}
}
