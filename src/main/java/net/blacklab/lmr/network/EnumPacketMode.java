package net.blacklab.lmr.network;

/** Every message of the mod. The server ignores a message that is not meant for it, and the client likewise. */
public enum EnumPacketMode {

	/** The player changed one entry of his friend/foe list. Value, name. */
	SERVER_CHANGE_IFF		(0x00, false,  true, false),
	/** The player's screen asks for one entry of his friend/foe list. Name. */
	SERVER_REQUEST_IFF		(0x01, false,  true, false),
	/** The player closed his friend/foe list. */
	SERVER_SAVE_IFF			(0x02, false,  true, false),
	/** Answer to SERVER_REQUEST_IFF. Value, name. */
	CLIENT_RESPOND_IFF		(0x03, false, false,  true),

	/** She died. */
	CLIENT_ONDEATH			(0x12,  true, false,  true),

	/** She swings an arm. Arm, sound, forced or not. */
	CLIENT_SWINGARM			(0x21,  true, false,  true),
	/** She says something. Sound, forced or not. */
	CLIENT_PLAY_SOUND		(0x22,  true, false,  true),
	/** Her model (0), the model of her armour (1) or of one piece of it (2 feet, 3 legs, 4 chest, 5 head). Which, name. */
	SYNC_MODEL				(0x23,  true,  true,  true),
	/** Which layers of her armour are drawn. */
	SYNC_ARMORFLAG			(0x24,  true,  true,  true),
	/** Her experience boost. */
	SYNC_EXPBOOST			(0x25,  true,  true,  true),
	/** The owner wants to give her this colour and pays with a dye. */
	SERVER_DECREMENT_DYE	(0x26,  true,  true, false),

	/** The voice her owner chose. Its id. */
	SYNC_VOICE				(0x27,  true,  true,  true),

	/** The owner sets her free or calls her back. */
	SERVER_CHAMGE_FREEDOM	(0x30,  true,  true, false);

	public final byte modeByte;
	/** It is about one maid. If it goes to the server, only her owner may send it. */
	public final boolean withEntity;
	public final boolean toServer;
	public final boolean toClient;

	private EnumPacketMode(int pByte, boolean withEntity, boolean toServer, boolean toClient) {
		modeByte = (byte) pByte;
		this.withEntity = withEntity;
		this.toServer = toServer;
		this.toClient = toClient;
	}

	public static EnumPacketMode getEnumPacketMode(byte pByte) {
		for (EnumPacketMode sMode : values()) {
			if (sMode.modeByte == pByte) {
				return sMode;
			}
		}
		return null;
	}

}
