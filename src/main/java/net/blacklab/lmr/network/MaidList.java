package net.blacklab.lmr.network;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import net.blacklab.lmr.registry.MaidState;
import net.minecraft.util.math.BlockPos;

/** What the Maid Manager shows of each maid, as it travels from the server to her owner. */
public final class MaidList {

	/** The first byte of a message: the list starts, the list is complete, maids may be called here, and those far away take orders. */
	public static final int FIRST = 1, LAST = 2, MAY_CALL = 4, FAR_ORDERS = 8;
	static final int MAX_BYTES = 1_000;
	private static final int MAX_NAME = 64;
	private static final int MAX_LOOK = 200;

	/** One maid. What her owner can tell her to do. */
	public static final int OPEN = 0, WAIT = 1, FOLLOW = 2, CALL = 3;
	/** All who follow him or wait. */
	public static final int CALL_ALL = 4;
	/** The free ones too. They follow him afterwards. */
	public static final int CALL_EVERYONE = 5;

	/**
	 * @param secondsAgo since she was seen there. 0 if she is in the world now
	 * @param creature her look as a creature, or empty
	 * @param movement as in EntityLittleMaid
	 * @param ordered she does not know yet whether she shall wait, because she is away
	 */
	public static final class Entry {

		private final UUID maid;
		private final String name;
		private final MaidState state;
		private final String look;
		private final String creature;
		private final int color;
		private final String job;
		private final int movement;
		private final boolean waiting;
		private final boolean strike;
		private final float health;
		private final float maxHealth;
		private final int dimension;
		private final String dimensionName;
		private final BlockPos position;
		private final int secondsAgo;
		private final boolean ordered;

		public Entry(UUID maid, String name, MaidState state, String look, String creature, int color, String job, int movement, boolean waiting,
				boolean strike, float health, float maxHealth, int dimension, String dimensionName, BlockPos position, int secondsAgo, boolean ordered) {
			this.maid = maid;
			this.name = name;
			this.state = state;
			this.look = look;
			this.creature = creature;
			this.color = color;
			this.job = job;
			this.movement = movement;
			this.waiting = waiting;
			this.strike = strike;
			this.health = health;
			this.maxHealth = maxHealth;
			this.dimension = dimension;
			this.dimensionName = dimensionName;
			this.position = position;
			this.secondsAgo = secondsAgo;
			this.ordered = ordered;
		}

		public UUID maid() {
			return maid;
		}

		public String name() {
			return name;
		}

		public MaidState state() {
			return state;
		}

		public String look() {
			return look;
		}

		public String creature() {
			return creature;
		}

		public int color() {
			return color;
		}

		public String job() {
			return job;
		}

		public int movement() {
			return movement;
		}

		public boolean waiting() {
			return waiting;
		}

		public boolean strike() {
			return strike;
		}

		public float health() {
			return health;
		}

		public float maxHealth() {
			return maxHealth;
		}

		public int dimension() {
			return dimension;
		}

		public String dimensionName() {
			return dimensionName;
		}

		public BlockPos position() {
			return position;
		}

		public int secondsAgo() {
			return secondsAgo;
		}

		public boolean ordered() {
			return ordered;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Entry)) {
				return false;
			}
			Entry that = (Entry) other;
			return Objects.equals(maid, that.maid) && Objects.equals(name, that.name) && Objects.equals(state, that.state)
					&& Objects.equals(look, that.look) && Objects.equals(creature, that.creature) && color == that.color
					&& Objects.equals(job, that.job) && movement == that.movement && waiting == that.waiting && strike == that.strike
					&& Float.compare(health, that.health) == 0 && Float.compare(maxHealth, that.maxHealth) == 0 && dimension == that.dimension
					&& Objects.equals(dimensionName, that.dimensionName) && Objects.equals(position, that.position)
					&& secondsAgo == that.secondsAgo && ordered == that.ordered;
		}

		@Override
		public int hashCode() {
			return Objects.hash(maid, name, state, look, creature, color, job, movement, waiting, strike, health, maxHealth, dimension, dimensionName, position, secondsAgo, ordered);
		}
	}

	private MaidList() {}

	/** At least one message, even for an empty list. */
	public static List<byte[]> write(List<Entry> entries, boolean mayCall, boolean farOrders) {
		List<byte[]> parts = new ArrayList<>();
		ByteArrayOutputStream part = new ByteArrayOutputStream();
		part.write(0);
		for (Entry entry : entries) {
			byte[] bytes = write(entry);
			if (part.size() > 1 && part.size() + bytes.length > MAX_BYTES) {
				parts.add(part.toByteArray());
				part.reset();
				part.write(0);
			}
			part.write(bytes, 0, bytes.length);
		}
		parts.add(part.toByteArray());
		parts.forEach(bytes -> bytes[0] = (byte) ((mayCall ? MAY_CALL : 0) | (farOrders ? FAR_ORDERS : 0)));
		parts.get(0)[0] |= FIRST;
		parts.get(parts.size() - 1)[0] |= LAST;
		return parts;
	}

	private static String shorten(String text, int length) {
		return text.length() <= length ? text : text.substring(0, length);
	}

	private static byte[] write(Entry entry) {
		ByteArrayOutputStream bytes = new ByteArrayOutputStream();
		try (DataOutputStream out = new DataOutputStream(bytes)) {
			out.writeLong(entry.maid().getMostSignificantBits());
			out.writeLong(entry.maid().getLeastSignificantBits());
			out.writeUTF(shorten(entry.name(), MAX_NAME));
			out.writeByte(entry.state().ordinal());
			out.writeUTF(shorten(entry.look(), MAX_LOOK));
			out.writeUTF(shorten(entry.creature(), MAX_NAME));
			out.writeByte(entry.color());
			out.writeUTF(shorten(entry.job(), MAX_NAME));
			out.writeByte(entry.movement() | (entry.waiting() ? 4 : 0) | (entry.strike() ? 8 : 0) | (entry.ordered() ? 16 : 0));
			out.writeFloat(entry.health());
			out.writeFloat(entry.maxHealth());
			out.writeInt(entry.dimension());
			out.writeUTF(shorten(entry.dimensionName(), MAX_NAME));
			out.writeLong(entry.position().toLong());
			out.writeInt(entry.secondsAgo());
		} catch (IOException e) {
			throw new UncheckedIOException(e);
		}
		return bytes.toByteArray();
	}

	/** Without the first byte. Stops at the first entry that is not complete. */
	public static List<Entry> read(byte[] contents) {
		List<Entry> entries = new ArrayList<>();
		try (DataInputStream in = new DataInputStream(new ByteArrayInputStream(contents, 1, contents.length - 1))) {
			while (in.available() > 0) {
				UUID maid = new UUID(in.readLong(), in.readLong());
				String name = in.readUTF();
				MaidState state = MaidState.values()[in.readUnsignedByte()];
				String look = in.readUTF();
				String creature = in.readUTF();
				int color = in.readByte();
				String job = in.readUTF();
				int flags = in.readByte();
				entries.add(new Entry(maid, name, state, look, creature, color, job, flags & 3, (flags & 4) != 0, (flags & 8) != 0,
						in.readFloat(), in.readFloat(), in.readInt(), in.readUTF(), BlockPos.fromLong(in.readLong()), in.readInt(), (flags & 16) != 0));
			}
		} catch (IOException | IndexOutOfBoundsException e) {
			// What was read so far is good.
		}
		return entries;
	}
}
