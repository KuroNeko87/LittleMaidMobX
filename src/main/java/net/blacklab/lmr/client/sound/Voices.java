package net.blacklab.lmr.client.sound;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.function.BiConsumer;

import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.util.EnumSound;

/**
 * The voices a player can choose from. What is saved with a maid is only the id of one.
 * If its pack is missing, she speaks as her look does and keeps the id until the pack is back.
 */
public final class Voices {

	/** As in 8.0.1.66: the voice belongs to her look. */
	public static final String LOOK = "";
	public static final String SILENT = "silent";
	/** Sounds of the game, as without any voice pack. */
	public static final String GAME = "game";
	private static final String PACK = "pack:";
	/** The voice in the mod itself. Saved with maids, so it must not change. */
	public static final String OWN = "own";
	private static final String OWN_TITLE = "Amitaro (あみたろ)";

	/**
	 * @param look the voice was made for this look. Null if it is for every maid
	 * @param prefix stands before the names of this pack, because two packs may use the same name
	 */
	public static final class Voice {

		private final String id;
		private final String title;
		private final String pack;
		private final String look;
		private final SoundRegistry sounds;
		private final String prefix;

		public Voice(String id, String title, String pack, String look, SoundRegistry sounds, String prefix) {
			this.id = id;
			this.title = title;
			this.pack = pack;
			this.look = look;
			this.sounds = sounds;
			this.prefix = prefix;
		}

		public String id() {
			return id;
		}

		public String title() {
			return title;
		}

		public String pack() {
			return pack;
		}

		public String look() {
			return look;
		}

		public SoundRegistry sounds() {
			return sounds;
		}

		public String prefix() {
			return prefix;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Voice)) {
				return false;
			}
			Voice that = (Voice) other;
			return Objects.equals(id, that.id) && Objects.equals(title, that.title) && Objects.equals(pack, that.pack)
					&& Objects.equals(look, that.look) && Objects.equals(sounds, that.sounds) && Objects.equals(prefix, that.prefix);
		}

		@Override
		public int hashCode() {
			return Objects.hash(id, title, pack, look, sounds, prefix);
		}
	}

	/** What to play. The rate says how often she talks without a reason. */
	public static final class Line {

		private final String event;
		private final float rate;

		public Line(String event, float rate) {
			this.event = event;
			this.rate = rate;
		}

		public String event() {
			return event;
		}

		public float rate() {
			return rate;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Line)) {
				return false;
			}
			Line that = (Line) other;
			return Objects.equals(event, that.event) && Float.compare(rate, that.rate) == 0;
		}

		@Override
		public int hashCode() {
			return Objects.hash(event, rate);
		}
	}

	private static List<Voice> voices = new ArrayList<>();
	private static List<Voice> registries = new ArrayList<>();

	private Voices() {}

	static void clear() {
		voices = new ArrayList<>();
		registries = new ArrayList<>();
	}

	/** All voices of one pack. An empty text among the looks is the voice for every maid. */
	static void add(PackFile pack, SoundRegistry sounds, List<String> looks, String lookOfPack) {
		boolean own = pack.origin == PackFile.Origin.OWN;
		String title = own ? OWN_TITLE : pack.name.replaceFirst("(?i)\\.(zip|jar)$", "");
		String prefix = "voice" + registries.size() + ".";
		for (String look : looks) {
			boolean general = look.isEmpty();
			String id = own ? OWN : PACK + PackFile.small(title) + (general ? "" : "/" + PackFile.small(look));
			if (find(id) == null) {
				voices.add(new Voice(id, general ? title : look, own ? "LittleMaidMobX" : pack.name, general ? lookOfPack : look, sounds, prefix));
			}
		}
		registries.add(new Voice("", title, pack.name, null, sounds, prefix));
	}

	public static List<Voice> all() {
		return Collections.unmodifiableList(voices);
	}

	public static Voice find(String id) {
		for (Voice voice : voices) {
			if (voice.id().equals(id)) {
				return voice;
			}
		}
		return null;
	}

	/** Every sound name of every pack, for the game's list of sounds. */
	public static void forEachName(BiConsumer<String, List<String>> action) {
		for (Voice registry : registries) {
			for (String name : registry.sounds().names()) {
				List<String> files = registry.sounds().paths(name);
				if (files != null) {
					action.accept(registry.prefix() + name, files);
				}
			}
		}
	}

	/** Null if this voice has nothing for the sound. */
	public static Line line(Voice voice, EnumSound sound, String look, int color) {
		SoundRegistry sounds = voice == null ? SoundRegistry.common() : voice.sounds();
		String name = sounds.find(sound, voice == null || voice.look() == null ? look : voice.look(), color);
		if (name == null || name.isEmpty()) {
			return null;
		}
		if (sounds.paths(name) != null) {
			return new Line(voice == null ? name : voice.prefix() + name, sounds.ratio(name));
		}
		// The pack names a sound of another pack.
		return voice != null && SoundRegistry.getPathListFromRegisteredName(name) != null ? new Line(name, sounds.ratio(name)) : null;
	}
}
