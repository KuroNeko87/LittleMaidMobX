package net.blacklab.lmr.registry;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.world.WorldServer;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.world.ChunkEvent;
import net.minecraftforge.fml.common.eventhandler.EventPriority;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

public class RegistryEvents {

	@SubscribeEvent(priority = EventPriority.HIGHEST)
	public void onJoin(EntityJoinWorldEvent event) {
		if (!event.getWorld().isRemote && event.getEntity() instanceof EntityLittleMaid) {
			EntityLittleMaid maid = (EntityLittleMaid) event.getEntity();
			if (MaidRegistry.of(event.getWorld()).isOldCopy(maid)) {
				MaidRegistry.setAside(maid, "she was recovered before");
				event.setCanceled(true);
			}
		}
	}

	@SubscribeEvent
	public void onChunkLoad(ChunkEvent.Load event) {
		if (!event.getWorld().isRemote) {
			MaidRegistry.of(event.getWorld()).chunkLoaded(event.getWorld(), event.getChunk().x, event.getChunk().z);
		}
	}

	@SubscribeEvent
	public void onWorldTick(TickEvent.WorldTickEvent event) {
		if (event.phase == TickEvent.Phase.END && event.world instanceof WorldServer) {
			MaidRegistry.of(event.world).tick((WorldServer) event.world);
		}
	}
}
