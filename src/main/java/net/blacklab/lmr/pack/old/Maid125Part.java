package net.blacklab.lmr.pack.old;

import net.blacklab.lmr.entity.maidmodel.ModelBase;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;
import org.lwjgl.opengl.GL11;

/**
 * A part of a model made for Minecraft 1.2.5. Such parts were not put into one another. Instead a part could take the whole pose
 * of another one, and had a second position and rotation that came after the first.
 */
public class Maid125Part extends ModelRenderer {

	/** Not the part this one hangs on, but the one whose pose it takes. */
	public ModelRenderer parentModel;
	public float preRotationPointX;
	public float preRotationPointY;
	public float preRotationPointZ;
	public float preRotateAngleX;
	public float preRotateAngleY;
	public float preRotateAngleZ;
	/** Whether the second rotation comes before the second position. */
	public boolean angleFirst;

	public Maid125Part(ModelBase model, int textureX, int textureY) {
		super(model, textureX, textureY);
	}

	public void preRotateRender(float scale) {
		draw(scale, radFactor);
	}

	public void preRotateRenderDeg(float scale) {
		draw(scale, 1F);
	}

	private void draw(float scale, float toDegrees) {
		if (parentModel != null) {
			// Kept afterwards: some models read it from here.
			setRotationPoint(parentModel.rotationPointX, parentModel.rotationPointY, parentModel.rotationPointZ);
			setRotateAngle(parentModel.rotateAngleX, parentModel.rotateAngleY, parentModel.rotateAngleZ);
			if (!parentModel.showModel) {
				return;
			}
		}
		if (isHidden || !showModel) {
			return;
		}
		if (!compiled) {
			compileDisplayList(scale);
		}
		GL11.glPushMatrix();
		pose(scale);
		if (!angleFirst) {
			GL11.glTranslatef(preRotationPointX * scale, preRotationPointY * scale, preRotationPointZ * scale);
		}
		GL11.glRotatef(preRotateAngleZ * toDegrees, 0F, 0F, 1F);
		GL11.glRotatef(preRotateAngleY * toDegrees, 0F, 1F, 0F);
		GL11.glRotatef(preRotateAngleX * toDegrees, 1F, 0F, 0F);
		if (angleFirst) {
			GL11.glTranslatef(preRotationPointX * scale, preRotationPointY * scale, preRotationPointZ * scale);
		}
		renderObject(scale, !(baseModel instanceof Maid125Model) || ((Maid125Model) baseModel).drawing);
		GL11.glPopMatrix();
	}

	/** Goes to where the part is, without its second position and rotation. */
	void pose(float scale) {
		GL11.glTranslatef(rotationPointX * scale, rotationPointY * scale, rotationPointZ * scale);
		setRotation();
	}

	public void setPreRotationPointLM(float x, float y, float z) {
		preRotationPointX = x;
		preRotationPointY = y;
		preRotationPointZ = z;
	}

	// What gave back something else than today.

	@Override
	public Maid125Part setTextureOffset(int x, int y) {
		super.setTextureOffset(x, y);
		return this;
	}

	@Override
	public Maid125Part addPlate(float x, float y, float z, int width, int height, int facing) {
		super.addPlate(x, y, z, width, height, facing);
		return this;
	}

	@Override
	public Maid125Part addPlate(float x, float y, float z, int width, int height, int facing, float larger) {
		super.addPlate(x, y, z, width, height, facing, larger);
		return this;
	}

	@Override
	public Maid125Part addPlate(String name, float x, float y, float z, int width, int height, int facing) {
		super.addPlate(name, x, y, z, width, height, facing);
		return this;
	}

	public void addBoxLM(float x, float y, float z, int width, int height, int depth) {
		addBox(x, y, z, width, height, depth);
	}

	public void addBoxLM(float x, float y, float z, int width, int height, int depth, float larger) {
		addBox(x, y, z, width, height, depth, larger);
	}

	public void setRotationPointLM(float x, float y, float z) {
		setRotationPoint(x, y, z);
	}

	public void renderLM(float scale) {
		render(scale);
	}

	public void renderWithRotationLM(float scale) {
		renderWithRotation(scale);
	}

	public void postRenderLM(float scale) {
		postRender(scale);
	}
}
