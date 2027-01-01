package net.blacklab.lmr.client.compat;

import java.lang.reflect.Constructor;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.blacklab.lmr.pack.PackLibrary;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;

/**
 * Models of ModchuLib, if the player has installed it: looks whose model is in no pack get theirs from there.
 * ModchuLib has its own bridge class for the models of LittleMaidReengaged. It is only used here, nothing of it is in this mod.
 */
public final class ModchuModels {

	private static final String BRIDGE = "modchu.lib.lmm.common.mc190_222.ModchuLmrModel";
	private static final String[] PLACES = {"modchu.model.multimodel.MultiModel_", "modchu.model.multimodel.base.MultiModel_"};

	private static Constructor<?> bridge;

	private ModchuModels() {}

	public static boolean isExpected() {
		return Loader.isModLoaded("modchulib");
	}

	public static void start() {
		if (isExpected()) {
			MinecraftForge.EVENT_BUS.register(new ModchuModels());
		}
	}

	/** ModchuLib is ready some moments after the game shows its menu. Looks are only read again while no world is open. */
	@SubscribeEvent
	public void onTick(TickEvent.ClientTickEvent event) {
		if (event.phase != TickEvent.Phase.END || Minecraft.getMinecraft().world != null) {
			return;
		}
		try {
			if (!Class.forName("modchu.model.ModchuModel_Main").getField("initModsLoaded").getBoolean(null)) {
				return;
			}
			MinecraftForge.EVENT_BUS.unregister(this);
			// It knows this mod by the display name of former versions. Set later than its own start, so that it
			// does not change our list of looks by itself.
			Class<?> maids = Class.forName("modchu.lib.Modchu_LMMManager");
			for (String flag : new String[] {"isMMM", "isLMM", "isLMR"}) {
				maids.getField(flag).setBoolean(null, true);
			}
			bridge = Class.forName(BRIDGE).getConstructor(Class.class, float.class);
		} catch (ClassNotFoundException e) {
			// ModchuLib alone has no models.
			MinecraftForge.EVENT_BUS.unregister(this);
			PackLibrary.report();
			return;
		} catch (ReflectiveOperationException | LinkageError e) {
			MinecraftForge.EVENT_BUS.unregister(this);
			LittleMaidReengaged.LOGGER.warn("This version of ModchuLib is not known, its models are not used: {}", e.toString());
			PackLibrary.report();
			return;
		}
		PackLibrary.answersChanged();
		ModelManager.instance.reload();
		LittleMaidReengaged.LOGGER.info("Connected to ModchuLib");
		PackLibrary.report();
	}

	/** The body and two sizes of armour. Null if ModchuLib is missing or has no such model. */
	public static ModelMultiBase[] find(String name) {
		if (bridge == null) {
			return null;
		}
		for (String place : PLACES) {
			Class<?> type;
			try {
				type = Class.forName(place + name);
			} catch (ClassNotFoundException | LinkageError e) {
				continue;
			}
			try {
				ModelMultiBase body = (ModelMultiBase) bridge.newInstance(type, 0F);
				float[] armor = body.getArmorModelsSize();
				return new ModelMultiBase[] {body, (ModelMultiBase) bridge.newInstance(type, armor[0]), (ModelMultiBase) bridge.newInstance(type, armor[1])};
			} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
				LittleMaidReengaged.LOGGER.warn("Model {} of ModchuLib cannot be used", name, e);
				return null;
			}
		}
		return null;
	}
}
