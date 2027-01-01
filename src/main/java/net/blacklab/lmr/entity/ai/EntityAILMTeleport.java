package net.blacklab.lmr.entity.ai;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.pathnavigate.MaidMoveNodeProcessor;
import net.minecraft.entity.ai.EntityAIBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;

/**
 * Brings a following maid to her owner if she cannot come on foot. She walks as long as she gets closer.
 * Not while she waits, works, fights, rides or is on a lead, and never into another dimension.
 */
public class EntityAILMTeleport extends EntityAIBase {

	/** From here she may teleport if she does not get closer. */
	private static final double FAR_SQ = 12 * 12;
	/** From here she does not try to walk. */
	private static final double VERY_FAR_SQ = 24 * 24;
	private static final int PATIENCE = 40;

	private final EntityLittleMaid maid;
	private final MaidMoveNodeProcessor ground = new MaidMoveNodeProcessor();
	private double nearestSq = Double.MAX_VALUE;
	private int lastProgress;
	private BlockPos target;

	public EntityAILMTeleport(EntityLittleMaid maid) {
		this.maid = maid;
		setMutexBits(3);
	}

	@Override
	public boolean shouldExecute() {
		EntityPlayer owner = maid.getMaidMasterEntity();
		if (!LittleMaidReengaged.cfg_teleport || owner == null || !mayLeave()) {
			nearestSq = Double.MAX_VALUE;
			return false;
		}
		double distanceSq = maid.getDistanceSq(owner);
		if (distanceSq < Math.max(FAR_SQ, maid.getActiveModeClass().getDistanceSqToStartFollow())) {
			nearestSq = Double.MAX_VALUE;
			return false;
		}
		if (Math.sqrt(distanceSq) < Math.sqrt(nearestSq) - 1D) {
			nearestSq = distanceSq;
			lastProgress = maid.ticksExisted;
		}
		if (distanceSq < VERY_FAR_SQ && maid.ticksExisted - lastProgress < PATIENCE) {
			return false;
		}
		// Not while he falls or flies: there is nothing to stand on.
		if (owner.isSpectator() || !owner.onGround && !owner.isInWater() && !owner.isRiding()) {
			return false;
		}
		target = findPlace(owner);
		return target != null;
	}

	private boolean mayLeave() {
		return maid.isContractEX() && !maid.isFreedom() && !maid.isMaidWaitEx() && maid.isActiveModeClass()
				&& !maid.isWorking() && maid.getAttackTarget() == null
				&& !maid.isRiding() && !maid.isBeingRidden() && !maid.getLeashed();
	}

	@Override
	public boolean shouldContinueExecuting() {
		return false;
	}

	@Override
	public void startExecuting() {
		maid.getNavigator().clearPath();
		maid.setLocationAndAngles(target.getX() + 0.5D, target.getY(), target.getZ() + 0.5D, maid.rotationYaw, maid.rotationPitch);
		maid.motionX = maid.motionY = maid.motionZ = 0D;
		maid.fallDistance = 0F;
		maid.onWarp();
		nearestSq = Double.MAX_VALUE;
	}

	/** He called her: at once and from anywhere in this dimension, if there is a safe place. */
	public boolean bringTo(EntityPlayer owner) {
		target = findPlace(owner);
		if (target == null) {
			return false;
		}
		startExecuting();
		return true;
	}

	/** Two or three blocks beside him, if possible where he can see it. */
	private BlockPos findPlace(EntityPlayer owner) {
		BlockPos middle = new BlockPos(owner.posX, owner.getEntityBoundingBox().minY + 0.5D, owner.posZ);
		List<BlockPos> places = new ArrayList<>();
		for (int x = -3; x <= 3; x++) {
			for (int z = -3; z <= 3; z++) {
				if (Math.max(Math.abs(x), Math.abs(z)) >= 2) {
					for (int y = -1; y <= 1; y++) {
						places.add(middle.add(x, y, z));
					}
				}
			}
		}
		Collections.shuffle(places, maid.getRNG());
		BlockPos hidden = null;
		for (BlockPos place : places) {
			if (!isSafe(place)) {
				continue;
			}
			Vec3d eyes = new Vec3d(owner.posX, owner.posY + owner.getEyeHeight(), owner.posZ);
			if (maid.world.rayTraceBlocks(eyes, new Vec3d(place).add(0.5D, 1D, 0.5D), false, true, false) == null) {
				return place;
			}
			hidden = place;
		}
		return hidden;
	}

	/** Firm ground without fire, lava, cactus or water, and room for her. */
	private boolean isSafe(BlockPos place) {
		if (!maid.world.isBlockLoaded(place)
				|| ground.getPathNodeType(maid.world, place.getX(), place.getY(), place.getZ()) != PathNodeType.WALKABLE) {
			return false;
		}
		double half = maid.width / 2D;
		double x = place.getX() + 0.5D;
		double z = place.getZ() + 0.5D;
		AxisAlignedBB room = new AxisAlignedBB(x - half, place.getY(), z - half, x + half, place.getY() + maid.height, z + half);
		return maid.world.getCollisionBoxes(maid, room).isEmpty() && !maid.world.containsAnyLiquid(room);
	}
}
