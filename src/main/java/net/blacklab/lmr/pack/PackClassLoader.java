package net.blacklab.lmr.pack;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;

/**
 * Loads the classes of one pack and gives old names their present ones. Classes outside of packs are never touched.
 * It keeps packs apart. It does not protect the computer from them.
 */
final class PackClassLoader extends ClassLoader {

	private static final Map<String, String> NAMES = new HashMap<>();
	/** Methods and fields: "class name" and the name today. */
	private static final Map<String, String> MEMBERS = new HashMap<>();

	static {
		registerAsParallelCapable();
		readNames();
	}

	private final PackFile pack;

	PackClassLoader(PackFile pack, ClassLoader game) {
		super(game);
		this.pack = pack;
	}

	@Override
	protected Class<?> loadClass(String name, boolean resolve) throws ClassNotFoundException {
		synchronized (getClassLoadingLock(name)) {
			Class<?> type = findLoadedClass(name);
			if (type == null) {
				type = search(name);
			}
			if (resolve) {
				resolveClass(type);
			}
			return type;
		}
	}

	/** The game first, so that no pack can replace a part of it. Then this pack, then other allowed packs. */
	private Class<?> search(String name) throws ClassNotFoundException {
		String entry = name.replace('.', '/') + ".class";
		if (isShortName(name) && !pack.hasClass(entry)) {
			// A class of the game under its short name of that time. Today other classes have these names, so the pack gets an
			// empty one: "is this a horse?" is answered with no, and a call into it fails and is reported.
			return placeholder(name);
		}
		// Cleanroom puts all archives of the mods folder where the game looks for classes. There they have their old names
		// and nobody has allowed them, so what lies in a pack never counts as a part of the game.
		URL place = getParent().getResource(entry);
		boolean inPack = place != null && PackLibrary.isInPack(place);
		if (pack.hasClass(entry) && (place == null || inPack) && !name.startsWith("net.minecraft.")) {
			return define(name, entry);
		}
		if (!inPack) {
			try {
				return getParent().loadClass(name);
			} catch (ClassNotFoundException e) {
				// Perhaps another pack has it.
			}
		}
		// Backwards by name: of two versions of a pack, the newer one.
		List<PackFile> others = PackLibrary.packs();
		for (int i = others.size() - 1; i >= 0; i--) {
			PackFile other = others.get(i);
			if (other != pack && other.origin == PackFile.Origin.PACK && other.hasClass(entry) && PackLibrary.mayRun(other)) {
				return other.loader().own(name, entry);
			}
		}
		throw new ClassNotFoundException(name);
	}

	private Class<?> own(String name, String entry) throws ClassNotFoundException {
		synchronized (getClassLoadingLock(name)) {
			Class<?> type = findLoadedClass(name);
			return type != null ? type : define(name, entry);
		}
	}

	private Class<?> placeholder(String name) {
		ClassWriter out = new ClassWriter(0);
		out.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, name, null, "java/lang/Object", null);
		out.visitEnd();
		byte[] code = out.toByteArray();
		return defineClass(name, code, 0, code.length);
	}

	static boolean isShortName(String name) {
		return name.length() <= 3 && name.indexOf('.') < 0 && name.equals(PackFile.small(name));
	}

	private Class<?> define(String name, String entry) throws ClassNotFoundException {
		try {
			byte[] code = rename(pack.read(entry, PackFile.MAX_CLASS));
			return defineClass(name, code, 0, code.length);
		} catch (IOException | RuntimeException e) {
			throw new ClassNotFoundException(name + " cannot be read", e);
		}
	}

	static byte[] rename(byte[] code) {
		ClassWriter out = new ClassWriter(0);
		new ClassReader(code).accept(new ClassRemapper(out, new Remapper() {
			@Override
			public String map(String name) {
				return NAMES.getOrDefault(name, name);
			}

			@Override
			public String mapMethodName(String owner, String name, String descriptor) {
				return MEMBERS.getOrDefault(owner + " " + name, name);
			}

			@Override
			public String mapFieldName(String owner, String name, String descriptor) {
				return MEMBERS.getOrDefault(owner + " " + name, name);
			}
		}), 0);
		return out.toByteArray();
	}

	private static void readNames() {
		String file = "/assets/lmreengaged/packs/old-names.txt";
		try (InputStream in = PackClassLoader.class.getResourceAsStream(file);
				BufferedReader lines = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			for (String line; (line = lines.readLine()) != null; ) {
				String[] part = line.trim().split("\\s+");
				if (line.startsWith("#")) {
					continue;
				}
				if (part.length == 2) {
					NAMES.put(part[0], part[1]);
				} else if (part.length == 3) {
					MEMBERS.put(part[0] + " " + part[1], part[2]);
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException(file + " cannot be read", e);
		}
	}

	/** For tests. */
	static Map<String, String> names() {
		return NAMES;
	}
}
