package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.client.entity.EntityLittleMaidForTexSelect;
import net.blacklab.lmr.client.renderer.ModelGuard;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.blacklab.lmr.entity.maidmodel.TextureBox;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.init.Items;
import net.minecraft.item.EnumDyeColor;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

/** Her look with its sixteen colours, and the look of her armour, for all pieces or for each. */
public class GuiLookBrowser extends GuiBrowser<TextureBox> {

	private static final int TAB_BODY = 10;
	private static final int TAB_ARMOR = 11;
	private static final int PIECE = 20;
	private static final int ALL_PIECES = 4;
	private static final int NAME = 12;
	private static final int SIDE = 84;
	private static final String[] MATERIALS = new String[ModelManager.armorFilenamePrefix.length + 1];
	private static final TextureBox NOTHING = new TextureBox();

	static {
		MATERIALS[0] = "default";
		System.arraycopy(ModelManager.armorFilenamePrefix, 0, MATERIALS, 1, MATERIALS.length - 1);
		NOTHING.models = new ModelMultiBase[3];
	}

	private final EntityLittleMaid maid;
	/** One bit for each colour the player has a dye for. */
	private final int dyes;
	private final EntityLittleMaidForTexSelect doll;
	private final PreviewTextures pictures = new PreviewTextures();

	private boolean armor;
	/** Feet, legs, chest, head or all. */
	private int piece = ALL_PIECES;
	private String body;
	private int color;
	private String commonArmor;
	private final String[] pieceArmor = new String[4];
	private String material = "iron";

	public GuiLookBrowser(GuiScreen parent, EntityLittleMaid maid, int dyes) {
		super(parent);
		this.maid = maid;
		this.dyes = dyes;
		body = maid.getModelNameMain();
		color = maid.getColor();
		commonArmor = maid.getModelNameArmor();
		for (int i = 0; i < 4; i++) {
			String name = maid.getModelNameArmor(i);
			pieceArmor[i] = name.equals(commonArmor) ? null : name;
		}
		doll = new EntityLittleMaidForTexSelect(maid.world);
		doll.setContract(maid.isContract());
	}

	// ------------------------------------------------------------------ the list

	@Override
	protected String title() {
		return I18n.format("littleMaidMob.gui.browser.looks");
	}

	@Override
	protected String searchHint() {
		return I18n.format("littleMaidMob.gui.browser.searchlooks");
	}

	@Override
	protected List<TextureBox> entries() {
		List<TextureBox> boxes = new ArrayList<>();
		for (TextureBox box : ModelManager.getTextureList()) {
			if (armor ? box.hasArmor() : (maid.isContract() ? box.getContractColorBits() : box.getWildColorBits()) != 0) {
				boxes.add(box);
			}
		}
		boxes.sort((a, b) -> a.textureName.compareToIgnoreCase(b.textureName));
		return boxes;
	}

	@Override
	protected String[] texts(TextureBox box) {
		return new String[] {box.textureName, packName(box)};
	}

	private static String packName(TextureBox box) {
		return box.pack == null ? null : box.pack.origin == PackFile.Origin.OWN ? "LittleMaidMobX" : box.pack.name;
	}

	private int cell() {
		return listWidth / (armor ? MATERIALS.length : 16);
	}

	@Override
	protected int wantedWidth() {
		return 16 * 20;
	}

	@Override
	protected int sideWidth() {
		// The list goes first in a small window.
		return width >= 16 * 16 + SIDE + 30 ? SIDE : 0;
	}

	@Override
	protected int headHeight() {
		return 22;
	}

	@Override
	protected int rowHeight() {
		return NAME + (armor ? 56 : 2 * (listWidth / 16));
	}

	private String armorOf(int part) {
		return part < ALL_PIECES && pieceArmor[part] != null ? pieceArmor[part] : commonArmor;
	}

	@Override
	protected boolean isChosen(TextureBox box) {
		return box.textureName.equals(armor ? armorOf(piece) : body);
	}

	// ------------------------------------------------------------------ buttons above the list

	@Override
	public void initGui() {
		super.initGui();
		int y = listTop - 27;
		GuiButton first = addButton(new GuiButton(TAB_BODY, listLeft - 4, y, 70, 20, I18n.format("littleMaidMob.gui.browser.body")));
		GuiButton second = addButton(new GuiButton(TAB_ARMOR, listLeft + 68, y, 70, 20, I18n.format("littleMaidMob.gui.browser.armor")));
		first.enabled = armor;
		second.enabled = !armor;
		if (armor) {
			ItemStack[] icons = {new ItemStack(Items.IRON_BOOTS), new ItemStack(Items.IRON_LEGGINGS), new ItemStack(Items.IRON_CHESTPLATE),
					new ItemStack(Items.IRON_HELMET), new ItemStack(Items.ARMOR_STAND)};
			for (int i = ALL_PIECES; i >= 0; i--) {
				int part = i;
				addPiece(part, listLeft + 144 + (ALL_PIECES - i) * 22, y, () -> icons[part]);
			}
		}
	}

	private void addPiece(int part, int x, int y, Supplier<ItemStack> icon) {
		addButton(new GuiButtonIcon(PIECE + part, x, y, icon,
				() -> Collections.singletonList(I18n.format("littleMaidMob.gui.browser.piece." + part)))).enabled = part != piece;
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == TAB_BODY || button.id == TAB_ARMOR) {
			armor = button.id == TAB_ARMOR;
			initGui();
			showChosen();
		} else if (button.id >= PIECE && button.id <= PIECE + ALL_PIECES) {
			piece = button.id - PIECE;
			initGui();
			showChosen();
		} else {
			super.actionPerformed(button);
		}
	}

	@Override
	protected List<String> headTooltip(int mouseX, int mouseY) {
		for (GuiButton button : buttonList) {
			if (button instanceof GuiButtonIcon && button.isMouseOver()) {
				return ((GuiButtonIcon) button).getTooltip();
			}
		}
		return null;
	}

	// ------------------------------------------------------------------ choosing

	private boolean mayHave(int wanted) {
		return wanted == maid.getColor() || (dyes & 1 << wanted) != 0;
	}

	@Override
	protected boolean clickRow(TextureBox box, int x, int y, int button) {
		if (button != 0 || box.isBroken()) {
			return false;
		}
		int column = x / cell();
		if (armor) {
			if (y >= NAME && column < MATERIALS.length && hasMaterial(box, column)) {
				material = MATERIALS[column];
			}
			if (piece == ALL_PIECES) {
				commonArmor = box.textureName;
				Arrays.fill(pieceArmor, null);
			} else {
				pieceArmor[piece] = box.textureName.equals(commonArmor) ? null : box.textureName;
			}
			return true;
		}
		// A click on a colour she cannot have, or on the name, chooses the look and keeps the colour if it has it.
		if (y >= NAME && column < 16 && box.hasColor(column, maid.isContract()) && mayHave(column)) {
			color = column;
		} else if (!box.hasColor(color, maid.isContract())) {
			if (!box.hasColor(maid.getColor(), maid.isContract())) {
				return false;
			}
			color = maid.getColor();
		}
		body = box.textureName;
		return true;
	}

	@Override
	protected void done() {
		if (!body.equals(maid.getModelNameMain())) {
			maid.setTextureNameMain(body);
		}
		maid.setTextureNameArmor(commonArmor);
		for (int i = 0; i < 4; i++) {
			if (pieceArmor[i] != null) {
				maid.setTextureNameArmor(i, pieceArmor[i]);
			}
		}
		maid.syncModelNames();
		if (color != maid.getColor()) {
			// The server takes the dye and changes the colour.
			maid.syncNet(EnumPacketMode.SERVER_DECREMENT_DYE, new byte[] {(byte) color});
		}
	}

	@Override
	protected List<String> tooltip(TextureBox box, int x, int y) {
		List<String> text = new ArrayList<>();
		text.add(box.textureName);
		if (packName(box) != null) {
			text.add(TextFormatting.GRAY + packName(box));
		}
		if (box.isBroken()) {
			text.add(TextFormatting.RED + I18n.format("littleMaidMob.gui.packs.broken"));
			return text;
		}
		int column = x / cell();
		if (armor) {
			if (y >= NAME && column < MATERIALS.length && hasMaterial(box, column)) {
				text.add(I18n.format("littleMaidMob.gui.browser.material." + MATERIALS[column]));
			}
			return text;
		}
		if (y >= NAME && column < 16 && box.hasColor(column, maid.isContract())) {
			String name = I18n.format("item.fireworksCharge." + EnumDyeColor.byMetadata(column).getTranslationKey());
			if (column == maid.getColor()) {
				text.add(I18n.format("littleMaidMob.gui.browser.hercolor", name));
			} else if (mc.player.capabilities.isCreativeMode) {
				text.add(name);
			} else if (mayHave(column)) {
				text.add(I18n.format("littleMaidMob.gui.browser.dye", name));
			} else {
				text.add(TextFormatting.RED + I18n.format("littleMaidMob.gui.browser.nodye", name));
			}
		} else if (!box.hasColor(maid.getColor(), maid.isContract())) {
			text.add(TextFormatting.YELLOW + I18n.format("littleMaidMob.gui.browser.othercolor"));
		}
		return text;
	}

	// ------------------------------------------------------------------ drawing

	private static boolean hasMaterial(TextureBox box, int column) {
		return column == 0 ? box.armors.containsKey("default") : box.armors.containsKey(MATERIALS[column]);
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		pictures.nextFrame();
		// Her name is shown above what the player looks at.
		Entity lookedAt = mc.getRenderManager().pointedEntity;
		mc.getRenderManager().pointedEntity = null;
		try {
			super.drawScreen(mouseX, mouseY, partialTicks);
		} finally {
			mc.getRenderManager().pointedEntity = lookedAt;
		}
	}

	@Override
	protected void drawRow(TextureBox box, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks) {
		boolean chosen = isChosen(box);
		int cell = cell();
		int bottom = y + rowHeight();
		drawRect(x, y, x + listWidth, y + NAME - 1, chosen ? 0xFF2E6B2E : over ? 0xFF606060 : 0xFF404040);
		drawString(fontRenderer, fontRenderer.trimStringToWidth(box.textureName, listWidth - 6), x + 3, y + 2, box.isBroken() ? 0xFF5555 : 0xFFFFFF);
		if (box.isBroken()) {
			drawString(fontRenderer, I18n.format("littleMaidMob.gui.packs.broken"), x + 6, y + NAME + 8, 0xFF5555);
			return;
		}
		int columns = armor ? MATERIALS.length : 16;
		TextureBox look = armor ? box(body) : null;
		int lookColor = armor ? colorFor(look) : 0;
		for (int i = 0; i < columns; i++) {
			boolean has = armor ? hasMaterial(box, i) : box.hasColor(i, maid.isContract());
			if (!has) {
				continue;
			}
			int left = x + i * cell;
			boolean overCell = over && mouseX >= left && mouseX < left + cell && mouseY >= y + NAME;
			if (chosen && (armor ? MATERIALS[i].equals(material) : i == color)) {
				drawRect(left, y + NAME, left + cell, bottom - 1, 0xFF2E6B2E);
			} else if (overCell) {
				drawRect(left, y + NAME, left + cell, bottom - 1, 0xFF505050);
			}
			if (armor) {
				// On her, because a few floating plates say little.
				dress(look, lookColor, box, null, MATERIALS[i]);
			} else {
				dress(box, i, NOTHING, null, "default");
			}
			if (!pictures.ready(needed())) {
				drawCenteredString(fontRenderer, "...", left + cell / 2, y + NAME + cell - 8, 0x606060);
				continue;
			}
			drawDoll(left + cell / 2F, bottom - 3, cell, rowHeight() - NAME - 4, 30F, 0F, partialTicks);
			if (!armor && !mayHave(i)) {
				// In front of her.
				GlStateManager.disableDepth();
				drawRect(left, y + NAME, left + cell, bottom - 1, 0x70000000);
				GlStateManager.enableDepth();
			}
		}
	}

	private List<ResourceLocation> needed() {
		List<ResourceLocation> all = new ArrayList<>();
		for (int i = 0; i < 5; i++) {
			all.addAll(Arrays.asList(doll.getTextures(i)));
		}
		return all;
	}

	private void dress(TextureBox look, int lookColor, TextureBox common, TextureBox[] pieces, String armorMaterial) {
		doll.textureData.textureBox = new TextureBox[] {look, common};
		for (int i = 0; i < 4; i++) {
			doll.textureData.pieceBox[i] = pieces == null ? null : pieces[i];
			for (int kind = 1; kind < 5; kind++) {
				doll.textureData.textures[kind][i] = null;
			}
		}
		doll.textureData.textures[0][0] = doll.textureData.textures[0][1] = null;
		doll.setColor(lookColor);
		doll.modeArmor = common != NOTHING;
		doll.setTextureNames(armorMaterial);
	}

	/** Her feet are at (x, y). She is as large as the space allows, but small models do not become giants. */
	private void drawDoll(float x, float y, int maxWidth, int maxHeight, float turn, float look, float partialTicks) {
		TextureBox box = (TextureBox) doll.textureData.textureBox[0];
		float height = 1.35F;
		if (box != NOTHING) {
			height = MathHelper.clamp(box.getHeight(doll.textureData.entityCaps), 1F, 6F);
		}
		float scale = Math.min(maxHeight / (height * 1.15F), maxWidth / 0.8F);
		GlStateManager.pushMatrix();
		GlStateManager.translate(x, y, 100F);
		GlStateManager.scale(scale, -scale, scale);
		GlStateManager.enableRescaleNormal();
		GlStateManager.enableColorMaterial();
		GlStateManager.enableDepth();
		GlStateManager.color(1F, 1F, 1F, 1F);
		GlStateManager.pushMatrix();
		GlStateManager.rotate(-15F, 0F, 1F, 0F);
		RenderHelper.enableStandardItemLighting();
		GlStateManager.popMatrix();
		doll.renderYawOffset = doll.prevRenderYawOffset = turn;
		doll.rotationYawHead = doll.prevRotationYawHead = turn + look;
		doll.rotationPitch = doll.prevRotationPitch = 0F;
		OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);
		mc.getRenderManager().setRenderShadow(false);
		try {
			mc.getRenderManager().renderEntity(doll, 0D, 0D, 0D, 0F, partialTicks, false);
		} finally {
			mc.getRenderManager().setRenderShadow(true);
			RenderHelper.disableStandardItemLighting();
			GlStateManager.popMatrix();
			GlStateManager.disableRescaleNormal();
			GlStateManager.disableBlend();
			GlStateManager.enableAlpha();
			GlStateManager.setActiveTexture(OpenGlHelper.lightmapTexUnit);
			GlStateManager.disableTexture2D();
			GlStateManager.setActiveTexture(OpenGlHelper.defaultTexUnit);
			GlStateManager.enableTexture2D();
			GlStateManager.color(1F, 1F, 1F, 1F);
		}
	}

	/** How she will look. */
	@Override
	protected void drawSide(int mouseX, int mouseY, float partialTicks) {
		if (sideWidth() == 0) {
			return;
		}
		int left = listLeft + listWidth + 14;
		int right = Math.min(width - 4, left + SIDE - 8);
		int bottom = Math.min(listTop + 150, listTop + listHeight);
		drawRect(left, listTop - 4, right, bottom, 0xFFC6C6C6);
		drawRect(left + 3, listTop - 1, right - 3, bottom - 3, 0xFF000000);
		TextureBox look = box(body);
		TextureBox[] pieces = new TextureBox[4];
		for (int i = 0; i < 4; i++) {
			pieces[i] = pieceArmor[i] == null ? null : box(pieceArmor[i]);
		}
		dress(look, colorFor(look), armor ? box(commonArmor) : NOTHING, armor ? pieces : null, material);
		if (pictures.ready(needed())) {
			float middle = (left + right) / 2F;
			float turn = MathHelper.clamp((mouseX - middle) / 3F, -40F, 40F);
			drawDoll(middle, bottom - 14, right - left - 10, bottom - listTop - 24, -turn, -turn / 3F, partialTicks);
		}
		drawCenteredString(fontRenderer, fontRenderer.trimStringToWidth(armor ? armorOf(piece) : body, right - left - 8), (left + right) / 2, bottom - 12, 0xFFFFFF);
	}

	/** The default look, which stands in for a missing one, may not have the chosen colour. */
	private int colorFor(TextureBox look) {
		return look.hasColor(color, maid.isContract()) ? color : 12;
	}

	private static TextureBox box(String name) {
		TextureBox box = ModelManager.instance.getTextureBox(name);
		return box != null ? box : ModelManager.instance.getTextureBox("default_" + ModelManager.defaultModelName);
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		pictures.releaseAll();
	}
}
