package net.blacklab.lmr.pack.old;

import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelCapsHelper;
import net.blacklab.lmr.entity.maidmodel.ModelLittleMaidBase;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;
import net.minecraft.entity.EntityLivingBase;

/** The maid model of Minecraft 1.5, from which packs of that time made theirs. It got the maid herself, not only her data. */
public class OldMaidModel extends ModelLittleMaidBase {

	public IModelCaps modelCaps;
	public int heldLeft;
	public int heldRight;

	public OldMaidModel() {
		this(0F);
	}

	public OldMaidModel(float size) {
		this(size, 0F);
	}

	public OldMaidModel(float size, float offset) {
		super(size, offset, 64, 32);
		// Such a model does not have them, but showing and hiding armour asks for them.
		bipedTorso = orEmpty(bipedTorso);
		bipedNeck = orEmpty(bipedNeck);
		bipedPelvic = orEmpty(bipedPelvic);
	}

	private ModelRenderer orEmpty(ModelRenderer part) {
		return part != null ? part : new ModelRenderer(this);
	}

	@Override
	public void setLivingAnimations(IModelCaps caps, float swing, float swingAmount, float partialTicks) {
		modelCaps = caps;
		EntityLivingBase maid = maid(caps);
		if (maid != null) {
			living(maid, swing, swingAmount, partialTicks);
		}
	}

	@Override
	public void setRotationAngles(float swing, float swingAmount, float ticks, float headYaw, float headPitch, float scale, IModelCaps caps) {
		modelCaps = caps;
		heldRight = (int) heldItem[0];
		heldLeft = (int) heldItem[1];
		onGround = onGrounds[dominantArm];
		EntityLivingBase maid = maid(caps);
		if (maid != null) {
			angles(swing, swingAmount, ticks, headYaw, headPitch, scale, maid);
		}
	}

	private static EntityLivingBase maid(IModelCaps caps) {
		Object maid = ModelCapsHelper.getCapsValue(caps, caps_Entity);
		return maid instanceof EntityLivingBase ? (EntityLivingBase) maid : null;
	}

	public void living(EntityLivingBase maid, float swing, float swingAmount, float partialTicks) {
		super.setLivingAnimations(modelCaps, swing, swingAmount, partialTicks);
	}

	public void angles(float swing, float swingAmount, float ticks, float headYaw, float headPitch, float scale, net.minecraft.entity.Entity maid) {
		super.setRotationAngles(swing, swingAmount, ticks, headYaw, headPitch, scale, modelCaps);
	}
}
