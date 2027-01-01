package net.blacklab.lmr.item;

import java.util.List;

import javax.annotation.Nullable;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.rules.Rule;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.InventoryCrafting;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.common.crafting.CraftingHelper;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;
import net.minecraftforge.oredict.ShapedOreRecipe;

/** Anywhere in her inventory it saves her life once and is used up. Only while {@link Rule#TOTEM} is on. */
public class ItemMaidTotem extends Item {

	public static final ResourceLocation NAME = new ResourceLocation(LittleMaidReengaged.DOMAIN, "maidtotem");

	public ItemMaidTotem() {
		setMaxStackSize(1);
		setRegistryName(NAME);
		setTranslationKey(LittleMaidReengaged.DOMAIN + ":maidtotem");
		setCreativeTab(CreativeTabs.COMBAT);
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		tooltip.add(TextFormatting.GRAY + I18n.format("littleMaidMob.totem.below"));
		if (!Rule.TOTEM.isOnHere()) {
			tooltip.add(TextFormatting.RED + I18n.format("littleMaidMob.totem.off"));
		}
	}

	/** Can only be crafted while it works. */
	public static class Recipe extends ShapedOreRecipe {

		public Recipe(Item totem, Object... pattern) {
			super(NAME, new ItemStack(totem), CraftingHelper.parseShaped(pattern));
			setRegistryName(NAME);
		}

		@Override
		public boolean matches(InventoryCrafting grid, World world) {
			return Rule.TOTEM.isOn(world) && super.matches(grid, world);
		}
	}
}
