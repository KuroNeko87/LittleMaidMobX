package net.blacklab.lmr.pack;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.blacklab.lmr.pack.old.NewJava;
import net.blacklab.lmr.pack.old.OldGame;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassVisitor;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.FieldVisitor;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;
import org.objectweb.asm.Type;
import org.objectweb.asm.commons.ClassRemapper;
import org.objectweb.asm.commons.Remapper;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldNode;

/**
 * Loads the classes of one pack and gives old names their present ones. Classes outside of packs are never touched.
 * It keeps packs apart. It does not protect the computer from them.
 */
final class PackClassLoader extends ClassLoader {

	private static final int JAVA_11 = 55;

	private static final Map<String, String> NAMES = new HashMap<>();
	/** Methods and fields: "class name" and the name today. */
	private static final Map<String, String> MEMBERS = new HashMap<>();

	/** "class name" of a function or field, and the function of {@link OldGame} that is called instead. */
	private static final Map<String, String> CALLS = new HashMap<>();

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
		if (name.startsWith("modchu.") && pack.hasClass(entry)) {
			// Converted packs bring the parts of ModchuLib they need. They do not fit the real one, if that is installed, too.
			return define(name, entry);
		}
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

	static byte[] rename(byte[] original) {
		int version = (original[6] & 255) << 8 | original[7] & 255;
		byte[] code = original;
		if (version > Opcodes.V1_8) {
			// Made with a newer Java than that of the game. Most such classes only say so, and use little of it.
			code = original.clone();
			code[6] = 0;
			code[7] = Opcodes.V1_8;
		}
		ClassReader in = new ClassReader(code);
		ClassNode content = new ClassNode();
		in.accept(content, ClassReader.SKIP_CODE);
		ClassWriter out = new ClassWriter(0);
		ClassVisitor names = new ClassRemapper(out, new Remapper() {
			@Override
			public String map(String name) {
				return NAMES.getOrDefault(name, name);
			}

			@Override
			public String mapMethodName(String owner, String name, String descriptor) {
				return member(owner, name, descriptor);
			}

			@Override
			public String mapFieldName(String owner, String name, String descriptor) {
				for (FieldNode own : content.fields) {
					if (owner.equals(content.name) && own.name.equals(name)) {
						return name;
					}
				}
				return member(owner, name, descriptor);
			}

			/** What a class got from an old class has the name of its own class in front of it. */
			private String member(String owner, String name, String descriptor) {
				String now = MEMBERS.get(owner + " " + name + descriptor);
				if (now == null) {
					now = MEMBERS.get(owner + " " + name);
				}
				return now == null && owner.equals(content.name) && content.superName != null ? member(content.superName, name, descriptor)
						: now == null ? name : now;
			}
		});
		// Since Java 11, a class may use private parts of the class it lies in, and the other way round.
		int hidden = version >= JAVA_11 && !content.innerClasses.isEmpty() ? Opcodes.ACC_PRIVATE : 0;
		in.accept(new ClassVisitor(Opcodes.ASM5, names) {
			@Override
			public FieldVisitor visitField(int access, String name, String descriptor, String signature, Object value) {
				return super.visitField(access & ~hidden, name, descriptor, signature, value);
			}

			@Override
			public MethodVisitor visitMethod(int access, String name, String descriptor, String signature, String[] exceptions) {
				return new CallVisitor(super.visitMethod(access & ~hidden, name, descriptor, signature, exceptions));
			}
		}, 0);
		return out.toByteArray();
	}

	/** The functions there have different names, and take more general kinds than the old call may say. */
	static String descriptor(String function) {
		for (Method method : OldGame.class.getDeclaredMethods()) {
			if (method.getName().equals(function)) {
				return Type.getMethodDescriptor(method);
			}
		}
		throw new IllegalStateException("No function " + function);
	}

	/** Leads calls to functions that are gone or different today to {@link OldGame}. */
	private static final class CallVisitor extends MethodVisitor {

		CallVisitor(MethodVisitor next) {
			super(Opcodes.ASM5, next);
		}

		private void call(String function) {
			super.visitMethodInsn(Opcodes.INVOKESTATIC, Type.getInternalName(OldGame.class), function, descriptor(function), false);
		}

		@Override
		public void visitMethodInsn(int opcode, String owner, String name, String descriptor, boolean isInterface) {
			String function = CALLS.get(owner + " " + name + descriptor);
			if (function == null) {
				super.visitMethodInsn(opcode, owner, name, descriptor, isInterface);
			} else {
				call(function);
			}
		}

		@Override
		public void visitInvokeDynamicInsn(String name, String descriptor, Handle maker, Object... constants) {
			Handle own = maker.getOwner().equals("java/lang/invoke/StringConcatFactory")
					? new Handle(maker.getTag(), Type.getInternalName(NewJava.class), maker.getName(), maker.getDesc()) : maker;
			super.visitInvokeDynamicInsn(name, descriptor, own, constants);
		}

		@Override
		public void visitFieldInsn(int opcode, String owner, String name, String descriptor) {
			String function = opcode == Opcodes.GETFIELD ? CALLS.get(owner + " " + name) : null;
			if (function == null) {
				super.visitFieldInsn(opcode, owner, name, descriptor);
			} else {
				call(function);
			}
		}

		@Override
		public void visitTypeInsn(int opcode, String type) {
			super.visitTypeInsn(opcode, type);
			String function = opcode == Opcodes.CHECKCAST ? CALLS.get(type + " cast") : null;
			if (function != null) {
				call(function);
			}
		}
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
				} else if (part.length == 4 && part[2].equals("->")) {
					CALLS.put(part[0] + " " + part[1], part[3]);
				} else if (part.length == 3) {
					MEMBERS.put(part[0] + " " + part[1], part[2]);
				}
			}
		} catch (IOException e) {
			throw new IllegalStateException(file + " cannot be read", e);
		}
	}

	/** For tests. */
	static Map<String, String> calls() {
		return CALLS;
	}

	/** For tests. */
	static Map<String, String> names() {
		return NAMES;
	}
}
