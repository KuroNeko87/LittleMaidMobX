package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.blacklab.lmr.rules.Choices;
import net.blacklab.lmr.rules.Preset;
import net.blacklab.lmr.rules.Rule;
import net.blacklab.lmr.rules.Rules;
import net.minecraft.client.Minecraft;
import net.minecraft.client.audio.PositionedSoundRecord;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.init.SoundEvents;
import net.minecraft.util.text.TextFormatting;

/** Classic or Enhanced, and what shall differ from it. On somebody else's server his rules are shown and cannot be changed. */
public class GuiRules extends GuiBrowser<Rule> {

	private static final int PRESET = 10;
	private static final int PACKS = 11;
	private static final int CHOICE = 104;

	private final boolean mine;
	/** In force only after "Done". */
	private Choices choices = Rules.now();
	private GuiButton preset;

	public GuiRules(GuiScreen parent) {
		super(parent);
		Minecraft mc = Minecraft.getMinecraft();
		mine = mc.world == null || mc.isIntegratedServerRunning();
	}

	@Override
	public void initGui() {
		super.initGui();
		int y = listTop - 27;
		preset = addButton(new GuiButton(PRESET, listLeft - 4, y, 150, 20, ""));
		preset.enabled = mine;
		preset.displayString = mine ? I18n.format("littleMaidMob.gui.rules.preset", name(choices.preset)) : I18n.format("littleMaidMob.gui.rules.server");
		addButton(new GuiButton(PACKS, listLeft + 150, y, 100, 20, I18n.format("littleMaidMob.gui.packs.title")));
	}

	private static String name(Preset preset) {
		return I18n.format("littleMaidMob.gui.rules.preset." + preset.key);
	}

	private static String onOff(boolean on) {
		return I18n.format(on ? "options.on" : "options.off");
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == PRESET) {
			choices = choices.with(choices.preset == Preset.CLASSIC ? Preset.ENHANCED : Preset.CLASSIC);
			preset.displayString = I18n.format("littleMaidMob.gui.rules.preset", name(choices.preset));
		} else if (button.id == PACKS) {
			mc.displayGuiScreen(new GuiPackList(this));
		} else {
			super.actionPerformed(button);
		}
	}

	@Override
	protected String title() {
		return I18n.format("littleMaidMob.gui.rules.title");
	}

	@Override
	protected String searchHint() {
		return I18n.format("littleMaidMob.gui.rules.search");
	}

	@Override
	protected List<Rule> entries() {
		return Arrays.asList(Rule.values());
	}

	private static String text(Rule rule) {
		return I18n.format("littleMaidMob.rule." + rule.key);
	}

	@Override
	protected String[] texts(Rule rule) {
		return new String[] {text(rule), rule.key};
	}

	@Override
	protected int rowHeight() {
		return 22;
	}

	@Override
	protected int wantedWidth() {
		return 340;
	}

	@Override
	protected int headHeight() {
		return 22;
	}

	@Override
	protected boolean actsAtOnce() {
		return !mine;
	}

	@Override
	protected boolean isChosen(Rule rule) {
		return false;
	}

	@Override
	protected void drawRow(Rule rule, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks) {
		drawRect(x, y, x + listWidth, y + rowHeight() - 1, over ? 0xFF505050 : 0xFF303030);
		drawString(fontRenderer, fontRenderer.trimStringToWidth(text(rule), listWidth - CHOICE - 10), x + 4, y + 7, 0xFFFFFF);
		Boolean own = mine ? choices.own(rule) : null;
		boolean on = mine ? choices.isOn(rule) : rule.isOnHere();
		// As the preset says: gray.
		String value = mine && own == null ? I18n.format("littleMaidMob.gui.rules.aspreset", onOff(on)) : onOff(on);
		GuiButton button = new GuiButton(0, x + listWidth - CHOICE - 1, y, CHOICE, 20, (mine && own == null ? TextFormatting.GRAY : on ? TextFormatting.GREEN : TextFormatting.RED) + value);
		button.enabled = mine;
		button.drawButton(mc, mouseX, mouseY, partialTicks);
	}

	@Override
	protected boolean clickRow(Rule rule, int x, int y, int button) {
		if (mine && button == 0 && x >= listWidth - CHOICE - 1) {
			mc.getSoundHandler().playSound(PositionedSoundRecord.getMasterRecord(SoundEvents.UI_BUTTON_CLICK, 1F));
			Boolean own = choices.own(rule);
			choices = choices.with(rule, own == null ? Boolean.TRUE : own ? Boolean.FALSE : null);
		}
		return false;
	}

	@Override
	protected List<String> tooltip(Rule rule, int x, int y) {
		if (x >= listWidth - CHOICE - 1) {
			// It would cover the button.
			return null;
		}
		List<String> text = new ArrayList<>(fontRenderer.listFormattedStringToWidth(I18n.format("littleMaidMob.rule." + rule.key + ".below"), 220));
		for (Preset other : Preset.values()) {
			text.add(TextFormatting.GRAY + name(other) + ": " + onOff(rule.in(other)));
		}
		return text;
	}

	@Override
	protected void done() {
		if (mine) {
			Rules.change(choices);
		}
	}
}
