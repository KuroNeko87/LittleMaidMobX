package net.blacklab.lmr.client.gui;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Objects;
import java.util.TreeSet;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.util.IFF;
import net.minecraft.client.gui.GuiButton;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.resources.I18n;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.ModContainer;

/** She may look like a creature of the game or of another mod. Everything else about her stays as it is. */
public class GuiCreatures extends GuiBrowser<GuiCreatures.Entry> {

	/** @param id empty for her own look */
	static final class Entry {

		private final String id;
		private final String name;
		private final String title;
		private final String mod;

		Entry(String id, String name, String title, String mod) {
			this.id = id;
			this.name = name;
			this.title = title;
			this.mod = mod;
		}

		public String id() {
			return id;
		}

		public String name() {
			return name;
		}

		public String title() {
			return title;
		}

		public String mod() {
			return mod;
		}

		@Override
		public boolean equals(Object other) {
			if (!(other instanceof Entry)) {
				return false;
			}
			Entry that = (Entry) other;
			return Objects.equals(id, that.id) && Objects.equals(name, that.name) && Objects.equals(title, that.title) && Objects.equals(mod, that.mod);
		}

		@Override
		public int hashCode() {
			return Objects.hash(id, name, title, mod);
		}
	}

	private static final int LOOKS = 10;
	private static final int MOD = 11;
	private static final int PICTURE = 30;
	private static final int SIDE = 84;
	private static final String GAME = "minecraft";

	private final EntityLittleMaid maid;
	private final GuiScreen looks;
	private final List<Entry> entries = new ArrayList<>();
	private final List<String> mods = new ArrayList<>();
	private final CreaturePictures pictures = new CreaturePictures();
	private String chosen;
	/** Empty: all. */
	private String mod = "";

	/** @param looks the screen with her own looks */
	public GuiCreatures(GuiScreen parent, GuiScreen looks, EntityLittleMaid maid) {
		super(parent);
		this.looks = looks;
		this.maid = maid;
		chosen = maid.getCreature();
		IFF.creatures().forEach((name, entry) -> {
			if (EntityLittleMaid.mayLookLike(String.valueOf(entry.getRegistryName()))) {
				String key = "entity." + name + ".name";
				entries.add(new Entry(entry.getRegistryName().toString(), name, I18n.hasKey(key) ? I18n.format(key) : name, entry.getRegistryName().getNamespace()));
			}
		});
		// Those of other mods first: that is what one comes here for.
		entries.sort(Comparator.comparing((Entry entry) -> entry.mod().equals(GAME)).thenComparing(entry -> modName(entry.mod()), String.CASE_INSENSITIVE_ORDER)
				.thenComparing(Entry::title, String.CASE_INSENSITIVE_ORDER));
		TreeSet<String> all = new TreeSet<>(Comparator.comparing((String id) -> id.equals(GAME)).thenComparing(Comparator.naturalOrder()));
		entries.forEach(entry -> all.add(entry.mod()));
		mods.add("");
		mods.addAll(all);
	}

	private static String modName(String id) {
		ModContainer container = Loader.instance().getIndexedModList().get(id);
		return container == null ? id : container.getName();
	}

	@Override
	public void initGui() {
		super.initGui();
		int y = listTop - 27;
		addButton(new GuiButton(LOOKS, listLeft - 4, y, 70, 20, I18n.format("littleMaidMob.gui.browser.body")));
		addButton(new GuiButton(MOD, listLeft + 68, y, 170, 20,
				fontRenderer.trimStringToWidth(mod.isEmpty() ? I18n.format("littleMaidMob.gui.creatures.allmods") : modName(mod), 160)));
	}

	@Override
	protected void actionPerformed(GuiButton button) throws IOException {
		if (button.id == LOOKS) {
			mc.displayGuiScreen(looks);
		} else if (button.id == MOD) {
			int step = isShiftKeyDown() ? -1 : 1;
			mod = mods.get(Math.floorMod(mods.indexOf(mod) + step, mods.size()));
			initGui();
			showChosen();
		} else {
			super.actionPerformed(button);
		}
	}

	@Override
	protected String title() {
		return I18n.format("littleMaidMob.gui.creatures.title");
	}

	@Override
	protected String searchHint() {
		return I18n.format("littleMaidMob.gui.targets.search");
	}

	@Override
	protected List<Entry> entries() {
		List<Entry> list = new ArrayList<>();
		list.add(new Entry("", "", I18n.format("littleMaidMob.gui.creatures.own"), ""));
		for (Entry entry : entries) {
			if (mod.isEmpty() || mod.equals(entry.mod())) {
				list.add(entry);
			}
		}
		return list;
	}

	@Override
	protected String[] texts(Entry entry) {
		return new String[] {entry.title(), entry.id(), modName(entry.mod())};
	}

	@Override
	protected int rowHeight() {
		return 30;
	}

	@Override
	protected int wantedWidth() {
		return 260;
	}

	@Override
	protected int headHeight() {
		return 22;
	}

	@Override
	protected int sideWidth() {
		return width >= 220 + SIDE + 30 ? SIDE : 0;
	}

	@Override
	protected boolean isChosen(Entry entry) {
		return entry.id().equals(chosen);
	}

	@Override
	protected boolean clickRow(Entry entry, int x, int y, int button) {
		if (button != 0) {
			return false;
		}
		chosen = entry.id();
		return true;
	}

	@Override
	protected List<String> tooltip(Entry entry, int x, int y) {
		return null;
	}

	@Override
	protected void done() {
		if (!chosen.equals(maid.getCreature())) {
			maid.syncNet(EnumPacketMode.SYNC_CREATURE, chosen.getBytes(StandardCharsets.UTF_8));
		}
	}

	@Override
	public void drawScreen(int mouseX, int mouseY, float partialTicks) {
		pictures.nextFrame();
		super.drawScreen(mouseX, mouseY, partialTicks);
	}

	@Override
	protected void drawRow(Entry entry, int x, int y, int mouseX, int mouseY, boolean over, float partialTicks) {
		drawRect(x, y, x + listWidth, y + rowHeight() - 1, isChosen(entry) ? 0xFF2E6B2E : over ? 0xFF505050 : 0xFF303030);
		int textWidth = listWidth - PICTURE - 8;
		if (entry.id().isEmpty()) {
			drawString(fontRenderer, fontRenderer.trimStringToWidth(entry.title(), textWidth), x + PICTURE + 4, y + 10, 0xFFFFFF);
			return;
		}
		drawRect(x, y, x + PICTURE, y + rowHeight() - 1, 0xFF596070);
		drawString(fontRenderer, fontRenderer.trimStringToWidth(entry.title(), textWidth), x + PICTURE + 4, y + 5, 0xFFFFFF);
		drawString(fontRenderer, fontRenderer.trimStringToWidth(modName(entry.mod()), textWidth), x + PICTURE + 4, y + 16, 0x909090);
		pictures.draw(entry.name(), x, y, PICTURE, rowHeight() - 1, listTop, listTop + listHeight, 18);
	}

	@Override
	protected void drawSide(int mouseX, int mouseY, float partialTicks) {
		if (sideWidth() == 0 || chosen.isEmpty()) {
			return;
		}
		for (Entry entry : entries) {
			if (entry.id().equals(chosen)) {
				int left = listLeft + listWidth + 14;
				int right = Math.min(width - 4, left + SIDE - 8);
				int bottom = Math.min(listTop + 150, listTop + listHeight);
				drawRect(left, listTop - 4, right, bottom, 0xFFC6C6C6);
				drawRect(left + 3, listTop - 1, right - 3, bottom - 3, 0xFF000000);
				pictures.draw(entry.name(), left + 3, listTop, right - left - 6, bottom - listTop - 18, 0, height, 70);
				drawCenteredString(fontRenderer, fontRenderer.trimStringToWidth(entry.title(), right - left - 8), (left + right) / 2, bottom - 12, 0xFFFFFF);
				return;
			}
		}
	}
}
