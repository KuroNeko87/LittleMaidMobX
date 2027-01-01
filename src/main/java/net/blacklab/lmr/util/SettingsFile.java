package net.blacklab.lmr.util;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.blacklab.lmr.LittleMaidReengaged;

/**
 * The mod's settings file: one {@code name=value} per line, comments start with {@code #}.
 * It is the format of 8.0.1.66, so existing files keep working.
 */
public class SettingsFile {

	private final Map<String, String> values = new LinkedHashMap<>();
	private final Map<String, String> comments = new HashMap<>();

	public void load(File file) throws IOException {
		if (!file.canRead()) {
			return;
		}
		for (String line : Files.readAllLines(file.toPath(), StandardCharsets.UTF_8)) {
			int split = line.indexOf('=');
			if (split >= 0 && !line.startsWith("#")) {
				values.put(line.substring(0, split), line.substring(split + 1));
			}
		}
	}

	public void save(File file) throws IOException {
		List<String> lines = new ArrayList<>();
		values.forEach((name, value) -> {
			if (comments.containsKey(name)) {
				lines.add("#" + comments.get(name));
			}
			lines.add(name + "=" + value);
		});
		Files.write(file.toPath(), lines, StandardCharsets.UTF_8);
	}

	public void setComment(String name, String comment) {
		comments.put(name, comment);
	}

	public boolean getBoolean(String name, boolean defaultValue) {
		return Boolean.parseBoolean(get(name, String.valueOf(defaultValue)));
	}

	public int getInt(String name, int defaultValue) {
		try {
			return Integer.parseInt(get(name, String.valueOf(defaultValue)).trim());
		} catch (NumberFormatException e) {
			return useDefault(name, defaultValue);
		}
	}

	public float getFloat(String name, float defaultValue) {
		try {
			return Float.parseFloat(get(name, String.valueOf(defaultValue)));
		} catch (NumberFormatException e) {
			return useDefault(name, defaultValue);
		}
	}

	public String getText(String name, String defaultValue) {
		return get(name, defaultValue);
	}

	public void set(String name, String value) {
		values.put(name, value);
	}

	/** The value makes no sense. */
	public void complain(String name, String defaultValue) {
		LittleMaidReengaged.LOGGER.warn("Setting {} cannot be \"{}\". Using {}", name, values.get(name), defaultValue);
		values.put(name, defaultValue);
	}

	private String get(String name, String defaultValue) {
		return values.computeIfAbsent(name, n -> defaultValue);
	}

	private <T> T useDefault(String name, T defaultValue) {
		System.err.println("[" + LittleMaidReengaged.NAME + "] Setting " + name + " is not a number: \"" + values.get(name) + "\". Using " + defaultValue);
		values.put(name, String.valueOf(defaultValue));
		return defaultValue;
	}
}
