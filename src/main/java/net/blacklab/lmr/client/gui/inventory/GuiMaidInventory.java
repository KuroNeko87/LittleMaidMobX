package net.blacklab.lmr.client.gui.inventory;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Collections;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Random;
import java.util.Set;

import org.lwjgl.input.Keyboard;
import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.client.gui.AddonButtons;
import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.client.gui.GuiButtonArmorToggle;
import net.blacklab.lmr.client.gui.GuiButtonBoostChange;
import net.blacklab.lmr.client.gui.GuiButtonIcon;
import net.blacklab.lmr.client.gui.GuiButtonNextPage;
import net.blacklab.lmr.client.gui.GuiLookBrowser;
import net.blacklab.lmr.client.gui.GuiMaidManager;
import net.blacklab.lmr.client.gui.GuiTargets;
import net.blacklab.lmr.client.gui.GuiVoiceBrowser;
import net.blacklab.lmr.client.renderer.CreatureLook;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.experience.ExperienceUtil;
import net.blacklab.lmr.inventory.ContainerInventoryLittleMaid;
import net.blacklab.lmr.inventory.InventoryLittleMaid;
import net.blacklab.lmr.item.ItemMaidContract;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.rules.Rule;
import net.blacklab.lmr.util.helper.NetworkHelper;
import net.minecraft.block.material.Material;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiYesNo;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.MobEffects;
import net.minecraft.inventory.IInventory;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

/**
 * Her inventory and everything the owner can set.
 * <pre>
 *  armour layers           experience boost
 *  +------------------------------+
 *  | armour  picture   level      |
 *  |                   health     |
 *  | armour  picture   main  off  |
 *  | what she does          title |
 *  | her items                    |
 *  | the player's items           |
 *  +------------------------------+
 *  buttons on the left, potion effects left of them
 * </pre>
 */
public class GuiMaidInventory extends GuiContainer {

	private static final ResourceLocation PANEL =
			new ResourceLocation(LittleMaidReengaged.DOMAIN, "textures/gui/container/littlemaidinventory2.png");
	private static final int TEXT_COLOR = 0x404040;

	private static final int BUTTON_MODEL_PREVIOUS = 100;
	private static final int BUTTON_MODEL_NEXT = 101;
	private static final int BUTTON_ARMOR_PREVIOUS = 110;
	private static final int BUTTON_ARMOR_NEXT = 111;
	private static final int BUTTON_MODEL = 200;
	private static final int BUTTON_VOICE = 201;
	private static final int BUTTON_ARMOR_LAYER = 300;
	private static final int BUTTON_MOVEMENT = 311;
	private static final int BUTTON_BOOST_MINUS = 320;
	private static final int BUTTON_BOOST_PLUS = 321;
	private static final int BUTTON_TARGETS = 400;
	private static final int BUTTON_TEMPER = 401;
	private static final int BUTTON_PROTECT = 402;
	private static final int BUTTON_MANAGER = 403;
	private static final int BUTTON_CONTRACT = 404;
	/** And those after it. */
	private static final int BUTTON_ADDON = 500;

	/** The black field with her picture. */
	private static final int PICTURE_X = 26, PICTURE_Y = 8, PICTURE_WIDTH = 52, PICTURE_HEIGHT = 52;
	/** Right of the picture. */
	private static final int INFO_X = 97, INFO_WIDTH = 72;
	private static final int LEVEL_Y = 7, HEALTH_Y = 19, SECOND_ROW_Y = 28;
	private static final int EFFECT_WIDTH = 124, EFFECT_WIDTH_SMALL = 28;

	public final EntityLittleMaid entitylittlemaid;

	private final IInventory playerInventory;
	private final IInventory maidInventory;
	private final Random rand = new Random();
	private int updateCounter;
	private boolean pictureFailed;
	/** The player chooses her protected slots. No item moves meanwhile. */
	private boolean choosingSlots;
	/** While he draws over several slots, all become the same. */
	private boolean protecting;

	private final GuiButtonNextPage[] pageButtons = new GuiButtonNextPage[4];
	private final GuiButtonArmorToggle[] layerButtons = new GuiButtonArmorToggle[4];
	private GuiButtonBoostChange boostMinus;
	private GuiButtonBoostChange boostPlus;

	public GuiMaidInventory(EntityPlayer pPlayer, EntityLittleMaid elmaid) {
		super(new ContainerInventoryLittleMaid(pPlayer.inventory, elmaid));
		playerInventory = pPlayer.inventory;
		maidInventory = elmaid.maidInventory;
		entitylittlemaid = elmaid;
		ySize = 207;
	}

	@Override
	public void initGui() {
		super.initGui();
		if (!entitylittlemaid.getActivePotionEffects().isEmpty()) {
			// Room for the effects, as far as the window allows.
			int wanted = GuiButtonIcon.SIZE + 4 + EFFECT_WIDTH;
			guiLeft = Math.max(guiLeft, Math.min(wanted, width - xSize - 4));
		}

		int left = guiLeft - GuiButtonIcon.SIZE - 2;
		addButton(new GuiButtonIcon(BUTTON_TARGETS, left, guiTop, () -> new ItemStack(Items.BOOK),
				() -> Collections.singletonList(I18n.format("littleMaidMob.gui.button.targets"))));
		addButton(new GuiButtonIcon(BUTTON_VOICE, left, guiTop + 22, () -> new ItemStack(Blocks.NOTEBLOCK),
				() -> Collections.singletonList(I18n.format("littleMaidMob.gui.button.voice", GuiVoiceBrowser.name(entitylittlemaid)))));
		addButton(new GuiButtonIcon(BUTTON_MODEL, left, guiTop + 44, () -> new ItemStack(Items.LEATHER_CHESTPLATE),
				() -> Collections.singletonList(I18n.format("littleMaidMob.gui.button.model")))).enabled = entitylittlemaid.canChangeModel();
		addButton(new GuiButtonIcon(BUTTON_MOVEMENT, left, guiTop + 66, this::movementIcon, this::movementTooltip));
		addButton(new GuiButtonIcon(BUTTON_TEMPER, left, guiTop + 88, () -> new ItemStack(entitylittlemaid.isAggressive() ? Items.IRON_AXE : Items.SHIELD), () -> {
			String temper = "littleMaidMob.gui.button.temper." + (entitylittlemaid.isAggressive() ? "aggressive" : "calm");
			return Arrays.asList(I18n.format(temper), TextFormatting.GRAY + I18n.format(temper + ".below"));
		}));
		addButton(new GuiButtonIcon(BUTTON_PROTECT, left, guiTop + 110, () -> new ItemStack(Blocks.CHEST), () -> Arrays.asList(
				I18n.format("littleMaidMob.gui.button.protect", Integer.bitCount(entitylittlemaid.maidInventory.getProtectedSlots())),
				TextFormatting.GRAY + I18n.format(choosingSlots ? "littleMaidMob.gui.button.protect.end" : "littleMaidMob.gui.button.protect.below"))));

		addButton(new GuiButtonIcon(BUTTON_CONTRACT, left, guiTop + 132, () -> new ItemStack(LittleMaidReengaged.maidContract), () -> Arrays.asList(
				I18n.format("littleMaidMob.contract.button"),
				ItemMaidContract.hasNothing(entitylittlemaid) ? TextFormatting.GRAY + I18n.format("littleMaidMob.contract.button.below")
						: TextFormatting.RED + I18n.format("littleMaidMob.contract.button.notempty")))).visible = Rule.CONTRACT.isOnHere();

		addButton(new GuiButtonIcon(BUTTON_MANAGER, guiLeft + xSize + 2, guiTop, () -> new ItemStack(Items.WRITABLE_BOOK),
				() -> Collections.singletonList(I18n.format("littleMaidMob.gui.manager.title"))));

		List<AddonButtons.Entry> added = AddonButtons.all();
		for (int i = 0; i < added.size(); i++) {
			AddonButtons.Entry entry = added.get(i);
			addButton(new GuiButtonIcon(BUTTON_ADDON + i, guiLeft + xSize + 2, guiTop + 22 * (i + 1), () -> entry.icon(entitylittlemaid),
					() -> entry.tooltip(entitylittlemaid))).visible = entry.isShown(entitylittlemaid);
		}

		pageButtons[0] = addButton(new GuiButtonNextPage(BUTTON_MODEL_PREVIOUS, guiLeft + 26, guiTop + 8, false));
		pageButtons[1] = addButton(new GuiButtonNextPage(BUTTON_MODEL_NEXT, guiLeft + 55, guiTop + 8, true));
		pageButtons[2] = addButton(new GuiButtonNextPage(BUTTON_ARMOR_PREVIOUS, guiLeft + 26, guiTop + 47, false));
		pageButtons[3] = addButton(new GuiButtonNextPage(BUTTON_ARMOR_NEXT, guiLeft + 55, guiTop + 47, true));

		String[] layers = {"inner", "innerlight", "outer", "outerlight"};
		for (int i = 0; i < 4; i++) {
			layerButtons[i] = addButton(new GuiButtonArmorToggle(BUTTON_ARMOR_LAYER + i, guiLeft + i * 16, guiTop - 16,
					"littleMaidMob.gui.toggle." + layers[i], entitylittlemaid.isArmorVisible(i))).setNode(i / 2).setLight(i % 2);
		}
		boostMinus = addButton(new GuiButtonBoostChange(BUTTON_BOOST_MINUS, guiLeft + 96, guiTop - 16, "")).setInverse(true);
		boostPlus = addButton(new GuiButtonBoostChange(BUTTON_BOOST_PLUS, guiLeft + xSize - 16, guiTop - 16, ""));
		updateButtons();
	}

	private void updateButtons() {
		for (int i = 0; i < 4; i++) {
			layerButtons[i].toggle = entitylittlemaid.isArmorVisible(i);
		}
		for (GuiButton button : buttonList) {
			if (button.id >= BUTTON_ADDON) {
				button.visible = AddonButtons.all().get(button.id - BUTTON_ADDON).isShown(entitylittlemaid);
			}
		}
		for (GuiButton button : buttonList) {
			if (button.id == BUTTON_CONTRACT) {
				button.visible = Rule.CONTRACT.isOnHere();
				button.enabled = ItemMaidContract.hasNothing(entitylittlemaid);
			}
		}
		int boost = entitylittlemaid.getExpBooster();
		boostMinus.setEnabled(boost > 1);
		boostPlus.setEnabled(boost < ExperienceUtil.getBoosterLimit(entitylittlemaid.getMaidLevel()));
	}

	@Override
	public void updateScreen() {
		super.updateScreen();
		updateCounter++;
		updateButtons();
	}

	// ------------------------------------------------------------------ what she does

	/** A look whose pack is missing, not allowed or faulty is named, so that the player knows what to look for. */
	private static String modelText(String key, String name) {
		String text = I18n.format(key, name);
		return ModelManager.instance.getTextureBox(name) != null ? text : text + TextFormatting.RED + " " + I18n.format("littleMaidMob.gui.text.missing");
	}

	private ItemStack movementIcon() {
		if (!entitylittlemaid.isFreedom()) {
			return new ItemStack(Items.LEAD);
		}
		return entitylittlemaid.isGuarding() ? new ItemStack(Blocks.OAK_FENCE) : new ItemStack(entitylittlemaid.isTracer() ? Items.REDSTONE : Items.FEATHER);
	}

	private static String movementName(int movement) {
		String[] names = {"escort", "freedom", "tracer", "guard"};
		return I18n.format("littleMaidMob.gui.movement." + names[movement]);
	}

	/** Escort, freedom, guard, tracer. Without redstone there is no tracer. */
	private int nextMovement() {
		switch (entitylittlemaid.getMovement()) {
		case EntityLittleMaid.MOVE_ESCORT:
			return EntityLittleMaid.MOVE_FREEDOM;
		case EntityLittleMaid.MOVE_FREEDOM:
			if (Rule.GUARD.isOnHere()) {
				return EntityLittleMaid.MOVE_GUARD;
			}
			// Without guards the next one is the tracer.
		case EntityLittleMaid.MOVE_GUARD:
			return hasRedstone() ? EntityLittleMaid.MOVE_TRACER : EntityLittleMaid.MOVE_ESCORT;
		default:
			return EntityLittleMaid.MOVE_ESCORT;
		}
	}

	private boolean hasRedstone() {
		return !Rule.TRACER.isOnHere() || mc.player.capabilities.isCreativeMode || mc.player.inventory.hasItemStack(new ItemStack(Items.REDSTONE));
	}

	private List<String> movementTooltip() {
		List<String> text = new ArrayList<>();
		text.add(I18n.format("littleMaidMob.gui.button.movement", movementName(entitylittlemaid.getMovement())));
		int next = nextMovement();
		text.add(TextFormatting.GRAY + I18n.format("littleMaidMob.gui.button.movement.next", movementName(next)));
		if (Rule.TRACER.isOnHere() && entitylittlemaid.getMovement() == (Rule.GUARD.isOnHere() ? EntityLittleMaid.MOVE_GUARD : EntityLittleMaid.MOVE_FREEDOM)) {
			text.add((next == EntityLittleMaid.MOVE_TRACER ? TextFormatting.GRAY : TextFormatting.RED) + I18n.format("littleMaidMob.gui.button.movement.redstone"));
		}
		return text;
	}

	/** For example "Escort: Fencer". What stops her from working comes first. */
	private String statusText() {
		String job = entitylittlemaid.getMaidModeString(entitylittlemaid.getMaidModeInt());
		String state = entitylittlemaid.getMaidModeString();
		String first = state.equals("Strike") || state.equals("Wait") ? I18n.format("littleMaidMob.mode." + state) : movementName(entitylittlemaid.getMovement());
		// Escorter means that she has no job.
		return job.isEmpty() || job.equals("Escorter") ? first : first + ": " + I18n.format("littleMaidMob.mode." + job);
	}

	// ------------------------------------------------------------------ drawing

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		boolean overPicture = isPointInRegion(PICTURE_X, PICTURE_Y, PICTURE_WIDTH, PICTURE_HEIGHT, mouseX, mouseY);
		for (GuiButton button : pageButtons) {
			button.visible = overPicture && entitylittlemaid.canChangeModel();
		}
		drawDefaultBackground();
		super.drawScreen(mouseX, mouseY, partialTicks);

		List<String> tooltip = tooltipAt(mouseX, mouseY);
		if (tooltip != null) {
			drawHoveringText(tooltip, mouseX, mouseY);
		} else {
			renderHoveredToolTip(mouseX, mouseY);
		}
	}

	private List<String> tooltipAt(int mouseX, int mouseY) {
		for (GuiButton button : buttonList) {
			if (button instanceof GuiButtonIcon && button.isMouseOver()) {
				return ((GuiButtonIcon) button).getTooltip();
			}
			if (button instanceof GuiButtonArmorToggle && button.isMouseOver()) {
				return Collections.singletonList(((GuiButtonArmorToggle) button).getTooltip());
			}
		}
		if (isPointInRegion(PICTURE_X, PICTURE_Y, PICTURE_WIDTH, PICTURE_HEIGHT, mouseX, mouseY)) {
			Set<String> text = new LinkedHashSet<>();
			text.add(modelText("littleMaidMob.gui.text.model", entitylittlemaid.getModelNameMain()));
			for (int piece = 3; piece >= 0; piece--) {
				text.add(modelText("littleMaidMob.gui.text.armormodel", entitylittlemaid.getModelNameArmor(piece)));
			}
			return new ArrayList<>(text);
		}
		if (isPointInRegion(INFO_X, HEALTH_Y, INFO_WIDTH, 17, mouseX, mouseY)) {
			return Arrays.asList(
					I18n.format("littleMaidMob.gui.text.health", MathHelper.ceil(entitylittlemaid.getHealth()), MathHelper.ceil(entitylittlemaid.getMaxHealth())),
					I18n.format("littleMaidMob.gui.text.armor", entitylittlemaid.getTotalArmorValue()));
		}
		if (isPointInRegion(INFO_X, LEVEL_Y, INFO_WIDTH, 11, mouseX, mouseY)) {
			return Collections.singletonList(I18n.format("littleMaidMob.gui.text.experience", MathHelper.floor(100 * levelProgress())));
		}
		if (isPointInRegion(96, -16, xSize - 96, 15, mouseX, mouseY)) {
			return Collections.singletonList(I18n.format("littleMaidMob.gui.text.expboost"));
		}
		if (isPointInRegion(7, 62, xSize - 14, 11, mouseX, mouseY)) {
			return Collections.singletonList(statusText());
		}
		return effectTooltip(mouseX, mouseY);
	}

	@Override
	protected void drawGuiContainerForegroundLayer(int mouseX, int mouseY) {
		String title = I18n.format(maidInventory.getName());
		int titleX = xSize - 8 - fontRenderer.getStringWidth(title);
		fontRenderer.drawString(title, titleX, 64, TEXT_COLOR);
		fontRenderer.drawString(shorten(choosingSlots ? I18n.format("littleMaidMob.gui.text.choosing") : statusText(), titleX - 8 - 6), 8, 64, TEXT_COLOR);
		fontRenderer.drawString(I18n.format(playerInventory.getName()), 8, 114, TEXT_COLOR);
		if (choosingSlots) {
			drawChoice();
		}
	}

	/** Protected slots have a green frame, all others are darker. */
	private void drawChoice() {
		GlStateManager.disableLighting();
		GlStateManager.disableDepth();
		GlStateManager.colorMask(true, true, true, false);
		for (Slot slot : inventorySlots.inventorySlots) {
			int x = slot.xPos;
			int y = slot.yPos;
			if (hers(slot) && entitylittlemaid.maidInventory.isProtected(slot.getSlotIndex())) {
				drawRect(x - 1, y - 1, x + 17, y, 0xFF30C030);
				drawRect(x - 1, y + 16, x + 17, y + 17, 0xFF30C030);
				drawRect(x - 1, y, x, y + 16, 0xFF30C030);
				drawRect(x + 16, y, x + 17, y + 16, 0xFF30C030);
			} else {
				drawRect(x, y, x + 16, y + 16, hers(slot) ? 0x90000000 : 0xB0000000);
			}
		}
		GlStateManager.colorMask(true, true, true, true);
		GlStateManager.enableDepth();
	}

	private boolean hers(Slot slot) {
		return slot != null && slot.inventory == maidInventory && slot.getSlotIndex() < InventoryLittleMaid.maxInventorySize;
	}

	private void protect(Slot slot, boolean protect) {
		InventoryLittleMaid hers = entitylittlemaid.maidInventory;
		if (hers(slot) && hers.isProtected(slot.getSlotIndex()) != protect) {
			hers.setProtectedSlots(hers.getProtectedSlots() ^ 1 << slot.getSlotIndex());
			byte[] slots = new byte[4];
			NetworkHelper.setIntToPacket(slots, 0, hers.getProtectedSlots());
			entitylittlemaid.syncNet(EnumPacketMode.SYNC_PROTECTED, slots);
		}
	}

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
		Slot slot = getSlotUnderMouse();
		if (!choosingSlots || slot == null) {
			super.mouseClicked(mouseX, mouseY, button);
		} else if (hers(slot)) {
			protecting = !entitylittlemaid.maidInventory.isProtected(slot.getSlotIndex());
			protect(slot, protecting);
		}
	}

	@Override
	protected void mouseClickMove(int mouseX, int mouseY, int button, long time) {
		if (choosingSlots) {
			protect(getSlotUnderMouse(), protecting);
		} else {
			super.mouseClickMove(mouseX, mouseY, button, time);
		}
	}

	@Override
	protected void mouseReleased(int mouseX, int mouseY, int button) {
		if (!choosingSlots || getSlotUnderMouse() == null) {
			super.mouseReleased(mouseX, mouseY, button);
		}
	}

	@Override
	protected void keyTyped(char character, int key) throws IOException {
		if (!choosingSlots) {
			super.keyTyped(character, key);
		} else if (key == Keyboard.KEY_ESCAPE || mc.gameSettings.keyBindInventory.isActiveAndMatches(key)) {
			choosingSlots = false;
		}
	}

	/** The whole text is in the tooltip. */
	private String shorten(String text, int maxWidth) {
		if (fontRenderer.getStringWidth(text) <= maxWidth) {
			return text;
		}
		return fontRenderer.trimStringToWidth(text, maxWidth - fontRenderer.getStringWidth("...")) + "...";
	}

	@Override
	protected void drawGuiContainerBackgroundLayer(float partialTicks, int mouseX, int mouseY) {
		GlStateManager.color(1F, 1F, 1F, 1F);
		drawPanel();
		for (int slot = 0; slot < InventoryLittleMaid.maxInventorySize; slot++) {
			if (entitylittlemaid.maidInventory.isProtected(slot)) {
				int x = guiLeft + 8 + slot % 9 * 18;
				int y = guiTop + 76 + slot / 9 * 18;
				drawRect(x, y, x + 16, y + 16, 0x4030C030);
			}
		}
		GlStateManager.color(1F, 1F, 1F, 1F);
		drawEffects();
		drawPicture(mouseX, mouseY);
		drawLevel();
		drawHealth();

		drawRect(guiLeft + 112, guiTop - 16, guiLeft + xSize - 16, guiTop, 0x80202020);
		drawCenteredString(fontRenderer, "x" + entitylittlemaid.getExpBooster(), guiLeft + 112 + (xSize - 128) / 2, guiTop - 12, 0xffffff);
		GlStateManager.color(1F, 1F, 1F, 1F);
	}

	private void drawPanel() {
		ResourceLocation packPanel = LittleMaidReengaged.cfg_packInventory ? entitylittlemaid.textureData.getGUITexture() : null;
		mc.getTextureManager().bindTexture(packPanel == null ? PANEL : packPanel);
		drawTexturedModalRect(guiLeft, guiTop, 0, 0, xSize, ySize);
		if (packPanel != null) {
			// Panels of old packs come from a time when she had no hand slots.
			mc.getTextureManager().bindTexture(PANEL);
			drawTexturedModalRect(guiLeft + 115, guiTop + 37, 115, 37, 18, 25);
			drawTexturedModalRect(guiLeft + 151, guiTop + 37, 151, 37, 18, 25);
		}
	}

	/** Large models are made smaller, nothing leaves the field, and a faulty model does not close the game. */
	private void drawPicture(int mouseX, int mouseY) {
		if (pictureFailed) {
			return;
		}
		int scale = MathHelper.clamp((int) (Math.min(45F / entitylittlemaid.height, 40F / entitylittlemaid.width)), 1, 30);
		scale = Math.max(1, (int) (scale / CreatureLook.size(entitylittlemaid)));
		int x = guiLeft + PICTURE_X + PICTURE_WIDTH / 2 - 1;
		int y = guiTop + PICTURE_Y + PICTURE_HEIGHT - 3;
		int factor = new ScaledResolution(mc).getScaleFactor();
		int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
		// Her name is shown above what the player looks at, and he usually looks at her.
		Entity lookedAt = mc.getRenderManager().pointedEntity;
		mc.getRenderManager().pointedEntity = null;
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor((guiLeft + PICTURE_X) * factor, mc.displayHeight - (guiTop + PICTURE_Y + PICTURE_HEIGHT) * factor,
				PICTURE_WIDTH * factor, PICTURE_HEIGHT * factor);
		try {
			GuiInventory.drawEntityOnScreen(x, y, scale, x - mouseX, y - 1.2F * scale - mouseY, entitylittlemaid);
		} catch (RuntimeException | LinkageError e) {
			pictureFailed = true;
			LittleMaidReengaged.LOGGER.error("The model \"{}\" cannot be drawn", entitylittlemaid.getModelNameMain(), e);
			while (GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH) > depth) {
				GlStateManager.popMatrix();
			}
			RenderHelper.disableStandardItemLighting();
		} finally {
			mc.getRenderManager().pointedEntity = lookedAt;
			GL11.glDisable(GL11.GL_SCISSOR_TEST);
			GlStateManager.color(1F, 1F, 1F, 1F);
		}
	}

	private float levelProgress() {
		int level = Math.min(entitylittlemaid.getMaidLevel(), ExperienceUtil.EXP_FUNCTION_MAX - 1);
		float from = ExperienceUtil.getRequiredExpToLevel(level);
		float to = ExperienceUtil.getRequiredExpToLevel(level + 1);
		return MathHelper.clamp((entitylittlemaid.getMaidExperience() - from) / (to - from), 0F, 1F);
	}

	private void drawLevel() {
		int x = guiLeft + INFO_X;
		int y = guiTop + LEVEL_Y;
		drawRect(x, y, x + INFO_WIDTH, y + 11, 0xff373737);
		drawGradientRect(x + 1, y + 1, x + 1 + (int) ((INFO_WIDTH - 2) * levelProgress()), y + 10, 0xff30a030, 0xff207020);
		drawCenteredString(fontRenderer, I18n.format("littleMaidMob.gui.text.level", entitylittlemaid.getMaidLevel()), x + INFO_WIDTH / 2, y + 2, 0xffffff);
		GlStateManager.color(1F, 1F, 1F, 1F);
	}

	/** Ten hearts. Below them: further rows of hearts as a number, and armour, or the air she has left. */
	private void drawHealth() {
		mc.getTextureManager().bindTexture(ICONS);
		int health = MathHelper.ceil(entitylittlemaid.getHealth());
		int maxHealth = MathHelper.ceil(entitylittlemaid.getMaxHealth());
		int fullRows = health <= 0 ? 0 : (health - 1) / 20;
		int inThisRow = health - fullRows * 20;
		int heartsInThisRow = Math.min(10, (maxHealth - fullRows * 20 + 1) / 2);
		int kind = entitylittlemaid.isPotionActive(MobEffects.POISON) ? 36 : entitylittlemaid.isPotionActive(MobEffects.WITHER) ? 72 : 0;
		rand.setSeed(updateCounter * 312871L);
		for (int i = 0; i < heartsInThisRow; i++) {
			int x = guiLeft + INFO_X + i * 7;
			int y = guiTop + HEALTH_Y + (health <= 4 ? rand.nextInt(2) : 0);
			drawTexturedModalRect(x, y, 16, 0, 9, 9);
			if (i * 2 + 1 < inThisRow) {
				drawTexturedModalRect(x, y, 52 + kind, 0, 9, 9);
			} else if (i * 2 + 1 == inThisRow) {
				drawTexturedModalRect(x, y, 61 + kind, 0, 9, 9);
			}
		}

		int y = guiTop + SECOND_ROW_Y;
		if (entitylittlemaid.isInsideOfMaterial(Material.WATER)) {
			int air = entitylittlemaid.getAir();
			int full = MathHelper.ceil((air - 2) * 10.0D / 300.0D);
			int bubbles = MathHelper.ceil(air * 10.0D / 300.0D);
			for (int i = 0; i < bubbles; i++) {
				drawTexturedModalRect(guiLeft + INFO_X + i * 7, y, i < full ? 16 : 25, 18, 9, 9);
			}
			return;
		}
		int armor = entitylittlemaid.getTotalArmorValue();
		if (armor > 0) {
			drawTexturedModalRect(guiLeft + INFO_X, y, 34, 9, 9, 9);
		}
		if (fullRows > 0) {
			drawTexturedModalRect(guiLeft + INFO_X + 40, y, 16, 0, 9, 9);
			drawTexturedModalRect(guiLeft + INFO_X + 40, y, 52 + kind, 0, 9, 9);
		}
		if (armor > 0) {
			fontRenderer.drawString(String.valueOf(armor), guiLeft + INFO_X + 11, y + 1, TEXT_COLOR);
		}
		if (fullRows > 0) {
			fontRenderer.drawString("+" + fullRows * 20, guiLeft + INFO_X + 51, y + 1, TEXT_COLOR);
		}
		GlStateManager.color(1F, 1F, 1F, 1F);
	}

	// ------------------------------------------------------------------ potion effects

	private boolean hasRoomForEffectNames() {
		return guiLeft - GuiButtonIcon.SIZE - 4 >= EFFECT_WIDTH;
	}

	private int effectLeft() {
		return guiLeft - GuiButtonIcon.SIZE - 4 - (hasRoomForEffectNames() ? EFFECT_WIDTH : EFFECT_WIDTH_SMALL);
	}

	private int effectHeight(int count) {
		return count > 5 ? (ySize - 32) / (count - 1) : 33;
	}

	private static String effectName(PotionEffect effect) {
		String name = I18n.format(effect.getEffectName());
		return effect.getAmplifier() > 0 ? name + " " + I18n.format("potion.potency." + effect.getAmplifier()) : name;
	}

	private void drawEffects() {
		Collection<PotionEffect> effects = entitylittlemaid.getActivePotionEffects();
		int x = effectLeft();
		int y = guiTop;
		for (PotionEffect effect : effects) {
			Potion potion = effect.getPotion();
			GlStateManager.color(1F, 1F, 1F, 1F);
			mc.getTextureManager().bindTexture(INVENTORY_BACKGROUND);
			if (hasRoomForEffectNames()) {
				drawTexturedModalRect(x, y, 0, 166, 120, 32);
			} else {
				drawRect(x, y, x + 26, y + 26, 0xc0202020);
				GlStateManager.color(1F, 1F, 1F, 1F);
			}
			int margin = hasRoomForEffectNames() ? 7 : 4;
			if (potion.hasStatusIcon()) {
				int icon = potion.getStatusIconIndex();
				drawTexturedModalRect(x + margin - 1, y + margin, icon % 8 * 18, 198 + icon / 8 * 18, 18, 18);
			}
			potion.renderInventoryEffect(effect, this, x, y, zLevel);
			if (hasRoomForEffectNames()) {
				fontRenderer.drawStringWithShadow(shorten(effectName(effect), 88), x + 28, y + 6, 0xffffff);
				fontRenderer.drawStringWithShadow(Potion.getPotionDurationString(effect, 1F), x + 28, y + 16, 0x7f7f7f);
			}
			y += effectHeight(effects.size());
		}
		GlStateManager.color(1F, 1F, 1F, 1F);
	}

	private List<String> effectTooltip(int mouseX, int mouseY) {
		List<PotionEffect> effects = new ArrayList<>(entitylittlemaid.getActivePotionEffects());
		int width = hasRoomForEffectNames() ? EFFECT_WIDTH - 4 : EFFECT_WIDTH_SMALL - 2;
		if (effects.isEmpty() || mouseX < effectLeft() || mouseX >= effectLeft() + width || mouseY < guiTop) {
			return null;
		}
		int index = (mouseY - guiTop) / effectHeight(effects.size());
		if (index >= effects.size()) {
			return null;
		}
		return Arrays.asList(effectName(effects.get(index)), Potion.getPotionDurationString(effects.get(index), 1F));
	}

	// ------------------------------------------------------------------ clicks

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		switch (button.id) {
		case BUTTON_MODEL_PREVIOUS:
			entitylittlemaid.setNextTexturePackege(0);
			modelChanged();
			break;
		case BUTTON_MODEL_NEXT:
			entitylittlemaid.setPrevTexturePackege(0);
			modelChanged();
			break;
		case BUTTON_ARMOR_PREVIOUS:
			entitylittlemaid.setNextTexturePackege(1);
			modelChanged();
			break;
		case BUTTON_ARMOR_NEXT:
			entitylittlemaid.setPrevTexturePackege(1);
			modelChanged();
			break;
		case BUTTON_MODEL:
			mc.displayGuiScreen(new GuiLookBrowser(this, entitylittlemaid, availableColors()));
			break;
		case BUTTON_VOICE:
			mc.displayGuiScreen(new GuiVoiceBrowser(this, entitylittlemaid));
			break;
		case BUTTON_MANAGER:
			mc.displayGuiScreen(new GuiMaidManager(this));
			break;
		case BUTTON_TARGETS:
			mc.displayGuiScreen(new GuiTargets(this));
			break;
		case BUTTON_MOVEMENT:
			entitylittlemaid.syncNet(EnumPacketMode.SERVER_CHAMGE_FREEDOM, new byte[] {(byte) nextMovement()});
			break;
		case BUTTON_TEMPER:
			entitylittlemaid.syncNet(EnumPacketMode.SERVER_AGGRESSIVE, new byte[] {(byte) (entitylittlemaid.isAggressive() ? 0 : 1)});
			break;
		case BUTTON_PROTECT:
			choosingSlots = !choosingSlots;
			break;
		case BUTTON_CONTRACT:
			mc.displayGuiScreen(new GuiYesNo(this, I18n.format("littleMaidMob.contract.ask", entitylittlemaid.getName()), I18n.format("littleMaidMob.contract.ask.below"),
					I18n.format("littleMaidMob.contract.yes"), I18n.format("gui.cancel"), BUTTON_CONTRACT));
			break;
		case BUTTON_BOOST_MINUS:
			setBoost(entitylittlemaid.getExpBooster() - 1);
			break;
		case BUTTON_BOOST_PLUS:
			setBoost(entitylittlemaid.getExpBooster() + 1);
			break;
		default:
			if (button.id >= BUTTON_ADDON && button.id < BUTTON_ADDON + AddonButtons.all().size()) {
				LMRNetwork.sendAction(entitylittlemaid, AddonButtons.all().get(button.id - BUTTON_ADDON).action);
				break;
			}
			if (button.id >= BUTTON_ARMOR_LAYER && button.id < BUTTON_ARMOR_LAYER + 4) {
				GuiButtonArmorToggle clicked = layerButtons[button.id - BUTTON_ARMOR_LAYER];
				clicked.toggle = !clicked.toggle;
				entitylittlemaid.setMaidArmorVisible(layerButtons[0].toggle, layerButtons[1].toggle, layerButtons[2].toggle, layerButtons[3].toggle);
				entitylittlemaid.syncMaidArmorVisible();
			}
			break;
		}
	}

	@Override
	public void confirmClicked(boolean yes, int question) {
		mc.displayGuiScreen(this);
		if (yes && question == BUTTON_CONTRACT) {
			// The server closes this screen.
			entitylittlemaid.syncNet(EnumPacketMode.SERVER_CONTRACT, new byte[0]);
		}
	}

	private void modelChanged() {
		pictureFailed = false;
		entitylittlemaid.setTextureNames();
		entitylittlemaid.syncModelNames();
	}

	private void setBoost(int boost) {
		entitylittlemaid.setExpBooster(boost);
		entitylittlemaid.syncExpBoost();
	}

	/** One bit for each colour the player has a dye for. */
	private int availableColors() {
		if (!Rule.DYES.isOnHere() || mc.player.capabilities.isCreativeMode) {
			return 0xffff;
		}
		int colors = 0;
		for (ItemStack stack : mc.player.inventory.mainInventory) {
			if (stack.getItem() == Items.DYE) {
				colors |= 1 << (15 - stack.getItemDamage());
			}
		}
		return colors;
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		entitylittlemaid.onGuiClosed();
	}
}
