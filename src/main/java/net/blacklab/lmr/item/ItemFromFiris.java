package net.blacklab.lmr.item;

import java.util.List;

import javax.annotation.Nullable;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.minecraft.client.resources.I18n;
import net.minecraft.client.util.ITooltipFlag;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.EnumActionResult;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.util.text.TextFormatting;
import net.minecraft.world.World;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

/**
 * The items of Firis's Patch, so that they survive in its worlds. Some of them hold a maid, and she must come out again.
 * They have the same names and data as there. They cannot be crafted.
 */
public class ItemFromFiris extends Item {

	public enum Kind {
		/** Holds a maid who died. */
		maid_souvenir,
		/** Holds a maid who is carried around. */
		maid_carry,
		/** Turns an animal that was a maid back into her, and her into the animal. */
		maid_sugar,
		maid_spawn_egg,
		/** Spawns a hired maid. */
		maid_contract,
		/** Made maids wait. Does nothing here. */
		maid_stick
	}

	private static final String MAID = "Mob";
	private static final String OTHER_SHAPE = "animalLittleMaid";

	private final Kind kind;

	public ItemFromFiris(Kind kind) {
		this.kind = kind;
		setRegistryName(LittleMaidReengaged.DOMAIN, kind.name());
		setTranslationKey(LittleMaidReengaged.DOMAIN + ":" + kind.name());
		if (kind == Kind.maid_souvenir || kind == Kind.maid_carry || kind == Kind.maid_stick) {
			setMaxStackSize(1);
		}
	}

	private static boolean holdsMaid(ItemStack stack) {
		return stack.hasTagCompound() && stack.getTagCompound().hasKey(MAID, 10);
	}

	@Override
	public EnumActionResult onItemUse(EntityPlayer player, World world, BlockPos pos, EnumHand hand, EnumFacing side, float hitX, float hitY, float hitZ) {
		ItemStack stack = player.getHeldItem(hand);
		BlockPos place = pos.offset(side);
		switch (kind) {
		case maid_souvenir:
		case maid_carry:
			if (!holdsMaid(stack)) {
				return EnumActionResult.PASS;
			}
			if (!world.isRemote) {
				if (spawn(stack.getTagCompound().getCompoundTag(MAID), world, place.getX() + 0.5, place.getY(), place.getZ() + 0.5) == null) {
					// The item stays, and she in it.
					player.sendMessage(new TextComponentTranslation("littleMaidMob.firis.stays"));
					return EnumActionResult.FAIL;
				}
				if (kind == Kind.maid_souvenir) {
					player.setHeldItem(hand, ItemStack.EMPTY);
				} else {
					stack.setTagCompound(null);
				}
			}
			return EnumActionResult.SUCCESS;
		case maid_spawn_egg:
		case maid_contract:
			if (!player.canPlayerEdit(place, side, stack)) {
				return EnumActionResult.FAIL;
			}
			if (!world.isRemote) {
				Entity maid = ItemMaidSpawnEgg.spawnMaid(world, place.getX() + 0.5, place.getY(), place.getZ() + 0.5);
				if (stack.hasDisplayName()) {
					maid.setCustomNameTag(stack.getDisplayName());
				}
				if (kind == Kind.maid_contract) {
					((EntityLittleMaid) maid).hire(player);
					((EntityLittleMaid) maid).maidInventory.addItemStackToInventory(new ItemStack(Items.SUGAR, 16 + world.rand.nextInt(9)));
				}
				if (!player.capabilities.isCreativeMode) {
					stack.shrink(1);
				}
			}
			return EnumActionResult.SUCCESS;
		default:
			return EnumActionResult.PASS;
		}
	}

	@Override
	public boolean itemInteractionForEntity(ItemStack stack, EntityPlayer player, EntityLivingBase target, EnumHand hand) {
		return changeShape(stack, player, target);
	}

	@Override
	public boolean onLeftClickEntity(ItemStack stack, EntityPlayer player, Entity target) {
		return changeShape(stack, player, target);
	}

	/** Each shape has the other one in its data. */
	private boolean changeShape(ItemStack stack, EntityPlayer player, Entity target) {
		if (kind != Kind.maid_sugar || !(target instanceof EntityLiving) || target.isDead || !target.getEntityData().hasKey(OTHER_SHAPE, 10)) {
			return false;
		}
		World world = target.world;
		if (world.isRemote) {
			return true;
		}
		NBTTagCompound other = target.getEntityData().getCompoundTag(OTHER_SHAPE);
		target.getEntityData().removeTag(OTHER_SHAPE);
		NBTTagCompound own = new NBTTagCompound();
		if (target.writeToNBTAtomically(own)) {
			other = other.copy();
			NBTTagCompound more = other.getCompoundTag("ForgeData");
			more.setTag(OTHER_SHAPE, own);
			other.setTag("ForgeData", more);
			if (spawn(other, world, target.posX, target.posY, target.posZ) != null) {
				target.setDead();
				if (!player.capabilities.isCreativeMode) {
					stack.shrink(1);
				}
				return true;
			}
			other.getCompoundTag("ForgeData").removeTag(OTHER_SHAPE);
		}
		target.getEntityData().setTag(OTHER_SHAPE, other);
		return true;
	}

	/** Null if she could not enter the world, for example because she is there already. */
	@Nullable
	private static Entity spawn(NBTTagCompound data, World world, double x, double y, double z) {
		Entity entity = EntityList.createEntityFromNBT(data, world);
		if (entity == null) {
			return null;
		}
		entity.setLocationAndAngles(x, y, z, 0, 0);
		entity.motionX = entity.motionY = entity.motionZ = 0;
		entity.fallDistance = 0;
		if (entity instanceof EntityLivingBase && ((EntityLivingBase) entity).getHealth() <= 0) {
			((EntityLivingBase) entity).deathTime = 0;
			((EntityLivingBase) entity).setHealth(((EntityLivingBase) entity).getMaxHealth());
		}
		return world.spawnEntity(entity) ? entity : null;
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
		if (holdsMaid(stack)) {
			tooltip.add(stack.getTagCompound().getString("maid_name"));
			tooltip.add(TextFormatting.GRAY + I18n.format("littleMaidMob.firis.inside"));
		} else {
			tooltip.add(TextFormatting.GRAY + I18n.format("littleMaidMob.firis.kept"));
		}
	}

	@Override
	@SideOnly(Side.CLIENT)
	public boolean hasEffect(ItemStack stack) {
		return holdsMaid(stack);
	}
}
