package net.blacklab.lmr.client.gui;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Function;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

/** Buttons of other mods for a maid's inventory. One that fails is left out from then on. */
public final class AddonButtons {

	/** As many as fit beside the inventory. */
	private static final int MAX = 8;

	public static final class Entry {

		public final ResourceLocation action;
		private final Function<EntityLittleMaid, ItemStack> icon;
		private final Function<EntityLittleMaid, List<String>> tooltip;
		private boolean failed;

		private Entry(ResourceLocation action, Function<EntityLittleMaid, ItemStack> icon, Function<EntityLittleMaid, List<String>> tooltip) {
			this.action = action;
			this.icon = icon;
			this.tooltip = tooltip;
		}

		private <T> T ask(Function<EntityLittleMaid, T> what, EntityLittleMaid maid) {
			if (failed) {
				return null;
			}
			try {
				return what.apply(maid);
			} catch (RuntimeException | LinkageError e) {
				failed = true;
				LittleMaidReengaged.LOGGER.error("Button {} of another mod failed", action, e);
				return null;
			}
		}

		public boolean isShown(EntityLittleMaid maid) {
			return ask(icon, maid) != null;
		}

		public ItemStack icon(EntityLittleMaid maid) {
			ItemStack stack = ask(icon, maid);
			return stack == null ? ItemStack.EMPTY : stack;
		}

		public List<String> tooltip(EntityLittleMaid maid) {
			List<String> lines = ask(tooltip, maid);
			return lines == null ? Collections.emptyList() : lines;
		}
	}

	private static final List<Entry> entries = new ArrayList<>();

	private AddonButtons() {}

	public static void add(ResourceLocation action, Function<EntityLittleMaid, ItemStack> icon, Function<EntityLittleMaid, List<String>> tooltip) {
		if (entries.size() >= MAX) {
			LittleMaidReengaged.LOGGER.warn("There is no room for button {}", action);
			return;
		}
		entries.add(new Entry(action, icon, tooltip));
	}

	public static List<Entry> all() {
		return entries;
	}
}
