package net.blacklab.lmr.rules;

/** A set of answers for all {@link Rule}s. Worlds are the same with both. */
public enum Preset {

	/** As 8.0.1.66. */
	CLASSIC("Classic"),
	ENHANCED("Enhanced");

	public final String key;

	Preset(String key) {
		this.key = key;
	}

	/** Null if there is none of this name. */
	public static Preset byKey(String key) {
		for (Preset preset : values()) {
			if (preset.key.equalsIgnoreCase(key.trim())) {
				return preset;
			}
		}
		return null;
	}
}
