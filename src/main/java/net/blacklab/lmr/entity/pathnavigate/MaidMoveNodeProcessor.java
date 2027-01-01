package net.blacklab.lmr.entity.pathnavigate;

import net.minecraft.block.BlockDoor;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.pathfinding.PathNodeType;
import net.minecraft.pathfinding.PathPoint;
import net.minecraft.pathfinding.WalkNodeProcessor;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.IBlockAccess;

public class MaidMoveNodeProcessor extends WalkNodeProcessor {

	protected boolean canSwim;

	@Override
	public void setCanSwim(boolean canSwimIn) {
		super.setCanSwim(canSwimIn);
		canSwim = canSwimIn;
	}

	/** The game keeps creatures off rails and sees the upper half of an open door as closed. */
	@Override
	public PathNodeType getPathNodeType(IBlockAccess world, int x, int y, int z) {
		PathNodeType type = super.getPathNodeType(world, x, y, z);
		if (type == PathNodeType.RAIL) {
			return PathNodeType.WALKABLE;
		}
		if (type == PathNodeType.DOOR_IRON_CLOSED || type == PathNodeType.DOOR_WOOD_CLOSED) {
			// Only the lower half of a door knows whether it is open.
			BlockPos door = new BlockPos(x, y, z);
			IBlockState state = world.getBlockState(door);
			if (state.getBlock() instanceof BlockDoor && state.getActualState(world, door).getValue(BlockDoor.OPEN)) {
				return PathNodeType.DOOR_OPEN;
			}
		}
		return type;
	}

	@Override
	public PathPoint getStart() {
		if (canSwim && entity.isInWater()) {
			return this.openPoint(MathHelper.floor(entity.getEntityBoundingBox().minX), MathHelper.floor(entity.getEntityBoundingBox().minY + 0.5D), MathHelper.floor(entity.getEntityBoundingBox().minZ));
		}
		return super.getStart();
	}

	@Override
	public PathPoint getPathPointToCoords(double x, double y, double z) {
		if (canSwim && entity.isInWater()) {
			return this.openPoint(MathHelper.floor(x - (double)(entity.width / 2.0F)), MathHelper.floor(y + 0.5D), MathHelper.floor(z - (double)(entity.width / 2.0F)));
		}
		return super.getPathPointToCoords(x, y, z);
	}

	@Override
	public int findPathOptions(PathPoint[] pathOptions, PathPoint currentPoint, PathPoint targetPoint,
			float maxDistance) {
		if (canSwim && entity.isInWater()) {
			int i = 0;

			for (EnumFacing enumfacing : EnumFacing.values()) {
				PathPoint pathpoint = this.getSafePoint(entity, currentPoint.x + enumfacing.getXOffset(), currentPoint.y + enumfacing.getYOffset(), currentPoint.z + enumfacing.getZOffset());

				if (pathpoint != null && !pathpoint.visited && pathpoint.distanceTo(targetPoint) < maxDistance) {
					pathOptions[i++] = pathpoint;
				}
			}

			return i;
		}
		return super.findPathOptions(pathOptions, currentPoint, targetPoint, maxDistance);
	}

	/**
	 * Returns a point that the entity can safely move to
	 */
	private PathPoint getSafePoint(Entity entityIn, int x, int y, int z) {
		int i = -1;//this.func_176186_b(entityIn, x, y, z);
		return i == -1 ? this.openPoint(x, y, z) : null;
	}

/*
	private int func_176186_b(Entity entityIn, int x, int y, int z) {

		for (int i = x; i < x + this.field_176168_c; ++i) {
			for (int j = y; j < y + this.field_176165_d; ++j) {
				for (int k = z; k < z + this.field_176166_e; ++k) {
					Block block = entityIn.world.getBlockState(new BlockPos(i, j, k)).getBlock();

					if (block.getMaterial() != Material.water) {
						return 0;
					}
				}
			}
		}

		return -1;
	}
*/
}
