package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.client.sound.SoundLoader;
import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.pack.PackLibrary;
import net.blacklab.lmr.pack.PackTrust.Choice;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;

/** All packs: what they contain, what went wrong, and whether their models may run. */
public class GuiPackList extends GuiScreen {

	private static final int ROW = 24;
	private static final int DONE = 1;
	private static final int ALLOW_ALL = 2;
	private static final int BACK = 3;
	private static final int NEXT = 4;
	private static final int FIRST_ROW = 100;

	private final GuiScreen parent;
	private final List<PackFile> packs = new ArrayList<>();
	/** Changed only with "Done". */
	private final Map<PackFile, Choice> choices = new LinkedHashMap<>();
	private int page;
	private int rows;
	private int top;
	private int left;
	private int listWidth;

	public GuiPackList(GuiScreen parent) {
		this.parent = parent;
		for (PackFile pack : PackLibrary.packs()) {
			if (pack.origin != PackFile.Origin.OWN) {
				packs.add(pack);
			}
			if (pack.origin == PackFile.Origin.PACK && pack.hasCode()) {
				Choice choice = PackLibrary.trust().of(pack);
				choices.put(pack, choice == Choice.ASK && PackLibrary.trust().isRecommended(pack) ? Choice.ALLOW : choice);
			}
		}
		// Those with a question first.
		packs.sort((a, b) -> Boolean.compare(choices.get(b) != null, choices.get(a) != null));
	}

	@Override
	public void initGui() {
		listWidth = Math.min(width - 20, 400);
		left = (width - listWidth) / 2;
		top = 24 + 10 * fontRenderer.listFormattedStringToWidth(I18n.format("littleMaidMob.gui.packs.explain"), listWidth).size();
		rows = Math.max(1, (height - top - 34) / ROW);
		page = Math.min(page, pages() - 1);
		buttonList.clear();
		int y = height - 26;
		buttonList.add(new GuiButton(BACK, left, y, 20, 20, "<"));
		buttonList.add(new GuiButton(NEXT, left + 24, y, 20, 20, ">"));
		GuiButton all = new GuiButton(ALLOW_ALL, left + listWidth - 224, y, 110, 20, I18n.format("littleMaidMob.gui.packs.allowall"));
		all.enabled = !choices.isEmpty();
		buttonList.add(all);
		buttonList.add(new GuiButton(DONE, left + listWidth - 110, y, 110, 20, I18n.format("gui.done")));
		buttonList.get(0).enabled = page > 0;
		buttonList.get(1).enabled = page < pages() - 1;
		for (int row = 0; row < rows && page * rows + row < packs.size(); row++) {
			Choice choice = choices.get(packs.get(page * rows + row));
			if (choice != null) {
				buttonList.add(new GuiButton(FIRST_ROW + row, left + listWidth - 90, top + row * ROW, 90, 20, name(choice)));
			}
		}
	}

	private int pages() {
		return Math.max(1, (packs.size() + rows - 1) / rows);
	}

	private static String name(Choice choice) {
		return I18n.format("littleMaidMob.gui.packs.choice." + PackFile.small(choice.name()));
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		switch (button.id) {
		case DONE:
			save();
			mc.displayGuiScreen(parent);
			return;
		case ALLOW_ALL:
			choices.replaceAll((pack, choice) -> Choice.ALLOW);
			break;
		case BACK:
			page--;
			break;
		case NEXT:
			page++;
			break;
		default:
			PackFile pack = packs.get(page * rows + button.id - FIRST_ROW);
			choices.put(pack, switch (choices.get(pack)) {
				case ASK -> Choice.ALLOW;
				case ALLOW -> Choice.PICTURES;
				case PICTURES -> Choice.BLOCK;
				case BLOCK -> Choice.ALLOW;
			});
			break;
		}
		initGui();
	}

	private void save() {
		boolean changed = false;
		boolean files = false;
		try {
			for (Map.Entry<PackFile, Choice> entry : choices.entrySet()) {
				Choice before = PackLibrary.trust().of(entry.getKey());
				Choice now = entry.getValue();
				if (now != before) {
					PackLibrary.trust().set(entry.getKey(), now);
					changed = true;
					files |= now == Choice.BLOCK || before == Choice.BLOCK;
				}
			}
			if (changed) {
				PackLibrary.trust().save();
			}
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.error("The answers about packs could not be saved", e);
		}
		// While a world is open, maids use the present models. The next start uses the answers.
		if (changed && mc.world == null) {
			PackLibrary.answersChanged();
			ModelManager.instance.reload();
			SoundLoader.load();
			PackLibrary.report();
			if (files || SoundLoader.isFoundSoundpack()) {
				mc.refreshResources();
			}
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		drawDefaultBackground();
		drawCenteredString(fontRenderer, I18n.format("littleMaidMob.gui.packs.title"), width / 2, 8, 0xFFFFFF);
		int y = 22;
		for (String line : fontRenderer.listFormattedStringToWidth(I18n.format("littleMaidMob.gui.packs.explain"), listWidth)) {
			drawString(fontRenderer, line, left, y, 0xA0A0A0);
			y += 10;
		}
		if (packs.isEmpty()) {
			drawCenteredString(fontRenderer, I18n.format("littleMaidMob.gui.packs.none"), width / 2, top + 10, 0xFFFFFF);
		}
		PackFile hovered = null;
		for (int row = 0; row < rows && page * rows + row < packs.size(); row++) {
			PackFile pack = packs.get(page * rows + row);
			int rowTop = top + row * ROW;
			int textWidth = listWidth - 96;
			drawString(fontRenderer, fontRenderer.trimStringToWidth(pack.name, textWidth), left, rowTop + 1, 0xFFFFFF);
			drawString(fontRenderer, fontRenderer.trimStringToWidth(content(pack), textWidth), left, rowTop + 11, isUndecided(pack) ? 0xA0A0A0 : pack.problems().isEmpty() ? 0x80C080 : 0xE0C060);
			if (mouseX >= left && mouseX < left + textWidth && mouseY >= rowTop && mouseY < rowTop + ROW) {
				hovered = pack;
			}
		}
		drawCenteredString(fontRenderer, (page + 1) + " / " + pages(), left + 66, height - 20, 0xA0A0A0);
		super.drawScreen(mouseX, mouseY, partialTicks);
		if (hovered != null && !isUndecided(hovered) && !hovered.problems().isEmpty()) {
			List<String> text = new ArrayList<>();
			for (String problem : hovered.problems().subList(0, Math.min(8, hovered.problems().size()))) {
				text.addAll(fontRenderer.listFormattedStringToWidth(problem, 240));
			}
			drawHoveringText(text, mouseX, mouseY);
		}
	}

	private boolean isUndecided(PackFile pack) {
		return choices.containsKey(pack) && PackLibrary.trust().of(pack) == Choice.ASK;
	}

	private String content(PackFile pack) {
		if (isUndecided(pack)) {
			return I18n.format("littleMaidMob.gui.packs.models", pack.modelClasses().size());
		}
		List<String> parts = new ArrayList<>();
		if (pack.looks > 0) {
			parts.add(I18n.format("littleMaidMob.gui.packs.looks", pack.looks));
		}
		if (pack.voices > 0) {
			parts.add(I18n.format("littleMaidMob.gui.packs.voices", pack.voices));
		}
		if (!pack.problems().isEmpty()) {
			parts.add(I18n.format("littleMaidMob.gui.packs.problems", pack.problems().size()));
		}
		return parts.isEmpty() ? I18n.format("littleMaidMob.gui.packs.nothing") : String.join(", ", parts);
	}
}
