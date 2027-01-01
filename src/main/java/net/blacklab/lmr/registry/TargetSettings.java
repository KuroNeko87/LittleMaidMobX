package net.blacklab.lmr.registry;

import java.util.HashMap;
import java.util.Map;
import java.util.TreeMap;
import java.util.UUID;

import net.blacklab.lmr.util.IFF;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.world.World;
import net.minecraft.world.storage.WorldSavedData;

/**
 * Whom the maids of each player may fight, saved with the world. Only what differs from the default is kept,
 * so a better default reaches old worlds too. Server side only.
 */
public class TargetSettings extends WorldSavedData {

	private static final String FILE = "lmmx_targets";

	private final Map<UUID, Map<String, Integer>> players = new HashMap<>();
	/** Entries that could not be read. They are written back unchanged. */
	private final NBTTagCompound unreadable = new NBTTagCompound();

	/** Needed by the game. */
	public TargetSettings(String name) {
		super(name);
	}

	public static TargetSettings of(World world) {
		if (world.isRemote) {
			throw new IllegalStateException("The target settings exist on the server only");
		}
		TargetSettings settings = (TargetSettings) world.getMapStorage().getOrLoadData(TargetSettings.class, FILE);
		if (settings == null) {
			settings = new TargetSettings(FILE);
			world.getMapStorage().setData(FILE, settings);
		}
		return settings;
	}

	/** What he changed. In a world that does not know him, it starts with his old friend/foe file. */
	public Map<String, Integer> player(UUID player) {
		Map<String, Integer> rules = players.get(player);
		if (rules == null) {
			rules = new TreeMap<>();
			players.put(player, rules);
			for (Map.Entry<String, Integer> old : IFF.readFile(player).entrySet()) {
				set(player, old.getKey(), old.getValue());
			}
			markDirty();
		}
		return rules;
	}

	public void set(UUID player, String name, int rule) {
		Map<String, Integer> rules = player(player);
		if (rule == IFF.defaultOf(name)) {
			rules.remove(name);
		} else {
			rules.put(name, rule);
		}
		markDirty();
	}

	@Override
	public void readFromNBT(NBTTagCompound tag) {
		players.clear();
		NBTTagCompound all = tag.getCompoundTag("players");
		for (String key : all.getKeySet()) {
			UUID player;
			try {
				player = UUID.fromString(key);
			} catch (IllegalArgumentException e) {
				unreadable.setTag(key, all.getTag(key));
				continue;
			}
			Map<String, Integer> rules = new TreeMap<>();
			NBTTagCompound saved = all.getCompoundTag(key);
			for (String name : saved.getKeySet()) {
				int rule = saved.getInteger(name);
				if (IFF.isRule(rule)) {
					rules.put(name, rule);
				}
			}
			players.put(player, rules);
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound tag) {
		NBTTagCompound all = unreadable.copy();
		players.forEach((player, rules) -> {
			NBTTagCompound saved = new NBTTagCompound();
			rules.forEach((name, rule) -> saved.setByte(name, rule.byteValue()));
			all.setTag(player.toString(), saved);
		});
		tag.setTag("players", all);
		return tag;
	}
}
