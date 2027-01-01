package net.blacklab.lmr.release;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;
import org.objectweb.asm.ClassReader;
import org.objectweb.asm.tree.AbstractInsnNode;
import org.objectweb.asm.tree.AnnotationNode;
import org.objectweb.asm.tree.ClassNode;
import org.objectweb.asm.tree.FieldInsnNode;
import org.objectweb.asm.tree.MethodInsnNode;
import org.objectweb.asm.tree.MethodNode;

/**
 * REG-009 and REG-011: code that a dedicated server runs must not use methods or fields that exist in the client only.
 * It cannot see calls that go through the superclass of a client class; those need a real server.
 */
class ServerSafetyTest {

	private static final Path CLASSES = Path.of(System.getProperty("lmmx.classes"));

	/** Drawing code. Servers load the model classes too, but never call these methods. */
	private static final List<String> CLIENT_CODE = List.of(
			"net/blacklab/lmr/client/", "net/blacklab/lmr/network/ProxyClient", "net/blacklab/lmr/entity/renderfactory/",
			"net/blacklab/lmr/entity/maidmodel/", "net/blacklab/lmr/pack/old/", "net/blacklab/lmr/util/helper/RendererHelper");

	private final Map<String, ClassNode> game = new HashMap<>();

	@Test
	void commonCodeUsesNothingThatExistsInTheClientOnly() throws IOException {
		Set<String> found = new TreeSet<>();
		for (Path file : ReleaseContentTest.files(CLASSES, ".class")) {
			ClassNode node = new ClassNode();
			new ClassReader(Files.readAllBytes(file)).accept(node, ClassReader.SKIP_DEBUG);
			if (CLIENT_CODE.stream().anyMatch(node.name::startsWith)) {
				continue;
			}
			for (MethodNode method : node.methods) {
				if (clientOnly(method.visibleAnnotations)) {
					continue;
				}
				for (AbstractInsnNode instruction : method.instructions) {
					String use = null;
					if (instruction instanceof MethodInsnNode call && isClientOnly(call.owner, call.name + call.desc)) {
						use = call.owner + "." + call.name;
					} else if (instruction instanceof FieldInsnNode field && isClientOnly(field.owner, field.name)) {
						use = field.owner + "." + field.name;
					}
					if (use != null) {
						found.add(node.name + "." + method.name + " uses " + use);
					}
				}
			}
		}
		assertEquals(Set.of(), found);
	}

	private boolean isClientOnly(String owner, String member) throws IOException {
		for (String name = owner; name != null; ) {
			ClassNode node = load(name);
			if (node == null) {
				return false;
			}
			if (clientOnly(node.visibleAnnotations)) {
				return true;
			}
			for (MethodNode method : node.methods) {
				if (member.equals(method.name + method.desc)) {
					return clientOnly(method.visibleAnnotations);
				}
			}
			for (var field : node.fields) {
				if (member.equals(field.name)) {
					return clientOnly(field.visibleAnnotations);
				}
			}
			name = node.superName;
		}
		return false;
	}

	private ClassNode load(String name) throws IOException {
		if (!name.startsWith("net/minecraft") && !name.startsWith("net/blacklab")) {
			return null;
		}
		if (!game.containsKey(name)) {
			try (InputStream in = getClass().getClassLoader().getResourceAsStream(name + ".class")) {
				ClassNode node = null;
				if (in != null) {
					node = new ClassNode();
					new ClassReader(in.readAllBytes()).accept(node, ClassReader.SKIP_CODE);
				}
				game.put(name, node);
			}
		}
		return game.get(name);
	}

	private static boolean clientOnly(List<AnnotationNode> annotations) {
		if (annotations != null) {
			for (AnnotationNode annotation : annotations) {
				if (annotation.desc.equals("Lnet/minecraftforge/fml/relauncher/SideOnly;")
						&& ((String[]) annotation.values.get(1))[1].equals("CLIENT")) {
					return true;
				}
			}
		}
		return false;
	}
}
