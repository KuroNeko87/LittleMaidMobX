package net.blacklab.lmr.pack.old;

import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;

import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelCapsHelper;
import net.blacklab.lmr.entity.maidmodel.ModelLittleMaidBase;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import org.lwjgl.opengl.GL11;

/**
 * The maid of Minecraft 1.2.5, from which packs of 2011 and 2012 made their models. All positions are measured from the same
 * point, 8 above her shoulders. The names of its parts today are in old-names-1.2.5.txt.
 */
public class Maid125Model extends ModelLittleMaidBase {

	private static final float PX = 0.0625F;
	/** Where a tool was held if a model did not say otherwise. Our hands are already in the right place for it. */
	private static final float HELD_X = 0.02F;
	private static final float HELD_Y = 0.13F;

	public Maid125Part head;
	public Maid125Part hair;
	public Maid125Part body;
	public Maid125Part rightArm;
	public Maid125Part leftArm;
	public Maid125Part rightLeg;
	public Maid125Part leftLeg;
	public Maid125Part skirt;
	public Maid125Part ChignonR;
	public Maid125Part ChignonL;
	public Maid125Part ChignonB;
	public Maid125Part Tail;
	public Maid125Part SideTailR;
	public Maid125Part SideTailL;
	/** Never drawn, but models set them. */
	public ModelRenderer ears;
	public ModelRenderer cloak;
	public int heldLeft;
	public int heldRight;

	/** False while only the places of the parts are needed. */
	boolean drawing = true;
	private IModelCaps caps;
	/** Parts that the model hid when it was made. They are not shown again. */
	private Set<Maid125Part> never;

	public Maid125Model() {
		this(0F);
	}

	public Maid125Model(float size) {
		this(size, 0F);
	}

	public Maid125Model(float size, float offset) {
		this(size, offset, true);
	}

	public Maid125Model(float size, float offset, boolean parts) {
		super(size, offset, 64, 32);
		if (!parts) {
			return;
		}
		float top = 8F + offset;
		cloak = new ModelRenderer(this, 0, 0);
		ears = new ModelRenderer(this, 0, 16);

		head = part(0, 0, 0F, top);
		head.addBox(-4F, -8F, -4F, 8, 8, 8, size);
		hair = onHead(24, 0, top);
		hair.addBox(-4F, 0F, 1F, 8, 4, 3, size);
		ChignonR = onHead(24, 18, top);
		ChignonR.addBox(-5F, -7F, 0.2F, 1, 3, 3, size);
		ChignonL = onHead(24, 18, top);
		ChignonL.addBox(4F, -7F, 0.2F, 1, 3, 3, size);
		ChignonB = onHead(52, 10, top);
		ChignonB.addBox(-2F, -7.2F, 4F, 4, 4, 2, size);
		Tail = onHead(46, 20, top);
		Tail.addBox(-1.5F, -6.8F, 4F, 3, 9, 3, size);
		SideTailR = onHead(58, 21, top);
		SideTailR.addBox(-5.5F, -6.8F, 0.9F, 1, 8, 2, size);
		SideTailL = onHead(58, 21, top);
		SideTailL.mirror = true;
		SideTailL.addBox(4.5F, -6.8F, 0.9F, 1, 8, 2, size);

		body = part(32, 8, 0F, top);
		body.addBox(-3F, 0F, -2F, 6, 7, 4, size);
		rightArm = part(48, 0, -3F, top + 1.5F);
		rightArm.addBox(-2F, -1F, -1F, 2, 8, 2, size);
		leftArm = part(56, 0, 3F, top + 1.5F);
		leftArm.addBox(0F, -1F, -1F, 2, 8, 2, size);
		rightLeg = part(32, 19, -1F, top + 7F);
		rightLeg.addBox(-2F, 0F, -2F, 3, 9, 4, size);
		leftLeg = part(32, 19, 1F, top + 7F);
		leftLeg.mirror = true;
		leftLeg.addBox(-1F, 0F, -2F, 3, 9, 4, size);
		skirt = part(0, 16, 0F, top + 7F);
		skirt.addBox(-4F, -2F, -4F, 8, 8, 8, size);
	}

	private Maid125Part part(int textureX, int textureY, float x, float y) {
		Maid125Part part = new Maid125Part(this, textureX, textureY);
		part.setRotationPoint(x, y, 0F);
		return part;
	}

	private Maid125Part onHead(int textureX, int textureY, float y) {
		Maid125Part part = part(textureX, textureY, 0F, y);
		part.parentModel = head;
		return part;
	}

	/** Only what today's mod needs. The parts are made by the constructor, as they were then. */
	@Override
	public void initModel(float size, float offset) {
		mainFrame = new ModelRenderer(this);
		Arms[0] = new Hand(false);
		Arms[1] = new Hand(true);
	}

	// What today's mod calls

	@Override
	public void setLivingAnimations(IModelCaps maid, float walk, float speed, float partialTicks) {
		remember(maid);
		EntityLivingBase entity = entity(maid);
		if (entity != null) {
			setLivingAnimationsLM(entity, walk, speed, partialTicks);
		}
	}

	@Override
	public void setRotationAngles(float walk, float speed, float age, float headYaw, float headPitch, float scale, IModelCaps maid) {
		remember(maid);
		setRotationAngles(walk, speed, age, headYaw, headPitch, scale);
	}

	@Override
	public void render(IModelCaps maid, float walk, float speed, float age, float headYaw, float headPitch, float scale, boolean draw) {
		remember(maid);
		drawing = draw;
		try {
			renderLM(entity(maid), walk, speed, age, headYaw, headPitch, scale);
		} finally {
			drawing = true;
		}
	}

	private void remember(IModelCaps maid) {
		caps = maid;
		onGround = onGrounds[dominantArm];
		heldRight = (int) heldItem[0];
		heldLeft = (int) heldItem[1];
	}

	private static EntityLivingBase entity(IModelCaps maid) {
		Object entity = ModelCapsHelper.getCapsValue(maid, caps_Entity);
		return entity instanceof EntityLivingBase ? (EntityLivingBase) entity : null;
	}

	@Override
	public void renderFirstPersonHand(IModelCaps maid) {
		GL11.glColor3f(1F, 1F, 1F);
		onGrounds[0] = onGrounds[1] = 0F;
		setRotationAngles(0F, 0F, 0F, 0F, 0F, PX, maid);
		rightArm.preRotateRender(PX);
	}

	@Override
	public void renderItems(IModelCaps maid) {
		// The game draws them, at the hands below.
	}

	@Override
	public void setDefaultPause(float walk, float speed, float age, float headYaw, float headPitch, float scale, IModelCaps maid) {
		// There was no such thing.
	}

	@Override
	public void showAllParts() {
		show(true, head, body, rightArm, leftArm, skirt, rightLeg, leftLeg);
	}

	@Override
	public int showArmorParts(int parts, int index) {
		show(parts == 3, head);
		show(parts == 2, body, rightArm, leftArm);
		show(parts == 1, skirt);
		show(parts == 0, rightLeg, leftLeg);
		return -1;
	}

	private void show(boolean visible, Maid125Part... parts) {
		if (never == null) {
			never = Collections.newSetFromMap(new IdentityHashMap<>());
			for (Maid125Part part : new Maid125Part[] {head, body, rightArm, leftArm, skirt, rightLeg, leftLeg}) {
				if (!part.showModel) {
					never.add(part);
				}
			}
		}
		for (Maid125Part part : parts) {
			part.showModel = visible && !never.contains(part);
		}
	}

	// What the models call or replace

	public void setRotationAngles(float walk, float speed, float age, float headYaw, float headPitch, float scale) {
		setRotationAnglesLM(walk, speed, age, headYaw, headPitch, scale);
	}

	public void renderLM(Entity maid, float walk, float speed, float age, float headYaw, float headPitch, float scale) {
		setRotationAngles(walk, speed, age, headYaw, headPitch, scale);
		for (Maid125Part part : new Maid125Part[] {head, hair, ChignonR, ChignonL, ChignonB, Tail, SideTailR, SideTailL, body,
				rightArm, leftArm, rightLeg, leftLeg, skirt}) {
			part.preRotateRender(scale);
		}
	}

	public void setLivingAnimationsLM(EntityLivingBase maid, float walk, float speed, float partialTicks) {
		head.rotateAngleZ = hair.rotateAngleZ = ModelCapsHelper.getCapsValueFloat(caps, caps_interestedAngle, partialTicks);
	}

	public void setRotationAnglesLM(float walk, float speed, float age, float headYaw, float headPitch, float scale) {
		head.rotateAngleX = hair.rotateAngleX = headPitch * ModelRenderer.degFactor;
		head.rotateAngleY = hair.rotateAngleY = headYaw * ModelRenderer.degFactor;
		float swing = mh_cos(walk * 0.6662F) * speed;
		rightArm.setRotateAngle(-swing, 0F, 0F);
		leftArm.setRotateAngle(swing, 0F, 0F);
		rightLeg.rotateAngleX = swing * 1.4F;
		leftLeg.rotateAngleX = -swing * 1.4F;
		rightLeg.rotateAngleY = leftLeg.rotateAngleY = 0F;
		if (isRiding) {
			rightArm.rotateAngleX -= PI / 5F;
			leftArm.rotateAngleX -= PI / 5F;
			rightLeg.rotateAngleX = leftLeg.rotateAngleX = -PI * 0.4F;
			rightLeg.rotateAngleY = PI / 10F;
			leftLeg.rotateAngleY = -PI / 10F;
		}
		if (heldLeft != 0) {
			leftArm.rotateAngleX = leftArm.rotateAngleX * 0.5F - PI / 10F * heldLeft;
		}
		if (heldRight != 0) {
			rightArm.rotateAngleX = rightArm.rotateAngleX * 0.5F - PI / 10F * heldRight;
		}
		if (onGround > -9990F && !aimedBow) {
			strike();
		}
		stand(isSneak);
		if (isWait) {
			float breath = mh_sin(age * 0.067F) * 0.05F - 0.7F;
			rightArm.setRotateAngle(breath, 0F, -0.4F);
			leftArm.setRotateAngle(breath, 0F, 0.4F);
			return;
		}
		if (aimedBow) {
			float hit = mh_sin(onGround * PI);
			float back = hit * 1.2F - mh_sin((1F - (1F - onGround) * (1F - onGround)) * PI) * 0.4F;
			float together = 0.1F - hit * 0.6F;
			rightArm.setRotateAngle(head.rotateAngleX - 1.470796F - back, head.rotateAngleY - together, 0F);
			leftArm.setRotateAngle(head.rotateAngleX - 1.470796F - back, head.rotateAngleY + together, 0F);
		} else {
			rightArm.rotateAngleZ += 0.5F;
			leftArm.rotateAngleZ -= 0.5F;
		}
		float apart = mh_cos(age * 0.09F) * 0.05F + 0.05F;
		float along = mh_sin(age * 0.067F) * 0.05F;
		rightArm.rotateAngleZ += apart;
		leftArm.rotateAngleZ -= apart;
		rightArm.rotateAngleX += along;
		leftArm.rotateAngleX -= along;
	}

	private void strike() {
		float turn = mh_sin(mh_sqrt_float(onGround) * PI * 2F) * 0.2F;
		body.rotateAngleY = skirt.rotateAngleY = turn;
		rightArm.rotationPointX = 1F - mh_cos(turn) * 4F;
		rightArm.rotationPointZ = mh_sin(turn) * 4F;
		leftArm.rotationPointX = -rightArm.rotationPointX;
		leftArm.rotationPointZ = -rightArm.rotationPointZ;
		float left = 1F - onGround;
		left *= left;
		left *= left;
		float hit = mh_sin(onGround * PI);
		rightArm.rotateAngleX -= mh_sin((1F - left) * PI) * 1.2F - hit * (head.rotateAngleX - 0.7F) * 0.75F;
		rightArm.rotateAngleY += turn * 3F;
		rightArm.rotateAngleZ = hit * -0.4F;
		leftArm.rotateAngleX += turn;
		leftArm.rotateAngleY += turn;
	}

	private void stand(boolean sneaking) {
		head.rotationPointY = hair.rotationPointY = sneaking ? 9F : 8F;
		body.rotateAngleX = sneaking ? 0.5F : 0F;
		rightLeg.rotationPointY = leftLeg.rotationPointY = sneaking ? 14F : 15F;
		rightLeg.rotationPointZ = leftLeg.rotationPointZ = sneaking ? 3F : 0F;
		skirt.rotationPointY = sneaking ? 13.8F : 15F;
		skirt.rotationPointZ = sneaking ? 2.7F : 0F;
		skirt.rotateAngleX = sneaking ? 0.2F : 0F;
		if (sneaking) {
			rightArm.rotateAngleX += 0.4F;
			leftArm.rotateAngleX += 0.4F;
		}
	}

	// Where she holds things. Only the one for tools is asked for today.

	public void equippedItemPosition3D() {
		GL11.glTranslatef(HELD_X, HELD_Y, 0F);
	}

	public void equippedBlockPosition() {}

	public void equippedItemPosition() {}

	public void equippedHeadItemPosition() {}

	public void equippedItemBow() {}

	public boolean getIsRiding() {
		return isRiding;
	}

	public boolean getIsSneak() {
		return isSneak;
	}

	public float getOnGround() {
		return onGround;
	}

	/** Where an item is held. Models could move and turn that place. The left hand is the right one in a mirror. */
	private final class Hand extends ModelRenderer {

		private final boolean left;

		Hand(boolean left) {
			super(Maid125Model.this);
			this.left = left;
		}

		@Override
		public void postRender(float scale) {
			float side = left ? -1F : 1F;
			(left ? leftArm : rightArm).pose(scale);
			GL11.glScalef(side, 1F, 1F);
			equippedItemPosition3D();
			GL11.glTranslatef(-HELD_X - scale, -HELD_Y + 5F * scale, -scale);
			GL11.glScalef(side, 1F, 1F);
		}
	}
}
