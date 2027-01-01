package net.blacklab.lmr.pack.old;

import net.blacklab.lmr.entity.maidmodel.ModelBox;
import net.blacklab.lmr.entity.maidmodel.ModelRenderer;
import net.minecraft.client.renderer.Tessellator;

/** A box of a model up to 1.6. Some packs make their own kinds of it, which draw with the tessellator of that time. */
public class OldBox extends ModelBox {

	private Tessellator game;

	public OldBox(ModelRenderer part, Object... values) {
		super(part, values);
	}

	@Override
	public void render(Tessellator tessellator, float scale) {
		game = tessellator;
		render(new OldTessellator(tessellator), scale);
	}

	public void render(OldTessellator tessellator, float scale) {
		super.render(game, scale);
	}
}
