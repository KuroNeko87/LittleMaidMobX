package net.blacklab.lmr.gametest;

import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.TreeSet;
import java.util.UUID;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.rules.Preset;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.world.WorldServer;

/** One maid for each job, saved with the world. The second start compares every field. */
final class Saved {

	private static final File FILE = new File("gametest-saved.dat");
	private static final String[] JOBS = { "Escorter", "FarmPorter", "Fencer", "Bloodsucker", "Archer", "Blazingstar", "Ripper", "TNT-D", "Detonator",
			"Cooking", "Healer", "Farmer", "Torcher", "Pharmacist", "Playing", "gone_mod:beekeeper" };
	private static final List<EntityLittleMaid> MAIDS = new ArrayList<>();

	private Saved() {}

	static List<GameTest> beforeRestart() {
		List<GameTest> tests = new ArrayList<>();
		GameTest test = new GameTest(Preset.ENHANCED, "REG-030", "One waiting maid for each job before a restart", 10, pen -> {
			for (int i = 0; i < JOBS.length; i++) {
				ItemStack named = Pen.item("diamond_pickaxe", 1);
				named.setStackDisplayName("Tool of " + JOBS[i]);
				named.setItemDamage(i);
				MAIDS.add(pen.maid(-6 + i % 8, -6 + i / 8 * 3, JOBS[i], "{Wait:1b,CustomName:\"" + JOBS[i] + "\",Color:" + i % 16 + ",lmmx:{protectedSlots:" + i + "}}",
						named, "diamond", 1 + i, "iron_helmet"));
			}
			return GameTest.always(5, () -> MAIDS.stream().allMatch(Entity::isEntityAlive), "one is gone");
		});
		test.stays = true;
		tests.add(test);
		return tests;
	}

	static void remember() throws IOException {
		NBTTagList list = new NBTTagList();
		for (EntityLittleMaid maid : MAIDS) {
			NBTTagCompound tag = new NBTTagCompound();
			maid.writeToNBT(tag);
			list.appendTag(tag);
		}
		NBTTagCompound all = new NBTTagCompound();
		all.setTag("maids", list);
		CompressedStreamTools.write(all, FILE);
	}

	static List<GameTest> afterRestart(WorldServer world) {
		List<GameTest> tests = new ArrayList<>();
		NBTTagList list;
		try {
			list = CompressedStreamTools.read(FILE).getTagList("maids", 10);
		} catch (IOException | NullPointerException e) {
			throw new IllegalStateException("Nothing was saved before the restart", e);
		}
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound before = list.getCompoundTagAt(i);
			NBTTagList position = before.getTagList("Pos", 6);
			// Her chunk is loaded now, before the first tick, so that she has not changed yet.
			world.getChunk((int) Math.floor(position.getDoubleAt(0)) >> 4, (int) Math.floor(position.getDoubleAt(2)) >> 4);
			Entity maid = world.getEntityFromUuid(new UUID(before.getLong("UUIDMost"), before.getLong("UUIDLeast")));
			String differences = maid == null ? "she is gone" : differences(before, maid);
			tests.add(new GameTest(Preset.CLASSIC, "REG-030", "After a restart: " + before.getString("CustomName"), 1, pen -> {
				Check.that(differences.isEmpty(), differences);
				return null;
			}));
		}
		tests.add(new GameTest(Preset.CLASSIC, "REG-030", "After a restart: all are there", 1, pen -> {
			Check.same(JOBS.length, list.tagCount(), "maids");
			return null;
		}));
		return tests;
	}

	private static String differences(NBTTagCompound before, Entity maid) {
		NBTTagCompound after = new NBTTagCompound();
		maid.writeToNBT(after);
		StringBuilder text = new StringBuilder();
		TreeSet<String> keys = new TreeSet<>(before.getKeySet());
		keys.addAll(after.getKeySet());
		// Her pose follows from "Wait" in the first ticks.
		keys.remove("Sitting");
		for (String key : keys) {
			String was = String.valueOf(before.getTag(key));
			String is = String.valueOf(after.getTag(key));
			if (!was.equals(is)) {
				text.append(key).append(": ").append(was).append(" became ").append(is).append("; ");
			}
		}
		return text.toString();
	}
}
