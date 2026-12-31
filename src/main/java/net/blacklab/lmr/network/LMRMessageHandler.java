package net.blacklab.lmr.network;

import net.blacklab.lmr.LittleMaidReengaged;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class LMRMessageHandler implements IMessageHandler<LMRMessage, IMessage> {

	/** Called on the network's own thread, where nothing of the world may be touched. The game thread does the work. */
	@Override
	public IMessage onMessage(LMRMessage message, MessageContext ctx) {
		if (message.data != null) {
			if (ctx.side.isClient()) {
				LittleMaidReengaged.proxy.onClientCustomPayLoad(message);
			} else {
				EntityPlayerMP player = ctx.getServerHandler().player;
				player.getServerWorld().addScheduledTask(() -> LMRNetwork.onServerCustomPayload(player, message));
			}
		}
		return null;
	}
}
