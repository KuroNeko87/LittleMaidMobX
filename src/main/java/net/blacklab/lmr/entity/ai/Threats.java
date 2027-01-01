package net.blacklab.lmr.entity.ai;

import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;

/** Who is dangerous for whom. For the rule that she protects herself, her owner and his other maids, in this order. */
final class Threats {

	static final int TO_HER = 0;
	static final int TO_OWNER = 1;
	static final int TO_OTHERS = 2;
	static final int NONE = 3;

	private static final int RANGE = 12;

	private Threats() {}

	/** Whom it attacks now. */
	static int of(EntityLivingBase creature, EntityLittleMaid maid) {
		EntityLivingBase victim = creature instanceof EntityLiving ? ((EntityLiving) creature).getAttackTarget() : null;
		if (creature == maid.getRevengeTarget() || victim == maid) {
			return TO_HER;
		}
		EntityPlayer owner = maid.getMaidMasterEntity();
		if (owner != null && (creature == owner.getRevengeTarget() || victim == owner)) {
			return TO_OWNER;
		}
		return victim instanceof EntityLittleMaid && isSister(maid, (EntityLittleMaid) victim) ? TO_OTHERS : NONE;
	}

	private static boolean isSister(EntityLittleMaid maid, EntityLittleMaid other) {
		return other != maid && other.isContract() && maid.getMaidMasterUUID().equals(other.getMaidMasterUUID());
	}

	/** The nearest of the most dangerous ones, or null. */
	static EntityLivingBase first(EntityLittleMaid maid, Predicate<EntityLivingBase> mayFight) {
		List<EntityLivingBase> near = maid.world.getEntitiesWithinAABB(EntityLivingBase.class, maid.getEntityBoundingBox().grow(RANGE, 4, RANGE),
				found -> found != maid && found.isEntityAlive() && of(found, maid) != NONE);
		near.sort(Comparator.<EntityLivingBase>comparingInt(found -> of(found, maid)).thenComparingDouble(maid::getDistanceSq));
		for (EntityLivingBase found : near) {
			if (mayFight.test(found)) {
				return found;
			}
		}
		return null;
	}
}
