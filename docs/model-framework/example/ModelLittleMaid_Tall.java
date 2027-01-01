import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelLittleMaidBase;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;

/** A tall maid with elbows and knees. She shares no part with the ordinary maid. */
public class ModelLittleMaid_Tall extends ModelLittleMaidBase {

	public ModelRenderer hair;
	public ModelRenderer foreArmR, foreArmL;
	public ModelRenderer shinR, shinL;
	public ModelRenderer skirtLow;

	public ModelLittleMaid_Tall(float psize) {
		super(psize, 0F, 64, 64);
	}

	/** Builds her. There is no super.initModel here, so every part is made in this method. */
	@Override
	public void initModel(float psize, float pyoffset) {
		// --- Head ---
		bipedHead = new ModelRenderer(this, 0, 0);
		bipedHead.addBox(-4F, -8F, -4F, 8, 8, 8, psize);
		bipedHead.setTextureOffset(40, 38).addBox(-4.3F, -3F, -4.3F, 1, 7, 1, psize); // locks
		bipedHead.setTextureOffset(40, 38).addBox(3.3F, -3F, -4.3F, 1, 7, 1, psize);
		hair = new ModelRenderer(this, 32, 0);
		hair.addBox(-4F, 0F, 0F, 8, 12, 1, psize);
		hair.setRotationPoint(0F, -7F, 3.5F);
		bipedHead.addChild(hair);
		// What she wears on her head, such as a flower
		HeadMount.setRotationPoint(0F, -4F, 0F);
		HeadTop.setRotationPoint(0F, -13F, 0F);
		bipedHead.addChild(HeadMount);
		bipedHead.addChild(HeadTop);

		// --- Chest and waist ---
		bipedBody = new ModelRenderer(this, 0, 16);
		bipedBody.addBox(-3F, 0F, -2F, 6, 5, 4, psize);
		bipedBody.setTextureOffset(20, 16).addBox(-3F, 1.5F, -2.8F, 6, 3, 1, psize);
		bipedBody.setTextureOffset(20, 20).addBox(-2F, 5F, -1.5F, 4, 4, 3, psize);

		// --- Arms: upper arm, then forearm fixed to its end ---
		bipedRightArm = new ModelRenderer(this, 52, 0);
		bipedRightArm.addBox(-2F, -1F, -1F, 2, 6, 2, psize);
		foreArmR = new ModelRenderer(this, 52, 8);
		foreArmR.addBox(-1F, 0F, -1F, 2, 6, 2, psize);
		foreArmR.setRotationPoint(-1F, 5F, 0F); // the elbow
		bipedRightArm.addChild(foreArmR);

		bipedLeftArm = new ModelRenderer(this, 52, 0).setMirror(true);
		bipedLeftArm.addBox(0F, -1F, -1F, 2, 6, 2, psize);
		foreArmL = new ModelRenderer(this, 52, 8).setMirror(true);
		foreArmL.addBox(-1F, 0F, -1F, 2, 6, 2, psize);
		foreArmL.setRotationPoint(1F, 5F, 0F);
		bipedLeftArm.addChild(foreArmL);

		// What she holds. Fixed to the forearm, so it follows the elbow.
		Arms[0] = new ModelRenderer(this);
		Arms[0].setRotationPoint(0F, 4F, -1F);
		foreArmR.addChild(Arms[0]);
		Arms[1] = new ModelRenderer(this);
		Arms[1].setRotationPoint(0F, 4F, -1F);
		Arms[1].isInvertX = true;
		foreArmL.addChild(Arms[1]);

		// --- Legs: thigh, then shin ---
		bipedRightLeg = new ModelRenderer(this, 36, 16);
		bipedRightLeg.addBox(-1.5F, 0F, -1.5F, 3, 7, 3, psize);
		shinR = new ModelRenderer(this, 48, 16);
		shinR.addBox(-1.5F, 0F, -1.5F, 3, 7, 3, psize);
		shinR.setRotationPoint(0F, 7F, 0F); // the knee
		bipedRightLeg.addChild(shinR);

		bipedLeftLeg = new ModelRenderer(this, 36, 16).setMirror(true);
		bipedLeftLeg.addBox(-1.5F, 0F, -1.5F, 3, 7, 3, psize);
		shinL = new ModelRenderer(this, 48, 16).setMirror(true);
		shinL.addBox(-1.5F, 0F, -1.5F, 3, 7, 3, psize);
		shinL.setRotationPoint(0F, 7F, 0F);
		bipedLeftLeg.addChild(shinL);

		// --- Skirt in two pieces ---
		Skirt = new ModelRenderer(this, 0, 27);
		Skirt.addBox(-4F, -2F, -3F, 8, 5, 6, psize);
		skirtLow = new ModelRenderer(this, 0, 38);
		skirtLow.addBox(-5F, 0F, -4.5F, 10, 5, 9, psize);
		skirtLow.setRotationPoint(0F, 2.5F, 0F);
		Skirt.addChild(skirtLow);

		// --- Put together: the whole maid hangs on mainFrame ---
		mainFrame = new ModelRenderer(this);
		bipedTorso = new ModelRenderer(this);
		bipedNeck = new ModelRenderer(this);
		bipedPelvic = new ModelRenderer(this);
		mainFrame.addChild(bipedTorso);
		bipedTorso.addChild(bipedNeck);
		bipedTorso.addChild(bipedBody);
		bipedTorso.addChild(bipedPelvic);
		bipedNeck.addChild(bipedHead);
		bipedNeck.addChild(bipedRightArm);
		bipedNeck.addChild(bipedLeftArm);
		bipedPelvic.addChild(bipedRightLeg);
		bipedPelvic.addChild(bipedLeftLeg);
		bipedPelvic.addChild(Skirt);
	}

	/** Her joints. Called before every movement, so nothing adds up from picture to picture. */
	@Override
	public void setDefaultPause(float walk, float speed, float age, float headYaw, float headPitch, float scale,
			IModelCaps maid) {
		super.setDefaultPause(walk, speed, age, headYaw, headPitch, scale, maid);
		// The ground is at 24. Chest and waist 10, thigh 7, shin 7: together 24, so the neck is at 0.
		mainFrame.setRotationPoint(0F, 0F, 0F);
		bipedPelvic.setRotationPoint(0F, 10F, 0F);
		bipedRightArm.setRotationPoint(-3F, 1.2F, 0F);
		bipedLeftArm.setRotationPoint(3F, 1.2F, 0F);
		bipedRightLeg.setRotationPoint(-1.6F, 0F, 0F);
		bipedLeftLeg.setRotationPoint(1.6F, 0F, 0F);
		// Long legs make longer steps, so they swing less.
		bipedRightLeg.rotateAngleX *= 0.5F;
		bipedLeftLeg.rotateAngleX *= 0.5F;
	}

	@Override
	public void setRotationAngles(float walk, float speed, float age, float headYaw, float headPitch, float scale,
			IModelCaps maid) {
		super.setRotationAngles(walk, speed, age, headYaw, headPitch, scale, maid);
		float breath = mh_sin(age * 0.067F);

		// A knee bends while its leg comes forward.
		float step = mh_sin(walk * 0.6662F) * speed;
		shinR.rotateAngleX = Math.max(0F, step);
		shinL.rotateAngleX = Math.max(0F, -step);
		foreArmR.rotateAngleX = foreArmL.rotateAngleX = -0.15F - 0.4F * speed;
		skirtLow.rotateAngleX = 0.05F * breath + 0.15F * speed;
		skirtLow.rotateAngleZ = 0.05F * step;

		// Her hair hangs down when she looks down, and flies when she runs.
		hair.rotateAngleX = Math.max(0.05F, -bipedHead.rotateAngleX) + 0.4F * speed + 0.03F * breath;

		if (aimedBow) {
			foreArmR.rotateAngleX = foreArmL.rotateAngleX = 0F;
		} else if (isWait) {
			foreArmR.rotateAngleX = foreArmL.rotateAngleX = -0.5F;
		} else {
			bipedRightArm.rotateAngleZ *= 0.4F; // slender arms, closer to her body
			bipedLeftArm.rotateAngleZ *= 0.4F;
		}
		if (isRiding) {
			shinR.rotateAngleX = shinL.rotateAngleX = 1.2F;
			Skirt.rotateAngleX = -0.7F;
			skirtLow.rotateAngleX = -0.4F;
		}
		if (isSneak) {
			bipedTorso.rotationPointZ -= 4F; // her feet stay where they are
		}
	}

	/** In blocks. */
	@Override
	public float getHeight() {
		return 1.8F;
	}

	@Override
	public float getWidth() {
		return 0.6F;
	}
}
