package net.blacklab.lmr.network;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Names with the rule for each and its default, as they travel between the game and the server. */
public final class TargetList {

	/** Instead of a rule: as the default is. */
	public static final int AS_DEFAULT = -1;
	/** One message is never larger. A long list takes several. */
	static final int MAX_BYTES = 1_000;

	public static final class Entry {

		private final String name;
		private final int rule;
		private final int standard;

		public Entry(String name, int rule, int standard) {
			this.name = name;
			this.rule = rule;
			this.standard = standard;
		}

		public String name() {
			return name;
		}

		public int rule() {
			return rule;
		}

		public int standard() {
			return standard;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Entry)) {
				return false;
			}
			Entry that = (Entry) other;
			return Objects.equals(name, that.name) && rule == that.rule && standard == that.standard;
		}

		@Override
		public int hashCode() {
			return Objects.hash(name, rule, standard);
		}
	}

	private TargetList() {}

	public static List<byte[]> write(Iterable<Entry> entries) {
		List<byte[]> messages = new ArrayList<>();
		ByteBuffer buffer = ByteBuffer.allocate(MAX_BYTES);
		for (Entry entry : entries) {
			byte[] name = entry.name().getBytes(StandardCharsets.UTF_8);
			if (name.length > MAX_BYTES - 4) {
				continue;
			}
			if (buffer.remaining() < name.length + 4) {
				messages.add(taken(buffer));
			}
			buffer.put((byte) entry.rule()).put((byte) entry.standard()).putShort((short) name.length).put(name);
		}
		if (buffer.position() > 0) {
			messages.add(taken(buffer));
		}
		return messages;
	}

	private static byte[] taken(ByteBuffer buffer) {
		byte[] bytes = new byte[buffer.position()];
		buffer.flip();
		buffer.get(bytes);
		buffer.clear();
		return bytes;
	}

	/** Stops at the first entry that is not complete. */
	public static List<Entry> read(byte[] contents) {
		List<Entry> entries = new ArrayList<>();
		ByteBuffer buffer = ByteBuffer.wrap(contents);
		while (buffer.remaining() >= 4) {
			int rule = buffer.get();
			int standard = buffer.get();
			int length = buffer.getShort();
			if (length < 0 || length > buffer.remaining()) {
				break;
			}
			byte[] name = new byte[length];
			buffer.get(name);
			entries.add(new Entry(new String(name, StandardCharsets.UTF_8), rule, standard));
		}
		return entries;
	}
}
