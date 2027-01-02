package net.blacklab.lmr.network;

/** Every message of the mod. The server ignores a message that is not meant for it, and the client likewise. */
public enum EnumPacketMode {

	/** The player changed for whom his maids are dangerous. See TargetList. */
	SERVER_CHANGE_TARGETS	(0x00, false,  true, false),
	/** The player's screen asks for his list. */
	SERVER_REQUEST_TARGETS	(0x01, false,  true, false),
	/** The player's Maid Manager asks for his maids. */
	SERVER_REQUEST_MAIDS	(0x02, false,  true, false),
	/** A part of his list. See TargetList. */
	CLIENT_TARGETS			(0x03, false, false,  true),
	/** A part of the list of his maids. See MaidList. */
	CLIENT_MAIDS			(0x04, false, false,  true),
	/** What he wants from one of his maids or from all. Action, UUID of the maid. See MaidList. */
	SERVER_MAID_ACTION		(0x05, false,  true, false),

	/** Which rules are in force. One bit each, see Rules. */
	CLIENT_RULES			(0x06, false, false,  true),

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

	/** Her slots that are closed to storing. One bit each, as an int. */
	SYNC_PROTECTED			(0x28,  true,  true,  true),

	/** The creature she looks like. Its id, or nothing. */
	SYNC_CREATURE			(0x29,  true,  true,  true),

	/** The owner wants her to follow him (0), to be free (1) or to follow redstone (2). */
	SERVER_CHAMGE_FREEDOM	(0x30,  true,  true, false),
	/** The owner wants her calm (0) or aggressive (1). */
	SERVER_AGGRESSIVE		(0x31,  true,  true, false),
	/** An action of another mod. Its name. */
	SERVER_ADDON			(0x32,  true,  true, false),
	/** The owner wants a contract for her, to give her away. */
	SERVER_CONTRACT			(0x33,  true,  true, false);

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
