package net.blacklab.lmr.api.client;

import java.util.List;
import java.util.function.Function;

import net.blacklab.lmr.client.gui.AddonButtons;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.network.LMRNetwork;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** For other mods, on the client only. */
public final class LittleMaidClientApi {

	private LittleMaidClientApi() {}

	/**
	 * A button on the right of a maid's inventory. A click runs the action of the same name on the server, see
	 * {@link net.blacklab.lmr.api.LittleMaidApi#registerAction}. Icon and text are asked for all the time, so that they can show her present state.
	 *
	 * @param icon null hides the button
	 * @param tooltip lines, already translated
	 */
	public static void addButton(ResourceLocation action, Function<EntityLittleMaid, ItemStack> icon, Function<EntityLittleMaid, List<String>> tooltip) {
		AddonButtons.add(action, icon, tooltip);
	}

	/** Runs an action on the server without a button, for example from a key or a screen of your own. */
	public static void sendAction(EntityLittleMaid maid, ResourceLocation action) {
		LMRNetwork.sendAction(maid, action);
	}
}
