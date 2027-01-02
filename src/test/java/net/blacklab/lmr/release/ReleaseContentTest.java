package net.blacklab.lmr.release;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.TreeSet;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/**
 * Checks what goes into the JAR. {@code gradlew test -Pchecked=<folder>} checks an unpacked older JAR instead; with
 * 8.0.1.66 the tests marked "fails on 8.0.1.66" must fail.
 */
class ReleaseContentTest {

	private static final Path CLASSES = Paths.get(System.getProperty("lmmx.classes"));
	private static final Path RESOURCES = Paths.get(System.getProperty("lmmx.resources"));

	/** REG-008, fails on 8.0.1.66: EBLib was needed but never declared. */
	@Test
	void needsNoOtherLibrary() throws IOException {
		assertEquals(Collections.emptyList(), usesOf(files(CLASSES, ".class"), "net/blacklab/lib/", "scala/"));
	}

	/** REG-007, fails on 8.0.1.66: Forge inspects these two classes at the start, on servers too. */
	@Test
	void entryClassesUseNoClientClass() throws IOException {
		List<Path> entry = Arrays.asList(
				CLASSES.resolve("net/blacklab/lmr/LittleMaidReengaged.class"),
				CLASSES.resolve("net/blacklab/lmr/event/EventHookLMRE.class"));
		assertEquals(Collections.emptyList(), usesOf(entry, "net/minecraft/client/", "net/blacklab/lmr/client/resource/", "org/lwjgl/"));
	}

	/** REG-013, fails on 8.0.1.66: its own steve.png changed the default skin of every player. */
	@Test
	void replacesNoFileOfTheGame() throws IOException {
		String own = "assets/minecraft/textures/entity/littlemaid/";
		assertEquals(Collections.emptyList(), files(RESOURCES, "").stream()
				.map(file -> RESOURCES.relativize(file).toString().replace('\\', '/'))
				.filter(name -> name.startsWith("assets/minecraft/") && !name.startsWith(own))
				.sorted().collect(Collectors.toList()));
	}

	/** REG-021, fails on 8.0.1.66: she was called "entity.LittleMaid.name". */
	@Test
	void everyNameIsTranslated() throws IOException {
		for (String language : Arrays.asList("en_US", "ja_JP", "zh_CN")) {
			Path file = RESOURCES.resolve("assets/lmreengaged/lang/" + language + ".lang");
			Set<String> keys = Files.readAllLines(file, StandardCharsets.UTF_8).stream()
					.filter(line -> line.contains("=")).map(line -> line.substring(0, line.indexOf('='))).collect(Collectors.toSet());
			for (String key : Arrays.asList("entity.LittleMaid.name", "item.lmreengaged:spawn_littlemaid_egg.name",
					"item.lmreengaged:registerkey.name", "item.lmreengaged:maidporter.name")) {
				assertTrue(keys.contains(key), language + " has no " + key);
			}
		}
	}

	/** The icon of the contract may be a bought one, and the licence must not seem to cover it. */
	@Test
	void licenceAndNoticeAreInside() throws IOException {
		assertTrue(new String(Files.readAllBytes(RESOURCES.resolve("LICENSE.md")), StandardCharsets.UTF_8).contains("NonCommercial"), "LICENSE.md");
		assertTrue(new String(Files.readAllBytes(RESOURCES.resolve("THIRD_PARTY_ASSETS.md")), StandardCharsets.UTF_8).contains("transfer_contract.png"), "THIRD_PARTY_ASSETS.md");
		assertTrue(Files.exists(RESOURCES.resolve("assets/lmreengaged/textures/items/transfer_contract.png")), "icon");
	}

	@Test
	void versionIsTheSameEverywhere() throws IOException {
		String version = System.getProperty("lmmx.version");
		String info = new String(Files.readAllBytes(RESOURCES.resolve("mcmod.info")), StandardCharsets.UTF_8);
		assertTrue(info.contains("\"version\": \"" + version + "\""), "mcmod.info");
		byte[] main = Files.readAllBytes(CLASSES.resolve("net/blacklab/lmr/LittleMaidReengaged.class"));
		assertTrue(new String(main, StandardCharsets.ISO_8859_1).contains(version), "LittleMaidReengaged.VERSION");
	}

	static List<Path> files(Path root, String ending) throws IOException {
		try (Stream<Path> all = Files.walk(root)) {
			return all.filter(Files::isRegularFile).filter(file -> file.toString().endsWith(ending)).collect(Collectors.toList());
		}
	}

	private static List<String> usesOf(List<Path> classes, String... prefixes) throws IOException {
		List<String> uses = new ArrayList<>();
		for (Path file : classes) {
			Set<String> names = new TreeSet<>();
			new ClassReader(Files.readAllBytes(file)).accept(new ClassRemapper(new ClassWriter(0), new Remapper() {
				@Override
				public String map(String name) {
					names.add(name);
					return name;
				}
			}), 0);
			for (String name : names) {
				for (String prefix : prefixes) {
					if (name.startsWith(prefix)) {
						uses.add(CLASSES.relativize(file) + " uses " + name);
					}
				}
			}
		}
		return uses;
	}
}
