package net.blacklab.lmr.pack.old;

import java.util.ArrayList;
import java.util.List;

import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelLittleMaidBase;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;

/** What models made for Firis's loader of 2020 and later find in their base class, and ours does not have. */
public abstract class LmmmMaidModel extends ModelLittleMaidBase {

	/** Empty: such movements come from addons of that loader. */
	public static List<LmmmMotion> littleMaidMotions = new ArrayList<>();

	public ModelRenderer linkEyeR;
	public ModelRenderer linkEyeL;

	public LmmmMaidModel() {
		super();
	}

	public LmmmMaidModel(float size) {
		super(size);
	}

	public LmmmMaidModel(float size, float offset, int textureWidth, int textureHeight) {
		super(size, offset, textureWidth, textureHeight);
	}

	/** That loader calls setRotationAngles first and render only draws. Its models that have a render of their own rely on it. */
	@Override
	public boolean movesInRender() {
		return false;
	}

	@Override
	public void render(IModelCaps maid, float walk, float speed, float age, float headYaw, float headPitch, float scale, boolean visible) {
		mainFrame.render(scale, visible);
	}

	public void postInitModel(float size, float offset) {
	}

	protected void postMotionRotationAngles(float walk, float speed, float age, float headYaw, float headPitch, float scale,
			IModelCaps maid) {
	}

	public boolean isUpdateSize() {
		return false;
	}
}
