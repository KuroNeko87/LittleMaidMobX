package net.blacklab.lmr.client.renderer;

import java.nio.FloatBuffer;

import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.entity.maidmodel.ModelRenderer;

/**
 * For packs that were converted for LittleMaidReBirth. There is no direct drawing in newer versions of the game, so their
 * calls go to a helper of that mod. Here they can go to the graphics card again. See packs/old-names.txt.
 */
public final class PackDrawing {

	/** Whose boxes are drawn by {@link #glCallList}. Set by the pack. */
	public static ModelRenderer modelRenderer;

	private static float red = 1F;
	private static float green = 1F;
	private static float blue = 1F;

	private PackDrawing() {}

	/** No model leaves its colour to the next one. */
	static void reset() {
		red = green = blue = ModelRenderer.alpha = 1F;
		modelRenderer = null;
	}

	/** The number means nothing. These packs have no lists of their own. */
	public static void glCallList(int list) {
		if (modelRenderer == null) {
			return;
		}
		boolean coloured = red != 1F || green != 1F || blue != 1F || ModelRenderer.alpha != 1F;
		if (coloured) {
			GL11.glColor4f(red, green, blue, ModelRenderer.alpha);
		}
		modelRenderer.renderBoxes();
		if (coloured) {
			GL11.glColor4f(1F, 1F, 1F, 1F);
		}
	}

	public static void glColor3f(float r, float g, float b) {
		red = r;
		green = g;
		blue = b;
	}

	public static void glPushMatrix() {
		GL11.glPushMatrix();
	}

	public static void glPopMatrix() {
		GL11.glPopMatrix();
	}

	public static void glTranslatef(float x, float y, float z) {
		GL11.glTranslatef(x, y, z);
	}

	public static void glScalef(float x, float y, float z) {
		GL11.glScalef(x, y, z);
	}

	public static void glRotatef(float angle, float x, float y, float z) {
		GL11.glRotatef(angle, x, y, z);
	}

	public static void glMatrixMode(int mode) {
		GL11.glMatrixMode(mode);
	}

	public static void glLoadIdentity() {
		GL11.glLoadIdentity();
	}

	public static void glGetFloat(int name, FloatBuffer target) {
		GL11.glGetFloatv(name, target);
	}

	public static void glLoadMatrix(FloatBuffer matrix) {
		GL11.glLoadMatrixf(matrix);
	}

	public static void glMultMatrix(FloatBuffer matrix) {
		GL11.glMultMatrixf(matrix);
	}
}
