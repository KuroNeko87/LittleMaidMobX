package net.blacklab.lmr.client.gui;

import java.util.List;
import java.util.function.Supplier;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.item.ItemStack;

/** A button beside a screen. It shows an item, and says what it does when the mouse is over it. */
public class GuiButtonIcon extends GuiButton {

	public static final int SIZE = 20;

	private final Supplier<ItemStack> icon;
	private final Supplier<List<String>> tooltip;

	/** Icon and text are asked for every time, because some buttons show the present state. */
	public GuiButtonIcon(int id, int x, int y, Supplier<ItemStack> icon, Supplier<List<String>> tooltip) {
		super(id, x, y, SIZE, SIZE, "");
		this.icon = icon;
		this.tooltip = tooltip;
	}

	public List<String> getTooltip() {
		return tooltip.get();
	}

	@Override
	public void drawButton(Minecraft mc, int mouseX, int mouseY, float partialTicks) {
		if (!visible) {
			return;
		}
		hovered = mouseX >= x && mouseY >= y && mouseX < x + width && mouseY < y + height;
		int state = getHoverState(hovered);
		mc.getTextureManager().bindTexture(BUTTON_TEXTURES);
		GlStateManager.color(1F, 1F, 1F, 1F);
		GlStateManager.enableBlend();
		drawTexturedModalRect(x, y, 0, 46 + state * 20, SIZE / 2, SIZE);
		drawTexturedModalRect(x + SIZE / 2, y, 200 - SIZE / 2, 46 + state * 20, SIZE / 2, SIZE);

		RenderHelper.enableGUIStandardItemLighting();
		mc.getRenderItem().renderItemAndEffectIntoGUI(icon.get(), x + 2, y + 2);
		RenderHelper.disableStandardItemLighting();
	}
}
