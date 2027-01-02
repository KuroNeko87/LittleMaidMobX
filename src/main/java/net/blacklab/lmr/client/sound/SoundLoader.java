package net.blacklab.lmr.client.sound;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.maidmodel.TextureBox;
import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.pack.PackLibrary;
import net.blacklab.lmr.util.EnumSound;
import net.blacklab.lmr.util.manager.ModelManager;

/**
 * Reads voice packs. "littleMaidMob.cfg" is for every maid, a file with the name of a look is for that look.
 * Lines look like "se_attack=name" or "se_attack=look;color;name,...". Everything else in a pack is ignored.
 */
public class SoundLoader {

	/** A sound file in a pack. */
	private static final class Sound {

		private final PackFile pack;
		private final String entry;

		private Sound(PackFile pack, String entry) {
			this.pack = pack;
			this.entry = entry;
		}

		PackFile pack() {
			return pack;
		}

		String entry() {
			return entry;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Sound)) {
				return false;
			}
			Sound that = (Sound) other;
			return Objects.equals(pack, that.pack) && Objects.equals(entry, that.entry);
		}

		@Override
		public int hashCode() {
			return Objects.hash(pack, entry);
		}
	}

	private static final int MAX_SETTINGS = 256 << 10;

	/** The sound files that are used. The place in this list is their name for the game. */
	private static List<Sound> sounds = new ArrayList<>();
	private static Map<Sound, String> numbers = new HashMap<>();
	private static boolean found;

	/** At least one voice was found. Without voice packs the game's own sounds are used. */
	public static boolean isFoundSoundpack() {
		return found;
	}

	public static void load() {
		SoundRegistry.clear();
		Voices.clear();
		sounds = new ArrayList<>();
		numbers = new HashMap<>();
		found = false;
		Map<String, String> looks = new HashMap<>();
		for (TextureBox box : ModelManager.getTextureList()) {
			if (box.textureName != null) {
				looks.put(PackFile.small(box.textureName), box.textureName);
			}
		}

		Map<PackFile, Set<String>> names = new HashMap<>();
		for (PackFile pack : PackLibrary.packs()) {
			// The voice of the mod itself comes last, see below.
			if (pack.origin == PackFile.Origin.OWN || !PackLibrary.isUsed(pack) || pack.sounds().isEmpty()) {
				continue;
			}
			for (String entry : pack.settings()) {
				String file = PackFile.small(entry.substring(entry.lastIndexOf('/') + 1));
				String name = file.substring(0, file.length() - ".cfg".length());
				boolean general = name.equals("littlemaidmob");
				if (!general && !looks.containsKey(name)) {
					continue;
				}
				String look = general ? looks.get(PackFile.small(pack.name).replaceFirst("\\.zip$", "")) : looks.get(name);
				try {
					decodeConfig(SoundRegistry.common(), pack, entry, look, names.computeIfAbsent(pack, key -> new HashSet<>()), true);
				} catch (IOException e) {
					pack.problem(entry + " cannot be read: " + e.getMessage());
				}
			}
		}
		SoundRegistry.copySoundsAdjust();

		Set<String> registered = new HashSet<>(SoundRegistry.getRegisteredNamesList());
		// First the files of the pack that names the sound. Only names that are still silent take them from other packs.
		names.forEach((pack, own) -> addFiles(SoundRegistry.common(), pack, own));
		registered.removeIf(name -> SoundRegistry.getPathListFromRegisteredName(name) != null);
		if (!registered.isEmpty()) {
			for (PackFile pack : PackLibrary.packs()) {
				if (PackLibrary.isUsed(pack) && pack.origin == PackFile.Origin.PACK) {
					addFiles(SoundRegistry.common(), pack, registered);
				}
			}
		}
		if (sounds.isEmpty() && LittleMaidReengaged.cfg_ownVoice) {
			loadOwnVoice();
		}
		found = !sounds.isEmpty();
		loadVoices(looks);
	}

	/** Without any voice pack, every maid speaks with the voice that is in the mod. With one it can be chosen, like any other. */
	private static void loadOwnVoice() {
		for (PackFile pack : PackLibrary.packs()) {
			if (pack.origin == PackFile.Origin.OWN && !pack.sounds().isEmpty()) {
				SoundRegistry.clear();
				Set<String> names = new HashSet<>();
				for (String entry : pack.settings()) {
					try {
						decodeConfig(SoundRegistry.common(), pack, entry, null, names, true);
					} catch (IOException e) {
						pack.problem(entry + " cannot be read: " + e.getMessage());
					}
				}
				SoundRegistry.copySoundsAdjust();
				addFiles(SoundRegistry.common(), pack, names);
			}
		}
	}

	/** Each pack once more, for itself, so that its voice can be chosen for any maid. */
	private static void loadVoices(Map<String, String> looks) {
		for (PackFile pack : PackLibrary.packs()) {
			if (!PackLibrary.isUsed(pack) || pack.sounds().isEmpty()) {
				continue;
			}
			SoundRegistry own = new SoundRegistry();
			Set<String> names = new HashSet<>();
			Set<String> voices = new TreeSet<>();
			String lookOfPack = looks.get(PackFile.small(pack.name).replaceFirst("\\.zip$", ""));
			for (String entry : pack.settings()) {
				String name = entry.substring(entry.lastIndexOf('/') + 1);
				name = name.substring(0, name.length() - ".cfg".length());
				boolean general = name.equalsIgnoreCase("littlemaidmob");
				String look = general ? lookOfPack : looks.getOrDefault(PackFile.small(name), name);
				int before = names.size();
				try {
					decodeConfig(own, pack, entry, look, names, false);
				} catch (IOException e) {
					// Already reported.
					continue;
				}
				if (names.size() > before || general) {
					voices.add(general ? "" : look);
				}
			}
			own.adjust();
			addFiles(own, pack, names);
			names.removeIf(name -> own.paths(name) == null);
			if (!names.isEmpty()) {
				Voices.add(pack, own, new ArrayList<>(voices), lookOfPack);
			}
		}
	}

	/** Files whose folder and name match a sound. "attack1.ogg" and "attack2.ogg" are two versions of "attack". */
	private static void addFiles(SoundRegistry registry, PackFile pack, Set<String> names) {
		for (String entry : pack.sounds()) {
			String name = PackFile.small(entry);
			name = name.substring(0, name.length() - ".ogg".length()).replaceFirst("(?<=.)[0-9]+$", "").replace('/', '.');
			Set<String> matches = new HashSet<>();
			for (int from = 0; ; ) {
				String part = name.substring(from);
				if (names.contains(part)) {
					matches.add(part);
				}
				if (names.contains("littlemaidmob." + part)) {
					matches.add("littlemaidmob." + part);
				}
				from = name.indexOf('.', from) + 1;
				if (from == 0 || name.indexOf('.', from) < 0) {
					break;
				}
			}
			if (!matches.isEmpty()) {
				Sound sound = new Sound(pack, entry);
				String number = numbers.computeIfAbsent(sound, key -> {
					sounds.add(sound);
					pack.voices++;
					return String.valueOf(sounds.size() - 1);
				});
				matches.forEach(match -> registry.addPath(match, number));
			}
		}
	}

	/** The content of a sound file, by its number. */
	public static java.io.InputStream open(int number) throws IOException {
		Sound sound = sounds.get(number);
		return sound.pack().openSound(sound.entry());
	}

	public static int count() {
		return sounds.size();
	}

	private static String text(byte[] content) {
		try {
			return StandardCharsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(content)).toString().replace("\uFEFF", "");
		} catch (CharacterCodingException e) {
			return new String(content, Charset.forName("windows-31j"));
		}
	}

	private static EnumSound sound(String name) {
		for (EnumSound sound : EnumSound.values()) {
			if (sound != EnumSound.Null && sound.name().equalsIgnoreCase(name)) {
				return sound;
			}
		}
		return null;
	}

	private static void decodeConfig(SoundRegistry registry, PackFile pack, String entry, String texture, Set<String> names, boolean report) throws IOException {
		if (texture != null) {
			registry.mark(texture);
		}
		List<String> readLines = Arrays.stream(text(pack.read(entry, MAX_SETTINGS)).split("\\r\\n|\\r|\\n")).map(String::trim).collect(Collectors.toList());

		// 先にlivingVoiceRateのみを読み込み
		float livingVoiceRate = LittleMaidReengaged.cfg_voiceRate;
		for (String buf: readLines) {
			if (buf.startsWith("LivingVoiceRate=")) {
				try {
					livingVoiceRate = Float.parseFloat(buf.substring(buf.indexOf('=') + 1).trim());
				} catch (NumberFormatException e) {
					if (report) {
						pack.problem(entry + ": not a number: " + buf);
					}
				}
			}
		}

		// 登録処理
		for (String buf: readLines) {
			int a = buf.indexOf('=');
			if (!buf.startsWith("se_") || a < 0) {
				continue;
			}
			EnumSound sound = sound(buf.substring(3, a).trim());
			if (sound == null) {
				if (report) {
					pack.problem(entry + ": unknown sound " + buf.substring(3, a));
				}
				continue;
			}
			for (String s : buf.substring(a + 1).split(",")) {
				String[] vlStrings = s.trim().split(";");
				if (vlStrings.length > 3) {
					continue;
				}
				String name = vlStrings[vlStrings.length - 1].trim();
				int col = -1;
				if (vlStrings.length > 1) {
					try {
						col = Math.max(-1, Math.min(15, Integer.parseInt(vlStrings[vlStrings.length - 2].trim())));
					} catch (NumberFormatException e) {
						if (report) {
							pack.problem(entry + ": not a colour: " + s);
						}
					}
				}
				String texname = vlStrings.length == 3 ? vlStrings[0].trim() : SoundRegistry.DEFAULT_TEXTURE_REGISTRATION_KEY;
				if (texture == null && registry.isMarked(texname)) {
					// That look has its own file.
					continue;
				}
				registry.addName(sound, texture != null ? texture : texname, col, name);
				names.add(PackFile.small(name));
				if (sound.isChatter()) {
					// LivingSound
					registry.setRatio(name, livingVoiceRate);
				}
			}
		}
	}

}
