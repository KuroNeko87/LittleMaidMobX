package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.network.TargetList;
import net.blacklab.lmr.util.IFF;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.gui.inventory.GuiInventory;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.registry.EntityEntry;

/** Whom the maids of this player may fight: when, with what, and what they stay away from. It counts for all of his maids. */
public class GuiTargets extends GuiBrowser<GuiTargets.Entry> {

	static class Entry {
		final String name;
		final String title;
		final String id;
		final int standard;
		final int before;
		int rule;

		Entry(String name, String title, String id, int rule, int standard) {
			this.name = name;
			this.title = title;
			this.id = id;
			this.standard = standard;
			this.before = rule;
			this.rule = rule;
		}
	}

	private static final int DEFAULTS = 10;
	private static final int ONLY_CHANGED = 11;
	private static final int PICTURE = 30;
	private static final int SLOT = 22;
	private static final int FORBIDDEN = IFF.NO_MELEE | IFF.NO_RANGED;

	private final List<Entry> entries = new ArrayList<>();
	private final Map<String, EntityLivingBase> pictures = new HashMap<>();
	private boolean onlyChanged;
	private boolean mayCreate;

	public GuiTargets(GuiScreen parent) {
		super(parent);
		LMRNetwork.sendToServer(EnumPacketMode.SERVER_REQUEST_TARGETS, new byte[0]);
	}

	/** A part of the list. The server knows it, this game only knows the pictures and names in the player's language. */
	public void receive(Collection<TargetList.Entry> part) {
		for (TargetList.Entry entry : part) {
			String base = IFF.baseName(entry.name());
			EntityEntry creature = IFF.creatures().get(base);
			if (creature == null || entry.name().equals("ArmorStand")) {
				continue;
			}
			String key = "entity." + base + ".name";
			String title = I18n.hasKey(key) ? I18n.format(key) : base;
			if (!base.equals(entry.name())) {
				title = I18n.format("littleMaidMob.gui.targets" + entry.name().substring(base.length()).replace(':', '.').toLowerCase(java.util.Locale.ROOT), title);
			}
			entries.add(new Entry(entry.name(), title, String.valueOf(creature.getRegistryName()), entry.rule(), entry.standard()));
		}
		entries.sort((a, b) -> a.title.compareToIgnoreCase(b.title));
		refresh();
	}

	// ------------------------------------------------------------------ the list

	@Override
	protected String title() {
		return I18n.format("littleMaidMob.gui.targets.title");
	}

	@Override
	protected String searchHint() {
		return I18n.format("littleMaidMob.gui.targets.search");
	}

	@Override
	protected List<Entry> entries() {
		if (!onlyChanged) {
			return entries;
		}
		List<Entry> changed = new ArrayList<>(entries);
		changed.removeIf(entry -> entry.rule == entry.standard);
		return changed;
	}

	@Override
	protected String[] texts(Entry entry) {
		return new String[] {entry.title, entry.id};
	}

	@Override
	protected int rowHeight() {
		return 30;
	}

	@Override
	protected int wantedWidth() {
		return 300;
	}

	@Override
	protected int headHeight() {
		return 22;
	}

	/** Nothing is chosen here: each row has its own buttons. */
	@Override
	protected boolean isChosen(Entry entry) {
		return false;
	}

	@Override
	public void initGui() {
		super.initGui();
		int y = listTop - 27;
		addButton(new GuiButton(ONLY_CHANGED, listLeft - 4, y, 120, 20, I18n.format("littleMaidMob.gui.targets." + (onlyChanged ? "showall" : "showchanged"))));
		addButton(new GuiButton(DEFAULTS, listLeft + 118, y, 120, 20, I18n.format("littleMaidMob.gui.targets.defaults")));
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == ONLY_CHANGED) {
			onlyChanged = !onlyChanged;
			initGui();
		} else if (button.id == DEFAULTS) {
			entries.forEach(entry -> entry.rule = entry.standard);
			refresh();
		} else {
			super.actionPerformed(button);
		}
	}

	// ------------------------------------------------------------------ the three buttons of a row

	/** 0 attack, 1 weapon, 2 distance, or -1. */
	private int columnAt(int x, int y) {
		int column = x - (listWidth - 3 * SLOT - 2);
		return column < 0 || column >= 3 * SLOT || column % SLOT >= GuiButtonIcon.SIZE || y < 4 || y >= 4 + GuiButtonIcon.SIZE ? -1 : column / SLOT;
	}

	private static int next(int rule, int column, int step) {
		if (column == 0) {
			return rule & ~3 | Math.floorMod((rule & 3) + step, 3);
		}
		if (column == 1) {
			int[] choices = {0, IFF.NO_MELEE, IFF.NO_RANGED};
			int now = (rule & IFF.NO_MELEE) != 0 ? 1 : (rule & IFF.NO_RANGED) != 0 ? 2 : 0;
			return rule & ~FORBIDDEN | choices[Math.floorMod(now + step, 3)];
		}
		return rule ^ IFF.KEEP_AWAY;
	}

	@Override
	protected boolean clickRow(Entry entry, int x, int y, int button) {
		int column = columnAt(x, y);
		if (column >= 0 && button <= 1) {
			entry.rule = next(entry.rule, column, button == 0 ? 1 : -1);
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
		}
		return false;
	}

	private static String[] keys(int rule) {
		String[] attack = {"enemy", "neutral", "friend"};
		return new String[] {attack[rule & 3], (rule & IFF.NO_MELEE) != 0 ? "nomelee" : (rule & IFF.NO_RANGED) != 0 ? "noranged" : "anyweapon",
				(rule & IFF.KEEP_AWAY) != 0 ? "away" : "near"};
	}

	@Override
	protected List<String> tooltip(Entry entry, int x, int y) {
		int column = columnAt(x, y);
		if (column < 0) {
			return entry.rule == entry.standard ? null : Arrays.asList(entry.title, TextFormatting.YELLOW + I18n.format("littleMaidMob.gui.targets.changed"));
		}
		return Arrays.asList(I18n.format("littleMaidMob.gui.targets." + keys(entry.rule)[column]),
				TextFormatting.GRAY + I18n.format("littleMaidMob.gui.targets.next", I18n.format("littleMaidMob.gui.targets." + keys(next(entry.rule, column, 1))[column])));
	}

	@Override
	protected void done() {
		List<TargetList.Entry> changed = new ArrayList<>();
		for (Entry entry : entries) {
			if (entry.rule != entry.before) {
				changed.add(new TargetList.Entry(entry.name, entry.rule == entry.standard ? TargetList.AS_DEFAULT : entry.rule, 0));
			}
		}
		for (byte[] part : TargetList.write(changed)) {
			LMRNetwork.sendToServer(EnumPacketMode.SERVER_CHANGE_TARGETS, part);
		}
	}

	// ------------------------------------------------------------------ drawing

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		// Creatures of other mods can be slow to make: one in each frame.
		mayCreate = true;
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	@Override
	protected void drawRow(Entry entry, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks) {
		drawRect(x, y, x + listWidth, y + rowHeight() - 1, over ? 0xFF505050 : 0xFF303030);
		drawRect(x, y, x + PICTURE, y + rowHeight() - 1, 0xFF596070);
		int textWidth = listWidth - PICTURE - 3 * SLOT - 10;
		drawString(fontRenderer, fontRenderer.trimStringToWidth(entry.title, textWidth), x + PICTURE + 4, y + 5, entry.rule == entry.standard ? 0xFFFFFF : 0xFFFF80);
		drawString(fontRenderer, fontRenderer.trimStringToWidth(entry.id, textWidth), x + PICTURE + 4, y + 16, 0x909090);

		ItemStack none = ItemStack.EMPTY;
		ItemStack no = new ItemStack(Blocks.BARRIER);
		int attack = entry.rule & 3;
		drawChoice(x, y, 0, mouseX, mouseY, new ItemStack(attack == IFF.iff_Enemy ? Items.IRON_SWORD : Items.SHIELD), none, attack == IFF.iff_Friendry ? no : null);
		drawChoice(x, y, 1, mouseX, mouseY, (entry.rule & IFF.NO_MELEE) != 0 ? new ItemStack(Items.IRON_SWORD) : (entry.rule & IFF.NO_RANGED) != 0 ? new ItemStack(Items.BOW) : none,
				(entry.rule & FORBIDDEN) != 0 ? no : none, null);
		drawChoice(x, y, 2, mouseX, mouseY, (entry.rule & IFF.KEEP_AWAY) != 0 ? new ItemStack(Items.SKULL, 1, 4) : none, none, null);
		drawPicture(entry, x, y);
	}

	/** @param instead drawn alone, if it is not null */
	private void drawChoice(int x, int y, int column, int mouseX, int mouseY, ItemStack item, ItemStack above, ItemStack instead) {
		int left = x + listWidth - 3 * SLOT - 2 + column * SLOT;
		new GuiButtonIcon(0, left, y + 4, () -> instead != null ? instead : item, () -> null).drawButton(mc, mouseX, mouseY, 0F);
		if (instead == null && !above.isEmpty()) {
			RenderHelper.enableGUIStandardItemLighting();
			GlStateManager.disableDepth();
			// Small, in the corner, so that the weapon below can still be seen.
			GlStateManager.pushMatrix();
			GlStateManager.translate(left + 9F, y + 13F, 0F);
			GlStateManager.scale(0.65F, 0.65F, 1F);
			mc.getRenderItem().renderItemIntoGUI(above, 0, 0);
			GlStateManager.popMatrix();
			GlStateManager.enableDepth();
			RenderHelper.disableStandardItemLighting();
		}
		GlStateManager.disableLighting();
	}

	private EntityLivingBase creature(Entry entry) {
		String base = IFF.baseName(entry.name);
		if (!pictures.containsKey(base)) {
			if (!mayCreate) {
				return null;
			}
			mayCreate = false;
			Entity made = null;
			try {
				made = IFF.creatures().get(base).newInstance(mc.world);
			} catch (RuntimeException | LinkageError e) {
				LittleMaidReengaged.LOGGER.warn("{} cannot be shown", entry.id, e);
			}
			pictures.put(base, made instanceof EntityLivingBase ? (EntityLivingBase) made : null);
		}
		return pictures.get(base);
	}

	/** Nothing leaves its field, and a creature that cannot be drawn is not tried again. */
	private void drawPicture(Entry entry, int x, int y) {
		EntityLivingBase creature = creature(entry);
		if (creature == null) {
			return;
		}
		int top = Math.max(y, listTop);
		int bottom = Math.min(y + rowHeight() - 1, listTop + listHeight);
		int factor = new ScaledResolution(mc).getScaleFactor();
		GL11.glScissor(x * factor, mc.displayHeight - bottom * factor, PICTURE * factor, Math.max(0, bottom - top) * factor);
		int scale = MathHelper.clamp((int) Math.min(23F / creature.height, 24F / creature.width), 1, 18);
		int depth = GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH);
		Entity lookedAt = mc.getRenderManager().pointedEntity;
		mc.getRenderManager().pointedEntity = null;
		try {
			GlStateManager.enableDepth();
			GuiInventory.drawEntityOnScreen(x + PICTURE / 2, y + rowHeight() - 4, scale, -30F, -5F, creature);
		} catch (RuntimeException | LinkageError e) {
			pictures.put(IFF.baseName(entry.name), null);
			LittleMaidReengaged.LOGGER.warn("{} cannot be shown", entry.id, e);
			while (GL11.glGetInteger(GL11.GL_MODELVIEW_STACK_DEPTH) > depth) {
				GlStateManager.popMatrix();
			}
			mc.getRenderManager().setRenderShadow(true);
			RenderHelper.disableStandardItemLighting();
		} finally {
			mc.getRenderManager().pointedEntity = lookedAt;
			GL11.glScissor(listLeft * factor, mc.displayHeight - (listTop + listHeight) * factor, listWidth * factor, listHeight * factor);
			GlStateManager.color(1F, 1F, 1F, 1F);
		}
	}
}
