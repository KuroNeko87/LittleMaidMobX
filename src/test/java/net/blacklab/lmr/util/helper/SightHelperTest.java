package net.blacklab.lmr.util.helper;

import static org.junit.jupiter.api.Assertions.assertEquals;

import net.minecraft.util.math.BlockPos;

import org.junit.jupiter.api.Test;

class SightHelperTest {

	/** REG-016. The library used by 8.0.1.66 cut the decimals off, which gives (-3, 64, 0) here. */
	@Test
	void findsTheRightBlockAtNegativeCoordinates() {
		assertEquals(new BlockPos(-4, 64, -1), SightHelper.blockAt(-3.5D, 64.9D, -0.1D));
		assertEquals(new BlockPos(3, 64, 0), SightHelper.blockAt(3.5D, 64.9D, 0.1D));
	}
}
