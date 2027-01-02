package net.blacklab.lmr.client.sound;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.Arrays;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;
import java.util.stream.Collectors;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIf;

import net.blacklab.lmr.util.EnumSound;

/** REG-066. The clips are not in the repository, so the last test only runs where they are. */
class OwnVoiceTest {

	private static final Path VOICE = Paths.get(System.getProperty("lmmx.resources")).resolve("assets/lmreengaged/voice");

	private static Map<String, Integer> cast() throws IOException {
		Map<String, Integer> cast = new TreeMap<>();
		for (String line : Files.readAllLines(Paths.get("tools/voice/cast.txt"))) {
			if (!line.trim().isEmpty() && !line.startsWith("#")) {
				String[] parts = line.split("=");
				assertEquals(null, cast.put(parts[0].trim(), parts[1].trim().split("\\s+").length), "twice: " + parts[0]);
			}
		}
		return cast;
	}

	@Test
	void everySoundHasItsLines() throws IOException {
		assertEquals(Arrays.stream(EnumSound.values()).filter(sound -> sound != EnumSound.Null).map(EnumSound::name)
				.collect(Collectors.toCollection(TreeSet::new)), new TreeSet<>(cast().keySet()));
	}

	static boolean voiceIsHere() {
		return Files.exists(VOICE);
	}

	@Test
	@EnabledIf("voiceIsHere")
	void filesFitToTheCast() throws IOException {
		int files = 0;
		for (Map.Entry<String, Integer> event : cast().entrySet()) {
			for (int number = 1; number <= event.getValue(); number++, files++) {
				assertTrue(Files.size(VOICE.resolve("amitaro/" + event.getKey() + number + ".ogg")) > 1000, event.getKey() + number);
			}
			assertTrue(Files.readAllLines(VOICE.resolve("littleMaidMob.cfg")).contains("se_" + event.getKey() + "=amitaro." + event.getKey()));
		}
		try (java.util.stream.Stream<Path> all = Files.list(VOICE.resolve("amitaro"))) {
			assertEquals(files, all.count());
		}
		assertTrue(Files.exists(VOICE.resolve("Amitaro_Readme.txt")) && Files.exists(VOICE.resolve("Amitaro_Readme_en.txt")));
	}
}
