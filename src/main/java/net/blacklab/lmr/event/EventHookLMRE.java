package net.blacklab.lmr.event;

import net.minecraftforge.event.entity.living.LivingSetAttackTargetEvent;
import net.minecraft.entity.EntityLiving;
import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.api.event.EventLMRE;
import net.blacklab.lmr.api.mode.UtilModeFarmer;
import net.blacklab.lmr.client.entity.EntityLittleMaidAvatarSP;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.EntityLittleMaidAvatarMP;
import net.blacklab.lmr.entity.IEntityLittleMaidAvatar;
import net.blacklab.lmr.entity.mode.EntityMode_Basic;
import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.rules.Rules;
import net.blacklab.lmr.util.IFF;
import net.blacklab.lmr.util.helper.ItemHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerPickupXpEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class EventHookLMRE
{
	@SubscribeEvent
	public void onEntityItemPickupEvent(EntityItemPickupEvent event)
	{
		if(event.getEntityPlayer() instanceof EntityLittleMaidAvatarSP)
		{
			if(event.getItem()!=null)
			{
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public void onEntityJoinWorld(EntityJoinWorldEvent event){
		if (event.isCanceled()) {
			return;
		}
		if(event.getEntity() instanceof EntityLittleMaid){
			EntityLittleMaid maid = (EntityLittleMaid) event.getEntity();
			if(maid.isContract()||maid.isWildSaved) return;
			maid.onSpawnWithEgg();
//			int c = maid.getTextureBox()[0].getWildColorBits();
//			if(c<=0) maid.setColor(12); else for(int i=15;i>=0;i--){
//				int x = (int) Math.pow(2, i);
//				if((c&x)==x) maid.setColor(i);
//			}
			maid.isWildSaved = true;
//			event.setResult(Result.ALLOW);
//			NBTTagCompound t = new NBTTagCompound();
//			maid.writeEntityToNBT(t);
//			maid.readEntityFromNBT(t);
			if(event.getWorld().isRemote) maid.setTextureNames();
		}

		// TODO issue #9 merge from LittleMaidMobAX(https://github.com/asiekierka/littleMaidMobX/commit/92b2850b1bc4a70b69629cfc84c92748174c8bc6)
		if (event.getEntity() instanceof EntityArrow) {
				EntityArrow arrow = (EntityArrow) event.getEntity();
				if (arrow.shootingEntity instanceof IEntityLittleMaidAvatar) {
					IEntityLittleMaidAvatar avatar = (IEntityLittleMaidAvatar) arrow.shootingEntity;
					/* if (arrow.isDead) {
						for (Object obj : arrow.world.loadedEntityList) {
							if (obj instanceof EntityCreature && !(obj instanceof LMM_EntityLittleMaid)) {
								EntityCreature ecr = (EntityCreature)obj;
								if (ecr.getEntityToAttack() == avatar) {
									ecr.setTarget(avatar.getMaid());
								}
							}
						}
					} */
					arrow.shootingEntity = avatar.getMaid();
					LittleMaidReengaged.Debug("Set "+event.getEntity().getClass()+" field shootingEntity from avator to maid");
			}
		}
	}

	@SubscribeEvent
	public void onLivingAttack(LivingAttackEvent event) {
		Entity entity = event.getSource().getTrueSource();
		EntityLittleMaid maid = entity instanceof EntityLittleMaidAvatarMP ? ((EntityLittleMaidAvatarMP) entity).avatar
				: entity instanceof EntityLittleMaid ? (EntityLittleMaid) entity : null;
		// Snowballs hurt nobody, and maids play with them.
		if (maid != null && event.getAmount() > 0F && maid.mustSpare(event.getEntity())) {
			event.setCanceled(true);
			return;
		}
		if (entity instanceof EntityLittleMaidAvatarMP) {
			((EntityLittleMaidAvatarMP) entity).avatar.addMaidExperience(0.16f * event.getAmount());
		}
	}

	@SubscribeEvent
	public void onLivingHurt(LivingHurtEvent event) {
		Entity entity = event.getSource().getImmediateSource();
		if (entity instanceof EntityArrow && ((EntityArrow) entity).shootingEntity instanceof EntityLittleMaid) {
			((EntityLittleMaid)((EntityArrow) entity).shootingEntity).addMaidExperience(0.18f * event.getAmount());
		}
	}

	@SubscribeEvent
	public void onPickUpXP(PlayerPickupXpEvent event) {
		EntityPlayer player = event.getEntityPlayer();
		if (player instanceof EntityLittleMaidAvatarMP) {
			EntityLittleMaid maid = ((EntityLittleMaidAvatarMP) player).avatar;
			maid.addMaidExperience(event.getOrb().getXpValue()/(maid.getExpBooster()*10f));
			maid.playSound("random.orb");
			event.getOrb().setDead();
			event.setCanceled(true);
		}
	}

	/** She appears for a player: he learns how she looks. */
	@SubscribeEvent
	public void onStartTracking(PlayerEvent.StartTracking event) {
		if (event.getTarget() instanceof EntityLittleMaid) {
			LMRNetwork.sendLook((EntityLittleMaid) event.getTarget(), event.getEntityPlayer());
		}
	}

	/** Reads his friend/foe list and registered items before his maids need them. */
	@SubscribeEvent
	public void onLogin(net.minecraftforge.fml.common.gameevent.PlayerEvent.PlayerLoggedInEvent event) {
		IFF.readItems(event.player.getUniqueID());
		Rules.tell(event.player);
	}

	@SubscribeEvent
	public void onItemPutChest(EventLMRE.ItemPutChestEvent event){
		LittleMaidReengaged.Debug("HOOK");
		EntityLittleMaid maid = event.maid;
		ItemStack stack = event.stack;

		if(ItemHelper.isSugar(stack.getItem()) || stack.getItem() == Items.CLOCK){
			event.setCanceled(true);
		}

		if(maid.getMaidModeInt() == EntityMode_Basic.mmode_FarmPorter){
			if(event.maidStackIndex <= 13 && UtilModeFarmer.isSeed(maid.getMaidMasterUUID(), stack.getItem()) || UtilModeFarmer.isHoe(maid, stack)){
				event.setCanceled(true);
			}
		}
	}

	/** She strikes through a stand-in player. Whoever wants to fight back, or helps a friend, must turn on her and not on it. */
	@SubscribeEvent
	public void onTargetStandIn(LivingSetAttackTargetEvent event) {
		if (event.getTarget() instanceof EntityLittleMaidAvatarMP && event.getEntityLiving() instanceof EntityLiving) {
			EntityLittleMaid maid = ((EntityLittleMaidAvatarMP) event.getTarget()).avatar;
			EntityLiving mob = (EntityLiving) event.getEntityLiving();
			mob.setAttackTarget(maid == mob || maid == null || maid.isDead ? null : maid);
		}
	}
}
