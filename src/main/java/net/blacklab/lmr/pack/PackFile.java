package net.blacklab.lmr.pack;

import com.google.common.io.ByteStreams;

import java.io.ByteArrayInputStream;
import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.net.URI;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipFile;

/**
 * One archive or folder with looks, voices or models. It is only read, never changed and never unpacked.
 * Names are looked up without regard to capitals, because the game has allowed only small letters since 1.11.
 */
public final class PackFile {

	/** Where the pack comes from. */
	public enum Origin {
		/** This mod itself. */
		OWN,
		/** A mod that the game runs anyway. */
		MOD,
		PACK
	}

	/** Folders with pictures, in small letters. */
	public static final List<String> PICTURE_FOLDERS = new ArrayList<>(Arrays.asList(
			"assets/minecraft/textures/entity/modelmulti/", "assets/minecraft/textures/entity/littlemaid/",
			"mob/modelmulti/", "mob/littlemaid/"));
	/** The class name of a model contains one of these. The rest is the name of the model. */
	public static final List<String> MODEL_CLASSES = new ArrayList<>(Arrays.asList("ModelMulti_", "ModelLittleMaid_"));
	/** The class name of a job contains this. "EntityModel" is something else and exists in many mods. */
	private static final String JOB_CLASS = "EntityMode";

	static final long MAX_FILE = 128L << 20;
	static final int MAX_ENTRIES = 20_000;
	static final int MAX_PICTURE = 16 << 20;
	static final int MAX_PICTURE_SIDE = 4096;
	static final int MAX_SOUND = 16 << 20;
	static final int MAX_CLASS = 2 << 20;
	static final int MAX_SETTINGS = 256 << 10;
	private static final int MAX_DEPTH = 12;
	private static final int MAX_PROBLEMS = 30;

	/** Archives packed on a Japanese computer. */
	private static final Charset JAPANESE = Charset.forName("windows-31j");

	public final Path path;
	public final String name;
	public final Origin origin;
	private final Path realPath;

	/** The name with "/" and the capitals of the author, and the name in the archive. */
	private final Map<String, String> entries = new LinkedHashMap<>();
	private final Map<String, String> bySmallName = new HashMap<>();
	private final List<String> problems = new ArrayList<>();
	private final boolean folder;
	private Charset charset = StandardCharsets.UTF_8;
	private ZipFile zip;
	private String hash;
	private PackClassLoader loader;
	/** Filled when the looks are built, for the list of packs. */
	public int looks;
	public int voices;

	private PackFile(Path path, Origin origin) {
		this.path = path;
		this.origin = origin;
		this.realPath = real(path);
		this.folder = Files.isDirectory(path);
		this.name = path.getFileName().toString();
	}

	public static PackFile open(Path path, Origin origin) throws IOException {
		PackFile pack = new PackFile(path, origin);
		if (pack.folder) {
			pack.readFolder(path);
		} else {
			if (origin == Origin.PACK && Files.size(path) > MAX_FILE) {
				throw new IOException("larger than " + (MAX_FILE >> 20) + " MB");
			}
			try {
				pack.readArchive();
			} catch (IOException | IllegalArgumentException e) {
				pack.close();
				pack.entries.clear();
				pack.bySmallName.clear();
				pack.problems.clear();
				pack.charset = JAPANESE;
				try {
					pack.readArchive();
				} catch (IOException | IllegalArgumentException again) {
					pack.close();
					throw new IOException("not a readable archive: " + e.getMessage(), e);
				}
			}
		}
		return pack;
	}

	/** Adds a second folder. Only for the mod itself while it is being developed, where pictures and classes are apart. */
	void readFolder(Path root) throws IOException {
		// Links are not followed.
		try (Stream<Path> files = Files.walk(root, MAX_DEPTH)) {
			files.filter(file -> Files.isRegularFile(file, LinkOption.NOFOLLOW_LINKS)).sorted().forEach(file -> {
				String entry = root.relativize(file).toString().replace(File.separatorChar, '/');
				add(entry, file.toString());
			});
		} catch (UncheckedIOException e) {
			throw e.getCause();
		}
	}

	private void readArchive() throws IOException {
		zip = new ZipFile(path.toFile(), charset);
		for (Enumeration<? extends ZipEntry> all = zip.entries(); all.hasMoreElements(); ) {
			ZipEntry entry = all.nextElement();
			if (!entry.isDirectory()) {
				add(entry.getName().replace('\\', '/'), entry.getName());
			}
		}
	}

	private void add(String entry, String real) {
		if (origin == Origin.PACK && entries.size() >= MAX_ENTRIES) {
			if (entries.size() == MAX_ENTRIES) {
				problem("More than " + MAX_ENTRIES + " files. The rest is ignored");
			}
			return;
		}
		if (entry.startsWith("/") || entry.indexOf(':') >= 0 || ("/" + entry + "/").contains("/../")) {
			problem("File with a forbidden path is ignored: " + entry);
			return;
		}
		String small = small(entry);
		String first = bySmallName.putIfAbsent(small, entry);
		if (first == null) {
			entries.put(entry, real);
		} else if (!small.endsWith(".class")) {
			problem("Two files with the same name, the first is used: " + first);
		} else {
			// Class names keep their capitals.
			entries.putIfAbsent(entry, real);
		}
	}

	/** Without regard to the language of the computer: a Turkish one makes another "i". */
	public static String small(String text) {
		return text.toLowerCase(Locale.ROOT);
	}

	private static String fileName(String entry) {
		return entry.substring(entry.lastIndexOf('/') + 1);
	}

	private List<String> entries(String ending) {
		List<String> found = new ArrayList<>();
		for (String entry : entries.keySet()) {
			if (small(entry).endsWith(ending)) {
				found.add(entry);
			}
		}
		return found;
	}

	/** Pictures of maids. Other pictures are left alone. */
	public List<String> pictures() {
		List<String> found = entries(".png");
		found.removeIf(entry -> PICTURE_FOLDERS.stream().noneMatch(small(entry)::startsWith));
		return found;
	}

	public List<String> modelClasses() {
		return classes(MODEL_CLASSES);
	}

	/** Classes whose file name contains one of these. Parts of other classes ("$") are left out. */
	public List<String> classes(List<String> parts) {
		List<String> found = entries(".class");
		found.removeIf(entry -> entry.indexOf('$') >= 0
				|| parts.stream().noneMatch(fileName(entry)::contains)
				|| parts.contains(JOB_CLASS) && fileName(entry).contains("EntityModel"));
		return found;
	}

	public List<String> sounds() {
		return entries(".ogg");
	}

	public List<String> settings() {
		return entries(".cfg");
	}

	/** It has something for maids. */
	public boolean isUseful() {
		return hasCode() || !pictures().isEmpty() || hasVoices();
	}

	private boolean hasVoices() {
		List<String> settings = settings();
		if (origin != Origin.PACK) {
			settings.removeIf(entry -> !fileName(entry).equalsIgnoreCase("littleMaidMob.cfg"));
		}
		return !settings.isEmpty() && !sounds().isEmpty();
	}

	/** It has models or jobs, which are programs. */
	public boolean hasCode() {
		return !modelClasses().isEmpty() || !classes(Collections.singletonList(JOB_CLASS)).isEmpty();
	}

	static Path real(Path path) {
		try {
			return path.toRealPath();
		} catch (IOException e) {
			return path.toAbsolutePath().normalize();
		}
	}

	/**
	 * Whether an address from a class loader leads into this pack. Class loaders write the same file in different ways:
	 * with or without codes for spaces and foreign letters, and on Windows with other capitals.
	 */
	boolean contains(String address) {
		String text = address.startsWith("jar:") ? address.substring("jar:".length()) : address;
		int inside = text.indexOf("!/");
		if (inside >= 0) {
			text = text.substring(0, inside);
		}
		if (!text.startsWith("file:")) {
			return false;
		}
		try {
			if (real(Paths.get(URI.create(text))).startsWith(realPath)) {
				return true;
			}
		} catch (IllegalArgumentException e) {
			// Not encoded, see below.
		}
		try {
			return real(new File(text.substring("file:".length())).toPath()).startsWith(realPath);
		} catch (InvalidPathException e) {
			return false;
		}
	}

	public boolean hasClass(String entry) {
		return entries.containsKey(entry);
	}

	/** Finds a file without regard to capitals. Null if there is none. */
	public String find(String entry) {
		return bySmallName.get(small(entry));
	}

	/** Reads a file completely. What the archive claims about its size is not trusted. */
	public byte[] read(String entry, int limit) throws IOException {
		String real = entries.get(entry);
		if (real == null) {
			throw new IOException(entry + " is not in " + name);
		}
		try (InputStream in = stream(real)) {
			byte[] content = ByteStreams.toByteArray(ByteStreams.limit(in, limit + 1L));
			if (content.length > limit) {
				throw new IOException(entry + " in " + name + " is larger than " + (limit >> 10) + " KB");
			}
			return content;
		}
	}

	private synchronized InputStream stream(String real) throws IOException {
		if (folder) {
			return Files.newInputStream(Paths.get(real));
		}
		if (zip == null) {
			zip = new ZipFile(path.toFile(), charset);
		}
		ZipEntry entry = zip.getEntry(real);
		if (entry == null) {
			throw new IOException(real + " has disappeared from " + name);
		}
		return zip.getInputStream(entry);
	}

	public InputStream openPicture(String entry) throws IOException {
		byte[] picture = read(entry, MAX_PICTURE);
		// The game stops drawing at a file that is no picture.
		if (picture.length < 24 || number(picture, 0) != 0x89504E47L) {
			problem("Not a PNG picture: " + entry);
			throw new IOException(entry + " in " + name + " is not a PNG picture");
		}
		// Width and height are at a fixed place in every PNG file. A small file can hold a huge picture.
		if (number(picture, 16) > MAX_PICTURE_SIDE || number(picture, 20) > MAX_PICTURE_SIDE) {
			problem("Larger than " + MAX_PICTURE_SIDE + " pixels: " + entry);
			throw new IOException(entry + " in " + name + " is larger than " + MAX_PICTURE_SIDE + " pixels");
		}
		return new ByteArrayInputStream(picture);
	}

	private static long number(byte[] data, int at) {
		return (data[at] & 0xffL) << 24 | (data[at + 1] & 0xff) << 16 | (data[at + 2] & 0xff) << 8 | data[at + 3] & 0xff;
	}

	public InputStream openSound(String entry) throws IOException {
		return new ByteArrayInputStream(read(entry, MAX_SOUND));
	}

	/** SHA-256 of the archive, or of all names and contents of a folder. */
	public synchronized String hash() throws IOException {
		if (hash == null) {
			try {
				MessageDigest digest = MessageDigest.getInstance("SHA-256");
				if (folder) {
					for (String entry : new TreeSet<>(entries.keySet())) {
						byte[] content = Files.readAllBytes(Paths.get(entries.get(entry)));
						digest.update((entry + '\n' + content.length + '\n').getBytes(StandardCharsets.UTF_8));
						digest.update(content);
					}
				} else {
					byte[] part = new byte[1 << 16];
					try (InputStream in = Files.newInputStream(path)) {
						for (int length; (length = in.read(part)) > 0; ) {
							digest.update(part, 0, length);
						}
					}
				}
				StringBuilder text = new StringBuilder();
				for (byte b : digest.digest()) {
					text.append(String.format("%02x", b));
				}
				hash = text.toString();
			} catch (NoSuchAlgorithmException e) {
				throw new IllegalStateException(e);
			}
		}
		return hash;
	}

	/** Loads a class of this pack. The caller has checked that the pack may run. */
	public Class<?> loadClass(String entry) throws ClassNotFoundException {
		String className = entry.substring(0, entry.length() - ".class".length()).replace('/', '.');
		if (origin != Origin.PACK) {
			return Class.forName(className, false, PackFile.class.getClassLoader());
		}
		return Class.forName(className, false, loader());
	}

	synchronized PackClassLoader loader() {
		if (loader == null) {
			loader = new PackClassLoader(this, PackFile.class.getClassLoader());
		}
		return loader;
	}

	public void problem(String text) {
		if (problems.size() < MAX_PROBLEMS && !problems.contains(text)) {
			problems.add(text);
		}
	}

	public List<String> problems() {
		return Collections.unmodifiableList(problems);
	}

	/** Before everything is read again. What was wrong with the file itself stays. */
	void forgetResults(int fileProblems) {
		problems.subList(Math.min(fileProblems, problems.size()), problems.size()).clear();
		looks = 0;
		voices = 0;
	}

	synchronized void close() {
		if (zip != null) {
			try {
				zip.close();
			} catch (IOException e) {
				// It was only read.
			}
			zip = null;
		}
	}

	@Override
	public String toString() {
		return name;
	}
}
