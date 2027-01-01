package net.blacklab.lmr.rules;

import java.io.File;
import java.io.IOException;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.util.SettingsFile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.server.MinecraftServer;
import net.minecraftforge.fml.common.FMLCommonHandler;

/** The rules in force. On a server those of its settings file. Players are told, and cannot change them. */
public final class Rules {

	private static volatile Choices now = new Choices(Preset.CLASSIC);
	/** What the server this player is on has told him. Null without a server. */
	private static volatile Integer told;
	private static SettingsFile file;
	private static File place;

	private Rules() {}

	public static Choices now() {
		return now;
	}

	static boolean here(Rule rule) {
		Integer bits = told;
		return bits == null ? now.isOn(rule) : (bits & 1 << rule.ordinal()) != 0;
	}

	/** From the settings file. */
	public static void load(SettingsFile settings, File settingsPlace) {
		file = settings;
		place = settingsPlace;
		now = Choices.read(settings);
	}

	/** In force at once, in the settings file, and known to all players. */
	public static void change(Choices choices) {
		if (choices.equals(now)) {
			return;
		}
		now = choices;
		synchronized (Rules.class) {
			if (file != null) {
				choices.write(file);
				try {
					file.save(place);
				} catch (IOException e) {
					LittleMaidReengaged.LOGGER.error("The settings could not be saved", e);
				}
			}
		}
		MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
		if (server != null && server.isServerRunning()) {
			server.addScheduledTask(() -> {
				for (EntityPlayerMP player : server.getPlayerList().getPlayers()) {
					tell(player);
				}
			});
		}
	}

	public static void tell(EntityPlayer player) {
		int bits = now.bits();
		LMRNetwork.sendToClient(EnumPacketMode.CLIENT_RULES, player, new byte[] {(byte) bits, (byte) (bits >> 8), (byte) (bits >> 16), (byte) (bits >> 24)});
	}

	/** On the client. */
	public static void hear(byte[] contents) {
		if (contents.length >= 4) {
			told = contents[0] & 255 | (contents[1] & 255) << 8 | (contents[2] & 255) << 16 | contents[3] << 24;
		}
	}

	/** On the client, after leaving a server. */
	public static void forget() {
		told = null;
	}
}
