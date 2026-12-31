package net.blacklab.lmr.client.resource;

import java.awt.image.BufferedImage;
import java.io.IOException;

import net.blacklab.lmr.LittleMaidReengaged;
import net.minecraft.client.renderer.texture.AbstractTexture;
import net.minecraft.client.renderer.texture.TextureUtil;
import net.minecraft.client.resources.IResource;
import net.minecraft.client.resources.IResourceManager;
import net.minecraft.util.ResourceLocation;

/**
 * The upper half of the game's Steve skin. The built-in look "Crafter_Steve" needs the 64x32 layout of older
 * versions; replacing the game's own picture instead changed the default skin of every player.
 */
public class ClassicSkinTexture extends AbstractTexture {

	public static final ResourceLocation LOCATION = new ResourceLocation(LittleMaidReengaged.DOMAIN, "textures/entity/steve_classic.png");
	private static final ResourceLocation STEVE = new ResourceLocation("textures/entity/steve.png");

	@Override
	public void loadTexture(IResourceManager resourceManager) throws IOException {
		deleteGlTexture();
		try (IResource resource = resourceManager.getResource(STEVE)) {
			BufferedImage skin = TextureUtil.readBufferedImage(resource.getInputStream());
			int height = Math.min(skin.getHeight(), skin.getWidth() / 2);
			TextureUtil.uploadTextureImage(getGlTextureId(), skin.getSubimage(0, 0, skin.getWidth(), height));
		}
	}
}
