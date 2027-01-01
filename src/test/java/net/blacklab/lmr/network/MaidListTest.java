package net.blacklab.lmr.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import net.blacklab.lmr.registry.MaidState;
import net.minecraft.util.math.BlockPos;

class MaidListTest {

	private static MaidList.Entry maid(String name, String look) {
		return new MaidList.Entry(UUID.randomUUID(), name, MaidState.NOT_FOUND, look, "somemod:cat", 15, "Farmer", 2, true, false, 17.5F, 20F, -1, "the_nether",
				new BlockPos(-3000, 70, 12345), 7200, true);
	}

	@Test
	void manyMaidsArriveCompleteInSmallParts() {
		List<MaidList.Entry> sent = new ArrayList<>();
		for (int i = 0; i < 300; i++) {
			sent.add(maid("メイド " + i, "SomePack_Model" + i));
		}
		List<byte[]> parts = MaidList.write(sent, true, true);
		List<MaidList.Entry> read = new ArrayList<>();
		for (int i = 0; i < parts.size(); i++) {
			byte[] part = parts.get(i);
			assertTrue(part.length < LMRMessage.MAX_SIZE, "part of " + part.length);
			assertEquals(i == 0, (part[0] & MaidList.FIRST) != 0);
			assertEquals(i == parts.size() - 1, (part[0] & MaidList.LAST) != 0);
			assertTrue((part[0] & MaidList.MAY_CALL) != 0);
			read.addAll(MaidList.read(part));
		}
		assertEquals(sent, read);
	}

	@Test
	void anEmptyListIsAlsoAnAnswer() {
		List<byte[]> parts = MaidList.write(Collections.emptyList(), false, false);
		assertEquals(1, parts.size());
		assertEquals(MaidList.FIRST | MaidList.LAST, parts.get(0)[0]);
		assertTrue(MaidList.read(parts.get(0)).isEmpty());
	}

	@Test
	void veryLongNamesStillFit() {
		char[] name = new char[2000];
		Arrays.fill(name, '狼');
		for (byte[] part : MaidList.write(Arrays.asList(maid(new String(name), new String(name)), maid("Mei", "default_Orign")), true, false)) {
			assertTrue(part.length < LMRMessage.MAX_SIZE, "part of " + part.length);
		}
	}

	@Test
	void aBrokenPartEndsWhereItIsBroken() {
		byte[] part = MaidList.write(Arrays.asList(maid("a", "b"), maid("c", "d")), true, true).get(0);
		assertEquals(1, MaidList.read(Arrays.copyOf(part, part.length - 3)).size());
	}
}
