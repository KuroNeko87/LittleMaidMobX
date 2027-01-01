package net.blacklab.lmr.api;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.player.EntityPlayer;

/** See {@link LittleMaidApi#registerAction}. */
@FunctionalInterface
public interface MaidAction {

	/** On the game thread of the server. */
	void run(EntityLittleMaid maid, EntityPlayer owner);
}
