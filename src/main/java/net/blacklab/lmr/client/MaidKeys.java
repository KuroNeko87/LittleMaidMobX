package net.blacklab.lmr.client;

import org.lwjgl.input.Keyboard;

import net.blacklab.lmr.client.gui.GuiMaidManager;
import net.blacklab.lmr.client.renderer.CreatureLook;
import net.blacklab.lmr.rules.Rules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.settings.KeyBinding;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.client.registry.ClientRegistry;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.InputEvent;
import net.minecraftforge.fml.common.network.FMLNetworkEvent;

/** Keys of the mod, and leaving a server. No key is set at first, because other mods already use the obvious ones. */
public final class MaidKeys {

	private static final KeyBinding MANAGER = new KeyBinding("key.littlemaidmobx.manager", Keyboard.KEY_NONE, "key.categories.littlemaidmobx");

	private MaidKeys() {}

	public static void register() {
		ClientRegistry.registerKeyBinding(MANAGER);
		MinecraftForge.EVENT_BUS.register(MaidKeys.class);
	}

	@SubscribeEvent
	public static void onLeave(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
		Rules.forget();
		CreatureLook.forget();
	}

	@SubscribeEvent
	public static void onKey(InputEvent.KeyInputEvent event) {
		Minecraft mc = Minecraft.getMinecraft();
		if (MANAGER.isPressed() && mc.currentScreen == null && mc.player != null) {
			mc.displayGuiScreen(new GuiMaidManager(null));
		}
	}
}
