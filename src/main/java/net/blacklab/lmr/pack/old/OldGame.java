package net.blacklab.lmr.pack.old;

import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelCapsHelper;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/**
 * What models made for Minecraft 1.2.5 to 1.6 ask the game for, and where it is today. Such models call the game by the short
 * names of their time. Which name leads to which function here is in old-names.txt and old-names-1.2.5.txt.
 */
public final class OldGame {

	private OldGame() {}

	public static float sin(float angle) {
		return MathHelper.sin(angle);
	}

	public static float cos(float angle) {
		return MathHelper.cos(angle);
	}

	public static float sqrt(float value) {
		return MathHelper.sqrt(value);
	}

	public static int entityId(Entity entity) {
		return entity.getEntityId();
	}

	public static int ticksExisted(Entity entity) {
		return entity.ticksExisted;
	}

	public static double motionY(Entity entity) {
		return entity.motionY;
	}

	public static float bodyYaw(EntityLivingBase entity) {
		return entity.renderYawOffset;
	}

	public static String name(Entity entity) {
		return entity.getName();
	}

	public static int floor(double value) {
		return MathHelper.floor(value);
	}

	public static Entity riding(Entity entity) {
		return entity.getRidingEntity();
	}

	public static World world(Entity entity) {
		return entity.world;
	}

	public static double posX(Entity entity) {
		return entity.posX;
	}

	public static double posZ(Entity entity) {
		return entity.posZ;
	}

	public static boolean sneaking(Entity entity) {
		return entity.isSneaking();
	}

	public static AxisAlignedBB box(Entity entity) {
		return entity.getEntityBoundingBox();
	}

	public static double top(AxisAlignedBB box) {
		return box.maxY;
	}

	public static boolean air(World world, int x, int y, int z) {
		return world.isAirBlock(new BlockPos(x, y, z));
	}

	public static boolean mating(EntityVillager villager) {
		return villager.isMating();
	}

	/** It was a whole number. */
	public static int health(EntityLivingBase entity) {
		return MathHelper.ceil(entity.getHealth());
	}

	/** No item was null in those days. */
	public static ItemStack orNull(ItemStack stack) {
		return stack == null || stack.isEmpty() ? null : stack;
	}

	// These gave back something else, and that is a part of a function's name in compiled code.

	public static void setRotationPoint(ModelRenderer part, float x, float y, float z) {
		part.setRotationPoint(x, y, z);
	}

	public static ModelRenderer setRotationPointLM(ModelRenderer part, float x, float y, float z) {
		return part.setRotationPoint(x, y, z);
	}

	public static void addBox(ModelRenderer part, float x, float y, float z, int width, int height, int depth, float larger) {
		part.addBox(x, y, z, width, height, depth, larger);
	}

	public static void setMirror(ModelRenderer part, boolean mirror) {
		part.setMirror(mirror);
	}

	public static void setRotateAngle(ModelRenderer part, float x, float y, float z) {
		part.setRotateAngle(x, y, z);
	}

	public static void setRotateAngleDeg(ModelRenderer part, float x, float y, float z) {
		part.setRotateAngleDeg(x, y, z);
	}

	public static float capsFloat(IModelCaps caps, int what, Object... with) {
		return ModelCapsHelper.getCapsValueFloat(caps, what, with);
	}
}
