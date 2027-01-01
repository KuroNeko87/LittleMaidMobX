package net.blacklab.lmr.client.sound;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Objects;
import java.util.TreeSet;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.util.EnumSound;

/**
 * Which sound name belongs to which event, look and colour. The static methods are for all packs together, as in 8.0.1.66.
 * {@link Voices} has one of its own for each pack.
 */
public class SoundRegistry {

	/** The look a voice belongs to. Color -1 means every color. */
	private static final class VoiceKey {

		private final String texture;
		private final int color;

		private VoiceKey(String texture, int color) {
			this.texture = texture;
			this.color = color;
		}

		String texture() {
			return texture;
		}

		int color() {
			return color;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof VoiceKey)) {
				return false;
			}
			VoiceKey that = (VoiceKey) other;
			return Objects.equals(texture, that.texture) && color == that.color;
		}

		@Override
		public int hashCode() {
			return Objects.hash(texture, color);
		}
	}

	public static final String DEFAULT_TEXTURE_REGISTRATION_KEY = "!#DEFAULT#!";

	// Sound→((テクスチャ名+色)+パス)の順．
	private EnumMap<EnumSound, HashMap<VoiceKey, String>> registerMap;
	// 実際の参照パス
	private Map<String, List<String>> pathMap;

	// LivingVoiceの再生レート
	private Map<String, Float> ratioMap;

	// ロックされたテクスチャ
	private List<String> markedTexture = new ArrayList<String>();

	private static SoundRegistry instR = new SoundRegistry();

	SoundRegistry() {
		registerMap = new EnumMap<EnumSound, HashMap<VoiceKey,String>>(EnumSound.class);
		pathMap = new HashMap<String, List<String>>();
		ratioMap = new HashMap<String, Float>();
	}

	static SoundRegistry common() {
		return instR;
	}

	/** Before the packs are read again. */
	static void clear() {
		instR = new SoundRegistry();
	}

	public static void registerSoundName(EnumSound enumSound, String texture, Integer color, String name) {
		instR.addName(enumSound, texture, color, name);
	}

	void addName(EnumSound enumSound, String texture, Integer color, String name) {
		// サウンド・ネームの登録
		Map<VoiceKey, String> map = registerMap.get(enumSound);
		if (map == null) {
			registerMap.put(enumSound, new HashMap<VoiceKey, String>());
			map = registerMap.get(enumSound);
		} else if (map.containsKey(new VoiceKey(texture, color)) && !map.get(new VoiceKey(texture, color)).equals("<P>")) {
			return;
		}
		map.put(new VoiceKey(texture, color), PackFile.small(name));
	}

	public static void setLivingVoiceRatio(String name, Float ratio) {
		instR.setRatio(name, ratio);
	}

	void setRatio(String name, Float ratio) {
		ratioMap.put(PackFile.small(name), ratio);
	}

	public static Float getLivingVoiceRatio(String name) {
		return instR.ratio(name);
	}

	Float ratio(String name) {
		Float f = ratioMap.get(name);
		if (f == null) {
			f = LittleMaidReengaged.cfg_voiceRate;
		}
		return f;
	}

	protected static void markTexVoiceReserved(String texture) {
		instR.mark(texture);
	}

	void mark(String texture) {
		markedTexture.add(texture);
		for (EnumSound enumSound: new ArrayList<EnumSound>(Arrays.asList(EnumSound.values()))) {
			Map<VoiceKey, String> map = registerMap.get(enumSound);
			if (map == null) {
				registerMap.put(enumSound, new HashMap<VoiceKey, String>());
				map = registerMap.get(enumSound);
			}
			map.put(new VoiceKey(texture, -1), "<P>");

			for (int i=0; i<16; i++) {
				map.remove(new VoiceKey(texture, i));
			}
		}
	}

	public static boolean isTexVoiceMarked(String texture) {
		return instR.isMarked(texture);
	}

	boolean isMarked(String texture) {
		return markedTexture.contains(texture);
	}

	protected static void copySoundsAdjust() {
		instR.adjust();
	}

	void adjust() {
		for (EnumSound eSound: EnumSound.values()) {
			int i = eSound.index;
			Map<VoiceKey, String> srcMap = registerMap.get(EnumSound.getEnumSound(i & 0xff0));
			if (srcMap == null) {
				continue;
			}
			Map<VoiceKey, String> dstMap = registerMap.get(eSound);
			if (dstMap == null) {
				registerMap.put(eSound, new HashMap<VoiceKey, String>());
				dstMap = registerMap.get(eSound);
			}

			for (Entry<VoiceKey, String> entryD: new HashMap<VoiceKey, String>(dstMap).entrySet()) {
				if ("^".equals(entryD.getValue())) {
					if (DEFAULT_TEXTURE_REGISTRATION_KEY.equals(entryD.getKey().texture()) &&
							entryD.getKey().color() == -1) {
						for (Entry<VoiceKey, String> entryS: srcMap.entrySet()) {
							if (!isMarked(entryS.getKey().texture())) {
								dstMap.put(entryS.getKey(), entryS.getValue());
							}
						}
					} else {
						dstMap.put(entryD.getKey(), srcMap.get(entryD.getKey()));
					}
				}
			}
		}
	}

	public static List<String> getRegisteredNamesList() {
		return instR.names();
	}

	List<String> names() {
		TreeSet<String> names = new TreeSet<String>();
		for (Map<VoiceKey, String> v: registerMap.values()) {
			for (String f: v.values()) {
				if (f != null && !f.endsWith("^") && !f.equals("<P>") && !f.isEmpty()) names.add(f);
			}
		}
		return new ArrayList<String>(names);
	}

	public static void registerSoundPath(String name, String path) {
		instR.addPath(name, path);
	}

	void addPath(String name, String path) {
		// サウンドの種類を増やす
		name = PackFile.small(name);
		List<String> g = pathMap.get(name);
		if (g == null) {
			pathMap.put(name, new ArrayList<String>());
			g = pathMap.get(name);
		}
		if (!g.contains(path)) g.add(path);
	}

	public static String getSoundRegisteredName(EnumSound sound, String texture, Integer color) {
		return instR.find(sound, texture, color);
	}

	String find(EnumSound sound, String texture, Integer color) {
		HashMap<VoiceKey, String> tMap = registerMap.get(sound);
		if (tMap == null) {
			return null;
		}
		// The most exact match wins: look and color, look, color, default.
		VoiceKey[] keys = {
				new VoiceKey(texture, color), new VoiceKey(texture, -1),
				new VoiceKey(DEFAULT_TEXTURE_REGISTRATION_KEY, color), new VoiceKey(DEFAULT_TEXTURE_REGISTRATION_KEY, -1)};
		for (VoiceKey key: keys) {
			String name = tMap.get(key);
			if ("<P>".equals(name)) {
				// This look has its own voices, and none for this sound.
				return null;
			}
			if (name != null && !name.isEmpty()) {
				return name;
			}
		}
		return null;
	}

	public static boolean isSoundNameRegistered(String name) {
		return getRegisteredNamesList().contains(PackFile.small(name));
	}

	public static List<String> getPathListFromRegisteredName(String name) {
		return instR.paths(name);
	}

	List<String> paths(String name) {
		return pathMap.get(PackFile.small(name));
	}

	public static String getPathFromRegisteredName(String name){
		List<String> g = getPathListFromRegisteredName(PackFile.small(name));
		if (g == null) return null;
		String ret = g.get((int)(Math.random() * g.size()));
		return ret;
	}

}
