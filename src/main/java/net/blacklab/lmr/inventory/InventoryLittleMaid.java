package net.blacklab.lmr.inventory;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.util.helper.ItemHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockTNT;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.InventoryPlayer;
import net.minecraft.init.Items;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemPotion;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.nbt.NBTTagList;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.potion.PotionUtils;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.text.ITextComponent;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.Explosion;
import net.minecraftforge.oredict.OreDictionary;

public class InventoryLittleMaid extends InventoryPlayer {

	/**
	 * 最大インベントリ数
	 */
	public static final int maxInventorySize = 18;
	/**
	 * Offset of mainHand slot's index
	 */
	public static final int handInventoryOffset = maxInventorySize + 4;

	/**
	 * Inventory "inside skirt"
	 */
//	public ItemStack mainInventory[] = new ItemStack[maxInventorySize];

	/**
	 * Armor Inventory
	 */
//	private ItemStack armorInventory[] = new ItemStack[4];

	/**
	 * Hand Slots
	 */
	public final ItemStack mainHandInventory[] = new ItemStack[] { ItemStack.EMPTY };

	/**
	 * オーナー
	 */
	public EntityLittleMaid entityLittleMaid;

	/**
	 * スロット変更チェック用
	 */
	public ItemStack prevItems[];

	/** The game has the same counter, but a dedicated server cannot read it. */
	private int changeCount;

	public InventoryLittleMaid(EntityLittleMaid par1EntityLittleMaid) {
		super(null); // her stand-in player sets itself here later

		entityLittleMaid = par1EntityLittleMaid;
//		player = entityLittleMaid.maidAvatar;
		// TODO InventoryPlayer.mainInventory became 'final'. S**t
//		mainInventory = new ItemStack[maxInventorySize];
		prevItems = new ItemStack[getSizeInventory()];
		for (int i = 0; i < prevItems.length; i++) {
			prevItems[i] = ItemStack.EMPTY;
		}
	}

	@Override
	public void markDirty() {
		super.markDirty();
		changeCount++;
	}

	public int getChangeCount() {
		return changeCount;
	}

	/** One bit for each of her slots. What is in them is never put into a chest. */
	private int protectedSlots;

	public int getProtectedSlots() {
		return protectedSlots;
	}

	public void setProtectedSlots(int slots) {
		protectedSlots = slots & (1 << maxInventorySize) - 1;
	}

	public boolean isProtected(int slot) {
		return slot >= 0 && slot < maxInventorySize && (protectedSlots & 1 << slot) != 0;
	}

	/** Is there anything she would put into a chest? */
	public boolean hasSomethingToStore() {
		for (int slot = 0; slot < maxInventorySize; slot++) {
			ItemStack stack = getStackInSlot(slot);
			if (!stack.isEmpty() && !isProtected(slot) && !ItemHelper.isSugar(stack.getItem()) && stack.getItem() != Items.CLOCK) {
				return true;
			}
		}
		return false;
	}

	/** Items that cannot be read, because their mod is missing or the slot is taken. They are kept and written back. */
	private final List<NBTTagCompound> unreadItems = new ArrayList<>();

	@Override
	public void readFromNBT(NBTTagList list) {
		clear();
		unreadItems.clear();
		for (int i = 0; i < list.tagCount(); i++) {
			NBTTagCompound tag = list.getCompoundTagAt(i);
			ItemStack stack;
			try {
				stack = new ItemStack(tag);
			} catch (RuntimeException e) {
				LittleMaidReengaged.LOGGER.error("{}: item cannot be read and is kept as it is: {}", entityLittleMaid, tag, e);
				stack = ItemStack.EMPTY;
			}
			if (stack.isEmpty()) {
				if (tag.getByte("Count") > 0 && !tag.getString("id").isEmpty() && !tag.getString("id").equals("minecraft:air")) {
					unreadItems.add(tag.copy());
				}
				continue;
			}
			int slot = slotFromSaved(tag.getByte("Slot") & 0xff);
			if (slot < 0 || !getStackInSlot(slot).isEmpty()) {
				slot = firstEmpty(true);
			}
			if (slot < 0) {
				unreadItems.add(tag.copy());
			} else {
				setInventorySlotContents(slot, stack);
			}
		}
	}

	private static int slotFromSaved(int saved) {
		if (saved < maxInventorySize) {
			return saved;
		} else if (saved >= 100 && saved < 104) {
			return saved - 100 + maxInventorySize;
		} else if (saved == 150) {
			return handInventoryOffset + 1;
		} else if (saved == 200) {
			return handInventoryOffset;
		}
		return -1;
	}

	private static int slotToSaved(int slot) {
		if (slot < maxInventorySize) {
			return slot;
		} else if (slot < handInventoryOffset) {
			return slot - maxInventorySize + 100;
		}
		return slot == handInventoryOffset ? 200 : 150;
	}

	@Override
	public NBTTagList writeToNBT(NBTTagList list) {
		for (int slot = 0; slot < getSizeInventory(); slot++) {
			ItemStack stack = getStackInSlot(slot);
			if (stack.isEmpty()) {
				continue;
			}
			try {
				NBTTagCompound tag = new NBTTagCompound();
				tag.setByte("Slot", (byte) slotToSaved(slot));
				stack.writeToNBT(tag);
				list.appendTag(tag);
			} catch (RuntimeException e) {
				LittleMaidReengaged.LOGGER.error("{}: item in slot {} cannot be saved", entityLittleMaid, slot, e);
			}
		}
		for (NBTTagCompound tag : unreadItems) {
			list.appendTag(tag.copy());
		}
		return list;
	}

	@Override
	public String getName() {
		return "InsideSkirt";
	}

	@Override
	public int getSizeInventory() {
		// 一応
		return handInventoryOffset + 2;
	}

	@Override
	public void openInventory(EntityPlayer player) {
		entityLittleMaid.onGuiOpened();
	}

	@Override
	public void closeInventory(EntityPlayer player) {
		entityLittleMaid.onGuiClosed();
	}

	public void decrementAnimations() {
		for (int li = 0; li < getSizeInventory(); ++li) {
			if (!getStackInSlot(li).isEmpty()) {
				try {
					getStackInSlot(li).updateAnimation(entityLittleMaid.world,
							entityLittleMaid, li, this.currentItem == li);
				} catch (ClassCastException e) {
					getStackInSlot(li).updateAnimation(entityLittleMaid.world,
							entityLittleMaid.maidAvatar, li, this.currentItem == li);
				}
			}
		}
	}

/*
	@Override
	public int getTotalArmorValue() {
		// 身に着けているアーマーの防御力の合算
		// 頭部以外
		ItemStack lis = armorInventory[3];
		armorInventory[3] = null;
		// int li = super.getTotalArmorValue() * 20 / 17;
		int li = super.getTotalArmorValue();
		// 兜分の補正
		for (int lj = 0; lj < armorInventory.length; lj++) {
			if (armorInventory[lj] != null
					&& armorInventory[lj].getItem() instanceof ItemArmor) {
				li++;
			}
		}
		armorInventory[3] = lis;
		return li;
	}
*/

	// From InventoryPlayer
	public void damageArmor(float pDamage) {
		pDamage = Math.max(pDamage/4, 1);

		for (int i = 0; i < armorInventory.size(); ++i) {
			if (!armorInventory.get(i).isEmpty() && armorInventory.get(i).getItem() instanceof ItemArmor) {
				armorInventory.get(i).damageItem((int)pDamage, player);

				if (armorInventory.get(i).getCount() == 0) {
					armorInventory.set(i, ItemStack.EMPTY);
				}
			}
		}
	}
/*
	@Override
	public int getDamageVsEntity(Entity entity) {
		return getDamageVsEntity(entity, currentItem);
	}

	public int getDamageVsEntity(Entity entity, int index) {
		if (index < 0 || index >= getSizeInventory()) return 1;
		ItemStack itemstack = getStackInSlot(index);
		if (itemstack != null) {
			if (itemstack.getItem() instanceof ItemAxe) {
				// アックスの攻撃力を補正
				return itemstack.getDamageVsEntity(entity) * 3 / 2 + 1;

			} else {
				return itemstack.getDamageVsEntity(entity);
			}
		} else {
			return 1;
		}
	}
*/
	public void dropAllItems(boolean detonator) {
		// インベントリをブチマケロ！
		Explosion lexp = null;
		if (detonator) {
			// Mobによる破壊の是非
			lexp = new Explosion(entityLittleMaid.world, entityLittleMaid,
					entityLittleMaid.posX, entityLittleMaid.posY, entityLittleMaid.posZ, 3F, false, entityLittleMaid.world.getGameRules().getBoolean("mobGriefing"));
		}

//		armorInventory[3] = null;
		for (int i = 0; i < getSizeInventory(); i++) {
			ItemStack it = getStackInSlot(i);
			if (!it.isEmpty()) {
				if (detonator && isItemExplord(i)) {
					Item j = it.getItem();
					for (int l = 0; l < it.getCount(); l++) {
						// 爆薬ぶちまけ
						((BlockTNT)Block.getBlockFromItem(j)).onExplosionDestroy(
								entityLittleMaid.world,
								new BlockPos(
									MathHelper.floor(entityLittleMaid.posX)
									+ entityLittleMaid.getRNG().nextInt(7) - 3,
									MathHelper.floor(entityLittleMaid.posY)
									+ entityLittleMaid.getRNG().nextInt(7) - 3,
									MathHelper.floor(entityLittleMaid.posZ)
									+ entityLittleMaid.getRNG().nextInt(7) - 3
								), lexp);
					}
				} else {
					entityLittleMaid.entityDropItem(it, 0F);
				}
			}
			setInventorySlotContents(i, ItemStack.EMPTY);
		}
		if (detonator) {
			lexp.doExplosionA();
			lexp.doExplosionB(true);
		}
	}

	public void dropAllItems() {
		dropAllItems(false);
	}

	@Override
	public boolean isUsableByPlayer(EntityPlayer entityplayer) {
		if (entityLittleMaid.isDead) {
			return false;
		}
		return entityplayer.getDistanceSq(entityLittleMaid) <= 64D;
	}

	public ItemStack getCurrentItem() {
		if (currentItem >= handInventoryOffset + 1) {
			return offHandInventory.get(currentItem - (handInventoryOffset + 1));
		}
		if (currentItem >= handInventoryOffset) {
			return mainHandInventory[currentItem - handInventoryOffset];
		}
		if (currentItem >= 0 && currentItem < InventoryLittleMaid.maxInventorySize) {
			return mainInventory.get(currentItem);
		}
		return ItemStack.EMPTY;
	}

	@Override
	public boolean addItemStackToInventory(final ItemStack par1ItemStack) {
		if (par1ItemStack.isEmpty()) {
			return false;
		}

		int empty = getFirstEmptyStack();

		// Picking up items
		ItemStack buffer = par1ItemStack;
		int originalStackSize = buffer.getCount();

		// Open slots first. A protected slot only takes more of what is already in it.
		merge(buffer, false);
		if (buffer.getCount() > 0 && empty >= 0) {
			setInventorySlotContents(empty, buffer.copy());
			buffer.setCount(0);
		}
		merge(buffer, true);

		if (buffer.getCount() < originalStackSize) {
			markDirty();
			return buffer.getCount() <= 0;
		}

		return false;
	}

	private void merge(ItemStack buffer, boolean intoProtected) {
		for (int i = 0; i < getSizeInventory() && !buffer.isEmpty(); i++) {
			ItemStack target = getStackInSlot(i);
			if (isProtected(i) != intoProtected || target.isEmpty() || target.getItem() != buffer.getItem()
					|| target.getItemDamage() != buffer.getItemDamage() || !ItemStack.areItemStackTagsEqual(target, buffer)) {
				continue;
			}
			int moved = Math.min(buffer.getCount(), target.getItem().getItemStackLimit(target) - target.getCount());
			if (moved > 0) {
				target.grow(moved);
				target.setAnimationsToGo(5);
				buffer.shrink(moved);
			}
		}
	}

	public void setInventoryCurrentSlotContents(ItemStack itemstack) {
		if (currentItem > -1) {
			setInventorySlotContents(currentItem, itemstack);
		}
	}

	public int getInventorySlotContainItem(Item item) {
		// 指定されたアイテムIDの物を持っていれば返す
		for (int j = 0; j < getSizeInventory(); j++) {
			if (!getStackInSlot(j).isEmpty() && getStackInSlot(j).getItem() == item) {
				return j;
			}
		}

		return -1;
	}

	public int getInventorySlotContainItem(Class<? extends Item> itemClass) {
		// 指定されたアイテムクラスの物を持っていれば返す
		for (int j = 0; j < getSizeInventory(); j++) {
			// if (mainInventory[j] != null &&
			// mainInventory[j].getItem().getClass().isAssignableFrom(itemClass))
			// {
			if (!getStackInSlot(j).isEmpty()
					&& itemClass.isAssignableFrom(getStackInSlot(j).getItem().getClass())) {
				return j;
			}
		}

		return -1;
	}

	protected int getInventorySlotContainItemAndDamage(Item item, int damege) {
		if (damege == OreDictionary.WILDCARD_VALUE) {
			return getInventorySlotContainItem(item);
		}

		for (int i = 0; i < getSizeInventory(); i++) {
			if (!getStackInSlot(i).isEmpty() && getStackInSlot(i).getItem() == item
					&& getStackInSlot(i).getItemDamage() == damege) {
				return i;
			}
		}

		return -1;
	}

	protected ItemStack getInventorySlotContainItemStack(Item item) {
		// いらんかも？
		int j = getInventorySlotContainItem(item);
		return j > -1 ? mainInventory.get(j) : ItemStack.EMPTY;
	}

	protected ItemStack getInventorySlotContainItemStackAndDamege(Item item, int damege) {
		// いらんかも？
		int j = getInventorySlotContainItemAndDamage(item, damege);
		return j > -1 ? mainInventory.get(j) : ItemStack.EMPTY;
	}

	public int getInventorySlotContainItemFood() {
		// インベントリの最初の食料を返す
		for (int j = 0; j < getSizeInventory(); j++) {
			ItemStack mi = getStackInSlot(j);
			if (!mi.isEmpty() && mi.getItem() instanceof ItemFood) {
				if (((ItemFood) mi.getItem()).getHealAmount(mi) > 0) {
					return j;
				}
			}
		}
		return -1;
	}

	public int getSmeltingItem() {
		// 調理可能アイテムを返す
		for (int i = 0; i < entityLittleMaid.maidInventory.getSizeInventory(); i++) {
			if (isItemSmelting(i) && i != currentItem) {
				ItemStack mi = getStackInSlot(i);
				if (mi.getMaxDamage() > 0 && mi.getItemDamage() == 0) {
					// 修復レシピ対策
					continue;
				}
				// レシピ対応品
				return i;
			}
		}
		return -1;
	}

	public int getInventorySlotContainItemPotion(boolean flag, int potionID, boolean isUndead) {
		// インベントリの最初のポーションを返す
		// flag = true: 攻撃・デバフ系、 false: 回復・補助系
		// potionID: 要求ポーションのID
		for (int j = 0; j < getSizeInventory(); j++) {
			if (!getStackInSlot(j).isEmpty()
					&& getStackInSlot(j).getItem() instanceof ItemPotion) {
				ItemStack is = getStackInSlot(j);
				List list = PotionUtils.getEffectsFromStack(is);
				nextPotion: if (list != null) {
					PotionEffect potioneffect;
					for (Iterator iterator = list.iterator(); iterator
							.hasNext();) {
						potioneffect = (PotionEffect) iterator.next();
						if (Potion.getIdFromPotion(potioneffect.getPotion()) == potionID) break;
						if (Potion.getIdFromPotion(potioneffect.getPotion()) == 6) {
							if ((!flag && isUndead) || (flag && !isUndead)) {
								break nextPotion;
							}
						} else if (Potion.getIdFromPotion(potioneffect.getPotion()) == 7) {
							if ((flag && isUndead) || (!flag && !isUndead)) {
								break nextPotion;
							}
						} else if (potioneffect.getPotion().isBadEffect() != flag) {
							break nextPotion;
						}
					}
					return j;
				}
			}
		}
		return -1;
	}

	/** For what she picks up. An empty protected slot is the player's. */
	@Override
	public int getFirstEmptyStack() {
		return firstEmpty(false);
	}

	private int firstEmpty(boolean alsoProtected) {
		for (int i = 0; i < InventoryLittleMaid.maxInventorySize; i++) {
			if (mainInventory.get(i).isEmpty() && (alsoProtected || !isProtected(i))) {
				return i;
			}
		}

		return -1;
	}

	public boolean isItemBurned(int index) {
		// 燃えるアイテムか?
		return index > -1 && ItemHelper.isItemBurned(getStackInSlot(index));
	}

	public boolean isItemSmelting(int index) {
		// 燃えるアイテムか?
		return ItemHelper.isItemSmelting(getStackInSlot(index));
	}

	public boolean isItemExplord(int index) {
		// 爆発物？
		return (index >= 0) && ItemHelper.isItemExplord(getStackInSlot(index));
	}

	// インベントリの転送関連
	public boolean isChanged(int pIndex) {
		// 変化があったかの判定
		ItemStack lis = getStackInSlot(pIndex);
		return !ItemStack.areItemStacksEqual(lis, prevItems[pIndex]);
		// return (lis == null || prevItems[pIndex] == null) ?
		// (prevItems[pIndex] != lis) : !ItemStack.areItemStacksEqual(lis,
		// prevItems[pIndex]);
		// return prevItems[pIndex] != getStackInSlot(pIndex);
	}

	public void setChanged(int pIndex) {
		if (pIndex >= getSizeInventory()) {
			return;
		}
		prevItems[pIndex] = new ItemStack(Items.SUGAR);
	}

	public void resetChanged(int pIndex) {
		// 処理済みのチェック
		ItemStack lis = getStackInSlot(pIndex);
		prevItems[pIndex] = (lis.isEmpty() ? ItemStack.EMPTY : lis.copy());
	}

	public void clearChanged() {
		// 強制リロード用、ダミーを登録して強制的に一周させる
		ItemStack lis = new ItemStack(Items.SUGAR);
		for (int li = 0; li < prevItems.length; li++) {
			prevItems[li] = lis;
		}
	}

	@Override
	public boolean hasCustomName() {
		return true;
	}

	@Override
	public ITextComponent getDisplayName() {
		return new TextComponentString("MaidInventory");
	}

	@Override
	public ItemStack getStackInSlot(int index) {
		if (index < 0 || index >= getSizeInventory()) {
			// Other mods look for an item she does not have and get -1.
			return ItemStack.EMPTY;
		}
		ItemStack pItemStack;
		if (index >= handInventoryOffset + 1) {
			pItemStack = offHandInventory.get(index - (handInventoryOffset + 1));
		} else if (index >= handInventoryOffset) {
			pItemStack = mainHandInventory[index - handInventoryOffset];
		} else if (index >= maxInventorySize) {
			pItemStack = armorInventory.get(index-maxInventorySize);
		} else {
			pItemStack = mainInventory.get(index);
		}

		if (!pItemStack.isEmpty() && pItemStack.getCount() <= 0) {
			setInventorySlotContents(index, ItemStack.EMPTY);
			pItemStack = ItemStack.EMPTY;
		}

		return pItemStack;
	}

	@Override
	public ItemStack decrStackSize(int index, int count) {
		ItemStack target, returned = ItemStack.EMPTY;
		if (!(target = getStackInSlot(index)).isEmpty()) {
			returned = target.splitStack(count);
			if (target.getCount() == 0) {
				setInventorySlotContents(index, ItemStack.EMPTY);
			}
			return returned;
		}
		return ItemStack.EMPTY;
	}

	@Override
	public ItemStack removeStackFromSlot(int index) {
		ItemStack stack = getStackInSlot(index);
		setInventorySlotContents(index, ItemStack.EMPTY);
		return stack;
	}

	/** Always takes the stack. To refuse one, ask {@link #isItemValidForSlot} before; here it would be lost. */
	@Override
	public void setInventorySlotContents(int index, ItemStack stack) {
		if (index >= handInventoryOffset + 1) {
			offHandInventory.set(index - (handInventoryOffset + 1), stack);
		} else if (index >= handInventoryOffset) {
			mainHandInventory[index - handInventoryOffset] = stack;
		} else if (index >= maxInventorySize) {
			armorInventory.set(index - maxInventorySize, stack);
		} else if (index >= 0) {
			mainInventory.set(index, stack);
		}
		markDirty();
	}

	@Override
	public int getInventoryStackLimit() {
		return 64;
	}

	@Override
	public boolean isItemValidForSlot(int index, ItemStack stack) {
		if (!stack.isEmpty() && index >= maxInventorySize && index < handInventoryOffset) {
			int armorSlotIndex = index - maxInventorySize;
			for (EntityEquipmentSlot slot: EntityEquipmentSlot.values()) {
				if (slot.getSlotType()==EntityEquipmentSlot.Type.ARMOR && slot.getIndex() == armorSlotIndex) {
					if (stack.getItem().isValidArmor(stack, slot, entityLittleMaid)) {
						return true;
					}
				}
			}
		} else if (index >= 0 && index < getSizeInventory()) {
			return true;
		}
		return false;
	}

	@Override
	public int getField(int id) {
		return 0;
	}

	@Override
	public void setField(int id, int value) {

	}

	@Override
	public int getFieldCount() {
		// TODO Auto-generated method stub
		return 0;
	}

	@Override
	public void clear() {
		for (int i=0; i<getSizeInventory(); i++) {
			setInventorySlotContents(i, ItemStack.EMPTY);
		}
	}

}
