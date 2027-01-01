import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.ModelLittleMaid_SR2;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;

/** The ordinary maid, with cat ears and a tail. */
public class ModelLittleMaid_Neko extends ModelLittleMaid_SR2 {

	// Only declare the parts here. Do not write "= null" or "= new ...", see the guide.
	public ModelRenderer earR;
	public ModelRenderer earL;
	public ModelRenderer tail;

	/** The mod makes every model with this constructor. 64, 64 is the size of the pictures. */
	public ModelLittleMaid_Neko(float psize) {
		super(psize, 0F, 64, 64);
	}

	/** Builds her. Called once. */
	@Override
	public void initModel(float psize, float pyoffset) {
		super.initModel(psize, pyoffset); // the ordinary maid

		earR = new ModelRenderer(this, 0, 32);                 // where its picture begins
		earR.addBox(-1.5F, -3F, -0.5F, 3, 3, 1, psize);        // corner, then width, height, depth
		earR.setRotationPoint(-2.5F, -7.5F, -1F);              // where it is fixed to the head
		bipedHead.addChild(earR);                              // now it moves with the head

		earL = new ModelRenderer(this, 8, 32);
		earL.addBox(-1.5F, -3F, -0.5F, 3, 3, 1, psize);
		earL.setRotationPoint(2.5F, -7.5F, -1F);
		bipedHead.addChild(earL);

		tail = new ModelRenderer(this, 16, 32);
		tail.addBox(-1F, 0F, -1F, 2, 8, 2, psize);
		tail.setRotationPoint(0F, 0F, 4F);
		bipedPelvic.addChild(tail);
	}

	/** Moves her. Called for every picture the game draws. */
	@Override
	public void setRotationAngles(float walk, float speed, float age, float headYaw, float headPitch, float scale,
			IModelCaps maid) {
		super.setRotationAngles(walk, speed, age, headYaw, headPitch, scale, maid);

		// The tail swings. While she waits, it hangs down and swings less.
		tail.rotateAngleX = isWait ? 0.4F : 1.0F;
		tail.rotateAngleZ = mh_sin(age * 0.1F) * (isWait ? 0.1F : 0.35F);

		// An ear twitches now and then.
		float twitch = mh_sin(age * 0.05F) > 0.97F ? mh_sin(age * 1.5F) * 0.3F : 0F;
		earR.rotateAngleZ = -0.15F + twitch;
		earL.rotateAngleZ = 0.15F;
	}
}
