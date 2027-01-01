package net.blacklab.lmr.client.gui;

import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

/**
 * Pictures that were loaded only to be shown in a list. Few are loaded in one frame, so that scrolling stays smooth,
 * and the oldest are given back, so that looking through thousands does not fill the memory of the graphics card.
 */
class PreviewTextures {

	private static final long TIME_PER_FRAME = 6_000_000L;
	private static final int KEPT = 1024;

	private final TextureManager textures = Minecraft.getMinecraft().getTextureManager();
	/** The one used last is the last. */
	private final Set<ResourceLocation> loaded = new LinkedHashSet<>();
	private long spent;

	void nextFrame() {
		spent = 0;
		if (loaded.size() > KEPT) {
			List<ResourceLocation> oldest = new ArrayList<>(loaded).subList(0, loaded.size() - KEPT);
			oldest.forEach(this::release);
		}
	}

	/** @return false if a picture has to wait for one of the next frames */
	boolean ready(Collection<ResourceLocation> needed) {
		for (ResourceLocation picture : needed) {
			if (picture == null) {
				continue;
			}
			if (textures.getTexture(picture) == null) {
				if (spent > TIME_PER_FRAME) {
					return false;
				}
				long start = System.nanoTime();
				textures.bindTexture(picture);
				spent += System.nanoTime() - start;
				loaded.add(picture);
			} else if (loaded.remove(picture)) {
				loaded.add(picture);
			}
		}
		return true;
	}

	private void release(ResourceLocation picture) {
		loaded.remove(picture);
		// If a maid in the world uses it too, the game loads it again.
		textures.deleteTexture(picture);
	}

	void releaseAll() {
		new ArrayList<>(loaded).forEach(this::release);
	}

	int size() {
		return loaded.size();
	}
}
