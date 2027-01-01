package net.blacklab.lmr.client.renderer;

import java.lang.reflect.Field;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.WeakHashMap;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.rules.Rule;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.IRangedAttackMob;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.util.EnumHandSide;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * A maid who looks like a creature of the game or of another mod. That mod draws her itself: it gets a creature of its own
 * that is not in the world, in her pose and with her things. Only the look is borrowed.
 */
public final class CreatureLook {

	/** Larger creatures are drawn smaller. */
	private static final float MAX_HEIGHT = 2.2F;

	private static final Map<EntityLittleMaid, EntityLiving> actors = new WeakHashMap<>();
	private static final Set<String> failed = new HashSet<>();

	private static final Field VEHICLE = ReflectionHelper.findField(Entity.class, "ridingEntity", "field_184239_as");

	private CreatureLook() {}

	private static void setVehicle(Entity rider, Entity vehicle) {
		try {
			VEHICLE.set(rider, vehicle);
		} catch (IllegalAccessException e) {
			throw new IllegalStateException(e);
		}
	}

	/** False if she has to be drawn as a maid: no such look, its mod is missing, or it does not work. */
	public static boolean draw(EntityLittleMaid maid, double x, double y, double z, float yaw, float partialTicks) {
		String id = maid.getCreature();
		if (id.isEmpty() || failed.contains(id) || !Rule.CREATURES.isOnHere()) {
			return false;
		}
		Throwable error = ModelGuard.attempt(() -> {
			EntityLiving actor = actor(maid, id);
			if (actor == null) {
				failed.add(id);
				return;
			}
			pose(actor, maid);
			RenderManager manager = Minecraft.getMinecraft().getRenderManager();
			Render<Entity> render = manager.getEntityRenderObject(actor);
			float scale = Math.min(1F, MAX_HEIGHT / actor.height);
			GlStateManager.pushMatrix();
			GlStateManager.translate(x, y, z);
			GlStateManager.scale(scale, scale, scale);
			// So that it sits. It is not really there, nobody else knows this rider.
			setVehicle(actor, maid.getRidingEntity());
			try {
				render.doRender(actor, 0D, 0D, 0D, yaw, partialTicks);
			} finally {
				setVehicle(actor, null);
			}
			GlStateManager.popMatrix();
		});
		if (error != null) {
			failed.add(id);
			actors.remove(maid);
			LittleMaidReengaged.LOGGER.warn("A maid cannot look like {}. She has her own look", id, error);
		}
		return !failed.contains(id);
	}

	/** After another list of mods or a new world, everything may be tried again. */
	public static void forget() {
		actors.clear();
		failed.clear();
	}

	/** How many times larger than a maid she is now, at least 1. */
	public static float size(EntityLittleMaid maid) {
		EntityLiving actor = actors.get(maid);
		if (actor == null || maid.getCreature().isEmpty() || failed.contains(maid.getCreature()) || !Rule.CREATURES.isOnHere()) {
			return 1F;
		}
		float scale = Math.min(1F, MAX_HEIGHT / actor.height);
		// Heads and ears are often above the height of a creature.
		return Math.max(1F, Math.max(actor.height * scale * 1.15F / 1.5F, actor.width * scale / 0.8F));
	}

	private static EntityLiving actor(EntityLittleMaid maid, String id) {
		EntityLiving actor = actors.get(maid);
		ResourceLocation name = new ResourceLocation(id);
		if (actor == null || actor.world != maid.world || !name.equals(EntityList.getKey(actor))) {
			Entity made = EntityList.createEntityByIDFromName(name, maid.world);
			actor = made instanceof EntityLiving && !(made instanceof EntityLittleMaid) ? (EntityLiving) made : null;
			if (actor != null) {
				// Some creatures look different by their number.
				actor.setEntityId(maid.getEntityId());
				actors.put(maid, actor);
			}
		}
		return actor;
	}

	private static void pose(EntityLiving actor, EntityLittleMaid maid) {
		actor.posX = maid.posX;
		actor.posY = maid.posY;
		actor.posZ = maid.posZ;
		actor.prevPosX = maid.prevPosX;
		actor.prevPosY = maid.prevPosY;
		actor.prevPosZ = maid.prevPosZ;
		actor.lastTickPosX = maid.lastTickPosX;
		actor.lastTickPosY = maid.lastTickPosY;
		actor.lastTickPosZ = maid.lastTickPosZ;
		actor.motionX = maid.motionX;
		actor.motionY = maid.motionY;
		actor.motionZ = maid.motionZ;
		actor.onGround = maid.onGround;
		actor.rotationYaw = maid.rotationYaw;
		actor.prevRotationYaw = maid.prevRotationYaw;
		actor.rotationPitch = maid.rotationPitch;
		actor.prevRotationPitch = maid.prevRotationPitch;
		actor.renderYawOffset = maid.renderYawOffset;
		actor.prevRenderYawOffset = maid.prevRenderYawOffset;
		actor.rotationYawHead = maid.rotationYawHead;
		actor.prevRotationYawHead = maid.prevRotationYawHead;
		actor.limbSwing = maid.limbSwing;
		actor.limbSwingAmount = maid.limbSwingAmount;
		actor.prevLimbSwingAmount = maid.prevLimbSwingAmount;
		// She has two arms that swing by themselves. The creature uses the stronger one.
		int arm = maid.getDominantArm();
		actor.swingProgress = maid.getSwingStatus(arm).swingProgress;
		actor.prevSwingProgress = maid.getSwingStatus(arm).prevSwingProgress;
		actor.hurtTime = maid.hurtTime;
		actor.maxHurtTime = maid.maxHurtTime;
		actor.deathTime = maid.deathTime;
		actor.attackedAtYaw = maid.attackedAtYaw;
		actor.ticksExisted = maid.ticksExisted;
		actor.setSneaking(maid.isSneaking());
		actor.setInvisible(maid.isInvisible());
		actor.setLeftHanded(maid.getPrimaryHand() == EnumHandSide.LEFT);
		if (actor instanceof IRangedAttackMob) {
			((IRangedAttackMob) actor).setSwingingArms(maid.isAimebow());
		}
		for (EntityEquipmentSlot slot : EntityEquipmentSlot.values()) {
			actor.setItemStackToSlot(slot, maid.getItemStackFromSlot(slot));
		}
		actor.setCustomNameTag(maid.hasCustomName() ? maid.getCustomNameTag() : "");
		actor.setAlwaysRenderNameTag(maid.hasCustomName() && (maid.getAlwaysRenderNameTag() || maid == Minecraft.getMinecraft().getRenderManager().pointedEntity));
	}
}
