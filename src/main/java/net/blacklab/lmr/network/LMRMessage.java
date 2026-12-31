package net.blacklab.lmr.network;

import io.netty.buffer.ByteBuf;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;

/** The envelope of every message. The first byte of the data is an {@link EnumPacketMode}. */
public class LMRMessage implements IMessage {

	/** The longest real message is the name of a model. */
	public static final int MAX_SIZE = 1024;

	public byte ch;
	/** Null if the message is empty or too long. Then it is ignored. */
	public byte[] data;

	public LMRMessage() {}

	public LMRMessage(int ch, byte[] sendData) {
		this.ch = (byte) ch;
		this.data = sendData;
	}

	@Override
	public void fromBytes(ByteBuf buf) {
		int size = buf.readableBytes() - 1;
		if (size < 1 || size > MAX_SIZE) {
			buf.skipBytes(buf.readableBytes());
			return;
		}
		// Not buf.array(): on a server the buffer usually has none.
		ch = buf.readByte();
		data = new byte[size];
		buf.readBytes(data);
	}

	@Override
	public void toBytes(ByteBuf buf) {
		buf.writeByte(ch);
		buf.writeBytes(data);
	}
}
