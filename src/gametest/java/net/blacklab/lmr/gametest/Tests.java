package net.blacklab.lmr.gametest;

import static net.blacklab.lmr.gametest.Check.same;
import static net.blacklab.lmr.gametest.Check.that;
import static net.blacklab.lmr.gametest.GameTest.after;
import static net.blacklab.lmr.gametest.GameTest.always;
import static net.blacklab.lmr.gametest.GameTest.until;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Function;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.api.event.EventLMRE;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.entity.experience.ExperienceUtil;
import net.blacklab.lmr.inventory.InventoryLittleMaid;
import net.blacklab.lmr.network.MaidList;
import net.blacklab.lmr.registry.MaidManager;
import net.blacklab.lmr.item.ItemMaidContract;
import net.blacklab.lmr.registry.MaidRecord;
import net.blacklab.lmr.registry.MaidRegistry;
import net.blacklab.lmr.registry.MaidState;
import net.blacklab.lmr.rules.Rules;
import net.blacklab.lmr.rules.Rule;
import net.blacklab.lmr.registry.TargetSettings;
import net.blacklab.lmr.rules.Preset;
import net.blacklab.lmr.util.IFF;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.ai.attributes.IAttribute;
import net.minecraft.entity.ai.attributes.RangedAttribute;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityCreeper;
import net.minecraft.entity.monster.EntityHusk;
import net.minecraft.entity.passive.EntityCow;
import net.minecraft.entity.passive.EntitySheep;
import net.minecraft.entity.passive.EntityVillager;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Blocks;
import net.minecraft.inventory.EntityEquipmentSlot;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EnumFacing;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.EnumHand;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.AttachCapabilitiesEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/** The tests. The IDs are those of docs/TEST_MATRIX.md. */
final class Tests {

	private static final List<GameTest> ALL = new ArrayList<>();
	private static final int GROUND = 13 * 13;
	private static Preset preset;

	private Tests() {}

	/** On the ground beside the middle of the pen. */
	private static void use(Pen pen, EntityPlayerMP player, ItemStack stack) {
		player.setHeldItem(EnumHand.MAIN_HAND, stack);
		stack.getItem().onItemUse(player, pen.world, pen.at(2, -1, 2), EnumHand.MAIN_HAND, EnumFacing.UP, 0, 0, 0);
	}

	private static void test(String id, String text, int seconds, Function<Pen, GameTest.Going> start) {
		ALL.add(new GameTest(preset, id, text, seconds, start));
	}

	static List<GameTest> all() {
		ALL.clear();
		for (Preset each : Preset.values()) {
			preset = each;
			jobs();
		}
		preset = Preset.CLASSIC;
		walking();
		owner();
		targets();
		levels();
		saving();
		onlyInEnhanced(false);
		preset = Preset.ENHANCED;
		onlyInEnhanced(true);
		return ALL;
	}

	// ------------------------------------------------------------------ jobs

	/** She gets the job as in the game: the tool in her hand, and sugar from her owner. */
	private static EntityLittleMaid hired(Pen pen, String tool, int count, String job, Object... items) {
		EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}", items);
		Pen.hand(maid, tool, count);
		Pen.use(pen.owner(1, 0), maid, Pen.item("sugar", 1));
		same(job, maid.getMaidModeString(maid.getMaidModeInt()), "job");
		that(!maid.isMaidWait(), "she still waits");
		maid.setFreedom(true);
		pen.world.playerEntities.removeIf(p -> p.getUniqueID().equals(pen.ownerId()));
		return maid;
	}

	private static void jobs() {
		test("AI-010", "Fencer defeats a husk", 60, pen -> {
			EntityLittleMaid maid = hired(pen, "iron_sword", 1, "Fencer");
			pen.spawn("husk", 4, 4);
			return until(() -> pen.all(EntityHusk.class).isEmpty(), () -> pen.all(EntityHusk.class) + " against " + maid + ", health " + maid.getHealth() + ", target "
					+ maid.getAttackTarget() + ", hand " + maid.getHeldItemMainhand() + ", job " + maid.getMaidModeString() + pen.all(EntityHusk.class).get(0).getHealth());
		});
		test("AI-010", "Bloodsucker defeats a husk", 60, pen -> {
			hired(pen, "iron_axe", 1, "Bloodsucker");
			pen.spawn("husk", 4, 4);
			return until(() -> pen.all(EntityHusk.class).isEmpty(), () -> pen.all(EntityHusk.class));
		});
		test("AI-010, REG-016", "Archer hits a husk, arrows are used", 90, pen -> {
			EntityLittleMaid maid = hired(pen, "bow", 1, "Archer", "arrow", 64);
			pen.spawn("husk", 5, 5, "{NoAI:1b}");
			return until(() -> pen.all(EntityHusk.class).isEmpty() && Pen.count(maid.maidInventory, "arrow") < 64,
					() -> Pen.count(maid.maidInventory, "arrow") + " arrows, " + pen.all(EntityHusk.class) + pen.all(EntityHusk.class).stream().map(h -> h.getHealth() + "/" + h.getMaxHealth() + " armour " + h.getTotalArmorValue() + h.getActivePotionEffects()).collect(java.util.stream.Collectors.toList()));
		});
		test("AI-010", "Blazing star sets fire", 90, pen -> {
			hired(pen, "bow", 1, "Blazingstar", "arrow", 64, "flint_and_steel");
			pen.spawn("husk", 5, 5, "{NoAI:1b}");
			return until(() -> pen.blocks(Blocks.FIRE) > 0 || pen.all(EntityHusk.class).isEmpty(), () -> pen.all(EntityHusk.class));
		});
		test("AI-010", "Shears: a sheep is shorn, not hurt", 60, pen -> {
			EntityLittleMaid maid = hired(pen, "shears", 1, "Ripper");
			EntitySheep sheep = (EntitySheep) pen.spawn("sheep", 4, 4);
			return until(() -> sheep.getSheared() && sheep.getHealth() == sheep.getMaxHealth()
					&& Pen.count(maid.maidInventory, "wool") + pen.dropped("wool") > 0, () -> sheep + ", shorn " + sheep.getSheared());
		});
		test("AI-010", "Shears: a creeper after her does not explode while they last", 40, pen -> {
			EntityLittleMaid maid = hired(pen, "shears", 1, "Ripper");
			maid.getHeldItemMainhand().setTagCompound(null);
			EntityCreeper creeper = (EntityCreeper) pen.spawn("creeper", 4, 4);
			return tick -> {
				creeper.setAttackTarget(maid);
				that(maid.isEntityAlive() && creeper.isEntityAlive(), "it exploded, after " + tick / 20 + " seconds");
				that(tick < 160 || maid.getHeldItemMainhand().getItemDamage() > 0, "the shears were not needed");
				return tick >= 160;
			};
		});
		test("AI-010", "Shears: burning TNT is put out", 20, pen -> {
			hired(pen, "shears", 1, "Ripper");
			pen.spawn("tnt", 3, 3, "{Fuse:100}");
			return after(8, () -> {
				same(GROUND, pen.blocks(Blocks.GRASS), "blocks of the ground");
				that(pen.all(net.minecraft.entity.item.EntityTNTPrimed.class).isEmpty(), "still burning");
			});
		});
		test("AI-010", "Cook fills a furnace and takes out the steaks", 120, pen -> {
			pen.set(4, 0, 4, "furnace 2");
			EntityLittleMaid maid = hired(pen, "coal", 4, "Cooking", "beef", 5);
			return until(() -> Pen.count(maid.maidInventory, "cooked_beef") == 5,
					() -> Pen.count(maid.maidInventory, "cooked_beef") + " steaks, furnace " + contents(pen.box(4, 0, 4)));
		});
		test("REG-043", "Cook with a full inventory loses nothing", 90, pen -> {
			pen.set(4, 0, 4, "furnace 2");
			EntityLittleMaid maid = hired(pen, "coal", 4, "Cooking");
			for (int i = 0; i < 18; i++) {
				maid.maidInventory.setInventorySlotContents(i, Pen.item("cobblestone", 64));
			}
			pen.box(4, 0, 4).setInventorySlotContents(2, Pen.item("cooked_beef", 64));
			return after(60, () -> same(64, Pen.count(pen.box(4, 0, 4), "cooked_beef") + Pen.count(maid.maidInventory, "cooked_beef") + pen.dropped("cooked_beef"), "steaks"));
		});
		test("AI-010", "Pharmacist brews potions with an effect", 150, pen -> {
			pen.set(4, 0, 4, "brewing_stand");
			ItemStack water = Pen.item("potion", 1);
			water.setTagCompound(Pen.tag("{Potion:\"minecraft:water\"}"));
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}", water.copy(), water.copy(), "nether_wart", 1, "sugar", 1, "blaze_powder", 3);
			maid.maidInventory.setInventorySlotContents(InventoryLittleMaid.handInventoryOffset, water.copy());
			Pen.use(pen.owner(1, 0), maid, Pen.item("sugar", 1));
			same("Pharmacist", maid.getMaidModeString(maid.getMaidModeInt()), "job");
			maid.setFreedom(true);
			pen.world.playerEntities.removeIf(p -> p.getUniqueID().equals(pen.ownerId()));
			return until(() -> brewed(maid.maidInventory) + brewed(pen.box(4, 0, 4)) == 3,
					() -> contents(maid.maidInventory) + " stand " + contents(pen.box(4, 0, 4)));
		});
		test("AI-010", "Torcher lights a dark room", 90, pen -> {
			pen.fill(-7, 0, -7, 7, 3, 7, "stone 0 outline").fill(-6, 0, -6, 6, 2, 6, "air");
			hired(pen, "torch", 16, "Torcher");
			return until(() -> pen.blocks(Blocks.TORCH) >= 2, () -> pen.blocks(Blocks.TORCH) + " torches");
		});
		test("AI-010, REG-016", "Farmer hoes, sows and harvests", 120, pen -> {
			pen.fill(-6, -1, -6, 6, -1, 6, "stone").fill(-4, -1, 0, 4, -1, 0, "water").fill(-4, -1, 1, 4, -1, 1, "dirt").fill(-4, -1, -1, 4, -1, -1, "farmland 7").fill(-4, 0, -1, 4, 0, -1, "wheat 7");
			EntityLittleMaid maid = pen.maid(0, 4, "Escorter", "{Wait:1b}", "wheat_seeds", 32);
			Pen.hand(maid, "iron_hoe", 1);
			Pen.use(pen.owner(1, 4), maid, Pen.item("sugar", 1));
			same("Farmer", maid.getMaidModeString(maid.getMaidModeInt()), "job");
			maid.setFreedom(true);
			pen.world.playerEntities.removeIf(p -> p.getUniqueID().equals(pen.ownerId()));
			return until(() -> pen.blocks(s -> s.getBlock() == Blocks.WHEAT && s.getValue(net.minecraft.block.BlockCrops.AGE) == 7) == 0
					&& pen.blocks(s -> s.getBlock() == Blocks.WHEAT) >= 16,
					() -> pen.blocks(Blocks.WHEAT) + " plants, " + pen.blocks(Blocks.FARMLAND) + " farmland, " + contents(maid.maidInventory));
		});
		for (String job : new String[] { "Escorter", "FarmPorter" }) {
			test("AI-010, REG-014", job + " puts things into a chest, and nothing is lost or doubled", 90, pen -> {
				pen.set(4, 0, 4, "chest 2");
				EntityLittleMaid maid = pen.maid(0, 0, job, "{}");
				for (int i = 0; i < 18; i++) {
					maid.maidInventory.setInventorySlotContents(i, Pen.item("dirt", 64));
				}
				return until(() -> {
					int chest = Pen.count(pen.box(4, 0, 4), "dirt");
					same(18 * 64, chest + Pen.count(maid.maidInventory, "dirt") + pen.dropped("dirt"), "dirt");
					return chest >= 9 * 64;
				}, () -> Pen.count(pen.box(4, 0, 4), "dirt") + " in the chest");
			});
		}
		test("AI-010", "Healer feeds her hungry owner", 60, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Healer", "{Freedom:0b}", "bread", 8);
			Pen.hand(maid, "bread", 8);
			EntityPlayerMP owner = pen.owner(2, 2);
			owner.getFoodStats().setFoodLevel(6);
			return until(() -> owner.getFoodStats().getFoodLevel() >= 11, () -> "food " + owner.getFoodStats().getFoodLevel());
		});
		test("AI-010", "She picks up what lies around", 30, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			pen.spawn("item", 4, 4, "{Item:{id:\"minecraft:diamond\",Count:3b,Damage:0s},PickupDelay:0s}");
			return until(() -> Pen.count(maid.maidInventory, "diamond") == 3, () -> contents(maid.maidInventory));
		});
		for (String tool : new String[] { "wooden_hoe", "wooden_sword", "torch" }) {
			test("AI-015", "A tool that burns does not make a cook: " + tool, 5, pen -> {
				hired(pen, tool, 1, tool.equals("torch") ? "Torcher" : tool.equals("wooden_hoe") ? "Farmer" : "Fencer");
				return null;
			});
		}
		test("REG-015", "A worn out sword is replaced by the next one", 60, pen -> {
			EntityLittleMaid maid = hired(pen, "iron_sword", 1, "Fencer", "stone_sword");
			maid.getHeldItemMainhand().setTagCompound(null);
			maid.getHeldItemMainhand().setItemDamage(maid.getHeldItemMainhand().getMaxDamage());
			pen.spawn("husk", 4, 4);
			return until(() -> Item.getByNameOrId("stone_sword") == maid.getHeldItemMainhand().getItem(), () -> "in her hand " + maid.getHeldItemMainhand());
		});
	}

	private static int brewed(IInventory inventory) {
		int count = 0;
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			NBTTagCompound tag = inventory.getStackInSlot(i).getTagCompound();
			if (tag != null && tag.hasKey("Potion") && !tag.getString("Potion").endsWith("water") && !tag.getString("Potion").endsWith("awkward")) {
				count++;
			}
		}
		return count;
	}

	private static String contents(IInventory inventory) {
		StringBuilder text = new StringBuilder("[");
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			if (!inventory.getStackInSlot(i).isEmpty()) {
				text.append(i).append(": ").append(inventory.getStackInSlot(i))
						.append(inventory.getStackInSlot(i).hasTagCompound() ? inventory.getStackInSlot(i).getTagCompound() : "").append(' ');
			}
		}
		return text + "]";
	}

	// ------------------------------------------------------------------ walking

	private static void follow(String id, String text, Function<Pen, Pen> build) {
		test(id, text, 30, pen -> {
			build.apply(pen);
			EntityLittleMaid maid = pen.maid(-4, 0, "Escorter", "{Freedom:0b}");
			EntityPlayerMP owner = pen.owner(5, 0);
			return until(() -> maid.getDistanceSq(owner) < 25, () -> "she is " + maid.getDistance(owner) + " blocks away");
		});
	}

	private static void walking() {
		follow("AI-001", "She follows over an open field", pen -> pen);
		follow("AI-002", "She follows through a gap", pen -> wall(pen).fill(0, 0, 0, 0, 1, 0, "air"));
		follow("AI-002", "She opens a closed door", pen -> wall(pen).set(0, 0, 0, "wooden_door 0").set(0, 1, 0, "wooden_door 8"));
		follow("AI-002", "She goes through an open iron door", pen -> wall(pen).set(0, 0, 0, "iron_door 4").set(0, 1, 0, "iron_door 8"));
		follow("AI-002", "She crosses rails", pen -> pen.fill(0, 0, -6, 0, 0, 6, "rail"));
		follow("AI-001", "She climbs a step", pen -> pen.fill(0, 0, -6, 6, 0, 6, "stone").fill(3, 0, -2, 6, 0, 2, "air"));
		test("AI-001", "She is brought to an owner who is far away", 30, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Freedom:0b}");
			EntityPlayerMP owner = pen.owner(0, 0);
			owner.setPosition(owner.posX, owner.posY, owner.posZ + 22);
			return until(() -> maid.getDistanceSq(owner) < 36, () -> "she is " + maid.getDistance(owner) + " blocks away");
		});
		test("AI-001", "Who waits is not brought along", 15, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Freedom:0b,Wait:1b}");
			EntityPlayerMP owner = pen.owner(0, 0);
			owner.setPosition(owner.posX, owner.posY, owner.posZ + 22);
			return always(10, () -> maid.getDistanceSq(pen.at(0, 0, 0)) < 9, "she left");
		});
		test("REG-009", "A wild maid without an owner lives in peace", 20, pen -> {
			EntityLittleMaid maid = (EntityLittleMaid) pen.spawn("lmreengaged:littlemaid", 0, 0);
			return always(15, maid::isEntityAlive, "she is gone");
		});
	}

	private static Pen wall(Pen pen) {
		return pen.fill(0, 0, -6, 0, 2, 6, "stone");
	}

	// ------------------------------------------------------------------ owner

	private static void owner() {
		test("REG-042", "A cake hires her, one cake is used", 5, pen -> {
			EntityLittleMaid maid = (EntityLittleMaid) pen.spawn("lmreengaged:littlemaid", 0, 0);
			EntityPlayerMP owner = pen.owner(1, 0);
			Ear ear = new Ear(maid);
			ItemStack left = Pen.use(owner, maid, Pen.item("cake", 1));
			that(left.isEmpty(), "the cake is still there");
			that(maid.isContractEX() && maid.isMaidContractOwner(owner), "not hired");
			same(1, ear.hired, "events");
			return null;
		});
		test("REG-042", "Hired with the other hand, that hand is emptied", 5, pen -> {
			EntityLittleMaid maid = (EntityLittleMaid) pen.spawn("lmreengaged:littlemaid", 0, 0);
			EntityPlayerMP owner = pen.owner(1, 0);
			owner.setHeldItem(EnumHand.MAIN_HAND, Pen.item("diamond", 5));
			owner.setHeldItem(EnumHand.OFF_HAND, Pen.item("cake", 1));
			maid.processInitialInteract(owner, EnumHand.OFF_HAND);
			that(maid.isMaidContractOwner(owner), "not hired");
			that(owner.getHeldItemOffhand().isEmpty(), "the cake is still there");
			same(5, owner.getHeldItemMainhand().getCount(), "diamonds");
			owner.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
			return null;
		});
		test("REG-042", "Sugar: wait and go on", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Freedom:0b}");
			EntityPlayerMP owner = pen.owner(1, 0);
			same(4, Pen.use(owner, maid, Pen.item("sugar", 5)).getCount(), "sugar left");
			that(maid.isMaidWait(), "she does not wait");
			Pen.use(owner, maid, Pen.item("sugar", 1));
			that(!maid.isMaidWait(), "she still waits");
			return null;
		});
		test("NET-010", "On strike: no sugar; the cake of another player counts, and he keeps her", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{LimitCount:-5}");
			EntityPlayerMP owner = pen.owner(1, 0);
			EntityPlayerMP other = pen.stranger(0, 1);
			that(!maid.isContractEX(), "not on strike");
			same(5, Pen.use(owner, maid, Pen.item("sugar", 5)).getCount(), "sugar left");
			Pen.use(other, maid, Pen.item("cake", 1));
			that(maid.isContractEX() && maid.isMaidContractOwner(other) && !maid.isMaidContractOwner(owner), "she belongs to " + maid.getMaidMasterUUID());
			return null;
		});
		test("NET-012", "A stranger cannot lead a hired maid, her owner can", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			EntityPlayerMP stranger = pen.stranger(0, 1);
			same(1, Pen.use(stranger, maid, Pen.item("lead", 1)).getCount(), "leads of the stranger");
			that(!maid.canBeLeashedTo(stranger), "the stranger may");
			EntityPlayerMP owner = pen.owner(1, 0);
			that(Pen.use(owner, maid, Pen.item("lead", 1)).isEmpty(), "the owner does not have her");
			return null;
		});
		test("NET-002", "Who may change her: her owner, and only near her", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			that(!maid.mayBeChangedBy(pen.stranger(0, 1)), "a stranger may");
			that(maid.mayBeChangedBy(pen.owner(1, 0)), "the owner may not");
			EntityPlayerMP owner = pen.owner(0, 0);
			owner.setPosition(owner.posX + 50, owner.posY, owner.posZ);
			that(!maid.mayBeChangedBy(owner), "from 50 blocks away");
			return null;
		});
		test("REG-042", "Feather: free, and back", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Freedom:0b}");
			EntityPlayerMP owner = pen.owner(1, 0);
			Pen.use(owner, maid, Pen.item("feather", 1));
			that(maid.isFreedom(), "not free");
			Pen.use(owner, maid, Pen.item("feather", 1));
			that(!maid.isFreedom(), "still free");
			return null;
		});
		test("REG-042", "A potion works and one is used", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			ItemStack potion = Pen.item("potion", 1);
			potion.setTagCompound(Pen.tag("{Potion:\"minecraft:swiftness\"}"));
			that(Pen.use(pen.owner(1, 0), maid, potion).getItem() != Item.getByNameOrId("potion"), "the potion is still there");
			same(1, maid.getActivePotionEffects().size(), "effects");
			return null;
		});
		test("AI-011", "A protected slot is never put into a chest", 40, pen -> {
			pen.set(3, 0, 3, "chest 2");
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{lmmx:{protectedSlots:1}}");
			maid.maidInventory.setInventorySlotContents(0, Pen.item("diamond", 7));
			for (int i = 1; i < 18; i++) {
				maid.maidInventory.setInventorySlotContents(i, Pen.item("dirt", 64));
			}
			return until(() -> {
				same(7, maid.maidInventory.getStackInSlot(0).getCount(), "diamonds in the protected slot");
				return Pen.count(pen.box(3, 0, 3), "dirt") >= 8 * 64;
			}, () -> Pen.count(pen.box(3, 0, 3), "dirt") + " in the chest");
		});
		test("REG-017", "An addon may keep a thing out of a chest, every listener hears of it", 40, pen -> {
			pen.set(3, 0, 3, "chest 2");
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			for (int i = 0; i < 18; i++) {
				maid.maidInventory.setInventorySlotContents(i, Pen.item(i == 0 ? "gold_ingot" : "dirt", 64));
			}
			Ear first = new Ear(maid);
			Ear second = new Ear(maid);
			return until(() -> {
				same(64, Pen.count(maid.maidInventory, "gold_ingot"), "gold of the maid");
				return first.stored > 0 && first.stored == second.stored && Pen.count(pen.box(3, 0, 3), "dirt") >= 8 * 64;
			}, () -> first.stored + " and " + second.stored + " events");
		});
		test("GUI-T8", "Maid Manager: wait, go on and call; not for strangers", 5, pen -> {
			EntityLittleMaid maid = pen.maid(-5, -5, "Escorter", "{Freedom:0b,Wait:1b}");
			MaidRegistry.of(pen.world).seen(maid, true);
			EntityPlayerMP owner = pen.owner(5, 5);
			MaidManager.act(pen.stranger(0, 0), maid.getUniqueID(), MaidList.FOLLOW);
			that(maid.isMaidWait(), "a stranger sent her off");
			MaidManager.act(owner, maid.getUniqueID(), MaidList.FOLLOW);
			that(!maid.isMaidWait(), "she still waits");
			MaidManager.act(owner, maid.getUniqueID(), MaidList.WAIT);
			that(maid.isMaidWait(), "she does not wait");
			return null;
		});
		test("REG-052", "The trigger key is used up after 32 times", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			EntityPlayerMP owner = pen.owner(1, 0);
			ItemStack key = new ItemStack(LittleMaidReengaged.registerKey);
			key.setTagCompound(Pen.tag("{\"lmreengaged:RK_MODE\":\"Sword\"}"));
			for (int i = 1; i <= 32; i++) {
				that(!key.isEmpty(), "gone after " + (i - 1));
				key = Pen.use(owner, maid, key);
				Pen.use(owner, maid, Pen.item("stick", 1));
			}
			that(key.isEmpty(), "still there: " + key);
			return null;
		});
		test("REG-051", "Nonsense in a book does not stop the server", 10, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}", "stick", 1);
			ItemStack book = Pen.item("writable_book", 1);
			book.setTagCompound(Pen.tag("{pages:[\"dominantArm:-1;dominantArm:99;color:-7;color:x;texture:;armor:no_such_thing;;:::\"]}"));
			Pen.use(pen.owner(1, 0), maid, book);
			that(maid.getDominantArm() >= 0 && maid.getDominantArm() < 2, "arm " + maid.getDominantArm());
			return always(3, maid::isEntityAlive, "she is gone");
		});
		test("REG-047", "What a command or another mod puts into her empty hand does not vanish", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			maid.setHeldItem(EnumHand.MAIN_HAND, Pen.item("diamond", 5));
			same(5, Pen.count(maid.maidInventory, "diamond"), "diamonds");
			same(5, maid.getHeldItemMainhand().getCount(), "in her hand");
			return null;
		});
	}

	/** Counts events of one maid. Keeps gold out of chests. */
	public static class Ear {
		private final EntityLittleMaid maid;
		int hired;
		int stored;
		final List<Integer> levels = new ArrayList<>();

		Ear(EntityLittleMaid maid) {
			this.maid = maid;
			MinecraftForge.EVENT_BUS.register(this);
		}

		@SubscribeEvent
		public void onHired(EventLMRE.HiredEvent event) {
			hired += event.maid == maid ? 1 : 0;
		}

		@SubscribeEvent
		public void onLevel(EventLMRE.MaidLevelUpEvent event) {
			if (event.maid == maid) {
				levels.add(event.level);
			}
		}

		@SubscribeEvent(receiveCanceled = true)
		public void onStored(EventLMRE.ItemPutChestEvent event) {
			if (event.maid == maid) {
				stored++;
				if (event.stack.getItem() == Item.getByNameOrId("gold_ingot")) {
					event.setCanceled(true);
				}
			}
		}
	}

	// ------------------------------------------------------------------ targets

	private static void targets() {
		test("AI-012", "Without PvP she cannot hurt a maid of another player", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Bloodsucker", "{}", "iron_axe");
			EntityLittleMaid other = pen.maid(1, 1, "Escorter", "{Wait:1b,OwnerUUID:\"" + new UUID(1, 2) + "\"}");
			net.minecraft.server.MinecraftServer server = pen.world.getMinecraftServer();
			boolean pvp = server.isPVPEnabled();
			server.setAllowPvp(false);
			float health = other.getHealth();
			maid.attackEntityAsMob(other);
			server.setAllowPvp(pvp);
			same(health, other.getHealth(), "health");
			return null;
		});
		test("AI-014", "Calm: fights a husk, leaves cow and villager alone", 40, pen -> {
			pen.maid(0, 0, "Fencer", "{}", "iron_sword");
			pen.spawn("husk", 4, 4);
			EntityLivingBase cow = (EntityLivingBase) pen.spawn("cow", -4, 4);
			EntityLivingBase villager = (EntityLivingBase) pen.spawn("villager", -4, -4, "{Invulnerable:0b}");
			return until(() -> {
				that(cow.getHealth() == cow.getMaxHealth(), "the cow is hurt");
				that(villager.isEntityAlive(), "the villager is dead");
				return pen.all(EntityHusk.class).isEmpty();
			}, () -> pen.all(EntityHusk.class));
		});
		test("AI-014", "Target setting \"never\": the husk is spared", 20, pen -> {
			TargetSettings.of(pen.world).set(pen.ownerId(), "Husk", IFF.iff_Friendry);
			EntityLittleMaid maid = pen.maid(0, 0, "Fencer", "{}", "iron_sword");
			EntityLiving husk = (EntityLiving) pen.spawn("husk", 4, 4, "{NoAI:1b}");
			that(maid.getIFF(husk), "the setting is not read: " + TargetSettings.of(pen.world).player(pen.ownerId()));
			return always(15, () -> husk.getHealth() == husk.getMaxHealth(), "the husk is hurt");
		});
		test("AI-012", "She leaves the wolf and the other maid of her owner alone", 20, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Bloodsucker", "{}", "iron_axe");
			EntityLittleMaid friend = pen.maid(3, 3, "Escorter", "{Wait:1b}");
			EntityLivingBase wolf = (EntityLivingBase) pen.spawn("wolf", -3, 3, "{OwnerUUID:\"" + pen.ownerId() + "\",Sitting:1b}");
			that(maid.getIFF(friend) && maid.getIFF(wolf), "friends would be targets");
			float health = friend.getHealth() + wolf.getHealth();
			return always(10, () -> friend.getHealth() + wolf.getHealth() >= health, "a friend is hurt");
		});
	}

	// ------------------------------------------------------------------ levels

	private static void levels() {
		test("LEVEL-001", "Rewards and health of every level up to 300", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			Ear ear = new Ear(maid);
			for (int level = 2; level <= 300; level++) {
				maid.addMaidExperience((ExperienceUtil.getRequiredExpToLevel(level) - maid.getMaidExperience()) / maid.getExpBooster() + 0.01F);
			}
			same(300, maid.getMaidLevel(), "level");
			rewards(pen, maid);
			same(299, ear.levels.size(), "events");
			return null;
		});
		test("LEVEL-002", "Many levels at once give the same, and one event for each", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			Ear ear = new Ear(maid);
			maid.addMaidExperience(Float.MAX_VALUE / 2);
			same(300, maid.getMaidLevel(), "level");
			rewards(pen, maid);
			same(299, ear.levels.size(), "events");
			same(2, ear.levels.get(0), "level of the first event");
			same(300, ear.levels.get(298), "level of the last event");
			return null;
		});
		test("LEVEL-003", "Nothing for a maid on strike, and no level is ever lost", 5, pen -> {
			EntityLittleMaid strike = pen.maid(3, 3, "Escorter", "{LimitCount:-5}");
			strike.addMaidExperience(500);
			same(1, strike.getMaidLevel(), "level on strike");
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			maid.addMaidExperience(ExperienceUtil.getRequiredExpToLevel(30) + 1);
			same(30, maid.getMaidLevel(), "level");
			maid.addMaidExperience(-1_000_000);
			same(30, maid.getMaidLevel(), "level after a loss");
			return null;
		});
		test("LEVEL-004", "Health of her level is still there after loading", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			maid.addMaidExperience(ExperienceUtil.getRequiredExpToLevel(80) + 1);
			float health = maid.getMaxHealth();
			that(health > 39, "health " + health);
			EntityLittleMaid again = reloaded(pen, maid);
			same(health, again.getMaxHealth(), "health");
			same(80, again.getMaidLevel(), "level");
			return null;
		});
		test("REG-035", "From level 20 she waits for revival, enough sugar saves her", 60, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			maid.addMaidExperience(ExperienceUtil.getRequiredExpToLevel(20) + 1);
			maid.attackEntityFrom(DamageSource.GENERIC, 1000);
			that(maid.getExperienceHandler().isWaitingForRevival(), "she does not wait for revival");
			Pen.give(maid, "sugar", 64);
			return until(() -> maid.isEntityAlive() && !maid.getExperienceHandler().isWaitingForRevival() && maid.getHealth() >= 8
					&& Pen.count(maid.maidInventory, "sugar") < 64, () -> "health " + maid.getHealth());
		});
		test("REG-035", "Without sugar her time runs out, and her things are left", 120, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}", "diamond", 9);
			maid.addMaidExperience(ExperienceUtil.getRequiredExpToLevel(20) + 1);
			maid.attackEntityFrom(DamageSource.GENERIC, 1000);
			return until(() -> !maid.isEntityAlive() && pen.dropped("diamond") == 9, () -> "dropped " + pen.dropped("diamond") + ", alive " + maid.isEntityAlive());
		});
	}

	private static void rewards(Pen pen, EntityLittleMaid maid) {
		String[] items = { "name_tag", "emerald", "diamond", "nether_star" };
		int[] counts = { 15, 6, 3, 2 };
		for (int i = 0; i < items.length; i++) {
			same(counts[i], Pen.count(maid.maidInventory, items[i]) + pen.dropped(items[i]), items[i]);
		}
		same(60F, maid.getMaxHealth(), "health");
	}

	// ------------------------------------------------------------------ saving

	/** Saved, taken out of the world and made again, as other mods do it. */
	private static EntityLittleMaid reloaded(Pen pen, EntityLittleMaid maid) {
		NBTTagCompound tag = new NBTTagCompound();
		that(maid.writeToNBTOptional(tag), "she is not saved");
		pen.world.removeEntityDangerously(maid);
		Entity again = net.minecraft.world.chunk.storage.AnvilChunkLoader.readWorldEntityPos(tag, pen.world, maid.posX, maid.posY, maid.posZ, true);
		that(again instanceof EntityLittleMaid, "she does not come back");
		same(maid.getUniqueID(), again.getUniqueID(), "ID");
		return (EntityLittleMaid) again;
	}

	/** Like a mod that gives every player a value of its own and reads it when he is hurt. */
	public static class Weighing {
		static final IAttribute VALUE = new RangedAttribute(null, "lmmxgametest.value", 3, 0, 9).setShouldWatch(true);
		double found = -1;

		@SubscribeEvent
		public void onPlayerMade(AttachCapabilitiesEvent<Entity> event) {
			if (event.getObject() instanceof EntityPlayer) {
				((EntityPlayer) event.getObject()).getAttributeMap().registerAttribute(VALUE);
			}
		}

		@SubscribeEvent
		public void onHurt(LivingHurtEvent event) {
			if (event.getEntityLiving() instanceof EntityPlayer) {
				found = event.getEntityLiving().getAttributeMap().getAttributeInstance(VALUE).getAttributeValue();
			}
		}
	}

	private static void saving() {
		test("REG-049", "Values that other mods give to players are there when she is hurt, and not in her save", 5, pen -> {
			Weighing mod = new Weighing();
			MinecraftForge.EVENT_BUS.register(mod);
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			maid.attackEntityFrom(DamageSource.GENERIC, 1);
			MinecraftForge.EVENT_BUS.unregister(mod);
			same(3.0, mod.found, "value");
			NBTTagCompound tag = new NBTTagCompound();
			maid.writeToNBT(tag);
			that(!tag.toString().contains("lmmxgametest.value"), "it is in her save");
			return null;
		});
		test("REG-034", "Carried away and put back: the same maid with everything", 5, pen -> {
			ItemStack named = Pen.item("diamond_sword", 1);
			named.setStackDisplayName("Excalibur");
			EntityLittleMaid maid = pen.maid(0, 0, "Fencer", "{CustomName:\"Rosa\",Color:5,lmmx:{voice:\"\",aggressive:1b,protectedSlots:3}}", named, "diamond", 9);
			EntityLittleMaid again = reloaded(pen, maid);
			same("Rosa", again.getName(), "name");
			same(5, again.getColor(), "colour");
			same("Fencer", again.getMaidModeString(again.getMaidModeInt()), "job");
			same(pen.ownerId(), again.getMaidMasterUUID(), "owner");
			same(3, again.maidInventory.getProtectedSlots(), "protected slots");
			that(again.isAggressive(), "no longer aggressive");
			same(contents(maid.maidInventory), contents(again.maidInventory), "items");
			return null;
		});
		test("REG-003, REG-037", "Unknown jobs, also those of addons, are kept and cost nothing", 10, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "gone_mod:beekeeper", "{}");
			same("Escorter", maid.getMaidModeString(maid.getMaidModeInt()), "job");
			return after(5, () -> {
				NBTTagCompound tag = new NBTTagCompound();
				maid.writeToNBT(tag);
				same("gone_mod:beekeeper", tag.getString("Mode"), "saved job");
			});
		});
		test("REG-038", "Items of a missing mod are kept in her save", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter",
					"{Inventory:[{Slot:3b,id:\"gone_mod:sword\",Count:1b,Damage:7s,tag:{keep:1b}},{Slot:4b,id:\"minecraft:apple\",Count:3b,Damage:0s}]}");
			same(3, Pen.count(maid.maidInventory, "apple"), "apples");
			NBTTagCompound tag = new NBTTagCompound();
			reloaded(pen, maid).writeToNBT(tag);
			that(tag.getTag("Inventory").toString().contains("gone_mod:sword"), "the sword is gone: " + tag.getTag("Inventory"));
			return null;
		});
		test("REG-006", "Broken data in one field does not cost her life", 10, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{DominantArm:-3,\"lmreengaged:riding\":1b,Tiles:5}", "diamond", 2);
			return after(3, () -> {
				that(maid.isEntityAlive(), "she is gone");
				same(2, Pen.count(maid.maidInventory, "diamond"), "diamonds");
			});
		});
		test("REG-040", "Each of her 24 slots can be filled and emptied", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}");
			for (int slot = 0; slot < maid.maidInventory.getSizeInventory(); slot++) {
				ItemStack stack = slot >= 18 && slot < 22 ? Pen.item(new String[] { "iron_boots", "iron_leggings", "iron_chestplate", "iron_helmet" }[slot - 18], 1) : Pen.item("stick", 1 + slot);
				maid.maidInventory.setInventorySlotContents(slot, stack);
				that(ItemStack.areItemStacksEqual(stack, maid.maidInventory.getStackInSlot(slot)), "slot " + slot + " has " + maid.maidInventory.getStackInSlot(slot));
				that(ItemStack.areItemStacksEqual(stack, reloaded(pen, maid).maidInventory.getStackInSlot(slot)), "slot " + slot + " is not saved");
				pen.all(EntityLittleMaid.class).forEach(Entity::setDead);
				maid = pen.maid(0, 0, "Escorter", "{Wait:1b}");
			}
			return null;
		});
		test("REG-045", "A lost maid comes back from the registry, once", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Fencer", "{CustomName:\"Lost\"}", "diamond", 9);
			MaidRegistry registry = MaidRegistry.of(pen.world);
			registry.seen(maid, true);
			UUID id = maid.getUniqueID();
			pen.world.removeEntityDangerously(maid);
			MaidRecord record = registry.get(id);
			that(record != null && record.copy != null, "no copy");
			EntityLittleMaid again = registry.recover(record, pen.world, maid.posX, maid.posY, maid.posZ);
			that(again != null, "not recovered");
			same(9, Pen.count(again.maidInventory, "diamond"), "diamonds");
			same(pen.ownerId(), again.getMaidMasterUUID(), "owner");
			that(registry.isOldCopy(maid), "the old maid would be a second one");
			return null;
		});
		test("REG-045", "A death is known to the registry", 10, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			MaidRegistry.of(pen.world).seen(maid, true);
			maid.attackEntityFrom(DamageSource.OUT_OF_WORLD, 1000);
			return until(() -> MaidRegistry.of(pen.world).get(maid.getUniqueID()).state == MaidState.DEAD, () -> MaidRegistry.of(pen.world).get(maid.getUniqueID()).state);
		});
		test("REG-050", "Armour that hurts everyone near its wearer does not kill her", 5, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			int[] answers = { 0 };
			Object armour = new Object() {
				@SubscribeEvent
				public void onHurt(LivingHurtEvent event) {
					if (event.getEntityLiving() instanceof EntityPlayer && answers[0]++ < 50) {
						maid.hurtResistantTime = 0;
						maid.attackEntityFrom(DamageSource.IN_FIRE, 3);
					}
				}
			};
			MinecraftForge.EVENT_BUS.register(armour);
			maid.attackEntityFrom(DamageSource.GENERIC, 1);
			MinecraftForge.EVENT_BUS.unregister(armour);
			same(1, answers[0], "answers to one blow");
			that(maid.isEntityAlive(), "she is dead");
			return null;
		});
		test("REG-060", "A contract brings the same maid to another owner, once", 5, pen -> {
			Rules.change(Rules.now().with(Rule.CONTRACT, true));
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{CustomName:\"Rosa\",Color:5,Wait:1b,LimitCount:30000,Dimension:-1,\"lmreengaged:MAID_EXP\":5000f,lmmx:{voice:\"a voice\",aggressive:1b,protectedSlots:3}}");
			int level = maid.getMaidLevel();
			String look = maid.getModelNameMain();
			UUID id = maid.getUniqueID();
			EntityPlayerMP owner = pen.owner(1, 0);
			EntityPlayerMP other = pen.stranger(-1, 0);
			owner.inventory.clear();
			that(!ItemMaidContract.make(other, maid), "a stranger may");
			that(ItemMaidContract.make(owner, maid), "no contract");
			Rules.change(Rules.now().with(Rule.CONTRACT, null));
			ItemStack contract = owner.inventory.getStackInSlot(0).copy();
			owner.inventory.clear();
			that(!contract.isEmpty(), "he has no contract");
			that(maid.isDead, "she is still there");
			same(MaidState.IN_CONTRACT, MaidRegistry.of(pen.world).get(id).state, "state");
			ItemStack copy = contract.copy();
			return after(1, () -> {
				pen.set(2, 0, 2, "stone");
				pen.set(2, 1, 2, "stone");
				use(pen, other, contract);
				that(!other.getHeldItemMainhand().isEmpty(), "used inside a wall");
				same(0, pen.all(EntityLittleMaid.class).size(), "maids inside a wall");
				pen.set(2, 1, 2, "air");
				pen.set(2, 0, 2, "air");
				use(pen, other, contract);
				that(other.getHeldItemMainhand().isEmpty(), "the contract is left");
				List<EntityLittleMaid> maids = pen.all(EntityLittleMaid.class);
				same(1, maids.size(), "maids");
				EntityLittleMaid again = maids.get(0);
				same(id, again.getUniqueID(), "id");
				same("Rosa", again.getName(), "name");
				same(5, again.getColor(), "colour");
				same(level, again.getMaidLevel(), "level");
				same(look, again.getModelNameMain(), "look");
				same("a voice", again.getVoice(), "voice");
				that(again.isAggressive(), "no longer aggressive");
				same(3, again.maidInventory.getProtectedSlots(), "protected slots");
				same(0, again.dimension, "dimension");
				that(again.getContractLimitDays() <= 2, "a new week for nothing: " + again.getContractLimitDays());
				that(again.isMaidContractOwner(other) && !again.isMaidContractOwner(owner), "wrong owner");
				that(!again.isMaidWait() && !again.isFreedom(), "she does not follow him");
				same(other.getUniqueID(), MaidRegistry.of(pen.world).get(id).owner, "owner in the registry");
				same(MaidState.LOADED, MaidRegistry.of(pen.world).get(id).state, "state");
				use(pen, other, copy);
				same(1, pen.all(EntityLittleMaid.class).size(), "maids after using a copy");
				that(!other.getHeldItemMainhand().isEmpty(), "the copy is gone");
				again.onRemovedFromWorld();
				that(!MaidRegistry.of(pen.world).isValid(id, copy.getTagCompound().getString("Number")), "the copy counts while she is away");
				again.setDead();
				other.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
			});
		});
		test("REG-061", "No contract while she has anything, or where it is switched off", 5, pen -> {
			EntityPlayerMP owner = pen.owner(1, 0);
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}", "iron_helmet");
			Rules.change(Rules.now().with(Rule.CONTRACT, true));
			that(!ItemMaidContract.make(owner, maid), "with a helmet");
			for (int slot = 0; slot < maid.maidInventory.getSizeInventory(); slot++) {
				maid.maidInventory.setInventorySlotContents(slot, ItemStack.EMPTY);
			}
			Rules.change(Rules.now().with(Rule.CONTRACT, false));
			that(!ItemMaidContract.make(owner, maid), "switched off");
			Rules.change(Rules.now().with(Rule.CONTRACT, null));
			that(maid.isEntityAlive(), "she is gone");
			return null;
		});
		test("REG-062", "If a contract is lost, an operator brings her back, and it does not count any more", 5, pen -> {
			Rules.change(Rules.now().with(Rule.CONTRACT, true));
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			EntityPlayerMP owner = pen.owner(1, 0);
			owner.inventory.clear();
			that(ItemMaidContract.make(owner, maid), "no contract");
			Rules.change(Rules.now().with(Rule.CONTRACT, null));
			ItemStack contract = owner.inventory.getStackInSlot(0).copy();
			MaidRegistry registry = MaidRegistry.of(pen.world);
			return after(1, () -> {
				EntityLittleMaid again = registry.recover(registry.get(maid.getUniqueID()), pen.world, maid.posX, maid.posY, maid.posZ);
				that(again != null, "not recovered");
				that(again.isMaidContractOwner(owner), "not for her owner");
				use(pen, owner, contract);
				that(!owner.getHeldItemMainhand().isEmpty(), "the contract was used");
				same(1, pen.all(EntityLittleMaid.class).size(), "maids");
				owner.inventory.clear();
			});
		});
		test("REG-064", "She welcomes her employer back once, when she sees him, and not on strike", 12, pen -> {
			Rules.change(Rules.now().with(Rule.WELCOME, true));
			EntityLittleMaid before = pen.maid(-1, 0, "Escorter", "{Wait:1b}");
			EntityLittleMaid first = pen.maid(0, 0, "Escorter", "{Wait:1b,lmmx:{welcome:1b}}");
			EntityLittleMaid second = pen.maid(1, 0, "Escorter", "{Wait:1b,lmmx:{welcome:1b}}");
			EntityLittleMaid third = pen.maid(0, 1, "Escorter", "{Wait:1b,lmmx:{lastNear:0L,lastNearClock:1L}}");
			EntityLittleMaid strike = pen.maid(1, 1, "Escorter", "{Wait:1b,LimitCount:-5,lmmx:{welcome:1b}}");
			EntityPlayerMP owner = pen.owner(0, 20);
			return tick -> {
				if (tick == 25) {
					that(first.isWelcomeDue() && second.isWelcomeDue(), "welcomed from 20 blocks away");
					that(third.isWelcomeDue(), "nothing is due after years outside of the game");
					that(!before.isWelcomeDue(), "due at the first meeting");
					that(!strike.isWelcomeDue(), "due on strike");
					BlockPos p = pen.at(0, 0, 2);
					owner.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
				} else if (tick == 40) {
					same(2, (first.isWelcomeDue() ? 1 : 0) + (second.isWelcomeDue() ? 1 : 0) + (third.isWelcomeDue() ? 1 : 0), "maids who wait for their turn");
				} else if (tick == 140) {
					that(!first.isWelcomeDue() && !second.isWelcomeDue() && !third.isWelcomeDue(), "somebody has not said it");
					Rules.change(Rules.now().with(Rule.WELCOME, null));
				}
				return tick >= 140;
			};
		});
		test("REG-041", "A Maid Porter gives back a maid who can be saved", 5, pen -> {
			ItemStack porter = new ItemStack(LittleMaidReengaged.maidPorter);
			porter.setTagCompound(Pen.tag("{\"lmreengaged:MAID_NAME\":\"Porta\",\"lmreengaged:MAID_INVENTORY\":[{Slot:3b,id:\"minecraft:diamond\",Count:7b,Damage:0s}]}"));
			EntityPlayerMP owner = pen.owner(1, 0);
			owner.setHeldItem(EnumHand.MAIN_HAND, porter);
			porter.getItem().onItemUse(owner, pen.world, pen.at(0, -1, 0), EnumHand.MAIN_HAND, EnumFacing.UP, 0, 0, 0);
			owner.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
			List<EntityLittleMaid> maids = pen.all(EntityLittleMaid.class);
			same(1, maids.size(), "maids");
			same(7, Pen.count(reloaded(pen, maids.get(0)).maidInventory, "diamond"), "diamonds");
			return null;
		});
		test("REG-012", "Named and damaged things go into a chest as they are", 40, pen -> {
			pen.set(3, 0, 3, "chest 2");
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			ItemStack named = Pen.item("paper", 20);
			named.setStackDisplayName("Letter");
			for (int i = 0; i < 18; i++) {
				maid.maidInventory.setInventorySlotContents(i, i % 2 == 0 ? Pen.item("paper", 20) : named.copy());
			}
			return until(() -> {
				int plain = 0;
				int letters = 0;
				for (IInventory box : new IInventory[] { maid.maidInventory, pen.box(3, 0, 3) }) {
					for (int i = 0; i < box.getSizeInventory(); i++) {
						ItemStack stack = box.getStackInSlot(i);
						plain += !stack.isEmpty() && !stack.hasDisplayName() ? stack.getCount() : 0;
						letters += !stack.isEmpty() && stack.hasDisplayName() ? stack.getCount() : 0;
					}
				}
				same("180 and 180", plain + " and " + letters, "plain paper and letters");
				return Pen.count(pen.box(3, 0, 3), "paper") >= 160;
			}, () -> contents(pen.box(3, 0, 3)));
		});
	}

	// ------------------------------------------------------------------ what Enhanced adds

	private static void onlyInEnhanced(boolean on) {
		test("GUI-T8", "Maid Manager: \"call\" " + (on ? "brings her" : "does nothing"), 5, pen -> {
			EntityLittleMaid maid = pen.maid(-5, -5, "Escorter", "{Freedom:0b,Wait:1b}");
			MaidRegistry.of(pen.world).seen(maid, true);
			EntityPlayerMP owner = pen.owner(5, 5);
			MaidManager.act(owner, maid.getUniqueID(), MaidList.CALL);
			same(on, maid.getDistanceSq(owner) < 36, "she came");
			return null;
		});
		test("P3B-T1", "Totem " + (on ? "saves her life once" : "does nothing"), 10, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}", new ItemStack(LittleMaidReengaged.maidTotem));
			maid.attackEntityFrom(DamageSource.GENERIC, 1000);
			same(on, maid.getHealth() > 0, "she lives");
			if (on) {
				same(0, Pen.count(maid.maidInventory, LittleMaidReengaged.maidTotem.getRegistryName().toString()), "totems left");
			}
			return null;
		});
		test("P3B-T1", "Wheat in her hand: " + (on ? "she breeds cows" : "no new job"), 60, pen -> {
			for (int i = 0; i < 4; i++) {
				pen.spawn("cow", -3 + i, 2);
			}
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{Wait:1b}", "wheat", 20);
			Pen.hand(maid, "wheat", 5);
			Pen.use(pen.owner(1, 0), maid, Pen.item("sugar", 1));
			// Some mods make wheat eatable, then she becomes a healer.
			same(on ? "Breeder" : Pen.item("wheat", 1).getItem() instanceof net.minecraft.item.ItemFood ? "Healer" : "Escorter", maid.getMaidModeString(maid.getMaidModeInt()), "job");
			if (!on) {
				return null;
			}
			maid.setFreedom(true);
			pen.world.playerEntities.removeIf(p -> p.getUniqueID().equals(pen.ownerId()));
			return until(() -> pen.all(EntityCow.class).size() >= 6, () -> pen.all(EntityCow.class).size() + " cows");
		});
		if (!on) {
			return;
		}
		test("P3B-T1", "No more than ten animals", 30, pen -> {
			for (int i = 0; i < 11; i++) {
				pen.spawn("cow", -5 + i, 4);
			}
			EntityLittleMaid maid = pen.maid(0, 0, "Breeder", "{}");
			Pen.hand(maid, "wheat", 5);
			return after(25, () -> {
				same(11, pen.all(EntityCow.class).size(), "cows");
				same(5, Pen.count(maid.maidInventory, "wheat"), "wheat");
			});
		});
		test("P3B-T1", "Sorting: diamonds to the diamonds", 90, pen -> {
			pen.set(-4, 0, -4, "chest 3").set(4, 0, 4, "chest 2");
			pen.box(-4, 0, -4).setInventorySlotContents(0, Pen.item("dirt", 5));
			pen.box(4, 0, 4).setInventorySlotContents(0, Pen.item("diamond", 5));
			EntityLittleMaid maid = pen.maid(-2, -2, "Escorter", "{}");
			for (int i = 0; i < 18; i++) {
				maid.maidInventory.setInventorySlotContents(i, Pen.item("diamond", 64));
			}
			return until(() -> {
				same(0, Pen.count(pen.box(-4, 0, -4), "diamond"), "diamonds in the wrong chest");
				return Pen.count(pen.box(4, 0, 4), "diamond") > 9 * 64;
			}, () -> Pen.count(pen.box(4, 0, 4), "diamond") + " diamonds");
		});
		test("P3B-T1", "A guard goes back to her place", 30, pen -> {
			EntityLittleMaid maid = pen.maid(5, 5, "Fencer", "{lmmx:{guard:1b}}", "iron_sword");
			maid.setPositionAndUpdate(maid.posX - 10, maid.posY, maid.posZ - 10);
			return until(() -> maid.getDistanceSq(pen.at(5, 0, 5)) < 9, () -> "she is at " + maid.getPosition());
		});
		test("P3B-T1", "A shield stops a blow from the front", 30, pen -> {
			EntityLittleMaid maid = pen.maid(0, 0, "Escorter", "{}");
			maid.setItemStackToSlot(EntityEquipmentSlot.OFFHAND, Pen.item("shield", 1));
			EntityLiving husk = (EntityLiving) pen.spawn("husk", 3, 3);
			husk.setAttackTarget(maid);
			return until(() -> maid.getHeldItemOffhand().getItemDamage() > 0, () -> "health " + maid.getHealth() + ", husk " + pen.all(EntityHusk.class));
		});
	}
}
