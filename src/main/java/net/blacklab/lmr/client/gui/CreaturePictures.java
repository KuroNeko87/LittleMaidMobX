package net.blacklab.lmr.client.gui;

import java.util.HashMap;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.client.renderer.ModelGuard;
import net.blacklab.lmr.util.IFF;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/** Small pictures of creatures in a list. One that cannot be drawn is not tried again. */
class CreaturePictures {

	private final Map<String, EntityLivingBase> made = new HashMap<>();
	private boolean mayCreate;

	/** Creatures of other mods can be slow to make: one in each frame. */
	void nextFrame() {
		mayCreate = true;
	}

	/** The name for an id such as "minecraft:cow". Empty if its mod is missing. */
	static String nameOf(String id) {
		EntityEntry entry = ForgeRegistries.ENTITIES.getValue(new ResourceLocation(id));
		return entry != null && IFF.creatures().get(entry.getName()) == entry ? entry.getName() : "";
	}

	boolean cannotShow(String name) {
		return made.containsKey(name) && made.get(name) == null;
	}

	private EntityLivingBase creature(String name) {
		if (!made.containsKey(name)) {
			if (!mayCreate) {
				return null;
			}
			mayCreate = false;
			Entity entity = null;
			try {
				entity = IFF.creatures().get(name).newInstance(Minecraft.getMinecraft().world);
			} catch (RuntimeException | LinkageError e) {
				LittleMaidReengaged.LOGGER.warn("{} cannot be shown", name, e);
			}
			made.put(name, entity instanceof EntityLivingBase ? (EntityLivingBase) entity : null);
		}
		return made.get(name);
	}

	/** In the field from (x, y), of which nothing is drawn above clipTop or below clipBottom. */
	void draw(String name, int x, int y, int width, int height, int clipTop, int clipBottom, int maxScale) {
		EntityLivingBase creature = creature(name);
		if (creature == null) {
			return;
		}
		Minecraft mc = Minecraft.getMinecraft();
		int top = Math.max(y, clipTop);
		int bottom = Math.min(y + height, clipBottom);
		int factor = new ScaledResolution(mc).getScaleFactor();
		boolean clipped = GL11.glIsEnabled(GL11.GL_SCISSOR_TEST);
		GL11.glPushAttrib(GL11.GL_SCISSOR_BIT);
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor(x * factor, mc.displayHeight - bottom * factor, width * factor, Math.max(0, bottom - top) * factor);
		int scale = MathHelper.clamp((int) Math.min((height - 6F) / creature.height, (width - 6F) / creature.width), 1, maxScale);
		Entity lookedAt = mc.getRenderManager().pointedEntity;
		mc.getRenderManager().pointedEntity = null;
		GlStateManager.enableDepth();
		// Otherwise it has the colour of what was drawn before.
		GlStateManager.color(1F, 1F, 1F, 1F);
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		Throwable error = ModelGuard.attempt(() -> GuiInventory.drawEntityOnScreen(x + width / 2, y + height - 3, scale, -30F, -5F, creature));
		if (error != null) {
			made.put(name, null);
			LittleMaidReengaged.LOGGER.warn("{} cannot be shown", name, error);
			mc.getRenderManager().setRenderShadow(true);
			RenderHelper.disableStandardItemLighting();
		}
		mc.getRenderManager().pointedEntity = lookedAt;
		GL11.glPopAttrib();
		if (!clipped) {
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
		}
		GlStateManager.color(1F, 1F, 1F, 1F);
	}
}
