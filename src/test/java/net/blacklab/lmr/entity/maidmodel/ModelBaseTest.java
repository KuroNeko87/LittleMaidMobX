package net.blacklab.lmr.entity.maidmodel;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ModelBaseTest {

	/** LMMX-093: below zero they were wrong, and the heads of some models lay on the ground. */
	@Test
	void sineAndCosineAreRightForEveryAngle() {
		for (float angle = -20F; angle <= 20F; angle += 0.01F) {
			assertEquals(Math.sin(angle), ModelBase.mh_sin(angle), 0.001, "sine of " + angle);
			assertEquals(Math.cos(angle), ModelBase.mh_cos(angle), 0.001, "cosine of " + angle);
		}
	}
}
