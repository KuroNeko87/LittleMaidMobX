package net.blacklab.lmr.setup;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;

/** Checks the development environment and the parts of the mod that saved worlds depend on. */
class EnvironmentTest {

	private static final Path MAIN = Path.of("src", "main");

	@Test
	void runsOnThePinnedJava() {
		assertEquals(Integer.getInteger("lmmx.java"), Runtime.version().feature());
	}

	@Test
	void minecraftAndForgeAreOnTheClasspath() {
		assertNotNull(resource("net/minecraft/entity/passive/EntityTameable.class"), "Minecraft with readable names");
		assertNotNull(resource("net/minecraftforge/common/MinecraftForge.class"), "Forge API");
	}

	@Test
	void cleanroomIsThePlatform() {
		assertNotNull(resource("com/cleanroommc/common/CleanroomContainer.class"), "Cleanroom");
	}

	@Test
	void modIdIsTheHistoricalOne() throws IOException {
		assertEquals("lmreengaged", System.getProperty("lmmx.modId"));
		String source = Files.readString(MAIN.resolve("java/net/blacklab/lmr/LittleMaidReengaged.java"), StandardCharsets.UTF_8);
		assertTrue(source.contains("DOMAIN = \"lmreengaged\""), "DOMAIN constant");
	}

	@Test
	void resourceFoldersDifferOnlyInCaseNowhere() throws IOException {
		try (Stream<Path> files = Files.walk(MAIN.resolve("resources"))) {
			List<String> names = files.map(Path::toString).collect(Collectors.toList());
			long distinct = names.stream().map(String::toLowerCase).distinct().count();
			assertEquals(names.size(), distinct, "two resources differ only in letter case");
		}
	}

	private static InputStream resource(String name) {
		return EnvironmentTest.class.getClassLoader().getResourceAsStream(name);
	}
}
