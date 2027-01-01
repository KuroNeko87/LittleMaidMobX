package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import net.blacklab.lmr.util.SearchText;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.GuiTextField;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.math.MathHelper;

/**
 * A long list in a panel, with a search box below it. Only the rows in sight are drawn.
 * Usually nothing is changed before the player clicks "Done".
 */
public abstract class GuiBrowser<T> extends GuiScreen {

	private static final int DONE = 1;
	private static final int CANCEL = 2;
	private static final int BAR = 6;
	private static final int BORDER = 4;

	protected final GuiScreen parent;
	protected final List<T> shown = new ArrayList<>();
	private GuiTextField search;
	private String typed = "";
	/** The list, without border and scroll bar. */
	protected int listLeft, listTop, listWidth, listHeight;
	private float scroll;
	private boolean draggingBar;
	private boolean opened;

	protected GuiBrowser(GuiScreen parent) {
		this.parent = parent;
	}

	// ------------------------------------------------------------------ for the lists

	protected abstract String title();

	protected abstract String searchHint();

	protected abstract List<T> entries();

	/** What can be searched. */
	protected abstract String[] texts(T entry);

	protected abstract int rowHeight();

	/** How wide the list should be, if the window allows. */
	protected abstract int wantedWidth();

	/** Room beside the panel, for a picture. */
	protected int sideWidth() {
		return 0;
	}

	/** Room above the list, for buttons. */
	protected int headHeight() {
		return 0;
	}

	/** There is nothing to confirm or to take back. */
	protected boolean actsAtOnce() {
		return false;
	}

	protected String emptyText() {
		return I18n.format("littleMaidMob.gui.browser.none");
	}

	protected abstract boolean isChosen(T entry);

	protected abstract void drawRow(T entry, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks);

	/** @return true if something was chosen with this click, so that a second one means "Done" */
	protected abstract boolean clickRow(T entry, int x, int y, int button);

	protected abstract List<String> tooltip(T entry, int x, int y);

	protected abstract void done();

	// ------------------------------------------------------------------ layout

	@Override
	public void initGui() {
		Keyboard.enableRepeatEvents(true);
		int side = sideWidth();
		listWidth = Math.min(wantedWidth(), width - 2 * BORDER - BAR - 8 - side);
		listLeft = (width - listWidth - BAR - side) / 2;
		listTop = 20 + headHeight() + BORDER;
		listHeight = height - listTop - 50;
		buttonList.clear();
		int y = height - 24;
		int half = (listWidth + BAR - 4) / 2;
		if (actsAtOnce()) {
			buttonList.add(new GuiButton(DONE, listLeft, y, listWidth + BAR, 20, I18n.format("gui.done")));
		} else {
			buttonList.add(new GuiButton(CANCEL, listLeft, y, half, 20, I18n.format("gui.cancel")));
			buttonList.add(new GuiButton(DONE, listLeft + half + 4, y, half, 20, I18n.format("gui.done")));
		}
		search = new GuiTextField(0, fontRenderer, listLeft + 1, height - 42, listWidth + BAR - 2, 14);
		search.setMaxStringLength(64);
		search.setText(typed);
		search.setFocused(true);
		refresh();
		if (!opened) {
			opened = true;
			showChosen();
		}
	}

	/** After a change of the list or of the words typed. */
	protected void refresh() {
		SearchText words = new SearchText(typed);
		shown.clear();
		for (T entry : entries()) {
			if (words.matches(texts(entry))) {
				shown.add(entry);
			}
		}
		scrollTo(scroll);
	}

	protected void showChosen() {
		for (int i = 0; i < shown.size(); i++) {
			if (isChosen(shown.get(i))) {
				scrollTo(i * rowHeight() - (listHeight - rowHeight()) / 2F);
				return;
			}
		}
		scrollTo(0);
	}

	private int range() {
		return Math.max(0, shown.size() * rowHeight() - listHeight);
	}

	private void scrollTo(float position) {
		scroll = MathHelper.clamp(position, 0, range());
	}

	@Override
	public boolean doesGuiPauseGame() {
		// Voices can only be heard while the game runs.
		return false;
	}

	@Override
	public void onGuiClosed() {
		Keyboard.enableRepeatEvents(false);
	}

	@Override
	public void updateScreen() {
		search.updateCursorCounter();
	}

	// ------------------------------------------------------------------ drawing

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRenderer, title(), listLeft + (listWidth + BAR) / 2, 7, 0xFFFFFF);
		int right = listLeft + listWidth + BAR;
		int bottom = listTop + listHeight;
		drawRect(listLeft - BORDER, listTop - BORDER, right + BORDER, height - 25, 0xFFC6C6C6);
		drawRect(listLeft - BORDER, listTop - BORDER, right + BORDER, listTop - BORDER + 1, 0xFFFFFFFF);
		drawRect(listLeft, listTop, right, bottom, 0xFF000000);

		if (draggingBar) {
			if (Mouse.isButtonDown(0)) {
				scrollTo((mouseY - listTop - barHeight() / 2F) / Math.max(1, listHeight - barHeight()) * range());
			} else {
				draggingBar = false;
			}
		}
		T over = entryAt(mouseX, mouseY);
		int factor = new ScaledResolution(mc).getScaleFactor();
		GL11.glEnable(GL11.GL_SCISSOR_TEST);
		GL11.glScissor(listLeft * factor, mc.displayHeight - bottom * factor, listWidth * factor, listHeight * factor);
		for (int i = (int) scroll / rowHeight(); i < shown.size(); i++) {
			int y = rowTop(i);
			if (y >= bottom) {
				break;
			}
			drawRow(shown.get(i), listLeft, y, mouseX, mouseY, shown.get(i) == over, partialTicks);
			GlStateManager.color(1F, 1F, 1F, 1F);
		}
		GL11.glDisable(GL11.GL_SCISSOR_TEST);
		if (shown.isEmpty()) {
			List<String> lines = fontRenderer.listFormattedStringToWidth(emptyText(), listWidth - 20);
			for (int i = 0; i < lines.size(); i++) {
				drawCenteredString(fontRenderer, lines.get(i), listLeft + listWidth / 2, listTop + listHeight / 2 - 5 * lines.size() + 10 * i, 0xA0A0A0);
			}
		}
		if (range() > 0) {
			int y = listTop + Math.round((listHeight - barHeight()) * scroll / range());
			drawRect(right - BAR, listTop, right, bottom, 0xFF303030);
			drawRect(right - BAR + 1, y, right - 1, y + barHeight(), draggingBar ? 0xFFFFFFFF : 0xFFA0A0A0);
		}

		search.drawTextBox();
		if (typed.isEmpty()) {
			drawString(fontRenderer, searchHint(), search.x + 4, search.y + 3, 0x707070);
		}
		String count = String.valueOf(shown.size());
		drawString(fontRenderer, count, search.x + search.width - 4 - fontRenderer.getStringWidth(count), search.y + 3, 0x707070);
		GlStateManager.color(1F, 1F, 1F, 1F);
		super.drawScreen(mouseX, mouseY, partialTicks);
		drawSide(mouseX, mouseY, partialTicks);
		List<String> text = over == null ? headTooltip(mouseX, mouseY) : tooltip(over, mouseX - listLeft, mouseY - rowTop(shown.indexOf(over)));
		if (text != null && !text.isEmpty()) {
			drawHoveringText(text, mouseX, mouseY);
			GlStateManager.disableLighting();
		}
	}

	protected void drawSide(int mouseX, int mouseY, float partialTicks) {
	}

	protected List<String> headTooltip(int mouseX, int mouseY) {
		return null;
	}

	private int barHeight() {
		return Math.max(12, listHeight * listHeight / Math.max(listHeight, shown.size() * rowHeight()));
	}

	private int rowTop(int index) {
		return listTop + index * rowHeight() - (int) scroll;
	}

	private T entryAt(int mouseX, int mouseY) {
		if (mouseX < listLeft || mouseX >= listLeft + listWidth || mouseY < listTop || mouseY >= listTop + listHeight) {
			return null;
		}
		int index = (mouseY - listTop + (int) scroll) / rowHeight();
		return index < shown.size() ? shown.get(index) : null;
	}

	// ------------------------------------------------------------------ mouse and keys

	private T lastClicked;
	private long lastClick;

	@Override
	protected void mouseClicked(int mouseX, int mouseY, int button) throws IOException {
		super.mouseClicked(mouseX, mouseY, button);
		if (mc.currentScreen != this) {
			return;
		}
		search.mouseClicked(mouseX, mouseY, button);
		// There is nothing else to type into.
		search.setFocused(true);
		if (button == 1 && mouseX >= search.x && mouseX < search.x + search.width && mouseY >= search.y && mouseY < search.y + search.height) {
			type("");
		}
		if (range() > 0 && mouseX >= listLeft + listWidth && mouseX < listLeft + listWidth + BAR && mouseY >= listTop && mouseY < listTop + listHeight) {
			draggingBar = true;
			return;
		}
		T entry = entryAt(mouseX, mouseY);
		if (entry != null && clickRow(entry, mouseX - listLeft, mouseY - rowTop(shown.indexOf(entry)), button)) {
			long now = System.currentTimeMillis();
			if (entry == lastClicked && now - lastClick < 250) {
				finish();
			}
			lastClicked = entry;
			lastClick = now;
		}
	}

	@Override
	public void handleMouseInput() throws IOException {
		super.handleMouseInput();
		int wheel = Mouse.getEventDWheel();
		if (wheel != 0) {
			scrollTo(scroll - Integer.signum(wheel) * Math.min(rowHeight(), 48));
		}
	}

	@Override
	protected void keyTyped(char character, int key) throws IOException {
		switch (key) {
		case Keyboard.KEY_ESCAPE:
			mc.displayGuiScreen(parent);
			break;
		case Keyboard.KEY_RETURN:
		case Keyboard.KEY_NUMPADENTER:
			finish();
			break;
		case Keyboard.KEY_UP:
			scrollTo(scroll - rowHeight());
			break;
		case Keyboard.KEY_DOWN:
			scrollTo(scroll + rowHeight());
			break;
		case Keyboard.KEY_PRIOR:
			scrollTo(scroll - listHeight);
			break;
		case Keyboard.KEY_NEXT:
			scrollTo(scroll + listHeight);
			break;
		default:
			if (search.textboxKeyTyped(character, key)) {
				type(search.getText());
			}
			break;
		}
	}

	private void type(String text) {
		if (!text.equals(typed)) {
			typed = text;
			if (!search.getText().equals(text)) {
				search.setText(text);
			}
			refresh();
			showChosen();
		}
	}

	private void finish() {
		done();
		mc.displayGuiScreen(parent);
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == DONE) {
			finish();
		} else if (button.id == CANCEL) {
			mc.displayGuiScreen(parent);
		}
	}
}
