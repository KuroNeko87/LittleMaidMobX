package net.blacklab.lmr.util;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class SearchTextTest {

	@Test
	void findsWordsInAnyOrderAndAnyText() {
		SearchText words = new SearchText("maid DEFAULT");
		assertTrue(words.matches("CW-DefaultMaid_Orign", "colours.zip"));
		assertTrue(words.matches("default_Orign", "LittleMaid pack.zip"));
		assertFalse(words.matches("default_Orign", "other.zip"));
	}

	@Test
	void underlineIsASpaceAndNothingFindsAll() {
		assertTrue(new SearchText("cv dog").matches("CV_DogAngel"));
		assertTrue(new SearchText("CV_Dog").matches("CV DogAngel"));
		assertTrue(new SearchText("桜\u3000犬").matches("犬と桜"));
		assertTrue(new SearchText("  ").matches((String) null));
	}

	@Test
	void signsAreOnlyText() {
		assertFalse(new SearchText(".*").matches("default_Orign"));
		assertTrue(new SearchText("(2)").matches("maid (2).zip"));
	}
}
