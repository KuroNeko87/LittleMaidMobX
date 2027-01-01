package net.blacklab.lmr.client.renderer.entity;

import java.util.List;

import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.client.renderer.ModelGuard;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.maidmodel.ModelConfigCompound;
import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.blacklab.lmr.entity.maidmodel.TextureBox;
import net.blacklab.lmr.entity.maidmodel.TextureBoxBase;
import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.IModelEntity;
import net.blacklab.lmr.entity.maidmodel.ModelBaseDuo;
import net.blacklab.lmr.entity.maidmodel.ModelBaseSolo;
import net.minecraft.client.renderer.entity.RenderLiving;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

public class RenderModelMulti extends RenderLiving {

	public ModelBaseSolo modelMain;
	public ModelBaseDuo modelFATT;
	public IModelCaps fcaps;

	public RenderModelMulti(RenderManager manager,float pShadowSize) {
		super(manager, null, pShadowSize);
		modelFATT = new ModelBaseDuo(this);
		modelFATT.isModelAlphablend = LittleMaidReengaged.cfg_isModelAlphaBlend;
		modelFATT.isRendering = true;
		modelMain = new ModelBaseSolo(this);
		modelMain.isModelAlphablend = LittleMaidReengaged.cfg_isModelAlphaBlend;
		modelMain.capsLink = modelFATT;
		mainModel = modelMain;
		//setRenderPassModel(modelFATT);
	}

	protected int showArmorParts(EntityLivingBase par1EntityLiving, int par2, float par3) {
		// アーマーの表示設定
		modelFATT.renderParts = par2;
		modelFATT.renderCount = 0;
		ItemStack is = ((List<ItemStack>)par1EntityLiving.getArmorInventoryList()).get(par2);
		if (!is.isEmpty() && is.getCount() > 0) {
			modelFATT.showArmorParts(par2);
			return is.isItemEnchanted() ? 15 : 1;
		}

		return -1;
	}

	@Override
	protected void preRenderCallback(EntityLivingBase entityliving, float f) {
		Float lscale = (Float)modelMain.getCapsValue(IModelCaps.caps_ScaleFactor);
		if (lscale != null) {
			GL11.glScalef(lscale, lscale, lscale);
		}
	}

	public void setModelValues(EntityLivingBase par1EntityLiving, double par2,
			double par4, double par6, float par8, float par9, IModelCaps pEntityCaps) {
		if (par1EntityLiving instanceof IModelEntity) {
			IModelEntity ltentity = (IModelEntity)par1EntityLiving;
			modelMain.model = ltentity.getModelConfigCompound().textureModel[0];
			modelFATT.modelInner = ltentity.getModelConfigCompound().textureModel[1];
			modelFATT.modelOuter = ltentity.getModelConfigCompound().textureModel[2];
//			modelMain.model = ((TextureBox)ltentity.getTextureBox()[0]).models[0];
			modelMain.textures = ltentity.getTextures(0);
//			modelFATT.modelInner = ((TextureBox)ltentity.getTextureBox()[1]).models[1];
//			modelFATT.modelOuter = ((TextureBox)ltentity.getTextureBox()[1]).models[2];
			modelFATT.textureInner = ltentity.getTextures(1);
			modelFATT.textureOuter = ltentity.getTextures(2);
			modelFATT.textureInnerLight = ltentity.getTextures(3);
			modelFATT.textureOuterLight = ltentity.getTextures(4);
			modelFATT.textureLightColor = (float[])modelFATT.getCapsValue(IModelCaps.caps_textureLightColor, pEntityCaps);
		}
		modelMain.setEntityCaps(pEntityCaps);
		modelFATT.setEntityCaps(pEntityCaps);
		modelMain.setRender(this);
		modelFATT.setRender(this);
		modelMain.showAllParts();
		modelFATT.showAllParts();
		modelMain.isAlphablend = true;
		modelFATT.isAlphablend = true;
		modelMain.renderCount = 0;
		modelFATT.renderCount = 0;
		modelMain.lighting = modelFATT.lighting = par1EntityLiving.getBrightnessForRender();

		modelMain.setCapsValue(IModelCaps.caps_heldItemLeft, (Integer)0);
		modelMain.setCapsValue(IModelCaps.caps_heldItemRight, (Integer)0);
//		modelMain.setCapsValue(IModelCaps.caps_onGround, getSwingProgress(par1EntityLiving, par9));
		modelMain.setCapsValue(IModelCaps.caps_isRiding, par1EntityLiving.isRiding());
		modelMain.setCapsValue(IModelCaps.caps_isSneak, par1EntityLiving.isSneaking());
		modelMain.setCapsValue(IModelCaps.caps_aimedBow, false);
		modelMain.setCapsValue(IModelCaps.caps_isWait, false);
		modelMain.setCapsValue(IModelCaps.caps_isChild, par1EntityLiving.isChild());
		modelMain.setCapsValue(IModelCaps.caps_entityIdFactor, 0F);
		modelMain.setCapsValue(IModelCaps.caps_ticksExisted, par1EntityLiving.ticksExisted);
	}

//	public void renderModelMulti(EntityLivingBase par1EntityLiving, double par2,
	public void renderModelMulti(EntityLiving par1EntityLiving, double par2,
			double par4, double par6, float par8, float par9, IModelCaps pEntityCaps) {
		ModelMultiBase model = null;
		if (par1EntityLiving instanceof IModelEntity) {
			ModelConfigCompound look = ((IModelEntity) par1EntityLiving).getModelConfigCompound();
			if (par1EntityLiving instanceof EntityLittleMaid && changed(look)) {
				((EntityLittleMaid) par1EntityLiving).refreshModels();
			}
			model = look.textureModel[0];
		}
		if (model == null) {
			// Only armour is shown, in the list of models.
			renderNow(par1EntityLiving, par2, par4, par6, par8, par9, pEntityCaps);
		} else {
			ModelGuard.run(model, () -> renderNow(par1EntityLiving, par2, par4, par6, par8, par9, pEntityCaps));
		}
	}

	private void renderNow(EntityLiving par1EntityLiving, double par2,
			double par4, double par6, float par8, float par9, IModelCaps pEntityCaps) {
		setModelValues(par1EntityLiving, par2, par4, par6, par8, par9, pEntityCaps);
		super.doRender(par1EntityLiving, par2, par4, par6, par8, par9);
	}

	@Override
	public void doRender(EntityLiving par1EntityLiving, double par2,
			double par4, double par6, float par8, float par9) {
		fcaps = (IModelCaps)par1EntityLiving;
		renderModelMulti(par1EntityLiving, par2, par4, par6, par8, par9, fcaps);
	}

	/**
	 * Each piece of armour may have a model of its own. It gets the same pose and settings as the others, and the usual models are back afterwards.
	 */
	protected void withArmorModel(EntityLivingBase entity, float partialTicks, int piece, Runnable action) {
		ModelConfigCompound look = ((IModelEntity) entity).getModelConfigCompound();
		ModelMultiBase inner = look.pieceModel[0][piece];
		ModelMultiBase outer = look.pieceModel[1][piece];
		if (inner == null || inner == look.textureModel[1] && outer == look.textureModel[2]) {
			ModelGuard.run(modelFATT.modelInner, action);
			return;
		}
		ModelMultiBase usualInner = look.textureModel[1];
		ModelMultiBase usualOuter = look.textureModel[2];
		look.textureModel[1] = inner;
		look.textureModel[2] = outer;
		try {
			ModelGuard.run(inner, () -> {
				setModelValues(entity, 0D, 0D, 0D, 0F, partialTicks, fcaps);
				action.run();
			});
		} finally {
			look.textureModel[1] = usualInner;
			look.textureModel[2] = usualOuter;
			setModelValues(entity, 0D, 0D, 0D, 0F, partialTicks, fcaps);
		}
	}

	/** A model has failed since she got her look. */
	private static boolean changed(ModelConfigCompound look) {
		for (TextureBoxBase piece : look.pieceBox) {
			if (piece != null && piece.isBroken()) {
				return true;
			}
		}
		return look.textureBox[0].isBroken() || look.textureBox[1].isBroken()
				|| look.textureBox[0] instanceof TextureBox && !((TextureBox) look.textureBox[0]).uses(look.textureModel[0]);
	}

	@Override
	protected void renderLeash(EntityLiving par1EntityLiving, double par2,
			double par4, double par6, float par8, float par9) {
		// 縄の位置のオフセット
		float lf = 0F;
		if (modelMain.model != null && fcaps != null) {
			lf = modelMain.model.getLeashOffset(fcaps);
		}
		super.renderLeash(par1EntityLiving, par2, par4 - lf, par6, par8, par9);
	}

	@Override
	protected void renderModel(EntityLivingBase par1EntityLiving, float par2,
			float par3, float par4, float par5, float par6, float par7) {
		if (!par1EntityLiving.isInvisible()) {
			modelMain.setArmorRendering(true);
		} else {
			modelMain.setArmorRendering(false);
		}
		// アイテムのレンダリング位置を獲得するためrenderを呼ぶ必要がある
		mainModel.render(par1EntityLiving, par2, par3, par4, par5, par6, par7);
	}

	// TODO いらん？
	/*
	@Override
	protected void renderEquippedItems(EntityLivingBase par1EntityLiving, float par2) {
		// ハードポイントの描画
		modelMain.renderItems(par1EntityLiving, this);
		renderArrowsStuckInEntity(par1EntityLiving, par2);
	}


	@Override
	protected void renderArrowsStuckInEntity(EntityLivingBase par1EntityLiving, float par2) {
		Client.renderArrowsStuckInEntity(par1EntityLiving, par2, this, modelMain.model);
	}



	@Override
	protected int getColorMultiplier(EntityLivingBase par1EntityLivingBase,
			float par2, float par3) {
		modelMain.renderCount = 16;
		return super.getColorMultiplier(par1EntityLivingBase, par2, par3);
	}

	*/

	@Override
	protected ResourceLocation getEntityTexture(Entity var1) {
		// テクスチャリソースを返すところだけれど、基本的に使用しない。
		return null;
	}


}
