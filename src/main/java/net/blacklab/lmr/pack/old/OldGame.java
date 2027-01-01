package net.blacklab.lmr.pack.old;

import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelCapsHelper;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;

/**
 * What models made for Minecraft 1.5 and 1.6 ask the game for, and where it is today. Such models call the game by the short
 * names of their time. Which name leads to which function here is in old-names.txt.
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

	public static float capsFloat(IModelCaps caps, int what, Object... with) {
		return ModelCapsHelper.getCapsValueFloat(caps, what, with);
	}
}
