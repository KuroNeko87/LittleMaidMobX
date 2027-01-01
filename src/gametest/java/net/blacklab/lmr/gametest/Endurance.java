package net.blacklab.lmr.gametest;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.registry.MaidRecord;
import net.blacklab.lmr.registry.MaidRegistry;
import net.blacklab.lmr.registry.MaidState;
import net.blacklab.lmr.rules.Preset;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.inventory.IInventory;
import net.minecraft.world.WorldServer;

/**
 * Many maids at work for a long time, with -Dlmmx.gametest.minutes=120 and -Dlmmx.gametest.maids=100. Minutes of the game,
 * of 1,200 ticks. They get new work every minute. At the end all must be there, and the log must hold no error of the mod.
 */
final class Endurance {

	static final int MINUTES = Integer.getInteger("lmmx.gametest.minutes", 0);
	private static final int MAIDS = Integer.getInteger("lmmx.gametest.maids", 48);
	private static final int IN_A_PEN = 4;
	private static final String[] JOBS = { "Fencer", "Farmer", "Cooking", "Archer", "Escorter", "Torcher", "Ripper", "Healer", "Bloodsucker", "Breeder", "Pharmacist", "FarmPorter" };
	private static final String[] TOOLS = { "iron_sword", "iron_hoe", "coal", "bow", "", "torch", "shears", "bread", "iron_axe", "wheat", "potion", "iron_hoe" };

	private Endurance() {}

	static List<GameTest> all() {
		List<GameTest> tests = new ArrayList<>();
		for (int first = 0; first < MAIDS; first += IN_A_PEN) {
			int start = first;
			tests.add(new GameTest(Preset.ENHANCED, "END", "Maids " + start + " to " + (start + IN_A_PEN - 1) + " work for " + MINUTES + " minutes", MINUTES * 60 + 60, pen -> {
				List<UUID> maids = new ArrayList<>();
				build(pen);
				for (int i = 0; i < IN_A_PEN; i++) {
					int job = (start + i) % JOBS.length;
					EntityLittleMaid maid = pen.maid(i * 2 - 3, 4, JOBS[job], "{CustomName:\"" + JOBS[job] + (start + i)
							+ "\",ActiveEffects:[{Id:11b,Amplifier:3b,Duration:100000000}]}", "sugar", 64);
					if (!TOOLS[job].isEmpty()) {
						Pen.hand(maid, TOOLS[job], 1);
					}
					maids.add(maid.getUniqueID());
				}
				return tick -> {
					if (tick % 1200 == 1) {
						moreWork(pen, maids);
					}
					if (tick % 200 == 0) {
						for (UUID id : maids) {
							Entity maid = pen.world.getEntityFromUuid(id);
							MaidRecord record = MaidRegistry.of(pen.world).get(id);
							Check.that(maid != null && maid.isEntityAlive(), (record == null ? id : record.name) + " is gone after " + tick / 1200 + " minutes, "
									+ (record == null ? "not in the registry" : record.state));
							Check.that(record != null && record.state == MaidState.LOADED, "the registry says " + (record == null ? "nothing" : record.state));
							((EntityLittleMaid) maid).setHealth(20);
						}
					}
					return tick >= MINUTES * 1200;
				};
			}));
		}
		return tests;
	}

	private static void build(Pen pen) {
		pen.fill(-6, -1, -6, 6, -1, -6, "water").fill(-6, -1, -5, 6, -1, -4, "farmland 7").fill(-6, 0, -5, 6, 0, -4, "wheat 7");
		pen.set(6, 0, 6, "furnace 2").set(-6, 0, 6, "chest 2").set(-6, 0, 3, "brewing_stand").set(6, 0, 3, "chest 2");
	}

	private static void moreWork(Pen pen, List<UUID> maids) {
		// What fell down and nobody wanted, and full chests: otherwise there is no work after an hour.
		pen.all(EntityItem.class).forEach(Entity::setDead);
		for (int z : new int[] { 3, 6 }) {
			IInventory chest = pen.box(z == 3 ? 6 : -6, 0, z);
			if (chest != null) {
				chest.clear();
			}
		}
		pen.fill(-6, 0, -5, 6, 0, -4, "wheat 7");
		if (pen.all(EntityHusk.class).size() < 2) {
			pen.spawn("husk", 0, 0);
		}
		if (pen.all(net.minecraft.entity.passive.EntityAnimal.class).size() < 8) {
			pen.spawn("sheep", -2, 0);
			pen.spawn("cow", 2, 0);
		}
		for (UUID id : maids) {
			EntityLittleMaid maid = (EntityLittleMaid) pen.world.getEntityFromUuid(id);
			if (maid == null) {
				continue;
			}
			String job = maid.getName().replaceAll("\\d", "");
			for (Object[] need : new Object[][] { { "Archer", "arrow", 32 }, { "Cooking", "beef", 8 }, { "Cooking", "coal", 2 }, { "Farmer", "wheat_seeds", 16 },
					{ "Breeder", "wheat", 16 }, { "Torcher", "torch", 4 }, { "Escorter", "dirt", 64 }, { job, "sugar", 8 } }) {
				if (job.equals(need[0])) {
					maid.maidInventory.addItemStackToInventory(Pen.item((String) need[1], (Integer) need[2]));
				}
			}
			int tool = Arrays.asList(JOBS).indexOf(job);
			if (maid.maidInventory.getStackInSlot(net.blacklab.lmr.inventory.InventoryLittleMaid.handInventoryOffset).isEmpty() && !TOOLS[tool].isEmpty()) {
				Pen.hand(maid, TOOLS[tool], 1);
			}
			if (!maid.getMaidModeString(maid.getMaidModeInt()).equals(job)) {
				maid.setMaidMode(job);
			}
		}
	}

	/** Time for each tick, and memory. */
	static final class Times {
		private final long[] last = new long[1200];
		private int count;
		private long started;
		private final List<String> minutes = new ArrayList<>();

		void before() {
			started = System.nanoTime();
		}

		void after(WorldServer world) {
			last[count++ % last.length] = System.nanoTime() - started;
			if (count % last.length == 0) {
				long[] sorted = last.clone();
				Arrays.sort(sorted);
				double sum = 0;
				for (long time : sorted) {
					sum += time;
				}
				Runtime memory = Runtime.getRuntime();
				if (count % (last.length * 10) == 0) {
					System.gc();
				}
				String line = String.format(java.util.Locale.ROOT, "minute %d: %.2f ms for each tick, slowest 5 percent %.2f, %d MB, %d creatures and things", count / last.length,
						sum / sorted.length / 1e6, sorted[sorted.length * 95 / 100] / 1e6, (memory.totalMemory() - memory.freeMemory()) >> 20, world.loadedEntityList.size());
				minutes.add(line);
				GameTests.LOG.info(line);
			}
		}
	}
}
