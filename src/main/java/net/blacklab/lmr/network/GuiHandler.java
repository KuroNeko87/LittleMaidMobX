package net.blacklab.lmr.network;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.inventory.ContainerInventoryLittleMaid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.IGuiHandler;

public class GuiHandler implements IGuiHandler
{
	public static final int GUI_ID_INVVENTORY	= 0;
	public static final int GUI_ID_IFF			= 1;
	
	/** @param x the number of the maid, see {@link EntityLittleMaid#displayGUIMaidInventory} */
	@Override
	public Object getServerGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z)
	{
		// The friend/foe list has no items, so the server has nothing to open for it.
		Entity entity = ID == GUI_ID_INVVENTORY ? world.getEntityByID(x) : null;
		return entity instanceof EntityLittleMaid ? new ContainerInventoryLittleMaid(player.inventory, (EntityLittleMaid) entity) : null;
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z)
	{
		return LittleMaidReengaged.proxy.getClientGuiElement(ID, player, world, x, y, z);
	}
}
