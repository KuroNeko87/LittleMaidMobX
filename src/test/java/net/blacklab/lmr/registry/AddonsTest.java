package net.blacklab.lmr.registry;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;

import net.blacklab.lmr.api.LittleMaidApi;
import net.blacklab.lmr.api.MaidTarget;
import net.blacklab.lmr.api.job.MaidJob;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.util.IFF;
import net.minecraft.entity.ai.EntityAITasks;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.junit.jupiter.api.Test;

class AddonsTest {

	private static MaidJob job(String name) {
		return new MaidJob(new ResourceLocation(name)) {
			@Override
			public boolean isTool(ItemStack stack) {
				return false;
			}

			@Override
			public void addTasks(EntityLittleMaid maid, EntityAITasks tasks) {}
		};
	}

	/** One test, because there is one list for the whole game. */
	@Test
	void mistakesOfAddonsAreReportedAtOnce() {
		LittleMaidApi.registerJob(job("bmod:second"));
		LittleMaidApi.registerJob(job("amod:first"));
		assertThrows(IllegalArgumentException.class, () -> LittleMaidApi.registerJob(job("amod:first")));
		assertThrows(IllegalArgumentException.class, () -> LittleMaidApi.registerJob(job("without_a_mod")));
		LittleMaidApi.registerAction(new ResourceLocation("amod:wave"), (maid, owner) -> {});
		assertThrows(IllegalArgumentException.class, () -> LittleMaidApi.registerAction(new ResourceLocation("amod:wave"), (maid, owner) -> {}));
		LittleMaidApi.setDefaultTarget(new ResourceLocation("amod:snail"), MaidTarget.NEVER);
		assertEquals(IFF.iff_Friendry, Addons.defaultTarget(new ResourceLocation("amod:snail")));
		assertNull(Addons.defaultTarget(new ResourceLocation("amod:other")));

		Addons.close();
		assertEquals("amod:first", Addons.jobs().get(0).getName().toString(), "the same order on server and client");
		assertThrows(IllegalStateException.class, () -> LittleMaidApi.registerJob(job("amod:late")));
	}
}
