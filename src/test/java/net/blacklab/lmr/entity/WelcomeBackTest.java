package net.blacklab.lmr.entity;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import net.minecraft.nbt.NBTTagCompound;
import org.junit.jupiter.api.Test;

/** REG-063: when he was away long enough. */
class WelcomeBackTest {

	private static final int DAY = 20;

	@Test
	void notAtTheFirstMeeting() {
		WelcomeBack welcome = new WelcomeBack();
		welcome.near(500000L, 900000000L, DAY);
		assertFalse(welcome.isDue());
	}

	@Test
	void afterADayOfTheWorld() {
		WelcomeBack welcome = new WelcomeBack();
		welcome.near(1000L, 0L, DAY);
		welcome.near(1000L + 23999L, 0L, DAY);
		assertFalse(welcome.isDue());
		welcome.near(1000L + 23999L + 24000L, 0L, DAY);
		assertTrue(welcome.isDue());
	}

	/** The world of a single player does not go on without him. */
	@Test
	void afterTimeOutsideOfTheGame() {
		WelcomeBack welcome = new WelcomeBack();
		welcome.near(1000L, 0L, DAY);
		welcome.near(1010L, 19 * 60000L, DAY);
		assertFalse(welcome.isDue());
		welcome.near(1020L, 39 * 60000L, DAY);
		assertTrue(welcome.isDue());
	}

	@Test
	void staysDueUntilSheSaysItAndIsSaved() {
		WelcomeBack welcome = new WelcomeBack();
		welcome.near(0L, 0L, DAY);
		welcome.near(30000L, 0L, DAY);
		welcome.near(30010L, 0L, DAY);
		NBTTagCompound tag = new NBTTagCompound();
		welcome.write(tag);
		WelcomeBack again = new WelcomeBack();
		again.read(tag);
		assertTrue(again.isDue());
		again.done();
		again.near(30020L, 0L, DAY);
		assertFalse(again.isDue());
	}

	@Test
	void aNewEmployerWasNeverAway() {
		WelcomeBack welcome = new WelcomeBack();
		welcome.near(0L, 0L, DAY);
		welcome.reset();
		welcome.near(90000L, 90000000L, DAY);
		assertFalse(welcome.isDue());
	}
}
