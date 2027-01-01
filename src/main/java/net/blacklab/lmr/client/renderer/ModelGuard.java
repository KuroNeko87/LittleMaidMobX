package net.blacklab.lmr.client.renderer;

import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.Tessellator;

/** Runs code of a model from a pack. A fault in it costs one look, not the game. */
public final class ModelGuard {

	private ModelGuard() {}

	public static void run(ModelMultiBase model, Runnable action) {
		if (model == null) {
			return;
		}
		if (model.getClass().getClassLoader() == ModelGuard.class.getClassLoader()) {
			// One of our own. A fault there should be seen.
			action.run();
			return;
		}
		PackDrawing.reset();
		int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
		try {
			action.run();
		} catch (RuntimeException | LinkageError e) {
			tidyUp(depth);
			ModelManager.instance.modelFailed(model, e);
		}
	}

	/** For drawing code of other mods. Returns what went wrong, or null. */
	public static Throwable attempt(Runnable action) {
		int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
		try {
			action.run();
			return null;
		} catch (RuntimeException | LinkageError e) {
			tidyUp(depth);
			return e;
		}
	}

	/** The model has stopped in the middle of something. */
	private static void tidyUp(int depth) {
		if (GL11.glGetInteger(GL11.GL_LIST_INDEX) != 0) {
			GL11.glEndList();
		}
		BufferBuilder buffer = Tessellator.getInstance().getBuffer();
		try {
			buffer.finishDrawing();
			buffer.reset();
		} catch (IllegalStateException e) {
			// It was not drawing.
		}
		for (int now = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH); now > depth; now--) {
			GL11.glPopMatrix();
		}
		GlStateManager.enableTexture2D();
		GlStateManager.color(1F, 1F, 1F, 1F);
	}
}
