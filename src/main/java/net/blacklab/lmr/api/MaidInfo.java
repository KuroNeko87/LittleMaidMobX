package net.blacklab.lmr.api;

import java.util.UUID;

import net.blacklab.lmr.registry.MaidRecord;
import net.blacklab.lmr.registry.MaidState;
import net.minecraft.util.math.BlockPos;

/** What is known about a maid, wherever she is. It does not change any more: ask again for the present state. */
public final class MaidInfo {

	private final UUID maid;
	private final UUID owner;
	private final String name;
	private final String job;
	private final float health;
	private final int dimension;
	private final BlockPos position;
	private final boolean loaded;
	private final boolean alive;

	/** Not for other mods. */
	public MaidInfo(MaidRecord record) {
		maid = record.maid;
		owner = record.owner;
		name = record.name;
		job = record.job;
		health = record.health;
		dimension = record.dimension;
		position = record.position;
		loaded = record.state == MaidState.LOADED;
		alive = record.state != MaidState.DEAD;
	}

	/** Also the UUID of the entity. */
	public UUID getMaid() {
		return maid;
	}

	public UUID getOwner() {
		return owner;
	}

	public String getName() {
		return name;
	}

	/** The name of her job as in her save, such as "Fencer" or "mymod:beekeeper". */
	public String getJob() {
		return job;
	}

	public float getHealth() {
		return health;
	}

	public int getDimension() {
		return dimension;
	}

	/** Where she was seen last. */
	public BlockPos getPosition() {
		return position;
	}

	/** She is in the world now, so that {@code WorldServer.getEntityFromUuid} finds her. */
	public boolean isLoaded() {
		return loaded;
	}

	public boolean isAlive() {
		return alive;
	}
}
