package net.blacklab.lmr.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import net.blacklab.lmr.client.sound.Voices;
import net.blacklab.lmr.client.sound.Voices.Voice;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.network.EnumPacketMode;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraft.util.text.TextFormatting;

import java.nio.charset.StandardCharsets;

/** Her voice: that of her look, one from a pack, sounds of the game, or none. */
public class GuiVoiceBrowser extends GuiBrowser<GuiVoiceBrowser.Entry> {

	record Entry(String id, String title, String below) {}

	private static final int LISTEN = 20;

	private final EntityLittleMaid maid;
	private final List<Entry> entries = new ArrayList<>();
	private String chosen;
	private String silentEntry;

	public GuiVoiceBrowser(GuiScreen parent, EntityLittleMaid maid) {
		super(parent);
		this.maid = maid;
		chosen = maid.getVoice();
		entries.add(new Entry(Voices.LOOK, I18n.format("littleMaidMob.gui.voice.look"), I18n.format("littleMaidMob.gui.voice.look.below", maid.getModelNameMain())));
		entries.add(new Entry(Voices.GAME, I18n.format("littleMaidMob.gui.voice.game"), I18n.format("littleMaidMob.gui.voice.game.below")));
		entries.add(new Entry(Voices.SILENT, I18n.format("littleMaidMob.gui.voice.silent"), I18n.format("littleMaidMob.gui.voice.silent.below")));
		if (!chosen.isEmpty() && !chosen.equals(Voices.GAME) && !chosen.equals(Voices.SILENT) && Voices.find(chosen) == null) {
			entries.add(new Entry(chosen, chosen.replaceFirst("^pack:", ""), TextFormatting.RED + I18n.format("littleMaidMob.gui.text.missing")));
		}
		for (Voice voice : Voices.all()) {
			entries.add(new Entry(voice.id(), voice.title(), voice.pack()));
		}
	}

	/** For the button on her screen. */
	public static String name(EntityLittleMaid maid) {
		String id = maid.getVoice();
		if (id.equals(Voices.LOOK)) {
			return I18n.format("littleMaidMob.gui.voice.look");
		}
		if (id.equals(Voices.GAME) || id.equals(Voices.SILENT)) {
			return I18n.format("littleMaidMob.gui.voice." + id);
		}
		Voice voice = Voices.find(id);
		return voice != null ? voice.title() : id.replaceFirst("^pack:", "") + " " + TextFormatting.RED + I18n.format("littleMaidMob.gui.text.missing");
	}

	@Override
	protected String title() {
		return I18n.format("littleMaidMob.gui.voice.title");
	}

	@Override
	protected String searchHint() {
		return I18n.format("littleMaidMob.gui.voice.search");
	}

	@Override
	protected List<Entry> entries() {
		return entries;
	}

	@Override
	protected String[] texts(Entry entry) {
		return new String[] {entry.title, entry.below};
	}

	@Override
	protected int rowHeight() {
		return 24;
	}

	@Override
	protected int wantedWidth() {
		return 240;
	}

	@Override
	protected boolean isChosen(Entry entry) {
		return entry.id.equals(chosen);
	}

	private boolean canBeHeard(Entry entry) {
		return !entry.id.equals(Voices.SILENT);
	}

	@Override
	protected void drawRow(Entry entry, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks) {
		drawRect(x, y, x + listWidth, y + rowHeight() - 1, isChosen(entry) ? 0xFF2E6B2E : over ? 0xFF505050 : 0xFF303030);
		int textWidth = listWidth - LISTEN - 8;
		drawString(fontRenderer, fontRenderer.trimStringToWidth(entry.title, textWidth), x + 4, y + 3, 0xFFFFFF);
		drawString(fontRenderer, fontRenderer.trimStringToWidth(entry.below, textWidth), x + 4, y + 13, 0xA0A0A0);
		if (canBeHeard(entry)) {
			boolean overButton = over && mouseX >= x + listWidth - LISTEN;
			drawCenteredString(fontRenderer, "\u266A", x + listWidth - LISTEN / 2, y + 8, overButton ? 0xFFFF80 : 0xC0C0C0);
		}
	}

	@Override
	protected boolean clickRow(Entry entry, int x, int y, int button) {
		if (button != 0) {
			return false;
		}
		if (x >= listWidth - LISTEN && canBeHeard(entry)) {
			silentEntry = maid.tryVoice(entry.id) ? null : entry.id;
			return false;
		}
		chosen = entry.id;
		return true;
	}

	@Override
	protected List<String> tooltip(Entry entry, int x, int y) {
		if (x < listWidth - LISTEN || !canBeHeard(entry)) {
			return null;
		}
		return Collections.singletonList(I18n.format(entry.id.equals(silentEntry) ? "littleMaidMob.gui.voice.nothing" : "littleMaidMob.gui.voice.listen"));
	}

	@Override
	protected void done() {
		if (!chosen.equals(maid.getVoice())) {
			maid.setVoice(chosen);
			maid.syncNet(EnumPacketMode.SYNC_VOICE, chosen.getBytes(StandardCharsets.UTF_8));
		}
	}
}
