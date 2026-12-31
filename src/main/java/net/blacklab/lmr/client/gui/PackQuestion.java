package net.blacklab.lmr.client.gui;

import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.pack.PackLibrary;
import net.blacklab.lmr.pack.PackTrust.Choice;
import net.minecraft.client.gui.GuiMainMenu;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** Asks about new packs with models once, when the main menu opens for the first time. */
public class PackQuestion {

	private static boolean asked;

	@SubscribeEvent
	public static void onGuiOpen(GuiOpenEvent event) {
		if (asked || !(event.getGui() instanceof GuiMainMenu)) {
			return;
		}
		asked = true;
		for (PackFile pack : PackLibrary.packs()) {
			if (PackLibrary.trust().of(pack) == Choice.ASK) {
				event.setGui(new GuiPackList(event.getGui()));
				return;
			}
		}
	}
}
