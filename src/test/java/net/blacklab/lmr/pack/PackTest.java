package net.blacklab.lmr.pack;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.OutputStream;
import java.nio.ByteBuffer;
import java.nio.charset.Charset;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.InvalidPathException;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.ZipEntry;
import java.util.zip.ZipOutputStream;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.ClassWriter;
import org.objectweb.asm.Handle;
import org.objectweb.asm.MethodVisitor;
import org.objectweb.asm.Opcodes;

import net.blacklab.lmr.pack.PackFile.Origin;
import net.blacklab.lmr.pack.PackTrust.Choice;

/** PACK-001, 003 and 004: what does not need the game. */
class PackTest {

	private static final String LOOK = "mob/littleMaid/Foo_SR2/mob_littleMaid_0C.PNG";

	@TempDir
	Path folder;

	private final List<PackFile> opened = new ArrayList<>();

	/** Windows cannot delete or replace a file that is still open. Linux can, so there it is checked here. */
	@AfterEach
	void nothingStaysOpen() throws IOException {
		opened.forEach(PackFile::close);
		Path handles = Paths.get("/proc/self/fd");
		if (Files.isDirectory(handles)) {
			try (Stream<Path> all = Files.list(handles)) {
				for (Path handle : all.collect(Collectors.toList())) {
					if (Files.isSymbolicLink(handle)) {
						Path file = Files.readSymbolicLink(handle);
						assertFalse(file.startsWith(folder.toRealPath()), "still open: " + file);
					}
				}
			}
		}
	}

	private PackFile open(Path file) throws IOException {
		PackFile pack = PackFile.open(file, Origin.PACK);
		opened.add(pack);
		return pack;
	}

	private Path zip(String name, Charset charset, Object... content) throws IOException {
		Path file = folder.resolve(name);
		try (OutputStream out = Files.newOutputStream(file); ZipOutputStream zip = new ZipOutputStream(out, charset)) {
			for (int i = 0; i < content.length; i += 2) {
				zip.putNextEntry(new ZipEntry((String) content[i]));
				zip.write(content[i + 1] instanceof byte[] ? (byte[]) content[i + 1] : ((String) content[i + 1]).getBytes(StandardCharsets.UTF_8));
			}
		}
		return file;
	}

	private PackFile pack(Object... content) throws IOException {
		return open(zip("a" + opened.size() + ".zip", StandardCharsets.UTF_8, content));
	}

	@Test
	void folderForPacksIsMadeOnceAndThenLeftAlone() throws IOException {
		Path packs = folder.resolve("LittleMaidPacks");
		PackLibrary.createFolder(folder);
		Path note = packs.resolve("Put skins, models and voice packs here.txt");
		assertEquals(0, Files.size(note));
		Files.delete(note);
		PackLibrary.createFolder(folder);
		assertFalse(Files.exists(note));
	}

	@Test
	void capitalsDoNotMatterButAreKept() throws IOException {
		PackFile pack = pack(LOOK, "picture", "readme.txt", "x", "textures/other.png", "x");
		assertEquals(Arrays.asList(LOOK), pack.pictures());
		assertEquals(LOOK, pack.find("mob/littlemaid/foo_sr2/mob_littlemaid_0c.png"));
		assertEquals("mob/littlemaid/foo_sr2/mob_littlemaid_0c.png", PackLibrary.location(LOOK));
		assertEquals("textures/entity/littlemaid/a/b_1.png", PackLibrary.location("assets/minecraft/textures/entity/littleMaid/A/b_1.png"));
		assertTrue(pack.isUseful());
		assertFalse(pack.hasCode());
	}

	@Test
	void smallLettersDoNotDependOnTheLanguage() {
		Locale before = Locale.getDefault();
		try {
			Locale.setDefault(Locale.forLanguageTag("tr"));
			assertEquals("littlemaid", PackFile.small("LITTLEMAID"));
		} finally {
			Locale.setDefault(before);
		}
	}

	@Test
	void archivesWithJapaneseNamesCanBeRead() throws IOException {
		Path file = zip("j.zip", Charset.forName("windows-31j"), "必ず見てください.txt", "x", LOOK, "picture");
		PackFile pack = open(file);
		assertArrayEquals("picture".getBytes(StandardCharsets.UTF_8), pack.read(LOOK, 100));
	}

	@Test
	void forbiddenPathsAndDoubleNamesAreReported() throws IOException {
		PackFile pack = pack("../mob/littleMaid/A_SR2/a_1.png", "x", "/mob/littleMaid/A_SR2/a_1.png", "x", "C:/mob/littleMaid/a_1.png", "x",
				LOOK, "first", LOOK.toLowerCase(Locale.ROOT), "second");
		assertEquals(Arrays.asList(LOOK), pack.pictures());
		assertEquals(4, pack.problems().size());
	}

	@Test
	void damagedAndHugeFilesAreRefused() throws IOException {
		Path broken = Files.write(folder.resolve("broken.zip"), ("this is no archive").getBytes(StandardCharsets.UTF_8));
		assertThrows(IOException.class, () -> PackFile.open(broken, Origin.PACK));

		PackFile pack = pack(LOOK, new byte[5000]);
		assertThrows(IOException.class, () -> pack.read(LOOK, 4999));
		assertEquals(5000, pack.read(LOOK, 5000).length);

		// A small file that says it is 60000 pixels wide.
		byte[] wide = ByteBuffer.allocate(32).putInt(0, 0x89504E47).putInt(16, 60000).putInt(20, 1).array();
		PackFile bomb = open(zip("b.zip", StandardCharsets.UTF_8, LOOK, wide));
		assertThrows(IOException.class, () -> bomb.openPicture(LOOK));
		assertThrows(IOException.class, () -> pack.openPicture(LOOK), "not a picture");
		assertEquals(1, pack.problems().size());
	}

	@Test
	void anUnpackedFolderIsAPackToo() throws IOException {
		Path file = folder.resolve("unpacked").resolve(LOOK);
		Files.createDirectories(file.getParent());
		Files.write(file, ("picture").getBytes(StandardCharsets.UTF_8));
		PackFile pack = open(folder.resolve("unpacked"));
		assertEquals(Arrays.asList(LOOK), pack.pictures());
		String before = pack.hash();
		Files.write(file, ("changed").getBytes(StandardCharsets.UTF_8));
		assertFalse(before.equals(open(folder.resolve("unpacked")).hash()));
	}

	@Test
	void modelsNeedApprovalAndAChangedFileAsksAgain() throws IOException {
		PackFile pack = pack("MMM_ModelLittleMaid_Foo.class", "one", LOOK, "picture");
		PackTrust trust = new PackTrust(folder.resolve("config"));
		trust.load();
		assertEquals(Choice.ASK, trust.of(pack));
		trust.set(pack, Choice.ALLOW);
		trust.save();

		PackTrust next = new PackTrust(folder.resolve("config"));
		next.load();
		assertEquals(Choice.ALLOW, next.of(pack));
		assertEquals(Choice.ASK, next.of(open(zip("a2.zip", StandardCharsets.UTF_8, "MMM_ModelLittleMaid_Foo.class", "two"))));
		assertEquals(Choice.ALLOW, next.of(pack(LOOK, "picture")), "pictures need no approval");

		next.set(pack, Choice.PICTURES);
		assertEquals(Choice.PICTURES, next.of(pack));
	}

	@Test
	void aDamagedListAllowsNothing() throws IOException {
		PackFile pack = pack("MMM_ModelLittleMaid_Foo.class", "one");
		Path config = Files.createDirectories(folder.resolve("config"));
		for (String content : Arrays.asList("{", "[]", "{\"" + pack.hash() + "\":{\"choice\":\"YES\",\"name\":\"a\"}}", "")) {
			Files.write(config.resolve("pack-trust.json"), (content).getBytes(StandardCharsets.UTF_8));
			PackTrust trust = new PackTrust(config);
			assertThrows(IOException.class, trust::load, content);
			assertEquals(Choice.ASK, trust.of(pack));
		}
	}

	@Test
	void aRecommendationIsNoApproval() throws IOException {
		PackFile pack = pack("MMM_ModelLittleMaid_Foo.class", "one");
		Path config = Files.createDirectories(folder.resolve("config"));
		Files.write(config.resolve("recommended-packs.json"), ("[\"" + pack.hash() + "\"]").getBytes(StandardCharsets.UTF_8));
		PackTrust trust = new PackTrust(config);
		trust.load();
		assertTrue(trust.isRecommended(pack));
		assertEquals(Choice.ASK, trust.of(pack));
	}

	@Test
	void classesOfOtherModsAreNotTakenForJobs() throws IOException {
		assertFalse(pack("foo/EntityModelLoader.class", "x").hasCode());
		assertTrue(pack("foo/EntityMode_Baker.class", "x").hasCode());
		assertEquals(Arrays.asList("a/ModelMulti_B.class"), pack("a/ModelMulti_B.class", "x", "a/ModelMulti_B$1.class", "x").modelClasses());
	}

	@Test
	void oldNamesAreReplacedAsAWhole() {
		ClassWriter out = new ClassWriter(0);
		out.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, "MMM_ModelLittleMaid_Foo", null, "MMM_ModelLittleMaidBase", null);
		out.visitField(Opcodes.ACC_PUBLIC, "part", "LMMM_ModelRenderer;", null, null);
		out.visitField(Opcodes.ACC_PUBLIC, "own", "LMMM_ModelRendererOfMine;", null, null);
		MethodVisitor method = out.visitMethod(Opcodes.ACC_PUBLIC, "test", "(LMMM_IModelCaps;)V", null, null);
		method.visitCode();
		method.visitTypeInsn(Opcodes.NEW, "mmmlibx/lib/multiModel/model/mc162/ModelRenderer");
		method.visitInsn(Opcodes.POP);
		method.visitInsn(Opcodes.RETURN);
		method.visitMaxs(1, 2);
		method.visitEnd();
		out.visitEnd();
		String text = new String(PackClassLoader.rename(out.toByteArray()), StandardCharsets.ISO_8859_1);
		ClassReader result = new ClassReader(PackClassLoader.rename(out.toByteArray()));
		assertEquals("MMM_ModelLittleMaid_Foo", result.getClassName());
		assertEquals("net/blacklab/lmr/entity/maidmodel/ModelLittleMaidBase", result.getSuperName());
		assertTrue(text.contains("LMMM_ModelRendererOfMine;"));
		assertFalse(text.contains("LMMM_ModelRenderer;"));
		assertFalse(text.contains("mmmlibx"));
	}

	/** A model of 1.6.4 that asks for the cosine and for a cross product by the short names of that time. */
	@Test
	void shortNamesOfOldGamesLeadToTheirFunctionsToday() throws Exception {
		ClassWriter out = new ClassWriter(0);
		out.visit(Opcodes.V1_6, Opcodes.ACC_PUBLIC, "OldModel", null, "java/lang/Object", null);
		MethodVisitor method = out.visitMethod(Opcodes.ACC_PUBLIC | Opcodes.ACC_STATIC, "test", "()D", null, null);
		method.visitCode();
		for (double[] vector : new double[][] {{2, 0, 0}, {0, 3, 0}}) {
			for (double value : vector) {
				method.visitLdcInsn(value);
			}
			method.visitMethodInsn(Opcodes.INVOKESTATIC, "atc", "a", "(DDD)Latc;", false);
		}
		method.visitMethodInsn(Opcodes.INVOKEVIRTUAL, "atc", "c", "(Latc;)Latc;", false);
		method.visitFieldInsn(Opcodes.GETFIELD, "atc", "e", "D");
		method.visitInsn(Opcodes.FCONST_0);
		method.visitMethodInsn(Opcodes.INVOKESTATIC, "ls", "b", "(F)F", false);
		method.visitInsn(Opcodes.F2D);
		method.visitInsn(Opcodes.DADD);
		method.visitInsn(Opcodes.DRETURN);
		method.visitMaxs(8, 0);
		method.visitEnd();
		out.visitEnd();
		byte[] code = PackClassLoader.rename(out.toByteArray());
		Class<?> model = new ClassLoader(getClass().getClassLoader()) {
			Class<?> define() {
				return defineClass("OldModel", code, 0, code.length);
			}
		}.define();
		assertEquals(7D, model.getMethod("test").invoke(null));
	}

	/** Java 17 joins texts through the system and lets classes that belong together use each other's private parts. */
	@Test
	void packsMadeWithANewerJavaRun() throws Exception {
		ClassWriter out = new ClassWriter(0);
		out.visit(Opcodes.V1_8, Opcodes.ACC_PUBLIC | Opcodes.ACC_SUPER, "Newer", null, "java/lang/Object", null);
		out.visitInnerClass("Newer$Part", "Newer", "Part", Opcodes.ACC_STATIC);
		MethodVisitor text = out.visitMethod(Opcodes.ACC_PRIVATE | Opcodes.ACC_STATIC, "text", "(ILjava/lang/String;)Ljava/lang/String;", null, null);
		text.visitCode();
		text.visitVarInsn(Opcodes.ILOAD, 0);
		text.visitVarInsn(Opcodes.ALOAD, 1);
		text.visitInvokeDynamicInsn("makeConcatWithConstants", "(ILjava/lang/String;)Ljava/lang/String;",
				new Handle(Opcodes.H_INVOKESTATIC, "java/lang/invoke/StringConcatFactory", "makeConcatWithConstants",
						"(Ljava/lang/invoke/MethodHandles$Lookup;Ljava/lang/String;Ljava/lang/invoke/MethodType;Ljava/lang/String;[Ljava/lang/Object;)Ljava/lang/invoke/CallSite;"),
				"\u0001 maids, \u0002: \u0001", "named");
		text.visitInsn(Opcodes.ARETURN);
		text.visitMaxs(2, 2);
		text.visitEnd();
		out.visitEnd();
		byte[] code = out.toByteArray();
		code[7] = 61;
		byte[] now = PackClassLoader.rename(code);
		Class<?> type = new ClassLoader(getClass().getClassLoader()) {
			Class<?> define() {
				return defineClass("Newer", now, 0, now.length);
			}
		}.define();
		java.lang.reflect.Method method = type.getDeclaredMethod("text", int.class, String.class);
		assertFalse(java.lang.reflect.Modifier.isPrivate(method.getModifiers()));
		method.setAccessible(true);
		assertEquals("3 maids, named: null", method.invoke(null, 3, null));
		assertEquals(61, code[7], "the pack itself stays as it is");
	}

	@Test
	void classesInAPackAreRecognisedByTheirAddress() throws IOException {
		for (String name : Arrays.asList("plain.zip", "with space #1 100%.zip", "\u30E1\u30A4\u30C9.zip")) {
			Path file;
			try {
				file = folder.resolve(name);
			} catch (InvalidPathException e) {
				// This computer cannot have a file with that name.
				continue;
			}
			PackFile pack = open(zip(name, StandardCharsets.UTF_8, "Foo.class", "x"));
			assertTrue(pack.contains("jar:" + file.toFile().toURI() + "!/Foo.class"), name);
			assertTrue(pack.contains("jar:" + file.toUri() + "!/Foo.class"), name);
			assertTrue(pack.contains("jar:file:" + file.toString().replace('\\', '/') + "!/Foo.class"), name + " not encoded");
			assertTrue(pack.contains("jar:" + folder.toUri() + "x/../" + file.toFile().toURI().toString().replaceFirst(".*/", "") + "!/Foo.class"), name + " by a detour");
			assertFalse(pack.contains("jar:" + folder.resolve("other.zip").toUri() + "!/Foo.class"));
			assertFalse(pack.contains("jrt:/java.base/java/lang/Object.class"));
		}
	}

	@Test
	void everyNewNameExists() {
		for (String name : PackClassLoader.names().classes.values()) {
			assertNotNull(getClass().getResource("/" + name + ".class"), name);
		}
		for (String function : PackClassLoader.names().calls.values()) {
			assertNotNull(PackClassLoader.descriptor(function), function);
		}
		assertTrue(PackClassLoader.isShortName("bfj"));
		assertFalse(PackClassLoader.isShortName("Foo"));
	}
}
