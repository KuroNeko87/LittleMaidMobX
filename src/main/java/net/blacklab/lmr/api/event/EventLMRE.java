package net.blacklab.lmr.api.event;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;
import net.minecraftforge.fml.common.eventhandler.Cancelable;
import net.minecraftforge.fml.common.eventhandler.Event;

/** The mod's own events. They are sent on {@code MinecraftForge.EVENT_BUS}. */
public class EventLMRE extends Event {

	public EntityLittleMaid maid;

	public static class MaidLevelUpEvent extends EventLMRE {
		
		public int level = 0;
		
		public MaidLevelUpEvent(EntityLittleMaid maid, int level) {
			super(maid);
			this.level = level;
		}
	}

	/** A player has hired her, also if she was hired before. On the server. */
	public static class HiredEvent extends EventLMRE {

		public final EntityPlayer owner;

		public HiredEvent(EntityLittleMaid maid, EntityPlayer owner) {
			super(maid);
			this.owner = owner;
		}
	}

	/** She has another job. On the server, also while she is loaded. */
	public static class JobChangedEvent extends EventLMRE {

		/** As in her save, such as "Fencer" or "mymod:beekeeper". */
		public final String job;

		public JobChangedEvent(EntityLittleMaid maid, String job) {
			super(maid);
			this.job = job;
		}
	}

	@Cancelable
	public static class ItemPutChestEvent extends EventLMRE{
		
		public IInventory target;
		public ItemStack stack;
		public int maidStackIndex;
	
		public ItemPutChestEvent(EntityLittleMaid maid, IInventory target, ItemStack stack, int maidStackIndex){
			super(maid);
			this.target = target;
			this.stack = stack;
			this.maidStackIndex = maidStackIndex;
		}
		
	}

	public EventLMRE(EntityLittleMaid living) {
		maid = living;
	}
	
	/** Once canceled, an event stays canceled. */
	@Override
	public void setCanceled(boolean flag) {
		super.setCanceled(flag || isCanceled());
	}
}
