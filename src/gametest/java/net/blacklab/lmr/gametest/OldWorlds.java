package net.blacklab.lmr.gametest;

import com.google.common.collect.ImmutableMap;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.rules.Preset;
import net.minecraft.entity.Entity;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.nbt.NBTTagDouble;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.chunk.storage.AnvilChunkLoader;

/**
 * 23 maids saved by 8.0.1.66 and 23 by Firis's Patch, with different jobs, items, looks, levels, effects and orders. Loaded
 * and saved again, every field must still be the same.
 */
final class OldWorlds {

	/**
	 * The place is that of the test, and her pose follows from "Wait". "texName" and "texArmor" are second copies for a server;
	 * the names that count are those with "ForClient". The rest is only of use to Firis's Patch.
	 */
	private static final Set<String> OTHERWISE = new HashSet<>(Arrays.asList("Pos", "Motion", "Rotation", "OnGround", "FallDistance", "id",
			"Sitting", "texName", "texArmor", "lmreengaged:MODETRIGGER", "WaitMotion"));
	/** Firis's Patch has other names for these. */
	private static final Map<String, String> JOBS = ImmutableMap.of("Escort", "Escorter", "Shearer", "Ripper", "TorchLayer", "Torcher");

	private OldWorlds() {}

	static List<GameTest> all() {
		List<GameTest> tests = new ArrayList<>();
		for (String version : new String[] { "8.0.1.66", "firis" }) {
			NBTTagList maids;
			try (InputStream in = OldWorlds.class.getResourceAsStream("/worlds/" + version + ".dat")) {
				maids = CompressedStreamTools.readCompressed(in).getTagList("maids", 10);
			} catch (IOException e) {
				throw new UncheckedIOException(e);
			}
			for (Preset preset : Preset.values()) {
				tests.add(new GameTest(preset, "REG-002", "Maids saved by " + version + " have every field as before", 5, pen -> {
					Check.same(23, maids.tagCount(), "maids in the file");
					StringBuilder differences = new StringBuilder();
					for (int i = 0; i < maids.tagCount(); i++) {
						compare(pen, maids.getCompoundTagAt(i).copy(), differences);
					}
					Check.that(differences.length() == 0, differences.toString());
					return null;
				}));
			}
		}
		return tests;
	}

	private static String sorted(NBTTagList items) {
		List<String> list = new ArrayList<>();
		items.forEach(item -> list.add(item.toString()));
		list.sort(null);
		return list.toString();
	}

	private static void compare(Pen pen, NBTTagCompound old, StringBuilder differences) {
		BlockPos place = pen.at(0, 0, 0);
		NBTTagList position = new NBTTagList();
		for (double d : new double[] { place.getX() + 0.5, place.getY(), place.getZ() + 0.5 }) {
			position.appendTag(new NBTTagDouble(d));
		}
		old.setTag("Pos", position);
		Entity maid = AnvilChunkLoader.readWorldEntityPos(old, pen.world, place.getX() + 0.5, place.getY(), place.getZ() + 0.5, true);
		String name = old.getString("CustomName");
		if (!(maid instanceof EntityLittleMaid)) {
			differences.append(name).append(" is lost; ");
			return;
		}
		NBTTagCompound now = new NBTTagCompound();
		maid.writeToNBT(now);
		for (String key : old.getKeySet()) {
			// Who follows is at home wherever she is, and with the job of a wild maid she is always free.
			if (OTHERWISE.contains(key) || key.startsWith("home") && !old.getBoolean("Freedom") || key.equals("Freedom") && old.getString("Mode").equals("Wild")) {
				continue;
			}
			String was = String.valueOf(old.getTag(key));
			String is = String.valueOf(now.getTag(key.equals("ColorB") ? "Color" : key));
			if (key.equals("Mode")) {
				was = '"' + JOBS.getOrDefault(old.getString(key), old.getString(key)) + '"';
			} else if (key.equals("ColorB")) {
				was = String.valueOf(old.getByte(key));
			} else if (key.equals("Attributes")) {
				// Other mods may add more.
				was = sorted(old.getTagList(key, 10)).replace("Modifiers:[],", "");
				NBTTagList kept = now.getTagList(key, 10);
				for (int i = kept.tagCount() - 1; i >= 0; i--) {
					if (!was.contains('"' + kept.getCompoundTagAt(i).getString("Name") + '"')) {
						kept.removeTag(i);
					}
				}
				is = sorted(kept);
			} else if (key.equals("Inventory")) {
				was = sorted(old.getTagList(key, 10));
				is = sorted(now.getTagList(key, 10));
			}
			if (!was.equals(is)) {
				differences.append(name).append(' ').append(key).append(": ").append(was).append(" became ").append(is).append("; ");
			}
		}
		pen.world.removeEntityDangerously(maid);
	}
}
