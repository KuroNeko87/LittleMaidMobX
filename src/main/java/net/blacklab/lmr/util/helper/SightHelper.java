package net.blacklab.lmr.util.helper;

import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.RayTraceResult;
import net.minecraft.util.math.Vec3d;

/** What a maid can see and where nothing is in her way. */
public final class SightHelper {

	private SightHelper() {}

	/**
	 * True if the first block on the line from her eyes is the given one.
	 *
	 * @param toTop aim near the top of the block, not at its middle
	 */
	public static boolean canBlockBeSeen(Entity entity, int x, int y, int z, boolean toTop, boolean stopOnLiquid, boolean ignoreNonSolid) {
		BlockPos pos = new BlockPos(x, y, z);
		IBlockState state = entity.world.getBlockState(pos);
		AxisAlignedBB box = state.getBoundingBox(entity.world, pos);
		Vec3d from = new Vec3d(entity.posX, entity.posY + entity.getEyeHeight(), entity.posZ);
		Vec3d to = new Vec3d(x + 0.5D, y + (box.maxY + box.minY) * (toTop ? 0.9D : 0.5D), z + 0.5D);
		RayTraceResult hit = entity.world.rayTraceBlocks(from, to, stopOnLiquid, ignoreNonSolid, false);
		return hit != null && hit.typeOfHit == RayTraceResult.Type.BLOCK && hit.getBlockPos().equals(pos);
	}

	/**
	 * True if no block is between her and the given point. The block at the point itself does not count.
	 *
	 * @param height height above her feet where the line starts
	 */
	public static boolean canMoveThrough(Entity entity, double height, double x, double y, double z, boolean toTop, boolean stopOnLiquid, boolean ignoreNonSolid) {
		Vec3d from = new Vec3d(entity.posX, entity.posY + height, entity.posZ);
		RayTraceResult hit = entity.world.rayTraceBlocks(from, new Vec3d(x, y, z), stopOnLiquid, ignoreNonSolid, false);
		return hit == null || hit.typeOfHit != RayTraceResult.Type.BLOCK || hit.getBlockPos().equals(blockAt(x, y, z));
	}

	/** Rounds down, so that it is also right at negative coordinates. */
	static BlockPos blockAt(double x, double y, double z) {
		return new BlockPos(MathHelper.floor(x), MathHelper.floor(y), MathHelper.floor(z));
	}
}
