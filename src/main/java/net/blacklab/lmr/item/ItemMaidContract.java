package net.blacklab.lmr.item;

import java.util.List;

import javax.annotation.Nullable;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.registry.MaidRegistry;
import net.blacklab.lmr.rules.Rule;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.ResourceLocation;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * A maid on her way to another owner. Her owner makes it in her inventory screen, and whoever uses it on the ground is her owner
 * from then on. It is the same maid: all her data is in here. Which contract counts is known to the {@link MaidRegistry},
 * so a copy of the item does not make a second maid.
 */
public class ItemMaidContract extends Item {

	public static final ResourceLocation NAME = new ResourceLocation(LittleMaidReengaged.DOMAIN, "transfer_contract");
	private static final String MESSAGE = "littleMaidMob.contract.";

	private static final String MAID = "Maid";
	private static final String NUMBER = "Number";
	private static final String MAID_NAME = "MaidName";
	private static final String LEVEL = "Level";
	private static final String FROM = "From";

	public ItemMaidContract() {
		setMaxStackSize(1);
		setRegistryName(NAME);
		setTranslationKey(LittleMaidReengaged.DOMAIN + ":" + NAME.getPath());
	}

	private static boolean holdsMaid(ItemStack stack) {
		return stack.hasTagCompound() && stack.getTagCompound().hasKey(MAID, 10);
	}

	private static void tell(EntityPlayer player, String message, Object... values) {
		player.sendMessage(new TextComponentTranslation(MESSAGE + message, values));
	}

	// ------------------------------------------------------------------ making it

	/** What she carries, wears and holds. The contract is only for herself. */
	public static boolean hasNothing(EntityLittleMaid maid) {
		for (int slot = 0; slot < maid.maidInventory.getSizeInventory(); slot++) {
			if (!maid.maidInventory.getStackInSlot(slot).isEmpty()) {
				return false;
			}
		}
		return true;
	}

	/** Server side. She leaves the world, and her owner gets the contract. If anything is in the way, she stays as she is. */
	public static boolean make(EntityPlayer owner, EntityLittleMaid maid) {
		if (!Rule.CONTRACT.isOn() || maid.world.isRemote || !maid.mayBeChangedBy(owner) || !maid.isEntityAlive() || !maid.isContractEX()) {
			return false;
		}
		// What he holds with the mouse goes back to him.
		owner.closeScreen();
		if (!hasNothing(maid)) {
			tell(owner, "notempty", maid.getDisplayName());
			return false;
		}
		maid.dismountRidingEntity();
		maid.removePassengers();
		maid.clearLeashed(true, true);
		NBTTagCompound data = new NBTTagCompound();
		if (!maid.writeToNBTAtomically(data)) {
			tell(owner, "failed", maid.getDisplayName());
			return false;
		}
		ItemStack stack = new ItemStack(LittleMaidReengaged.maidContract);
		NBTTagCompound tag = new NBTTagCompound();
		tag.setTag(MAID, data);
		tag.setString(NUMBER, MaidRegistry.of(maid.world).intoContract(maid, data));
		tag.setString(MAID_NAME, maid.getName());
		tag.setInteger(LEVEL, maid.getMaidLevel());
		tag.setString(FROM, owner.getName());
		stack.setTagCompound(tag);
		maid.setDead();
		// In creative mode the game would swallow what has no room.
		if (owner.inventory.getFirstEmptyStack() < 0 || !owner.inventory.addItemStackToInventory(stack)) {
			owner.dropItem(stack, false);
		}
		owner.inventoryContainer.detectAndSendChanges();
		tell(owner, "made", maid.getDisplayName());
		return true;
	}

	// ------------------------------------------------------------------ using it

	/** Also works while new contracts are switched off: nobody may be stuck in one. */
	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem(hand);
		// Grass and snow are no ground: she stands in them.
		BlockPos place = world.getBlockState(pos).getCollisionBoundingBox(world, pos) == null ? pos : pos.offset(side);
		if (!holdsMaid(stack)) {
			return EnumActionResult.PASS;
		}
		if (!player.canPlayerEdit(place, side, stack)) {
			return EnumActionResult.FAIL;
		}
		if (world.isRemote) {
			return EnumActionResult.SUCCESS;
		}
		NBTTagCompound tag = stack.getTagCompound();
		NBTTagCompound data = tag.getCompoundTag(MAID);
		MaidRegistry registry = MaidRegistry.of(world);
		if (!registry.isValid(data.getUniqueId("UUID"), tag.getString(NUMBER))) {
			tell(player, "invalid", tag.getString(MAID_NAME));
			return EnumActionResult.FAIL;
		}
		Entity entity = EntityList.createEntityFromNBT(data, world);
		if (!(entity instanceof EntityLittleMaid)) {
			tell(player, "failed", tag.getString(MAID_NAME));
			return EnumActionResult.FAIL;
		}
		EntityLittleMaid maid = (EntityLittleMaid) entity;
		maid.appearAt(place.getX() + 0.5, place.getY(), place.getZ() + 0.5, player.rotationYaw + 180F);
		if (!world.getCollisionBoxes(maid, maid.getEntityBoundingBox()).isEmpty()) {
			tell(player, "noroom", maid.getDisplayName());
			return EnumActionResult.FAIL;
		}
		maid.changeOwner(player);
		if (!world.spawnEntity(maid)) {
			tell(player, "failed", maid.getDisplayName());
			return EnumActionResult.FAIL;
		}
		player.setHeldItem(hand, ItemStack.EMPTY);
		maid.welcome(player);
		registry.seen(maid, true);
		tell(player, "signed", maid.getDisplayName());
		return EnumActionResult.SUCCESS;
	}

	@Override
	public String getItemStackDisplayName(ItemStack stack) {
		return holdsMaid(stack) ? net.minecraft.util.text.translation.I18n.translateToLocalFormatted(getTranslationKey() + ".of", stack.getTagCompound().getString(MAID_NAME))
				: super.getItemStackDisplayName(stack);
	}

	/** With a maid in it, it neither burns nor disappears. */
	@Override
	public boolean onEntityItemUpdate(EntityItem item) {
		if (holdsMaid(item.getItem()) && item.lifespan != Integer.MAX_VALUE) {
			item.setEntityInvulnerable(true);
			item.lifespan = Integer.MAX_VALUE;
		}
		return false;
	}

	@Override
	@SideOnly(Side.CLIENT)
	public void addInformation(ItemStack stack, @Nullable World world, List<String> tooltip, ITooltipFlag flag) {
		if (!holdsMaid(stack)) {
			tooltip.add(TextFormatting.GRAY + I18n.format(MESSAGE + "empty"));
			return;
		}
		NBTTagCompound tag = stack.getTagCompound();
		tooltip.add(TextFormatting.GRAY + I18n.format("littleMaidMob.gui.text.level", tag.getInteger(LEVEL)));
		tooltip.add(TextFormatting.GRAY + I18n.format(MESSAGE + "from", tag.getString(FROM)));
		tooltip.add(TextFormatting.GRAY + I18n.format(MESSAGE + "use"));
	}
}
