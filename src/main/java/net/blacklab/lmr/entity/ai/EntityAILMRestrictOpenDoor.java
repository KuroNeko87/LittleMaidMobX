package net.blacklab.lmr.entity.ai;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.entity.EntityCreature;
import net.minecraft.entity.ai.EntityAIRestrictOpenDoor;

public class EntityAILMRestrictOpenDoor extends EntityAIRestrictOpenDoor {

	protected EntityLittleMaid theMaid;

	public EntityAILMRestrictOpenDoor(EntityCreature p_i1651_1_) {
		super(p_i1651_1_);
		// TODO 自動生成されたコンストラクター・スタブ
		if(p_i1651_1_ instanceof EntityLittleMaid)
			theMaid = (EntityLittleMaid) p_i1651_1_;
	}

	/**
	 * Villagers stay behind the doors of their village at night. A maid stayed there too, and could not follow her owner.
	 */
	@Override
	public boolean shouldExecute() {
		return false;
	}

}
