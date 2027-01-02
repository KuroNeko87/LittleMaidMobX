package net.blacklab.lmr.registry;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.nio.file.Files;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Deque;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.nbt.CompressedStreamTools;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.util.math.BlockPos;
import net.minecraft.world.World;
import net.minecraft.world.WorldServer;
import net.minecraft.world.storage.WorldSavedData;

/**
 * Remembers every hired maid of the world: where she was last seen and what happened to her. It never loads a chunk
 * and never deletes an entry by itself. Server side only.
 */
public class MaidRegistry extends WorldSavedData {

	private static final String FILE = "lmmx_maids";
	/** Ticks between a chunk being loaded and the question whether its maids are there. */
	private static final int CHECK_DELAY = 100;
	private static final int MAX_CHECKS_PER_TICK = 20;

	private final Map<UUID, MaidRecord> records = new LinkedHashMap<>();
	/** Entries that could not be read. They are written back unchanged. */
	private final List<NBTTagCompound> unreadable = new ArrayList<>();
	private final Deque<Check> checks = new ArrayDeque<>();

	private static final class Check {

		private final UUID maid;
		private final int dimension;
		private final long time;

		private Check(UUID maid, int dimension, long time) {
			this.maid = maid;
			this.dimension = dimension;
			this.time = time;
		}

		UUID maid() {
			return maid;
		}

		int dimension() {
			return dimension;
		}

		long time() {
			return time;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Check)) {
				return false;
			}
			Check that = (Check) other;
			return Objects.equals(maid, that.maid) && dimension == that.dimension && time == that.time;
		}

		@Override
		public int hashCode() {
			return Objects.hash(maid, dimension, time);
		}
	}

	/** Needed by the game. */
	public MaidRegistry(String name) {
		super(name);
	}

	public static MaidRegistry of(World world) {
		if (world.isRemote) {
			throw new IllegalStateException("The maid registry exists on the server only");
		}
		MaidRegistry registry = (MaidRegistry) world.getMapStorage().getOrLoadData(MaidRegistry.class, FILE);
		if (registry == null) {
			registry = new MaidRegistry(FILE);
			world.getMapStorage().setData(FILE, registry);
		}
		return registry;
	}

	public Collection<MaidRecord> all() {
		return Collections.unmodifiableCollection(records.values());
	}

	public MaidRecord get(UUID maid) {
		return records.get(maid);
	}

	// ------------------------------------------------------------------ what maids report

	/**
	 * She is in the world.
	 *
	 * @param withCopy also keep her complete data. The first time this always happens
	 */
	public void seen(EntityLittleMaid maid, boolean withCopy) {
		MaidRecord record = records.get(maid.getUniqueID());
		if (!maid.isContract()) {
			if (record != null && record.state != MaidState.RELEASED) {
				record.state = MaidState.RELEASED;
				markDirty();
			}
			return;
		}
		if (record == null) {
			record = new MaidRecord(maid.getUniqueID());
			records.put(record.maid, record);
		} else if (record.state == MaidState.NOT_FOUND || record.state == MaidState.REMOVED && maid.world.getTotalWorldTime() - record.seen > 20) {
			// Less than a second is a journey, or an area that was loaded again at once.
			LittleMaidReengaged.LOGGER.info("Maid {} {} is back", maid.getName(), record.maid);
		}
		if (record.order != MaidRecord.NO_ORDER) {
			// Things may have changed since: another owner, or a strike. She has only just been read, so her days are asked for.
			if (maid.getContractLimitDays() > 0 && maid.getMaidMasterUUID().equals(record.owner)) {
				maid.setMaidWait(record.order == MaidRecord.WAIT);
			}
			record.order = MaidRecord.NO_ORDER;
		}
		update(record, maid, withCopy || record.copy == null);
		record.state = maid.getExperienceHandler().isWaitingForRevival() ? MaidState.REVIVING : MaidState.LOADED;
		record.entityId = maid.getEntityId();
	}

	/** She left the world: with her chunk, by death, or because something took her. */
	public void left(EntityLittleMaid maid) {
		MaidRecord record = records.get(maid.getUniqueID());
		// After a journey to another dimension, the old entity reports later than the new one.
		if (record == null || record.entityId != maid.getEntityId()) {
			return;
		}
		record.entityId = -1;
		if (record.state != MaidState.LOADED && record.state != MaidState.REVIVING) {
			return;
		}
		boolean taken = maid.isDead;
		// A dead entity does not write itself.
		maid.isDead = false;
		update(record, maid, true);
		maid.isDead = taken;
		record.state = taken ? MaidState.REMOVED : MaidState.UNLOADED;
	}

	public void died(EntityLittleMaid maid) {
		MaidRecord record = records.get(maid.getUniqueID());
		if (record != null) {
			update(record, maid, false);
			record.state = MaidState.DEAD;
		}
	}

	/**
	 * Her owner puts her into a contract. After this she is taken out of the world.
	 *
	 * @param data all of her
	 * @return the number of the contract
	 */
	public String intoContract(EntityLittleMaid maid, NBTTagCompound data) {
		seen(maid, false);
		MaidRecord record = records.get(maid.getUniqueID());
		record.copy = data.copy();
		record.copyTime = record.seen;
		record.state = MaidState.IN_CONTRACT;
		record.contract = UUID.randomUUID().toString();
		markDirty();
		return record.contract;
	}

	/** False for a copy of a contract that was used, and if she was brought back some other way. A maid from another world is not known here. */
	public boolean isValid(UUID maid, String contract) {
		MaidRecord record = records.get(maid);
		return record == null || record.state == MaidState.IN_CONTRACT && record.contract.equals(contract);
	}

	private void update(MaidRecord record, EntityLittleMaid maid, boolean withCopy) {
		record.owner = maid.getMaidMasterUUID();
		record.name = maid.getName();
		record.look = maid.getModelNameMain();
		record.color = maid.getColor();
		record.job = maid.getMaidModeString();
		record.health = maid.getHealth();
		record.dimension = maid.world.provider.getDimension();
		record.position = new BlockPos(maid);
		record.seen = maid.world.getTotalWorldTime();
		record.generation = Math.max(record.generation, maid.getGeneration());
		if (withCopy) {
			NBTTagCompound copy = new NBTTagCompound();
			if (maid.writeToNBTAtomically(copy)) {
				record.copy = copy;
				record.copyTime = record.seen;
			}
		}
		markDirty();
	}

	/** For a maid who is not in the world. She is told when she is back. */
	public void order(MaidRecord record, int order) {
		record.order = order;
		markDirty();
	}

	// ------------------------------------------------------------------ finding out who is missing

	/** A chunk was loaded for some other reason. Maids last seen there should appear within moments. */
	public void chunkLoaded(World world, int chunkX, int chunkZ) {
		int dimension = world.provider.getDimension();
		for (MaidRecord record : records.values()) {
			if (record.state == MaidState.UNLOADED && record.dimension == dimension
					&& record.position.getX() >> 4 == chunkX && record.position.getZ() >> 4 == chunkZ) {
				checks.add(new Check(record.maid, dimension, world.getTotalWorldTime() + CHECK_DELAY));
			}
		}
	}

	public void tick(WorldServer world) {
		int dimension = world.provider.getDimension();
		int count = Math.min(checks.size(), MAX_CHECKS_PER_TICK);
		for (int i = 0; i < count; i++) {
			Check check = checks.poll();
			if (check.dimension() != dimension || check.time() > world.getTotalWorldTime()) {
				checks.add(check);
				continue;
			}
			MaidRecord record = records.get(check.maid());
			if (record == null || record.state != MaidState.UNLOADED || record.dimension != dimension
					|| !world.getChunkProvider().chunkExists(record.position.getX() >> 4, record.position.getZ() >> 4)
					|| world.getEntityFromUuid(record.maid) != null) {
				continue;
			}
			record.state = MaidState.NOT_FOUND;
			markDirty();
			LittleMaidReengaged.LOGGER.warn("Maid {} {} is not where she was last seen: dimension {}, {}. See /lmmx missing",
					record.name, record.maid, record.dimension, record.position);
		}
	}

	// ------------------------------------------------------------------ copies and recovery

	/** True if this maid was recovered before and another copy of her turns up now. */
	public boolean isOldCopy(EntityLittleMaid maid) {
		MaidRecord record = records.get(maid.getUniqueID());
		return record != null && maid.getGeneration() < record.generation;
	}

	/**
	 * Keeps the data of a maid that must not enter the world, in the folder {@code data/lmmx_set_aside} of the world.
	 * Only after that she is taken out of her chunk.
	 */
	public static void setAside(EntityLittleMaid maid, String reason) {
		NBTTagCompound tag = new NBTTagCompound();
		maid.writeToNBTAtomically(tag);
		File folder = new File(maid.world.getSaveHandler().getWorldDirectory(), "data/lmmx_set_aside");
		File file = new File(folder, maid.getUniqueID() + ".dat");
		for (int i = 2; file.exists(); i++) {
			file = new File(folder, maid.getUniqueID() + "-" + i + ".dat");
		}
		try {
			Files.createDirectories(folder.toPath());
			try (OutputStream out = Files.newOutputStream(file.toPath())) {
				CompressedStreamTools.writeCompressed(tag, out);
			}
			maid.setDead();
			LittleMaidReengaged.LOGGER.warn("Second copy of maid {} {}: {}. Her data is kept in {}", maid.getName(), maid.getUniqueID(), reason, file.getName());
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.error("Second copy of maid {} {}: {}. Her data could not be written: {}", maid.getName(), maid.getUniqueID(), reason, tag, e);
		}
	}

	/** Brings a missing maid back from her last copy. Returns null if that is not possible. */
	public EntityLittleMaid recover(MaidRecord record, WorldServer world, double x, double y, double z) {
		if (!record.canBeRecovered()) {
			return null;
		}
		Entity entity = EntityList.createEntityFromNBT(record.copy, world);
		if (!(entity instanceof EntityLittleMaid)) {
			return null;
		}
		EntityLittleMaid maid = (EntityLittleMaid) entity;
		int before = record.generation;
		maid.dismountRidingEntity();
		if (maid.getHealth() <= 0F && !maid.getExperienceHandler().isWaitingForRevival()) {
			// Mods that carry creatures take their health away first.
			maid.setHealth(1F);
		}
		maid.appearAt(x, y, z, maid.rotationYaw);
		maid.setGeneration(before + 1);
		record.generation = before + 1;
		if (!world.spawnEntity(maid)) {
			record.generation = before;
			return null;
		}
		markDirty();
		LittleMaidReengaged.LOGGER.info("Maid {} {} was recovered", record.name, record.maid);
		return maid;
	}

	// ------------------------------------------------------------------ saving

	@Override
	public void readFromNBT(NBTTagCompound nbt) {
		NBTTagList list = nbt.getTagList("Maids", 10);
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			try {
				MaidRecord record = MaidRecord.read(tag);
				records.put(record.maid, record);
			} catch (RuntimeException e) {
				LittleMaidReengaged.LOGGER.error("Entry {} of the maid registry cannot be read and is kept as it is", i, e);
				unreadable.add(tag);
			}
		}
	}

	@Override
	public NBTTagCompound writeToNBT(NBTTagCompound compound) {
		NBTTagList list = new NBTTagList();
		for (MaidRecord record : records.values()) {
			list.appendTag(record.write());
		}
		for (NBTTagCompound tag : unreadable) {
			list.appendTag(tag);
		}
		compound.setTag("Maids", list);
		return compound;
	}
}
