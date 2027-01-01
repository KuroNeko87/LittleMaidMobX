package net.blacklab.lmr.rules;

import java.util.Arrays;
import java.util.Locale;

import net.blacklab.lmr.util.SettingsFile;

/** A preset and what was chosen otherwise. Never changed after it was made, so that every thread may read it. */
public final class Choices {

	public static final String PRESET = "Preset";
	private static final String AS_PRESET = "preset";

	public final Preset preset;
	/** Null: as the preset says. */
	private final Boolean[] own;

	private Choices(Preset preset, Boolean[] own) {
		this.preset = preset;
		this.own = own;
	}

	public Choices(Preset preset) {
		this(preset, new Boolean[Rule.values().length]);
	}

	public boolean isOn(Rule rule) {
		Boolean choice = own[rule.ordinal()];
		return choice != null ? choice : rule.in(preset);
	}

	/** Null if it follows the preset. */
	public Boolean own(Rule rule) {
		return own[rule.ordinal()];
	}

	public Choices with(Preset other) {
		return new Choices(other, own);
	}

	public Choices with(Rule rule, Boolean choice) {
		Boolean[] changed = own.clone();
		changed[rule.ordinal()] = choice;
		return new Choices(preset, changed);
	}

	/** One bit for each rule. */
	public int bits() {
		int bits = 0;
		for (Rule rule : Rule.values()) {
			if (isOn(rule)) {
				bits |= 1 << rule.ordinal();
			}
		}
		return bits;
	}

	// ------------------------------------------------------------------ words

	/** @return null for "preset"
	 * @throws IllegalArgumentException if it is none of these words */
	public static Boolean parse(String word) {
		switch (word.trim().toLowerCase(Locale.ROOT)) {
		case AS_PRESET:
			return null;
		case "on":
		case "true":
			return true;
		case "off":
		case "false":
			return false;
		default:
			throw new IllegalArgumentException(word);
		}
	}

	public static String word(Boolean choice) {
		return choice == null ? AS_PRESET : choice ? "on" : "off";
	}

	static Choices read(SettingsFile file) {
		file.setComment(PRESET, "Classic: as 8.0.1.66. Enhanced: more comfort. Worlds are the same with both. Each setting that follows the preset can also be \"on\" or \"off\".");
		Preset preset = Preset.byKey(file.getText(PRESET, Preset.CLASSIC.key));
		if (preset == null) {
			preset = Preset.CLASSIC;
			file.complain(PRESET, preset.key);
		}
		Choices choices = new Choices(preset);
		for (Rule rule : Rule.values()) {
			file.setComment(rule.key, rule.comment + " Classic: " + word(rule.in(Preset.CLASSIC)) + ", Enhanced: " + word(rule.in(Preset.ENHANCED)) + ".");
			try {
				choices = choices.with(rule, parse(file.getText(rule.key, AS_PRESET)));
			} catch (IllegalArgumentException e) {
				file.complain(rule.key, AS_PRESET);
			}
		}
		return choices;
	}

	void write(SettingsFile file) {
		file.set(PRESET, preset.key);
		for (Rule rule : Rule.values()) {
			file.set(rule.key, word(own(rule)));
		}
	}

	@Override
	public boolean equals(Object other) {
		return other instanceof Choices && ((Choices) other).preset == preset && Arrays.equals(((Choices) other).own, own);
	}

	@Override
	public int hashCode() {
		return Arrays.hashCode(own) * 31 + preset.hashCode();
	}
}
