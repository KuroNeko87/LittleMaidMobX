package net.blacklab.lmr.registry;

/** What the registry knows about a maid. Only {@link #DEAD} means that she died. */
public enum MaidState {
	/** In the world now. */
	LOADED,
	/** Saved with her chunk. */
	UNLOADED,
	/** Between death and revival. */
	REVIVING,
	/** Her death was seen. */
	DEAD,
	/** Her contract ended. */
	RELEASED,
	/** Taken out of the world without dying, for example picked up by another mod. */
	REMOVED,
	/** Her chunk was loaded, but she was not in it. */
	NOT_FOUND,
	/** In a contract that goes to another owner. See ItemMaidContract. */
	IN_CONTRACT;

	static MaidState byName(String name) {
		for (MaidState state : values()) {
			if (state.name().equals(name)) {
				return state;
			}
		}
		return UNLOADED;
	}
}
