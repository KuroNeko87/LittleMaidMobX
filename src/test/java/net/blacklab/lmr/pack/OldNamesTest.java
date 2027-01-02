package net.blacklab.lmr.pack;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import org.junit.jupiter.api.Test;

class OldNamesTest {

	/** LMMX-093: the loader of LittleMaidReBirth was called lmml at first, and packs exist for both names. */
	@Test
	void bothNamesOfTheReBirthLoaderLeadToTheSameClasses() throws Exception {
		Set<String> first = new TreeSet<String>();
		Set<String> later = new TreeSet<String>();
		try (InputStream in = getClass().getResourceAsStream("/assets/lmreengaged/packs/old-names.txt");
				BufferedReader r = new BufferedReader(new InputStreamReader(in, StandardCharsets.UTF_8))) {
			String line;
			while ((line = r.readLine()) != null) {
				if (line.startsWith("net/sistr/lmml/")) {
					first.add(line.substring("net/sistr/lmml/".length()));
				} else if (line.startsWith("net/sistr/littlemaidmodelloader/")) {
					later.add(line.substring("net/sistr/littlemaidmodelloader/".length()));
				}
			}
		}
		assertTrue(first.size() > 20);
		assertEquals(later, first);
	}

	/** LMMX-096: most packs for 1.12.2 since 2020 are made for the loader of Firis. */
	@Test
	void everyNameOfFirissLoaderLeadsToAClassWeHave() {
		int count = 0;
		for (Map.Entry<String, String> name : PackClassLoader.names().classes.entrySet()) {
			if (name.getKey().startsWith("firis/lmmm/")) {
				count++;
				assertNotNull(getClass().getResource("/" + name.getValue() + ".class"), name.getKey());
			}
		}
		assertEquals(16, count);
	}

	/** LMMX-099: a wrong line would only be noticed when a model is drawn. */
	@Test
	void everyNameOf125LeadsToSomethingWeHave() throws Exception {
		OldNames old = PackClassLoader.names125();
		for (String function : old.calls.values()) {
			assertNotNull(PackClassLoader.descriptor(function));
		}
		for (Map.Entry<String, String> member : old.members.entrySet()) {
			String owner = old.classes.get(member.getKey().split(" ")[0]);
			assertNotNull(owner, member.getKey());
			if (owner.startsWith("net/blacklab/")) {
				boolean found = false;
				for (Class<?> c = Class.forName(owner.replace('/', '.'), false, getClass().getClassLoader()); c != null && !found; c = c.getSuperclass()) {
					try (InputStream in = getClass().getResourceAsStream("/" + c.getName().replace('.', '/') + ".class")) {
						if (in == null) {
							break;
						}
						org.objectweb.asm.tree.ClassNode node = new org.objectweb.asm.tree.ClassNode();
						new org.objectweb.asm.ClassReader(in).accept(node, 0);
						found = node.fields.stream().anyMatch(f -> f.name.equals(member.getValue()))
								|| node.methods.stream().anyMatch(m -> m.name.equals(member.getValue()));
					}
				}
				assertTrue(found, member.toString());
			}
		}
	}
}
