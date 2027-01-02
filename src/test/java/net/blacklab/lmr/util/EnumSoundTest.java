package net.blacklab.lmr.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

/** REG-065 */
class EnumSoundTest {

	@Test
	void greetingsAreNotLeftToChance() {
		assertFalse(EnumSound.goodmorning.isChatter());
		assertFalse(EnumSound.goodnight.isChatter());
		assertFalse(EnumSound.welcomeBack.isChatter());
	}

	@Test
	void everyLivingSoundIsChatterAndNothingElse() {
		for (EnumSound sound : EnumSound.values()) {
			assertEquals(sound.name().startsWith("living_"), sound.isChatter(), sound.name());
		}
	}

	/** A sound whose number ends with 0 is the one that the others of its group may copy. */
	@Test
	void welcomeBackTakesNoLineOfAnother() {
		assertEquals(EnumSound.welcomeBack, EnumSound.getEnumSound(EnumSound.welcomeBack.index & 0xff0));
		assertTrue(EnumSound.welcomeBack.DefaultValue.isEmpty());
	}
}
