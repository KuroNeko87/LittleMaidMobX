package net.blacklab.lmr.api.event;

import net.blacklab.lmr.entity.EntityLittleMaid;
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
