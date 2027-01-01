package net.blacklab.lmr.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.EntityZombie;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntityWolf;

class TargetRuleTest {

	@Test
	void oldFilesMeanTheSame() {
		assertEquals(IFF.iff_Enemy, IFF.parse("0"));
		assertEquals(IFF.iff_Friendry, IFF.parse("2 "));
		assertEquals(IFF.iff_Unknown, IFF.parse("9"));
		assertNull(IFF.parse("x"));
	}

	@Test
	void everyRuleSurvivesTheFile() {
		for (int rule = 0; rule < 64; rule++) {
			if (IFF.isRule(rule)) {
				assertEquals(rule, IFF.parse(IFF.format(rule)));
			}
		}
		assertFalse(IFF.isRule(3));
		assertFalse(IFF.isRule(-1));
		assertFalse(IFF.isRule(32));
		assertTrue(IFF.isRule(2 | IFF.NO_MELEE | IFF.KEEP_AWAY));
	}

	@Test
	void defaultsAreThoseOfTheOldList() {
		assertEquals(IFF.iff_Enemy, IFF.defaultOf(EntityZombie.class, ""));
		assertEquals(IFF.iff_Unknown, IFF.defaultOf(EntityCow.class, ""));
		assertEquals(IFF.iff_Friendry, IFF.defaultOf(EntityArmorStand.class, ""));
		assertEquals(IFF.iff_Unknown, IFF.defaultOf(EntityWolf.class, ""));
		assertEquals(IFF.iff_Friendry, IFF.defaultOf(EntityWolf.class, IFF.PET));
		assertEquals(IFF.iff_Unknown, IFF.defaultOf(EntityWolf.class, IFF.OTHERS));
		assertEquals(IFF.iff_Unknown, IFF.defaultOf(EntityLittleMaid.class, ""));
		assertEquals(IFF.iff_Friendry, IFF.defaultOf(EntityLittleMaid.class, IFF.CONTRACT));
		assertEquals(IFF.iff_Friendry, IFF.defaultOf(EntityLittleMaid.class, IFF.OTHERS));
		assertEquals("Wolf", IFF.baseName("Wolf:Taim"));
	}
}
