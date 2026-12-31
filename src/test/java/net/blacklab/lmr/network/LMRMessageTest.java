package net.blacklab.lmr.network;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import java.util.Set;

import org.junit.jupiter.api.Test;

import io.netty.buffer.ByteBuf;
import io.netty.buffer.Unpooled;

/** The server must be able to read every honest message and must survive every other. */
class LMRMessageTest {

	private static LMRMessage read(ByteBuf buf) {
		LMRMessage message = new LMRMessage();
		message.fromBytes(buf);
		assertEquals(0, buf.readableBytes(), "Forge disconnects a player whose message is not read to the end");
		return message;
	}

	@Test
	void aMessageArrivesUnchanged() {
		byte[] data = {0x23, 0, 0, 1, 2, 0, 'a'};
		for (ByteBuf buf : new ByteBuf[] {Unpooled.buffer(), Unpooled.directBuffer()}) {
			new LMRMessage(2, data).toBytes(buf);
			LMRMessage read = read(buf);
			assertEquals(2, read.ch);
			assertArrayEquals(data, read.data);
		}
	}

	@Test
	void anEmptyMessageHasNoData() {
		assertNull(read(Unpooled.buffer()).data);
		assertNull(read(Unpooled.wrappedBuffer(new byte[] {2})).data);
	}

	@Test
	void aMessageThatIsTooLongIsNotKept() {
		assertNull(read(Unpooled.wrappedBuffer(new byte[LMRMessage.MAX_SIZE + 2])).data);
	}

	@Test
	void everyMessageHasItsOwnNumberAndADirection() {
		Set<Byte> numbers = new HashSet<>();
		for (EnumPacketMode mode : EnumPacketMode.values()) {
			assertTrue(numbers.add(mode.modeByte), mode + " has the number of another message");
			assertTrue(mode.toServer || mode.toClient, mode + " goes nowhere");
			assertEquals(mode, EnumPacketMode.getEnumPacketMode(mode.modeByte));
		}
	}

	@Test
	void theServerDoesNotAcceptItsOwnAnswers() {
		assertFalse(EnumPacketMode.CLIENT_RESPOND_IFF.toServer);
		assertFalse(EnumPacketMode.CLIENT_ONDEATH.toServer);
	}
}
