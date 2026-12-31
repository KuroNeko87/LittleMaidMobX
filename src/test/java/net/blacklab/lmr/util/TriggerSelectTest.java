package net.blacklab.lmr.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.UUID;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import net.minecraft.init.Bootstrap;
import net.minecraft.init.Items;

/** Items registered with the key belong to one player. */
class TriggerSelectTest {

	@BeforeAll
	static void game() {
		Bootstrap.register();
		TriggerSelect.appendTriggerItem(null, "Sword", "");
	}

	@Test
	void anItemRegisteredByOnePlayerDoesNotCountForAnother() {
		UUID one = new UUID(0, 1);
		UUID other = new UUID(0, 2);
		TriggerSelect.getUserTrigger(other);
		TriggerSelect.appendTriggerItem(one, "Sword", "minecraft:stick");
		assertTrue(TriggerSelect.checkTrigger(one, "Sword", Items.STICK));
		assertFalse(TriggerSelect.checkTrigger(other, "Sword", Items.STICK));
		assertFalse(TriggerSelect.getUserTrigger(null).values().stream().anyMatch(list -> list.contains(Items.STICK)));
	}

	@Test
	void readingTheSavedListTwiceDoesNotDoubleIt() {
		UUID player = new UUID(0, 3);
		TriggerSelect.appendTriggerItem(player, "Sword", "minecraft:stick,minecraft:bone");
		TriggerSelect.appendTriggerItem(player, "Sword", "minecraft:stick,minecraft:bone");
		assertEquals(2, TriggerSelect.getuserTriggerList(player, "Sword").size());
	}
}
