package net.blacklab.lmr.pack;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

/** One list of old names and what they are today. */
final class OldNames {

	final Map<String, String> classes = new HashMap<>();
	/** Functions and fields: "class name" and the name today. */
	final Map<String, String> members = new HashMap<>();
	/** "class name" of a function or field, and the function of {@link net.blacklab.lmr.pack.old.OldGame} that is called instead. */
	final Map<String, String> calls = new HashMap<>();

	private OldNames() {}

	static OldNames read(String fileName) {
		OldNames names = new OldNames();
		String file = "/assets/lmreengaged/packs/" + fileName;
		try (InputStream in = OldNames.class.getResourceAsStream(file);
				BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			for (String line; (line = lines.readLine()) != null; ) {
				String[] part = line.trim().split("\\s+");
				if (line.startsWith("#")) {
					continue;
				}
				if (part.length == 2) {
					names.classes.put(part[0], part[1]);
				} else if (part.length == 4 && part[2].equals("->")) {
					names.calls.put(part[0] + " " + part[1], part[3]);
				} else if (part.length == 3) {
					names.members.put(part[0] + " " + part[1], part[2]);
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException(file + " cannot be read", e);
		}
		return names;
	}
}
