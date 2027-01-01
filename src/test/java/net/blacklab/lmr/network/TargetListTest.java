package net.blacklab.lmr.network;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import org.junit.jupiter.api.Test;

import net.blacklab.lmr.network.TargetList.Entry;

class TargetListTest {

	@Test
	void aLongListArrivesCompleteInSmallParts() {
		List<Entry> sent = new ArrayList<>();
		for (int i = 0; i < 500; i++) {
			sent.add(new Entry("somemod.Creature" + i + ":Others", i % 3, TargetList.AS_DEFAULT));
		}
		sent.add(new Entry("狼", 26, 0));
		List<Entry> read = new ArrayList<>();
		for (byte[] part : TargetList.write(sent)) {
			assertTrue(part.length < LMRMessage.MAX_SIZE);
			read.addAll(TargetList.read(part));
		}
		assertEquals(sent, read);
	}

	@Test
	void aBrokenMessageEndsWhereItIsBroken() {
		byte[] part = TargetList.write(Arrays.asList(new Entry("Cow", 2, 1), new Entry("Pig", 0, 1))).get(0);
		assertEquals(1, TargetList.read(Arrays.copyOf(part, part.length - 1)).size());
		assertEquals(0, TargetList.read(new byte[] {0, 0, (byte) 0xff, (byte) 0xff, 1}).size());
		assertEquals(0, TargetList.read(new byte[] {0, 0, 0x7f, (byte) 0xff}).size());
	}
}
