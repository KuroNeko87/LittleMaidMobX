package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.maidmodel.TextureBox;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.network.MaidList;
import net.blacklab.lmr.registry.MaidState;
import net.blacklab.lmr.rules.Rule;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.entity.Entity;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.init.SoundEvents;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.TextFormatting;

/**
 * All maids of this player: where they are, how they are and what they do. The server sends the list again every two seconds.
 * Three buttons for each: her inventory, wait or go on, and come here.
 */
public class GuiMaidManager extends GuiBrowser<MaidList.Entry> {

	private static final int CALL_ALL = 10;
	private static final int SHOW_DEAD = 11;
	private static final int PICTURE = 30;
	private static final int SLOT = 22;
	private static final int PERIOD = 40;
	private static final double REACH_SQ = 64D;

	private List<MaidList.Entry> maids = Collections.emptyList();
	private final List<MaidList.Entry> arriving = new ArrayList<>();
	private final MaidDoll doll;
	private final CreaturePictures creatures = new CreaturePictures();
	private boolean complete;
	private boolean mayCall;
	private boolean farOrders;
	private boolean showDead;
	private int untilNext;
	private GuiButton callAll;
	private GuiButton deadButton;

	public GuiMaidManager(GuiScreen parent) {
		super(parent);
		doll = new MaidDoll(net.minecraft.client.Minecraft.getMinecraft().world, true);
	}

	// ------------------------------------------------------------------ the list

	@Override
	public void updateScreen() {
		super.updateScreen();
		if (--untilNext <= 0) {
			untilNext = PERIOD;
			LMRNetwork.sendToServer(EnumPacketMode.SERVER_REQUEST_MAIDS, new byte[0]);
		}
	}

	/** One part. The list changes only when all have arrived. */
	public void receive(byte[] part) {
		if (part.length == 0) {
			return;
		}
		if ((part[0] & MaidList.FIRST) != 0) {
			arriving.clear();
		}
		arriving.addAll(MaidList.read(part));
		if ((part[0] & MaidList.LAST) != 0) {
			complete = true;
			mayCall = (part[0] & MaidList.MAY_CALL) != 0;
			farOrders = (part[0] & MaidList.FAR_ORDERS) != 0;
			maids = new ArrayList<>(arriving);
			// Not by distance: a row must not move away under the mouse.
			maids.sort(Comparator.comparingInt((MaidList.Entry maid) -> group(maid.state())).thenComparing(MaidList.Entry::name, String.CASE_INSENSITIVE_ORDER)
					.thenComparing(MaidList.Entry::maid));
			refresh();
			updateButtons();
		}
	}

	private static int group(MaidState state) {
		switch (state) {
		case LOADED:
		case REVIVING:
			return 0;
		case NOT_FOUND:
		case REMOVED:
			return 1;
		case DEAD:
			return 3;
		default:
			return 2;
		}
	}

	@Override
	protected List<MaidList.Entry> entries() {
		List<MaidList.Entry> list = new ArrayList<>(maids);
		if (!showDead) {
			list.removeIf(maid -> maid.state() == MaidState.DEAD);
		}
		return list;
	}

	@Override
	protected String title() {
		return I18n.format("littleMaidMob.gui.manager.title");
	}

	@Override
	protected String searchHint() {
		return I18n.format("littleMaidMob.gui.manager.search");
	}

	@Override
	protected String emptyText() {
		return !complete ? I18n.format("littleMaidMob.gui.manager.loading") : maids.isEmpty() ? I18n.format("littleMaidMob.gui.manager.empty") : super.emptyText();
	}

	@Override
	protected String[] texts(MaidList.Entry maid) {
		return new String[] {maid.name(), status(maid), dimension(maid), maid.look()};
	}

	@Override
	protected int rowHeight() {
		return 38;
	}

	@Override
	protected int wantedWidth() {
		return 330;
	}

	@Override
	protected int headHeight() {
		return 22;
	}

	@Override
	protected boolean actsAtOnce() {
		return true;
	}

	@Override
	protected boolean isChosen(MaidList.Entry maid) {
		return false;
	}

	@Override
	protected void done() {
	}

	// ------------------------------------------------------------------ buttons above the list

	@Override
	public void initGui() {
		super.initGui();
		int y = listTop - 27;
		callAll = addButton(new GuiButton(CALL_ALL, listLeft - 4, y, 120, 20, I18n.format("littleMaidMob.gui.manager.callall")));
		deadButton = addButton(new GuiButton(SHOW_DEAD, listLeft + 118, y, 120, 20, ""));
		updateButtons();
	}

	private void updateButtons() {
		long dead = maids.stream().filter(maid -> maid.state() == MaidState.DEAD).count();
		callAll.visible = mayCall;
		deadButton.visible = dead > 0;
		deadButton.displayString = showDead ? I18n.format("littleMaidMob.gui.manager.hidelost") : I18n.format("littleMaidMob.gui.manager.showlost", dead);
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == CALL_ALL) {
			act(isShiftKeyDown() ? MaidList.CALL_EVERYONE : MaidList.CALL_ALL, null);
		} else if (button.id == SHOW_DEAD) {
			showDead = !showDead;
			updateButtons();
			refresh();
		} else {
			super.actionPerformed(button);
		}
	}

	@Override
	protected List<String> headTooltip(int mouseX, int mouseY) {
		return !callAll.visible || !callAll.isMouseOver() ? null : Arrays.asList(I18n.format("littleMaidMob.gui.manager.callall.below"),
				TextFormatting.GRAY + I18n.format("littleMaidMob.gui.manager.callall.shift"));
	}

	private void act(int action, MaidList.Entry maid) {
		LMRNetwork.sendMaidAction(action, maid == null ? null : maid.maid());
		// The answer shows what came of it.
		untilNext = 6;
	}

	// ------------------------------------------------------------------ the three buttons of a row

	private boolean here(MaidList.Entry maid) {
		return maid.state() == MaidState.LOADED && maid.dimension() == mc.player.dimension;
	}

	private double distanceSq(MaidList.Entry maid) {
		return mc.player.getDistanceSqToCenter(maid.position());
	}

	private boolean canDo(MaidList.Entry maid, int column) {
		if (!here(maid)) {
			return column == 1 && farOrders && !maid.strike() && (maid.state() == MaidState.LOADED || maid.state() == MaidState.UNLOADED);
		}
		return column == 0 ? distanceSq(maid) <= REACH_SQ : !maid.strike() && (column == 1 || mayCall);
	}

	private int columnAt(int x, int y) {
		int column = x - (listWidth - 3 * SLOT - 2);
		return column < 0 || column >= (mayCall ? 3 : 2) * SLOT || column % SLOT >= GuiButtonIcon.SIZE || y < 8 || y >= 8 + GuiButtonIcon.SIZE ? -1 : column / SLOT;
	}

	@Override
	protected boolean clickRow(MaidList.Entry maid, int x, int y, int button) {
		int column = columnAt(x, y);
		if (button == 0 && column >= 0 && canDo(maid, column)) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
			act(column == 0 ? MaidList.OPEN : column == 2 ? MaidList.CALL : maid.waiting() ? MaidList.FOLLOW : MaidList.WAIT, maid);
		}
		return false;
	}

	@Override
	protected List<String> tooltip(MaidList.Entry maid, int x, int y) {
		int column = columnAt(x, y);
		if (column < 0) {
			String below = "littleMaidMob.gui.manager.state." + maid.state().name().toLowerCase(Locale.ROOT) + ".below";
			return I18n.hasKey(below) ? fontRenderer.listFormattedStringToWidth(I18n.format(below), 200) : null;
		}
		String[] keys = {"open", maid.waiting() ? "follow" : "wait", "call"};
		String text = I18n.format("littleMaidMob.gui.manager." + keys[column]);
		if (canDo(maid, column)) {
			return here(maid) || maid.state() == MaidState.LOADED ? Collections.singletonList(text)
					: Arrays.asList(text, TextFormatting.GRAY + I18n.format("littleMaidMob.gui.manager.later"));
		}
		String why = maid.state() != MaidState.LOADED ? "away" : maid.dimension() != mc.player.dimension ? "otherdimension" : column == 0 ? "open.far" : "strike";
		return Arrays.asList(TextFormatting.GRAY + text, TextFormatting.RED + I18n.format("littleMaidMob.gui.manager." + why));
	}

	// ------------------------------------------------------------------ texts

	/** For example "Escort: Fencer". If she is not in the world, that is what she did last. */
	private static String status(MaidList.Entry maid) {
		if (maid.state() == MaidState.LOADED) {
			return work(maid);
		}
		String state = I18n.format("littleMaidMob.gui.manager.state." + maid.state().name().toLowerCase(Locale.ROOT));
		return maid.state() == MaidState.UNLOADED ? state + " (" + work(maid) + (maid.ordered() ? ", " + I18n.format("littleMaidMob.gui.manager.ordered") : "") + ")" : state;
	}

	private static String work(MaidList.Entry maid) {
		String[] movements = {"escort", "freedom", "tracer", "guard"};
		String first = maid.strike() ? I18n.format("littleMaidMob.mode.Strike") : maid.waiting() ? I18n.format("littleMaidMob.mode.Wait")
				: I18n.format("littleMaidMob.gui.movement." + movements[MathHelper.clamp(maid.movement(), 0, 3)]);
		return maid.job().isEmpty() || maid.job().equals("Escorter") ? first : first + ": " + I18n.format("littleMaidMob.mode." + maid.job());
	}

	private static String dimension(MaidList.Entry maid) {
		String key = "littleMaidMob.gui.manager.dimension." + maid.dimension();
		return I18n.hasKey(key) ? I18n.format(key) : maid.dimensionName();
	}

	private String place(MaidList.Entry maid) {
		String place = dimension(maid) + "  " + maid.position().getX() + " " + maid.position().getY() + " " + maid.position().getZ();
		if (maid.secondsAgo() > 0) {
			int seconds = maid.secondsAgo();
			String time = seconds < 60 ? I18n.format("littleMaidMob.gui.manager.seconds", seconds)
					: seconds < 3600 ? I18n.format("littleMaidMob.gui.manager.minutes", seconds / 60) : I18n.format("littleMaidMob.gui.manager.hours", seconds / 3600);
			return place + "  " + I18n.format("littleMaidMob.gui.manager.ago", time);
		}
		return here(maid) ? place + "  " + I18n.format("littleMaidMob.gui.manager.blocks", MathHelper.ceil(Math.sqrt(distanceSq(maid)))) : place;
	}

	private static int color(MaidList.Entry maid) {
		switch (maid.state()) {
		case LOADED:
			return maid.strike() ? 0xFFA040 : 0x80FF80;
		case NOT_FOUND:
		case REMOVED:
			return 0xFF6060;
		case REVIVING:
			return 0xFFD060;
		default:
			return 0xA0A0A0;
		}
	}

	// ------------------------------------------------------------------ drawing

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		doll.nextFrame();
		creatures.nextFrame();
		Entity lookedAt = mc.getRenderManager().pointedEntity;
		mc.getRenderManager().pointedEntity = null;
		try {
			super.drawScreen(mouseX, mouseY, partialTicks);
		} finally {
			mc.getRenderManager().pointedEntity = lookedAt;
		}
	}

	@Override
	protected void drawRow(MaidList.Entry maid, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks) {
		int height = rowHeight() - 1;
		drawRect(x, y, x + listWidth, y + height, over ? 0xFF505050 : 0xFF303030);
		drawRect(x, y, x + PICTURE, y + height, 0xFF596070);
		int left = x + PICTURE + 4;
		int textWidth = listWidth - PICTURE - 3 * SLOT - 10;
		String health = "\u2764 " + MathHelper.ceil(maid.health()) + (maid.maxHealth() > 0 ? "/" + MathHelper.ceil(maid.maxHealth()) : "");
		int healthWidth = maid.state() == MaidState.DEAD ? 0 : fontRenderer.getStringWidth(health) + 4;
		drawString(fontRenderer, fontRenderer.trimStringToWidth(maid.name(), textWidth - healthWidth), left, y + 4, 0xFFFFFF);
		if (healthWidth > 0) {
			boolean weak = maid.maxHealth() > 0 && maid.health() < maid.maxHealth() / 3;
			drawString(fontRenderer, health, left + textWidth - healthWidth + 4, y + 4, weak ? 0xFF6060 : 0xFFB0B0);
		}
		drawString(fontRenderer, fontRenderer.trimStringToWidth(status(maid), textWidth), left, y + 15, color(maid));
		drawString(fontRenderer, fontRenderer.trimStringToWidth(place(maid), textWidth), left, y + 26, 0xA0A0A0);

		drawAction(maid, x, y, 0, mouseX, mouseY, new ItemStack(Blocks.CHEST));
		drawAction(maid, x, y, 1, mouseX, mouseY, new ItemStack(maid.waiting() ? Items.LEATHER_BOOTS : Items.SUGAR));
		if (mayCall) {
			drawAction(maid, x, y, 2, mouseX, mouseY, new ItemStack(Items.ENDER_PEARL));
		}

		String creature = maid.creature().isEmpty() || !Rule.CREATURES.isOnHere() ? "" : CreaturePictures.nameOf(maid.creature());
		if (!creature.isEmpty() && !creatures.cannotShow(creature)) {
			creatures.draw(creature, x, y, PICTURE, height, listTop, listTop + listHeight, 18);
			GlStateManager.disableLighting();
			return;
		}
		TextureBox look = MaidDoll.box(maid.look());
		if (!look.isBroken() && doll.dress(look, look.hasColor(maid.color(), true) ? maid.color() : 12, MaidDoll.NOTHING, null, "default")) {
			doll.draw(x + PICTURE / 2F, y + height - 2, PICTURE - 2, height - 4, 20F, 0F, partialTicks);
		}
		GlStateManager.disableLighting();
	}

	private void drawAction(MaidList.Entry maid, int x, int y, int column, int mouseX, int mouseY, ItemStack icon) {
		GuiButtonIcon button = new GuiButtonIcon(0, x + listWidth - 3 * SLOT - 2 + column * SLOT, y + 8, () -> icon, () -> null);
		button.enabled = canDo(maid, column);
		button.drawButton(mc, mouseX, mouseY, 0F);
		GlStateManager.disableLighting();
	}

	@Override
	public void onGuiClosed() {
		super.onGuiClosed();
		doll.close();
	}
}
