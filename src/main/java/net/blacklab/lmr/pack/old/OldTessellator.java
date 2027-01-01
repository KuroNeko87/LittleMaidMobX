package net.blacklab.lmr.pack.old;

import net.minecraft.client.renderer.BufferBuilder;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.vertex.DefaultVertexFormats;

/** Draws faces as Minecraft 1.6 did: one normal for all corners that follow. */
public class OldTessellator {

	private final Tessellator game;
	private float normalX;
	private float normalY;
	private float normalZ;

	OldTessellator(Tessellator game) {
		this.game = game;
	}

	public void start(int shape) {
		normalX = normalY = normalZ = 0F;
		game.getBuffer().begin(shape, DefaultVertexFormats.OLDMODEL_POSITION_TEX_NORMAL);
	}

	public void normal(float x, float y, float z) {
		normalX = x;
		normalY = y;
		normalZ = z;
	}

	public void corner(double x, double y, double z, double u, double v) {
		BufferBuilder buffer = game.getBuffer();
		buffer.pos(x, y, z).tex(u, v).normal(normalX, normalY, normalZ).endVertex();
	}

	public int draw() {
		game.draw();
		return 0;
	}
}
