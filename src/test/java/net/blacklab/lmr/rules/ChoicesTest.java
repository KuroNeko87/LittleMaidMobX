package net.blacklab.lmr.rules;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import net.blacklab.lmr.util.SettingsFile;

class ChoicesTest {

	@TempDir
	Path folder;

	private SettingsFile file(String... lines) throws IOException {
		SettingsFile file = new SettingsFile();
		file.load(Files.write(folder.resolve("s.cfg"), Arrays.asList(lines)).toFile());
		return file;
	}

	@Test
	void withoutSettingsEverythingIsClassic() throws IOException {
		Choices choices = Choices.read(file("spawnWeight=5"));
		assertEquals(Preset.CLASSIC, choices.preset);
		for (Rule rule : Rule.values()) {
			assertEquals(rule.in(Preset.CLASSIC), choices.isOn(rule));
			assertNull(choices.own(rule));
		}
	}

	@Test
	void ownChoiceOutlivesAnotherPreset() {
		Choices choices = new Choices(Preset.CLASSIC).with(Rule.CALL, true).with(Rule.DYES, true);
		assertTrue(choices.isOn(Rule.CALL));
		choices = choices.with(Preset.ENHANCED);
		assertTrue(choices.isOn(Rule.DYES));
		assertFalse(choices.isOn(Rule.TRACER));
		assertFalse(choices.with(Rule.DYES, null).isOn(Rule.DYES));
	}

	@Test
	void savedAndReadAgain() throws IOException {
		SettingsFile file = file("DeathMessage=false");
		Choices.read(file);
		Choices choices = new Choices(Preset.ENHANCED).with(Rule.TELEPORT, false).with(Rule.DYES, true);
		choices.write(file);
		Path saved = folder.resolve("t.cfg");
		file.save(saved.toFile());
		SettingsFile again = new SettingsFile();
		again.load(saved.toFile());
		assertEquals(choices, Choices.read(again));
		assertFalse(again.getBoolean("DeathMessage", true));
		List<String> lines = Files.readAllLines(saved);
		assertTrue(lines.contains("TeleportToOwner=off"));
		assertTrue(lines.contains("CallMaids=preset"));
	}

	@Test
	void nonsenseIsTheDefault() throws IOException {
		Choices choices = Choices.read(file("Preset=Hard", "CallMaids=perhaps", "UseUpDyes= OFF"));
		assertEquals(Preset.CLASSIC, choices.preset);
		assertNull(choices.own(Rule.CALL));
		assertFalse(choices.isOn(Rule.DYES));
		assertThrows(IllegalArgumentException.class, () -> Choices.parse("5"));
	}
}
