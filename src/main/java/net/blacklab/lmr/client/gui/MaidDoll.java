package net.blacklab.lmr.client.gui;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.blacklab.lmr.client.entity.EntityLittleMaidForTexSelect;
import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.blacklab.lmr.entity.maidmodel.TextureBox;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.world.World;

/** A maid who is not in the world, to show looks in a list. Her pictures are loaded a few at a time. */
class MaidDoll {

	static final TextureBox NOTHING = new TextureBox();

	static {
		NOTHING.models = new ModelMultiBase[3];
	}

	private final EntityLittleMaidForTexSelect doll;
	private final PreviewTextures pictures = new PreviewTextures();

	MaidDoll(World world, boolean contract) {
		doll = new EntityLittleMaidForTexSelect(world);
		doll.setContract(contract);
	}

	/** Before the first doll of a frame. */
	void nextFrame() {
		pictures.nextFrame();
	}

	void close() {
		pictures.releaseAll();
	}

	/** The default look stands in for one that is missing. */
	static TextureBox box(String name) {
		TextureBox box = ModelManager.instance.getTextureBox(name);
		return box != null ? box : ModelManager.instance.getTextureBox("default_" + ModelManager.defaultModelName);
	}

	/** @return false if a picture has to wait for one of the next frames */
	boolean dress(TextureBox look, int lookColor, TextureBox common, TextureBox[] pieces, String armorMaterial) {
		doll.textureData.textureBox = new TextureBox[] {look, common};
		for (int i = 0; i < 4; i++) {
			doll.textureData.pieceBox[i] = pieces == null ? null : pieces[i];
			for (int kind = 1; kind < 5; kind++) {
				doll.textureData.textures[kind][i] = null;
			}
		}
		doll.textureData.textures[0][0] = doll.textureData.textures[0][1] = null;
		doll.setColor(lookColor);
		doll.modeArmor = common != NOTHING;
		doll.setTextureNames(armorMaterial);
		List<ResourceLocation> needed = new ArrayList<>();
		for (int i = 0; i < 5; i++) {
			needed.addAll(Arrays.asList(doll.getTextures(i)));
		}
		return pictures.ready(needed);
	}

	/** Her feet are at (x, y). She is as large as the space allows, but small models do not become giants. */
	void draw(float x, float y, int maxWidth, int maxHeight, float turn, float look, float partialTicks) {
		TextureBox box = (TextureBox) doll.textureData.textureBox[0];
		float height = 1.35F;
		if (box != NOTHING) {
			height = MathHelper.clamp(box.getHeight(doll.textureData.entityCaps), 1F, 6F);
		}
		float scale = Math.min(maxHeight / (height * 1.15F), maxWidth / 0.8F);
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, 100F);
		GlStateManager.scale(scale, -scale, scale);
		GlStateManager.enableRescaleNormal();
		GlStateManager.enableColorMaterial();
		GlStateManager.enableDepth();
		GlStateManager.color(1F, 1F, 1F, 1F);
		GlStateManager.pushMatrix();
		GlStateManager.rotate(-15F, 0F, 1F, 0F);
		RenderHelper.enableStandardItemLighting();
		GlStateManager.popMatrix();
		doll.renderYawOffset = doll.prevRenderYawOffset = turn;
		doll.rotationYawHead = doll.prevRotationYawHead = turn + look;
		doll.rotationPitch = doll.prevRotationPitch = 0F;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		Minecraft.getMinecraft().getRenderManager().setRenderShadow(false);
		try {
			Minecraft.getMinecraft().getRenderManager().renderEntity(doll, 0D, 0D, 0D, 0F, partialTicks, false);
		} finally {
			Minecraft.getMinecraft().getRenderManager().setRenderShadow(true);
			RenderHelper.disableStandardItemLighting();
			GlStateManager.popMatrix();
			GlStateManager.disableRescaleNormal();
			GlStateManager.disableBlend();
			GlStateManager.enableAlpha();
			GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
			GlStateManager.disableTexture2D();
			GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
			GlStateManager.enableTexture2D();
			GlStateManager.color(1F, 1F, 1F, 1F);
		}
	}
}
