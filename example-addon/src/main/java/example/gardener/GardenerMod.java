package example.gardener;

import java.util.Collections;

import net.blacklab.lmr.api.LittleMaidApi;
import net.blacklab.lmr.api.MaidTarget;
import net.blacklab.lmr.api.client.LittleMaidClientApi;
import net.blacklab.lmr.api.event.EventLMRE;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** An example for the addon API of LittleMaidMobX: a job, a button, a default target and an event. */
@Mod(modid = GardenerMod.ID, name = "Little Maid Gardener (example)", version = "1", dependencies = "required-after:lmreengaged")
public class GardenerMod {

	public static final String ID = "lmgardener";
	private static final ResourceLocation WAVE = new ResourceLocation(ID, "wave");

	@Mod.EventHandler
	public void init(FMLInitializationEvent event) {
		LittleMaidApi.registerJob(new GardenerJob());
		LittleMaidApi.registerAction(WAVE, (maid, owner) -> {
			maid.getJumpHelper().setJumping();
			owner.sendMessage(new TextComponentTranslation("lmgardener.wave", maid.getDisplayName(), LittleMaidApi.maidsOf(owner).size()));
		});
		// Gardeners like silverfish. Everyone can still change that in the list of targets.
		LittleMaidApi.setDefaultTarget(new ResourceLocation("silverfish"), MaidTarget.NEVER);
		MinecraftForge.EVENT_BUS.register(this);
		if (event.getSide().isClient()) {
			Buttons.register();
		}
	}

	@SubscribeEvent
	public void onHired(EventLMRE.HiredEvent event) {
		event.owner.sendMessage(new TextComponentTranslation("lmgardener.hired", event.maid.getDisplayName()));
	}

	/** In a class of its own, because a server does not have what it uses. */
	private static final class Buttons {

		static void register() {
			LittleMaidClientApi.addButton(WAVE, maid -> new ItemStack(Items.FIREWORKS), maid -> Collections.singletonList(I18n.format("lmgardener.button")));
		}
	}
}
