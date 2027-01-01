package net.blacklab.lmr.entity;

import net.blacklab.lmr.LittleMaidReengaged;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.fml.common.Loader;

/**
 * Some mods prepare a player when he enters the world. Her stand-in never enters it: the event for that would give it
 * things of all kinds, and every mod would think that somebody has joined. So what is needed is done here by name.
 */
final class StandInSetup {

	private static boolean broken;

	private StandInSetup() {}

	static void prepare(EntityPlayer standIn) {
		if (broken || !Loader.isModLoaded("minefantasyreforged")) {
			return;
		}
		try {
			// Without skills, MineFantasy Reforged reports an error at every blow.
			Class<?> playerData = Class.forName("minefantasy.mfr.data.PlayerData");
			Object data = playerData.getMethod("get", EntityPlayer.class).invoke(null, standIn);
			Class<?> skills = Class.forName("minefantasy.mfr.mechanics.RPGElements");
			if (data != null && skills.getField("isSystemActive").getBoolean(null)) {
				skills.getMethod("initSkills", playerData).invoke(null, data);
			}
		} catch (ReflectiveOperationException | RuntimeException | LinkageError e) {
			broken = true;
			LittleMaidReengaged.LOGGER.warn("Maids have no skills of MineFantasy Reforged. Another version of it?", e);
		}
	}
}
