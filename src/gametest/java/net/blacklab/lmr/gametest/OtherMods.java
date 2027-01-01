package net.blacklab.lmr.gametest;

import static net.blacklab.lmr.gametest.Check.same;
import static net.blacklab.lmr.gametest.Check.that;
import static net.blacklab.lmr.gametest.GameTest.until;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;

import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.inventory.InventoryLittleMaid;
import net.blacklab.lmr.registry.MaidRecord;
import net.blacklab.lmr.registry.MaidRegistry;
import net.blacklab.lmr.registry.MaidState;
import net.blacklab.lmr.rules.Preset;
import net.blacklab.lmr.util.helper.ItemHelper;
import net.minecraft.block.Block;
import net.minecraft.block.BlockCrops;
import net.minecraft.block.state.IBlockState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.InventoryBasic;
import net.minecraft.item.Item;
import net.minecraft.item.ItemArmor;
import net.minecraft.item.ItemAxe;
import net.minecraft.item.ItemStack;
import net.minecraft.item.ItemSword;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.tileentity.TileEntity;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.BlockPos;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.items.CapabilityItemHandler;
import net.minecraftforge.items.IItemHandler;

/** Tests together with other mods. Each needs its mods in the same server and is left out without them. IDs: docs/INTEROPERABILITY_MATRIX.md. */
final class OtherMods {

	private static final List<GameTest> ALL = new ArrayList<>();
	private static Preset preset;

	private OtherMods() {}

	private static void test(String id, String text, int seconds, Function<Pen, GameTest.Going> start) {
		ALL.add(new GameTest(preset, id, text, seconds, start));
	}

	static List<GameTest> all() {
		ALL.clear();
		preset = Preset.CLASSIC;
		if (!present()) {
			return ALL;
		}
		test("INT-07", "Every sword and axe of every mod hits once and wears", 20, OtherMods::weapons);
		test("INT-08", "Every armour of every mod is worn, protects and is saved", 20, OtherMods::armour);
		test("INT-09", "Every monster of every mod hits her and is hit", 20, OtherMods::monsters);
		if (Item.getByNameOrId("iceandfire:troll_weapon.axe") != null) {
			test("INT-07", "A troll's axe, which needs a pause before each blow", 60, pen -> {
				EntityLittleMaid maid = pen.maid(0, 0, "Fencer", "{}", "iceandfire:troll_weapon.axe");
				pen.spawn("husk", 4, 4);
				return until(() -> pen.all(EntityHusk.class).isEmpty(), () -> pen.all(EntityHusk.class) + ", charged " + maid.maidAvatar.getCooledAttackStrength(0));
			});
		}
		if (Loader.isModLoaded("carryon")) {
			test("INT-10", "Carry On: picked up, put down, nothing lost", 5, OtherMods::carried);
		}
		for (String crop : new String[] { "harvestcraft:pamtomatocrop", "harvestcraft:pamcorncrop", "harvestcraft:pamonioncrop", "growthcraft_rice:ricecrop" }) {
			if (Block.getBlockFromName(crop) instanceof BlockCrops) {
				test("INT-01", "Ripe " + crop + " is harvested, unripe is left alone", 60, pen -> farm(pen, crop));
			}
		}
		if (Loader.isModLoaded("foodfunk")) {
			test("INT-04", "Food Funk: food of different age is never put together", 5, pen -> {
				InventoryBasic chest = new InventoryBasic("", false, 27);
				EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}");
				for (int age = 1; age <= 3; age++) {
					String rot = "{start:" + age * 1000 + "L,time:168000L}";
					ItemStack apples = new ItemStack(Pen.tag("{id:\"minecraft:apple\",Count:5b,Damage:0s,ForgeCaps:{\"foodfunk:rot\":" + rot + "},tag:{Rot:" + rot + "}}"));
					that(maid.maidInventory.addItemStackToInventory(apples), "she does not take them");
				}
				for (int i = 0; i < 3; i++) {
					same((i + 1) * 1000L, age(maid.maidInventory.getStackInSlot(i)), "age with her");
					that(ItemHelper.store(chest, maid.maidInventory.getStackInSlot(i)), "not stored");
				}
				for (int i = 0; i < 3; i++) {
					same(5, chest.getStackInSlot(i).getCount(), "apples");
					same((i + 1) * 1000L, age(chest.getStackInSlot(i)), "age in the chest");
				}
				return null;
			});
		}
		if (Loader.isModLoaded("lootr")) {
			test("INT-05", "Lootr: nothing is put into a chest that is different for each player", 40, pen -> stays(pen, "lootr:lootr_chest"));
		}
		preset = Preset.ENHANCED;
		if (Loader.isModLoaded("ironchest")) {
			test("INT-05", "Iron Chests: things arrive once", 60, pen -> store(pen, "ironchest:iron_chest", false));
		}
		if (Loader.isModLoaded("storagedrawers")) {
			test("INT-05", "Storage Drawers: more of what is in a drawer, nothing else", 60, pen -> store(pen, "storagedrawers:basicdrawers", true));
		}
		if (Loader.isModLoaded("retro_sophisticated_backpacks")) {
			test("INT-06", "A backpack goes into a chest with what is in it", 5, OtherMods::backpack);
		}
		return ALL;
	}

	private static long age(ItemStack food) {
		return food.writeToNBT(new NBTTagCompound()).getCompoundTag("ForgeCaps").getCompoundTag("foodfunk:rot").getLong("start");
	}

	static boolean present() {
		return !Loader.instance().getActiveModList().stream().allMatch(mod -> isOwn(mod.getModId()));
	}

	private static boolean isOwn(String mod) {
		return java.util.Arrays.asList("minecraft", "mcp", "fml", "forge", "cleanroom", "cleanmix", "mixinbooter", "configanytime", "lmreengaged", "lmmxgametest")
				.contains(mod.toLowerCase(java.util.Locale.ROOT)) || mod.toLowerCase(java.util.Locale.ROOT).startsWith("lmreengaged");
	}

	/** All problems at once, and how many things were tried in each mod. */
	private static final class Result {
		private final Map<String, Integer> tried = new TreeMap<>();
		private final List<String> problems = new ArrayList<>();

		void attempt(Object name, Runnable part) {
			tried.merge(String.valueOf(name).replaceAll(":.*", ""), 1, Integer::sum);
			try {
				part.run();
			} catch (Throwable t) {
				problems.add(name + ": " + (t instanceof AssertionError ? t.getMessage() : t + " at " + t.getStackTrace()[0]));
			}
		}

		void report(String what) {
			GameTests.LOG.info("{}: {}", what, tried);
			that(problems.isEmpty(), problems.size() + " problems: " + String.join("; ", problems));
		}
	}

	// ------------------------------------------------------------------ fighting

	private static GameTest.Going weapons(Pen pen) {
		Result result = new Result();
		EntityLittleMaid maid = pen.maid(0, 0, "Bloodsucker", "{}");
		EntityLiving husk = (EntityLiving) pen.spawn("husk", 1, 1, "{NoAI:1b,Attributes:[{Name:\"generic.maxHealth\",Base:1000}],Health:1000f}");
		for (Item item : ForgeRegistries.ITEMS) {
			if (item.getRegistryName().getNamespace().equals("minecraft") || !(item instanceof ItemSword) && !(item instanceof ItemAxe)
					|| item.getRegistryName().getPath().startsWith("troll_weapon")) {
				// Those of Ice and Fire do nothing without a pause before the blow. They have their own test.
				continue;
			}
			result.attempt(item.getRegistryName(), () -> {
				ItemStack stack = new ItemStack(item);
				maid.maidInventory.setInventorySlotContents(InventoryLittleMaid.handInventoryOffset, stack);
				maid.setEquipItem(InventoryLittleMaid.handInventoryOffset);
				husk.setHealth(1000);
				husk.hurtResistantTime = 0;
				// Slow weapons need some time. Here all of it is over in one tick.
				for (int i = 0; i < 45 && husk.getHealth() == 1000; i++) {
					maid.attackEntityAsMob(husk);
				}
				that(husk.getHealth() < 1000, "no damage");
				that(husk.getHealth() > 800, "damage " + (1000 - husk.getHealth()));
				that(!stack.isItemStackDamageable() || stack.getItemDamage() <= 2, "wear " + stack.getItemDamage());
			});
		}
		result.report("Weapons");
		return null;
	}

	private static GameTest.Going armour(Pen pen) {
		Result result = new Result();
		for (Item item : ForgeRegistries.ITEMS) {
			if (item.getRegistryName().getNamespace().equals("minecraft") || !(item instanceof ItemArmor)) {
				continue;
			}
			result.attempt(item.getRegistryName(), () -> {
				EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}");
				try {
					EntityEquipmentSlot slot = ((ItemArmor) item).armorType;
					maid.setItemStackToSlot(slot, new ItemStack(item));
					pen.world.updateEntity(maid);
					maid.getTotalArmorValue();
					maid.attackEntityFrom(DamageSource.causeMobDamage(maid), 2);
					that(maid.isEntityAlive(), "she died");
					NBTTagCompound tag = new NBTTagCompound();
					maid.writeToNBT(tag);
					that(tag.getTag("Inventory").toString().contains('"' + item.getRegistryName().toString() + '"'), "not saved");
				} finally {
					maid.setDead();
				}
			});
		}
		result.report("Armour");
		return null;
	}

	private static GameTest.Going monsters(Pen pen) {
		Result result = new Result();
		for (EntityEntry entry : ForgeRegistries.ENTITIES) {
			if (entry.getRegistryName().getNamespace().equals("minecraft") || !IMob.class.isAssignableFrom(entry.getEntityClass())
					|| !EntityLiving.class.isAssignableFrom(entry.getEntityClass())) {
				continue;
			}
			EntityLittleMaid maid = pen.maid(0, 0, "Bloodsucker", "{}", "iron_axe");
			EntityLiving monster = (EntityLiving) EntityList.createEntityByIDFromName(entry.getRegistryName(), pen.world);
			if (monster == null) {
				continue;
			}
			monster.setPosition(maid.posX + 1, maid.posY, maid.posZ);
			result.attempt(entry.getRegistryName(), () -> {
				pen.world.spawnEntity(monster);
				monster.setAttackTarget(maid);
				monster.attackEntityAsMob(maid);
				maid.hurtResistantTime = 0;
				maid.attackEntityFrom(DamageSource.causeMobDamage(monster), 1);
				maid.hurtResistantTime = 0;
				maid.attackEntityFrom(DamageSource.causeIndirectDamage(new net.minecraft.entity.projectile.EntityTippedArrow(pen.world, monster), monster), 1);
				if (maid.isEntityAlive()) {
					maid.getIFF(monster);
					maid.attackEntityAsMob(monster);
					pen.world.updateEntity(maid);
				}
				that(!Double.isNaN(maid.motionX) && Math.abs(maid.motionX) < 20, "she flies away with " + maid.motionX);
			});
			maid.setDead();
			monster.setDead();
			pen.all(Entity.class).forEach(Entity::setDead);
		}
		result.report("Monsters");
		return null;
	}

	// ------------------------------------------------------------------ carrying

	private static GameTest.Going carried(Pen pen) {
		EntityLittleMaid maid = pen.maid(2, 2, "Fencer", "{CustomName:\"Rosa\"}", "iron_sword", 1, "diamond", 9);
		EntityPlayerMP owner = pen.owner(1, 1);
		owner.setSneaking(true);
		owner.getEntityData().setBoolean("carryOnKeyPressed", true);
		owner.capabilities.isCreativeMode = true;
		try {
			PlayerInteractEvent.EntityInteract event = new PlayerInteractEvent.EntityInteract(owner, EnumHand.MAIN_HAND, maid);
			MinecraftForge.EVENT_BUS.post(event);
			if (owner.getHeldItemMainhand().isEmpty()) {
				that(maid.isEntityAlive() && Pen.count(maid.maidInventory, "diamond") == 9, "not picked up, but changed");
				throw new AssertionError("not picked up");
			}
			that(!maid.isEntityAlive(), "she is there twice");
		} finally {
			owner.setSneaking(false);
			owner.capabilities.isCreativeMode = false;
			owner.getEntityData().removeTag("carryOnKeyPressed");
		}
		MaidRecord record = MaidRegistry.of(pen.world).get(maid.getUniqueID());
		that(record != null && record.copy != null, "not in the registry");
		return GameTest.after(2, () -> {
			that(record.state != MaidState.DEAD, "the registry thinks that she is dead");
			BlockPos ground = pen.at(-2, -1, -2);
			owner.getHeldItemMainhand().getItem().onItemUse(owner, pen.world, ground, EnumHand.MAIN_HAND, EnumFacing.UP, 0.5F, 1, 0.5F);
			owner.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
			List<EntityLittleMaid> there = pen.all(EntityLittleMaid.class);
			same(1, there.size(), "maids after putting her down");
			EntityLittleMaid again = there.get(0);
			same("Rosa", again.getName(), "name");
			same(9, Pen.count(again.maidInventory, "diamond"), "diamonds");
			same(pen.ownerId(), again.getMaidMasterUUID(), "owner");
			same(maid.getUniqueID(), again.getUniqueID(), "ID");
			that(again.getHealth() > 0, "no health");
		});
	}

	// ------------------------------------------------------------------ farm and storage

	private static GameTest.Going farm(Pen pen, String name) {
		BlockCrops crop = (BlockCrops) Block.getBlockFromName(name);
		pen.fill(-6, -1, -6, 6, -1, 6, "stone").fill(-4, -1, 0, 4, -1, 0, "water").fill(-4, -1, -1, 4, -1, -1, "farmland 7").fill(-4, -1, 1, 4, -1, 1, "farmland 7");
		for (int i = -4; i <= 4; i++) {
			pen.world.setBlockState(pen.at(i, 0, -1), crop.withAge(crop.getMaxAge()), 2);
			pen.world.setBlockState(pen.at(i, 0, 1), crop.withAge(0), 2);
		}
		pen.maid(0, 4, "Farmer", "{}", Pen.lasting("iron_hoe"));
		return until(() -> {
			int ripe = pen.blocks(state -> state.getBlock() == crop && crop.isMaxAge(state));
			int young = 0;
			for (int i = -4; i <= 4; i++) {
				IBlockState state = pen.world.getBlockState(pen.at(i, 0, 1));
				young += state.getBlock() == crop ? 1 : 0;
			}
			same(9, young, "young plants");
			return ripe == 0;
		}, () -> pen.blocks(state -> state.getBlock() == crop && crop.isMaxAge(state)) + " ripe plants left");
	}

	private static EntityLittleMaid fullMaid(Pen pen) {
		EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
		for (int i = 0; i < 18; i++) {
			maid.maidInventory.setInventorySlotContents(i, Pen.item(i % 2 == 0 ? "dirt" : "iron_ingot", 64));
		}
		return maid;
	}

	private static GameTest.Going stays(Pen pen, String chest) {
		that(Block.getBlockFromName(chest) != null, "no block " + chest);
		pen.set(3, 0, 3, chest);
		EntityLittleMaid maid = fullMaid(pen);
		return GameTest.always(30, () -> Pen.count(maid.maidInventory, "dirt") == 9 * 64, "she has put something into it");
	}

	private static int inside(Pen pen, String item) {
		TileEntity tile = pen.world.getTileEntity(pen.at(3, 0, 3));
		IItemHandler items = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
		int count = 0;
		for (int i = 0; i < items.getSlots(); i++) {
			count += items.getStackInSlot(i).getItem() == Item.getByNameOrId(item) ? items.getStackInSlot(i).getCount() : 0;
		}
		return count;
	}

	private static GameTest.Going store(Pen pen, String chest, boolean drawer) {
		pen.set(3, 0, 3, chest);
		TileEntity tile = pen.world.getTileEntity(pen.at(3, 0, 3));
		IItemHandler items = tile.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null);
		that(items != null, "no items in " + tile);
		ItemStack first = Pen.item("dirt", 1);
		for (int i = 0; i < items.getSlots() && !first.isEmpty(); i++) {
			first = items.insertItem(i, first, false);
		}
		same(1, inside(pen, "dirt"), "dirt at the beginning");
		EntityLittleMaid maid = fullMaid(pen);
		return until(() -> {
			same(9 * 64 + 1, inside(pen, "dirt") + Pen.count(maid.maidInventory, "dirt") + pen.dropped("dirt"), "dirt");
			same(9 * 64, inside(pen, "iron_ingot") + Pen.count(maid.maidInventory, "iron_ingot") + pen.dropped("iron_ingot"), "iron");
			that(!drawer || inside(pen, "iron_ingot") == 0, "iron in the drawer");
			return inside(pen, "dirt") >= 9 * 64;
		}, () -> inside(pen, "dirt") + " dirt in it, " + Pen.count(maid.maidInventory, "dirt") + " with her");
	}

	private static GameTest.Going backpack(Pen pen) {
		ItemStack pack = ItemStack.EMPTY;
		for (Item item : ForgeRegistries.ITEMS) {
			if (item.getRegistryName().getNamespace().equals("retro_sophisticated_backpacks") && item.getRegistryName().getPath().contains("backpack")
					&& new ItemStack(item).hasCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null)) {
				pack = new ItemStack(item);
				break;
			}
		}
		that(!pack.isEmpty(), "no backpack found");
		pack.getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).insertItem(0, Pen.item("diamond", 9), false);
		NBTTagCompound before = pack.writeToNBT(new NBTTagCompound());
		EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}");
		that(maid.maidInventory.addItemStackToInventory(pack), "she does not take it");
		ItemStack hers = maid.maidInventory.getStackInSlot(0);
		InventoryBasic chest = new InventoryBasic("", false, 27);
		that(ItemHelper.store(chest, hers), "not stored");
		same(before, chest.getStackInSlot(0).writeToNBT(new NBTTagCompound()), "backpack");
		same(9, chest.getStackInSlot(0).getCapability(CapabilityItemHandler.ITEM_HANDLER_CAPABILITY, null).getStackInSlot(0).getCount(), "diamonds in it");
		return null;
	}
}
