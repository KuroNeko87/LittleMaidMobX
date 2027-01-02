package net.blacklab.lmr.pack.old;

import net.blacklab.lmr.entity.maidmodel.IModelCaps;

/** An extra movement that addons of Firis's loader can give to every model. Nothing here makes one; models only ask for the list. */
public interface LmmmMotion {

	String getMotionId();

	/** Answers whether it has moved her, and then no other movement is asked. */
	boolean postRotationAngles(LmmmMaidModel model, String motion, float walk, float speed, float age, float headYaw, float headPitch,
			float scale, IModelCaps maid);
}
