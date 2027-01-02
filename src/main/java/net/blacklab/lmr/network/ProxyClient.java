package net.blacklab.lmr.network;

import net.blacklab.lmr.client.compat.ModchuModels;
import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.minecraft.item.Item;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.List;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.client.entity.EntityLittleMaidForTexSelect;
import net.blacklab.lmr.client.MaidKeys;
import net.blacklab.lmr.client.gui.GuiMaidManager;
import net.blacklab.lmr.client.gui.GuiTargets;
import net.blacklab.lmr.client.gui.inventory.GuiMaidInventory;
import net.blacklab.lmr.client.resource.ClassicSkinTexture;
import net.blacklab.lmr.client.gui.PackQuestion;
import net.blacklab.lmr.client.resource.PackResources;
import net.blacklab.lmr.client.sound.SoundLoader;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.EntityMarkerDummy;
import net.blacklab.lmr.entity.renderfactory.RenderFactoryLittleMaid;
import net.blacklab.lmr.entity.renderfactory.RenderFactoryMarkerDummy;
import net.blacklab.lmr.entity.renderfactory.RenderFactoryModelSelect;
import net.blacklab.lmr.item.ItemMaidContract;
import net.blacklab.lmr.item.ItemMaidTotem;
import net.blacklab.lmr.rules.Rules;
import net.blacklab.lmr.util.EnumSound;
import net.blacklab.lmr.util.IFF;
import net.blacklab.lmr.util.helper.NetworkHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.particle.ParticleItemPickup;
import net.minecraft.client.renderer.block.model.ModelBakery;
import net.minecraft.client.renderer.block.model.ModelResourceLocation;
import net.minecraft.client.resources.IResourcePack;
import net.minecraft.client.resources.SimpleReloadableResourceManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;
import net.minecraftforge.client.model.ModelLoader;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.FMLClientHandler;
import net.minecraftforge.fml.client.registry.RenderingRegistry;
import net.minecraftforge.fml.relauncher.ReflectionHelper;

/**
 * クライアント専用処理。
 * マルチ用に分離。
 * 分離しとかないとNoSuchMethodで落ちる。
 */
public class ProxyClient extends ProxyCommon
{
	public void rendererRegister() {
		ModelLoader.setCustomModelResourceLocation(
				LittleMaidReengaged.spawnEgg, 0, new ModelResourceLocation(
						LittleMaidReengaged.DOMAIN+":spawn_littlemaid_egg", "inventory"));
		ModelLoader.setCustomModelResourceLocation(LittleMaidReengaged.registerKey, 0,
				new ModelResourceLocation(LittleMaidReengaged.DOMAIN+":registerkey",
						"inventory"));
		ModelLoader.setCustomModelResourceLocation(LittleMaidReengaged.registerKey, 1,
				new ModelResourceLocation(LittleMaidReengaged.DOMAIN+":registerkey",
						"inventory"));

		ModelLoader.setCustomModelResourceLocation(LittleMaidReengaged.maidTotem, 0, new ModelResourceLocation(ItemMaidTotem.NAME, "inventory"));
		ModelLoader.setCustomModelResourceLocation(LittleMaidReengaged.maidContract, 0, new ModelResourceLocation(ItemMaidContract.NAME, "inventory"));
		for (Item item : LittleMaidReengaged.fromFiris) {
			ModelLoader.setCustomModelResourceLocation(item, 0, new ModelResourceLocation(item.getRegistryName(), "inventory"));
		}
		String porter_modelName_A = LittleMaidReengaged.DOMAIN + ":maidporter_0";
		String porter_modelName_B = LittleMaidReengaged.DOMAIN + ":maidporter_1";
//		ModelLoader.addVariantName(LittleMaidReengaged.maidPorter, LittleMaidReengaged.DOMAIN + ":maidporter_0", LittleMaidReengaged.DOMAIN + ":maidporter_1");
		ModelBakery.registerItemVariants(LittleMaidReengaged.maidPorter, new ResourceLocation(porter_modelName_A), new ResourceLocation(porter_modelName_B));
		ModelLoader.setCustomModelResourceLocation(LittleMaidReengaged.maidPorter, 0, new ModelResourceLocation(porter_modelName_A, "inventory"));
		ModelLoader.setCustomModelResourceLocation(LittleMaidReengaged.maidPorter, 1, new ModelResourceLocation(porter_modelName_B, "inventory"));

		RenderingRegistry.registerEntityRenderingHandler(EntityLittleMaid.class, new RenderFactoryLittleMaid());
		RenderingRegistry.registerEntityRenderingHandler(EntityLittleMaidForTexSelect.class, new RenderFactoryModelSelect());
		RenderingRegistry.registerEntityRenderingHandler(EntityMarkerDummy.class, new RenderFactoryMarkerDummy());
	}

	/* 呼び出し箇所なし
	public GuiContainer getContainerGUI(EntityClientPlayerMP var1, int var2,
			int var3, int var4, int var5) {
		Entity lentity = var1.world.getEntityByID(var3);
		if (lentity instanceof LMM_EntityLittleMaid) {
			LMM_GuiInventory lgui = new LMM_GuiInventory(var1, (LMM_EntityLittleMaid)lentity);
//			var1.openContainer = lgui.inventorySlots;
			return lgui;
		} else {
			return null;
		}
	}
	*/

// Avatarr

	public void onItemPickup(EntityPlayer pAvatar, Entity entity, int i) {
		// アイテム回収のエフェクト
		// TODO:こっちを使うか？
//		mc.effectRenderer.addEffect(new EntityPickupFX(mc.theWorld, entity, avatar, -0.5F));
		Minecraft mc = Minecraft.getMinecraft();
		mc.effectRenderer.addEffect(new ParticleItemPickup(mc.world, entity, pAvatar, 0.1F));
	}

	// TODO いらん？
	public void onCriticalHit(EntityPlayer pAvatar, Entity par1Entity) {
		//1.8後回し
//		MMM_Helper.mc.effectRenderer.addEffect(new EntityCrit2FX(MMM_Helper.mc.theWorld, par1Entity));
	}

	public void onEnchantmentCritical(EntityPlayer pAvatar, Entity par1Entity) {
		//1.8後回し
//		EntityCrit2FX entitycrit2fx = new EntityCrit2FX(MMM_Helper.mc.theWorld, par1Entity, "magicCrit");
//		MMM_Helper.mc.effectRenderer.addEffect(entitycrit2fx);
	}


	public EntityPlayer getClientPlayer()
	{
		return Minecraft.getMinecraft().player;
	}

	/* 呼び出し箇所なし
	public static void setAchievement() {
// MinecraftクラスからstatFileWriterが消えてる
//		MMM_Helper.mc.statFileWriter.readStat(mod_LMM_littleMaidMob.ac_Contract, 1);
	}
	*/

	/** In the first phase, before the game reads its sounds and pictures. */
	@Override
	public void registerResources() {
		SoundLoader.load();
		PackResources packs = new PackResources();
		// The game makes a new list from this one whenever resources are reloaded (F3+T, another resource pack or language).
		List<IResourcePack> always = ReflectionHelper.getPrivateValue(FMLClientHandler.class, FMLClientHandler.instance(), "resourcePackList");
		always.add(packs);
		Minecraft mc = Minecraft.getMinecraft();
		((SimpleReloadableResourceManager) mc.getResourceManager()).reloadResourcePack(packs);
	}

	@Override
	public void registerClientEvents() {
		ModchuModels.start();
		Minecraft mc = Minecraft.getMinecraft();
		mc.getTextureManager().loadTexture(ClassicSkinTexture.LOCATION, new ClassicSkinTexture());
		MinecraftForge.EVENT_BUS.register(PackQuestion.class);
		MaidKeys.register();
	}

	public boolean isSinglePlayer()
	{
		Minecraft mc = Minecraft.getMinecraft();
		// Not once the world is open to the local network.
		return mc.isSingleplayer() && mc.getIntegratedServer() != null && !mc.getIntegratedServer().getPublic();
	}

	@Override
	public void runCountThread(){
	}

	@Override
	public void playLittleMaidSound(World par1World, double x, double y, double z, String s, float v, float p, boolean b) {
/*
		if(!par1World.isRemote) return;
//		if(LMM_LittleMaidMobNX.proxy.OFFSET_COUNT==0){
//			LMM_LittleMaidMobNX.proxy.OFFSET_COUNT=2;
			if(soundCount<=1){
				soundCount++;
				try{
					par1World.playSound(x, y, z, s, v, p, b);
				}catch(Exception exception){
					Minecraft.getMinecraft().getSoundHandler().update();
				}
			}
//		}
*/
	}

	@Override
	public Object getClientGuiElement(int ID, EntityPlayer player, World world, int x, int y, int z) {
		Entity entity = world.getEntityByID(x);
		EntityLittleMaid maid = entity instanceof EntityLittleMaid ? (EntityLittleMaid) entity : null;
		switch(ID) {
			case GuiHandler.GUI_ID_INVVENTORY:
				return maid == null ? null : new GuiMaidInventory(player, maid);

			case GuiHandler.GUI_ID_IFF:
				return new GuiTargets(null);
		}
		return null;
	}

	@Override
	public void onClientCustomPayLoad(LMRMessage pPayload) {
		Minecraft.getMinecraft().addScheduledTask(() -> receive(pPayload));
	}

	private static void receive(LMRMessage pPayload) {
		EnumPacketMode lmode = EnumPacketMode.getEnumPacketMode(pPayload.data[0]);
		if (lmode == null || !lmode.toClient || Minecraft.getMinecraft().player == null) return;
		EntityLittleMaid lemaid = null;
		if (lmode.withEntity) {
			lemaid = LMRNetwork.getLittleMaid(pPayload.data, 1, Minecraft.getMinecraft().world);
			if (lemaid == null) return;
		}
		clientPayLoad(lmode, lemaid, Arrays.copyOfRange(pPayload.data, lmode.withEntity?5:1, pPayload.data.length));
	}

	private static void clientPayLoad(EnumPacketMode pMode, EntityLittleMaid lemaid, byte[] contents) {
		switch (pMode) {
		case CLIENT_SWINGARM :
			// 腕振り
			byte larm = contents[0];
			EnumSound lsound = EnumSound.getEnumSound(NetworkHelper.getIntFromPacket(contents, 1));
			lemaid.setSwinging(larm, lsound, NetworkHelper.getIntFromPacket(contents, 5)==1);
//			mod_LMM_littleMaidMob.Debug(String.format("SwingSound:%s", lsound.name()));
			break;

		case CLIENT_RULES :
			Rules.hear(contents);
			break;

		case CLIENT_MAIDS :
			if (Minecraft.getMinecraft().currentScreen instanceof GuiMaidManager) {
				((GuiMaidManager) Minecraft.getMinecraft().currentScreen).receive(contents);
			}
			break;

		case CLIENT_TARGETS :
			if (Minecraft.getMinecraft().currentScreen instanceof GuiTargets) {
				((GuiTargets) Minecraft.getMinecraft().currentScreen).receive(TargetList.read(contents));
			}
			break;

		case CLIENT_PLAY_SOUND :
			// 音声再生
			EnumSound lsound9 = EnumSound.getEnumSound(NetworkHelper.getIntFromPacket(contents, 0));
			LittleMaidReengaged.Debug(String.format("playSound:%s", lsound9.name()));
			lemaid.playSound(lsound9, contents[4]==1);
			break;
		case CLIENT_ONDEATH :
			lemaid.manualOnDeath();
			break;
		default:
			LMRNetwork.onClientSync(pMode, lemaid, contents);
			break;
		}
	}

	@Override
	public boolean looksAreComplete() {
		return !ModchuModels.isExpected();
	}

	@Override
	public ModelMultiBase[] otherModel(String name) {
		return ModchuModels.find(name);
	}

	public int soundCount = 0;

	public static class CountThread extends Thread{

		public boolean isRunning = true;

		@Override
		public void run() {
			while(isRunning){
				try {
					Thread.sleep(50);
				} catch (InterruptedException e) {
				}
				if(((ProxyClient)LittleMaidReengaged.proxy).soundCount>0){
					try {
						Thread.sleep(50);
					} catch (InterruptedException e) {
					}
					((ProxyClient)LittleMaidReengaged.proxy).soundCount--;
				}
			}
		}

		public void cancel(){
			isRunning = false;
		}
	}
}
