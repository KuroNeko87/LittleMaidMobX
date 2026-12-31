package net.blacklab.lmr.client.sound;

import java.io.InputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.util.EnumSound;
import net.blacklab.lmr.util.FileList;

public class SoundRegistry {

	/** The look a voice belongs to. Color -1 means every color. */
	private record VoiceKey(String texture, int color) {}

	public static final String DEFAULT_TEXTURE_REGISTRATION_KEY = "!#DEFAULT#!";

	// Sound→((テクスチャ名+色)+パス)の順．
	private EnumMap<EnumSound, HashMap<VoiceKey, String>> registerMap;
	// 実際の参照パス
	private Map<String, List<String>> pathMap;

	// LivingVoiceの再生レート
	private static Map<String, Float> ratioMap;

	// ロックされたテクスチャ
	private List<String> markedTexture = new ArrayList<String>();

	private static SoundRegistry instR = new SoundRegistry();

	private SoundRegistry() {
		registerMap = new EnumMap<EnumSound, HashMap<VoiceKey,String>>(EnumSound.class);
		pathMap = new HashMap<String, List<String>>();
		ratioMap = new HashMap<String, Float>();
	}

	public static void registerSoundName(EnumSound enumSound, String texture, Integer color, String name) {
		// サウンド・ネームの登録
		Map<VoiceKey, String> map = instR.registerMap.get(enumSound);
		if (map == null) {
			instR.registerMap.put(enumSound, new HashMap<VoiceKey, String>());
			map = instR.registerMap.get(enumSound);
		} else if (map.containsKey(new VoiceKey(texture, color)) && !map.get(new VoiceKey(texture, color)).equals("<P>")) {
			return;
		}
		map.put(new VoiceKey(texture, color), name.toLowerCase());
	}

	public static void setLivingVoiceRatio(String name, Float ratio) {
		ratioMap.put(name, ratio);
	}

	public static Float getLivingVoiceRatio(String name) {
		Float f = ratioMap.get(name);
		if (f == null) {
			f = LittleMaidReengaged.cfg_voiceRate;
		}
		return f;
	}

	protected static void markTexVoiceReserved(String texture) {
		instR.markedTexture.add(texture);
		for (EnumSound enumSound: new ArrayList<EnumSound>(Arrays.asList(EnumSound.values()))) {
			Map<VoiceKey, String> map = instR.registerMap.get(enumSound);
			if (map == null) {
				instR.registerMap.put(enumSound, new HashMap<VoiceKey, String>());
				map = instR.registerMap.get(enumSound);
			}
			map.put(new VoiceKey(texture, -1), "<P>");

			for (int i=0; i<16; i++) {
				map.remove(new VoiceKey(texture, i));
			}
		}
	}

	public static boolean isTexVoiceMarked(String texture) {
		return instR.markedTexture.contains(texture);
	}

	protected static void copySoundsAdjust() {
		for (EnumSound eSound: EnumSound.values()) {
			int i = eSound.index;
			Map<VoiceKey, String> srcMap = instR.registerMap.get(EnumSound.getEnumSound(i & 0xff0));
			if (srcMap == null) {
				continue;
			}
			Map<VoiceKey, String> dstMap = instR.registerMap.get(eSound);
			if (dstMap == null) {
				instR.registerMap.put(eSound, new HashMap<VoiceKey, String>());
				dstMap = instR.registerMap.get(eSound);
			}

			for (Entry<VoiceKey, String> entryD: new HashMap<VoiceKey, String>(dstMap).entrySet()) {
				if ("^".equals(entryD.getValue())) {
					if (DEFAULT_TEXTURE_REGISTRATION_KEY.equals(entryD.getKey().texture()) &&
							entryD.getKey().color() == -1) {
						for (Entry<VoiceKey, String> entryS: srcMap.entrySet()) {
							if (!isTexVoiceMarked(entryS.getKey().texture())) {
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
		List<String> retmap = new ArrayList<String>();
		for (Map<VoiceKey, String> v: instR.registerMap.values()) {
			for (String f: v.values()) {
				if (f!=null && !retmap.contains(f) && !f.endsWith("^") && !f.equals("<P>") && !f.isEmpty()) retmap.add(f);
			}
		}
		return retmap;
	}

	public static void registerSoundPath(String name, String path) {
		// サウンドの種類を増やす
		name = name.toLowerCase();
		List<String> g = instR.pathMap.get(name);
		if (g == null) {
			instR.pathMap.put(name, new ArrayList<String>());
			g = instR.pathMap.get(name);
		}
		g.add(path);
	}

	public static String getSoundRegisteredName(EnumSound sound, String texture, Integer color) {
		HashMap<VoiceKey, String> tMap = instR.registerMap.get(sound);
		if (tMap == null) {
			return null;
		}
		// The most exact match wins: look and color, look, color, default.
		VoiceKey[] keys = {
				new VoiceKey(texture, color), new VoiceKey(texture, -1),
				new VoiceKey(DEFAULT_TEXTURE_REGISTRATION_KEY, color), new VoiceKey(DEFAULT_TEXTURE_REGISTRATION_KEY, -1)};
		for (VoiceKey key: keys) {
			String name = tMap.get(key);
			if (name != null && !name.isEmpty()) {
				return name;
			}
		}
		return null;
	}

	public static boolean isSoundNameRegistered(String name) {
		return getRegisteredNamesList().contains(name.toLowerCase());
	}

	public static List<String> getPathListFromRegisteredName(String name) {
		return instR.pathMap.get(name.toLowerCase());
	}

	public static String getPathFromRegisteredName(String name){
		List<String> g = getPathListFromRegisteredName(name.toLowerCase());
		if (g == null) return null;
		String ret = g.get((int)(Math.random() * g.size()));
		return ret;
	}

	public static InputStream getSoundStream(String name) {
		String aString = getPathFromRegisteredName(name.toLowerCase());
		LittleMaidReengaged.Debug("GETSTREAM %s", aString);
		return FileList.COMMON_CLASS_LOADER.getResourceAsStream(aString);
	}

	public static InputStream getSoundStream(EnumSound sound, String texture, Integer color) {
		return getSoundStream(getSoundRegisteredName(sound, texture, color));
	}

}
