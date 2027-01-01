package net.blacklab.lmr.network;

import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
public class ProxyCommon
{
	public int OFFSET_COUNT = 0;
	public void rendererRegister() {}
	public void onItemPickup(EntityPlayer lmm_EntityLittleMaidAvatar,Entity entity, int i) {}
	public void onCriticalHit(EntityPlayer pAvatar, Entity par1Entity) {}
	public void onEnchantmentCritical(EntityPlayer pAvatar, Entity par1Entity) {}
	public EntityPlayer getClientPlayer(){ return null; }
	/** Pictures and sounds from packs. Client only. */
	public void registerResources() {}
	public void registerClientEvents() {}
	/** False if looks are read again later, and reported then. */
	public boolean looksAreComplete() {
		return true;
	}
	/** The model of another mod for a look without one. Null if there is none. Client only. */
	public ModelMultiBase[] otherModel(String name) {
		return null;
	}
	public void runCountThread() {}
	public void onClientCustomPayLoad(LMRMessage lmrMessage) {};
	
	public boolean isSinglePlayer()
	{
		return FMLCommonHandler.instance().getMinecraftServerInstance().isSinglePlayer();
	}
	public void playLittleMaidSound(World world, double posX, double posY,
			double posZ, String s, float soundVolume, float lpitch, boolean b) {
		
	}
	public Object getClientGuiElement(int iD, EntityPlayer player, World world, int x, int y, int z) {
		return null;
	}
}
