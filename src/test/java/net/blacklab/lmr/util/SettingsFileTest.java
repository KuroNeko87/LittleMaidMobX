package net.blacklab.lmr.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class SettingsFileTest {

	@TempDir
	Path folder;

	@Test
	void keepsTheSettingsOfAnOldFile() throws IOException {
		Path file = folder.resolve("LittleMaidReengaged.cfg");
		Files.write(file, Arrays.asList("#Print chat message when your maid dies.", "DeathMessage=false", "spawnWeight=0", "voiceRate=0.5", "OldSetting=a=b"));
		SettingsFile settings = new SettingsFile();
		settings.load(file.toFile());
		assertFalse(settings.getBoolean("DeathMessage", true));
		assertEquals(0, settings.getInt("spawnWeight", 5));
		assertEquals(0.5F, settings.getFloat("voiceRate", 0.2F));
		assertTrue(settings.getBoolean("Aggressive", true));
		settings.setComment("DeathMessage", "Print chat message when your maid dies.");
		settings.save(file.toFile());
		assertEquals(Arrays.asList("#Print chat message when your maid dies.", "DeathMessage=false", "spawnWeight=0", "voiceRate=0.5", "OldSetting=a=b", "Aggressive=true"),
				Files.readAllLines(file));
	}

	/** The library used by 8.0.1.66 stopped the game here. */
	@Test
	void aWrongNumberBecomesTheDefault() throws IOException {
		Path file = folder.resolve("wrong.cfg");
		Files.write(file, Arrays.asList("spawnWeight=many"));
		SettingsFile settings = new SettingsFile();
		settings.load(file.toFile());
		assertEquals(5, settings.getInt("spawnWeight", 5));
		assertEquals(5, settings.getInt("spawnWeight", 9));
	}

	@Test
	void aMissingFileIsNoError() throws IOException {
		SettingsFile settings = new SettingsFile();
		settings.load(folder.resolve("missing.cfg").toFile());
		assertEquals(3, settings.getInt("maxGroupSize", 3));
	}
}
