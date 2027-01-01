package net.blacklab.lmr.pack;

import java.io.File;
import java.io.IOException;
import java.net.URL;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.pack.PackFile.Origin;
import net.blacklab.lmr.pack.PackTrust.Choice;
import net.minecraftforge.fml.relauncher.FMLLaunchHandler;

/** All packs, in the order in which they count: this mod, other mods, then packs by name. */
public final class PackLibrary {

	private static final String OWN_FOLDER = "LittleMaidPacks";
	/** Folders of the game that are searched. The last two are those of Firis's Patch and of ReBirth. */
	private static final List<String> FOLDERS = Arrays.asList("mods", "mods/1.12.2", OWN_FOLDER, "LittleMaidResource", "LMMLResources");
	private static final String NOTE = "Put skins, models and voice packs here.txt";
	/** Part of a note about a pack. The log has one line for all of them. */
	public static final String WAITS = " waits for your approval";
	private static final int MAX_PACKS = 512;
	/** Archives may lie in folders inside those. */
	private static final int MAX_DEPTH = 3;

	/** A picture in a pack. */
	public static final class Picture {

		private final PackFile pack;
		private final String entry;

		public Picture(PackFile pack, String entry) {
			this.pack = pack;
			this.entry = entry;
		}

		public PackFile pack() {
			return pack;
		}

		public String entry() {
			return entry;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Picture)) {
				return false;
			}
			Picture that = (Picture) other;
			return Objects.equals(pack, that.pack) && Objects.equals(entry, that.entry);
		}

		@Override
		public int hashCode() {
			return Objects.hash(pack, entry);
		}
	}

	private static final List<PackFile> packs = new ArrayList<>();
	private static final Map<PackFile, Integer> fileProblems = new HashMap<>();
	private static final Map<String, Picture> pictures = new HashMap<>();
	private static PackTrust trust;

	private PackLibrary() {}

	/**
	 * Finds all packs. Runs once, at the start.
	 *
	 * @param own this mod
	 * @param mods files the game runs as mods
	 */
	public static void load(File own, Collection<File> mods, File gameFolder, File configFolder) {
		packs.clear();
		fileProblems.clear();
		trust = new PackTrust(configFolder.toPath().resolve("littlemaidmobx"));
		try {
			trust.load();
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.error("Which packs are allowed could not be read", e);
		}

		Set<Path> seen = new HashSet<>();
		Path ownPath = PackFile.real(own.toPath());
		try {
			PackFile mod = PackFile.open(ownPath, Origin.OWN);
			if (mod.pictures().isEmpty() && ownPath.endsWith(Paths.get("build", "classes", "java", "main"))) {
				mod.readFolder(ownPath.resolve("../../../resources/main").normalize());
			}
			packs.add(mod);
			seen.add(ownPath);
		} catch (IOException e) {
			throw new IllegalStateException("The mod cannot read its own file " + own, e);
		}

		Set<Path> modFiles = new HashSet<>();
		for (File mod : mods) {
			modFiles.add(PackFile.real(mod.toPath()));
		}
		createFolder(gameFolder.toPath());
		List<Path> found = new ArrayList<>();
		for (String folder : FOLDERS) {
			collect(gameFolder.toPath().resolve(folder), 0, found);
		}
		List<PackFile> other = new ArrayList<>();
		for (Path path : found) {
			Path file = PackFile.real(path);
			if (!seen.add(file)) {
				continue;
			}
			if (packs.size() + other.size() > MAX_PACKS) {
				LittleMaidReengaged.LOGGER.warn("More than {} packs. The rest is ignored", MAX_PACKS);
				break;
			}
			try {
				PackFile pack = PackFile.open(path, modFiles.contains(file) ? Origin.MOD : Origin.PACK);
				if (pack.isUseful()) {
					other.add(pack);
				} else {
					pack.close();
				}
			} catch (IOException e) {
				LittleMaidReengaged.LOGGER.warn("Pack {} is left out: {}", path.getFileName(), e.getMessage());
			}
		}
		other.sort((a, b) -> {
			int byOrigin = a.origin.compareTo(b.origin);
			return byOrigin != 0 ? byOrigin : a.name.compareToIgnoreCase(b.name);
		});
		packs.addAll(other);
		for (PackFile pack : packs) {
			fileProblems.put(pack, pack.problems().size());
		}
		index();
	}

	/** Makes the folder for packs, with an empty file whose name says what it is for. A folder that exists is left alone. */
	static void createFolder(Path gameFolder) {
		Path folder = gameFolder.resolve(OWN_FOLDER);
		if (Files.exists(folder)) {
			return;
		}
		try {
			Files.createDirectories(folder);
			Files.createFile(folder.resolve(NOTE));
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.warn("Folder {} cannot be made: {}", OWN_FOLDER, e.toString());
		}
	}

	private static void collect(Path folder, int depth, List<Path> found) {
		if (!Files.isDirectory(folder)) {
			return;
		}
		List<Path> content = new ArrayList<>();
		try (DirectoryStream<Path> files = Files.newDirectoryStream(folder)) {
			files.forEach(content::add);
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.warn("Folder {} cannot be read: {}", folder.getFileName(), e.getMessage());
			return;
		}
		Collections.sort(content);
		for (Path file : content) {
			String name = PackFile.small(file.getFileName().toString());
			if (Files.isDirectory(file)) {
				if (Files.isSymbolicLink(file)) {
					continue;
				}
				if (isUnpackedPack(file)) {
					found.add(file);
				} else if (depth < MAX_DEPTH) {
					collect(file, depth + 1, found);
				}
			} else if (name.endsWith(".zip") || name.endsWith(".jar")) {
				found.add(file);
			}
		}
	}

	private static boolean isUnpackedPack(Path folder) {
		try (DirectoryStream<Path> files = Files.newDirectoryStream(folder)) {
			for (Path file : files) {
				String name = PackFile.small(file.getFileName().toString());
				if (name.equals("mob") || name.equals("assets") || name.endsWith(".cfg") || name.endsWith(".class")) {
					return true;
				}
			}
		} catch (IOException e) {
			return false;
		}
		return false;
	}

	/** Which file gives which picture. The first one wins. */
	private static void index() {
		pictures.clear();
		for (PackFile pack : packs) {
			pack.forgetResults(fileProblems.get(pack));
			if (!isUsed(pack)) {
				continue;
			}
			for (String entry : pack.pictures()) {
				Picture first = pictures.putIfAbsent(location(entry), new Picture(pack, entry));
				if (first != null && pack.origin == Origin.PACK) {
					pack.problem("Some pictures are already in " + (first.pack().origin == Origin.OWN ? "the mod" : first.pack().name) + " and come from there");
				}
			}
		}
	}

	/** The name under which the game asks for a picture. */
	public static String location(String entry) {
		String small = PackFile.small(entry);
		return small.startsWith("assets/minecraft/") ? small.substring("assets/minecraft/".length()) : small;
	}

	static boolean isInPack(URL place) {
		String address = place.toString();
		for (PackFile pack : packs) {
			if (pack.origin == Origin.PACK && pack.contains(address)) {
				return true;
			}
		}
		return false;
	}

	/** Null if no pack has it. */
	public static Picture picture(String location) {
		return pictures.get(location.startsWith("/") ? location.substring(1) : location);
	}

	public static List<PackFile> packs() {
		return Collections.unmodifiableList(packs);
	}

	public static PackTrust trust() {
		return trust;
	}

	/** Pictures and sounds may be used. */
	public static boolean isUsed(PackFile pack) {
		return trust.of(pack) != Choice.BLOCK;
	}

	/** Models and jobs may run. */
	public static boolean mayRun(PackFile pack) {
		return trust.of(pack) == Choice.ALLOW;
	}

	/** After other answers. */
	public static void answersChanged() {
		index();
	}

	/** One line for each pack in the log, so that a problem can be found without the game. */
	public static void report() {
		for (PackFile pack : packs) {
			if (pack.origin == Origin.OWN) {
				continue;
			}
			LittleMaidReengaged.LOGGER.info("Pack {}: {} looks, {} voices{}", pack.name, pack.looks, pack.voices,
					!pack.hasCode() ? "" : FMLLaunchHandler.side().isServer() ? ", models are not used on a server"
							: trust.of(pack) == Choice.ASK ? ", has models that need your approval" : "");
			for (String problem : pack.problems()) {
				if (!problem.contains(WAITS)) {
					LittleMaidReengaged.LOGGER.warn("Pack {}: {}", pack.name, problem);
				}
			}
		}
	}
}
