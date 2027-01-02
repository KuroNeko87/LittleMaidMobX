package net.blacklab.lmr.registry;

import java.util.UUID;

import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;

/** The registry's entry for one maid. Her UUID is the only key. */
public class MaidRecord {

	public final UUID maid;
	public UUID owner;
	public String name = "";
	public String look = "";
	public int color;
	public String job = "";
	public float health;
	public int dimension;
	public BlockPos position = BlockPos.ORIGIN;
	/** World time when the position was seen. */
	public long seen;
	public MaidState state = MaidState.UNLOADED;
	/** Rises with every recovery. A maid with a lower number is an old copy. */
	public int generation;
	/** Her complete saved data, for recovery only. Null if there is none yet. */
	public NBTTagCompound copy;
	public long copyTime;

	/** Her owner said so while she was away: {@link #NO_ORDER}, {@link #WAIT} or {@link #GO_ON}. Only the newest counts. */
	public int order;

	public static final int NO_ORDER = 0, WAIT = 1, GO_ON = 2;

	/** While she is in a contract: which one. Only this one counts. */
	public String contract = "";

	/** Number of the entity in the world now. Not saved. */
	transient int entityId = -1;

	public MaidRecord(UUID maid) {
		this.maid = maid;
	}

	public boolean canBeRecovered() {
		return copy != null && (state == MaidState.NOT_FOUND || state == MaidState.REMOVED || state == MaidState.IN_CONTRACT);
	}

	NBTTagCompound write() {
		NBTTagCompound tag = new NBTTagCompound();
		tag.setUniqueId("Maid", maid);
		if (owner != null) {
			tag.setUniqueId("Owner", owner);
		}
		tag.setString("Name", name);
		tag.setString("Look", look);
		tag.setInteger("Color", color);
		tag.setString("Job", job);
		tag.setFloat("Health", health);
		tag.setInteger("Dimension", dimension);
		tag.setLong("Position", position.toLong());
		tag.setLong("Seen", seen);
		tag.setString("State", state.name());
		tag.setInteger("Generation", generation);
		if (order != NO_ORDER) {
			tag.setInteger("Order", order);
		}
		if (state == MaidState.IN_CONTRACT) {
			tag.setString("Contract", contract);
		}
		if (copy != null) {
			tag.setTag("Copy", copy);
			tag.setLong("CopyTime", copyTime);
		}
		return tag;
	}

	/** @throws IllegalArgumentException if the entry has no maid */
	static MaidRecord read(NBTTagCompound tag) {
		if (!tag.hasUniqueId("Maid")) {
			throw new IllegalArgumentException("Entry without a maid");
		}
		MaidRecord record = new MaidRecord(tag.getUniqueId("Maid"));
		record.owner = tag.hasUniqueId("Owner") ? tag.getUniqueId("Owner") : null;
		record.name = tag.getString("Name");
		record.look = tag.getString("Look");
		record.color = tag.getInteger("Color");
		record.job = tag.getString("Job");
		record.health = tag.getFloat("Health");
		record.dimension = tag.getInteger("Dimension");
		record.position = BlockPos.fromLong(tag.getLong("Position"));
		record.seen = tag.getLong("Seen");
		record.state = MaidState.byName(tag.getString("State"));
		if (record.state == MaidState.LOADED) {
			// The game was closed while she was in the world.
			record.state = MaidState.UNLOADED;
		}
		record.generation = tag.getInteger("Generation");
		record.order = tag.getInteger("Order");
		record.contract = tag.getString("Contract");
		if (tag.hasKey("Copy", 10)) {
			record.copy = tag.getCompoundTag("Copy");
			record.copyTime = tag.getLong("CopyTime");
		}
		return record;
	}
}
