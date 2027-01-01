package net.blacklab.lmr.gametest;

import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;
import java.util.stream.Collectors;

import com.mojang.authlib.GameProfile;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.inventory.InventoryLittleMaid;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.JsonToNBT;
import net.minecraft.nbt.NBTException;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.network.EnumPacketDirection;
import net.minecraft.network.NetHandlerPlayServer;
import net.minecraft.network.NetworkManager;
import net.minecraft.util.EnumHand;
import net.minecraft.util.math.AxisAlignedBB;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentString;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.util.FakePlayer;
import net.minecraftforge.common.util.FakePlayerFactory;

/** A fenced place of 13 by 13 blocks for one test. Positions are counted from its middle, height 0 is the first block above the ground. */
public final class Pen {

	/** From one pen to the next. */
	public static final int DISTANCE = 32;
	private static final int GROUND = 4;

	public final WorldServer world;
	private final int x;
	private final int z;
	private final int number;

	Pen(WorldServer world, int number, int x, int z) {
		this.world = world;
		this.number = number;
		this.x = x;
		this.z = z;
		run("fill %d 4 %d %d 9 %d air", x - 7, z - 7, x + 7, z + 7);
		run("fill %d 3 %d %d 3 %d grass", x - 7, z - 7, x + 7, z + 7);
		run("fill %d 4 %d %d 7 %d barrier 0 outline", x - 7, z - 7, x + 7, z + 7);
		run("fill %d 4 %d %d 7 %d air", x - 6, z - 6, x + 6, z + 6);
	}

	private void run(String command, Object... values) {
		world.getMinecraftServer().getCommandManager().executeCommand(world.getMinecraftServer(), String.format(command, values));
	}

	// ------------------------------------------------------------------ building

	public BlockPos at(int dx, int dy, int dz) {
		return new BlockPos(x + dx, GROUND + dy, z + dz);
	}

	public Pen fill(int x1, int y1, int z1, int x2, int y2, int z2, String block) {
		BlockPos a = at(x1, y1, z1);
		BlockPos b = at(x2, y2, z2);
		run("fill %d %d %d %d %d %d %s", a.getX(), a.getY(), a.getZ(), b.getX(), b.getY(), b.getZ(), block);
		return this;
	}

	public Pen set(int dx, int dy, int dz, String block) {
		BlockPos p = at(dx, dy, dz);
		run("setblock %d %d %d %s", p.getX(), p.getY(), p.getZ(), block);
		return this;
	}

	// ------------------------------------------------------------------ creatures

	/** @param data as in the command "summon" */
	public Entity spawn(String id, int dx, int dz, String data) {
		NBTTagCompound tag = tag(data);
		tag.setString("id", id.indexOf(':') < 0 ? "minecraft:" + id : id);
		BlockPos p = at(dx, 0, dz);
		Entity entity = net.minecraft.world.chunk.storage.AnvilChunkLoader.readWorldEntityPos(tag, world, p.getX() + 0.5, p.getY(), p.getZ() + 0.5, true);
		Check.that(entity != null, "cannot make " + id);
		if (entity instanceof EntityLiving) {
			// Far from all players, monsters would vanish by themselves.
			((EntityLiving) entity).enablePersistence();
		}
		for (int i = 0; i < 3 && entity instanceof EntityLittleMaid; i++) {
			// Her stand-in player and the state of her contract are there after the first tick.
			world.updateEntity(entity);
		}
		return entity;
	}

	public Entity spawn(String id, int dx, int dz) {
		return spawn(id, dx, dz, "{}");
	}

	/** Hired by the owner of this pen for a year, free, and at home where she stands. */
	public EntityLittleMaid maid(int dx, int dz, String job, String data, Object... items) {
		BlockPos p = at(dx, 0, dz);
		NBTTagCompound tag = new NBTTagCompound();
		tag.setString("Mode", job);
		tag.setBoolean("Freedom", true);
		tag.setInteger("LimitCount", 9_000_000);
		tag.setString("OwnerUUID", ownerId().toString());
		tag.setInteger("homeX", p.getX());
		tag.setInteger("homeY", p.getY());
		tag.setInteger("homeZ", p.getZ());
		tag.merge(tag(data));
		EntityLittleMaid maid = (EntityLittleMaid) spawn("lmreengaged:littlemaid", dx, dz, tag.toString());
		give(maid, items);
		return maid;
	}

	/** A name, a name and a number, or an ItemStack for each item. */
	public static void give(EntityLittleMaid maid, Object... items) {
		for (int i = 0; i < items.length; i++) {
			ItemStack stack = items[i] instanceof ItemStack ? (ItemStack) items[i]
					: item((String) items[i], i + 1 < items.length && items[i + 1] instanceof Integer ? (Integer) items[++i] : 1);
			Check.that(maid.maidInventory.addItemStackToInventory(stack), "no room for " + stack);
		}
	}

	public static void hand(EntityLittleMaid maid, String item, int count) {
		maid.maidInventory.setInventorySlotContents(InventoryLittleMaid.handInventoryOffset, count == 1 ? lasting(item) : item(item, count));
	}

	public static ItemStack item(String name, int count) {
		Item item = Item.getByNameOrId(name);
		Check.that(item != null, "no item " + name);
		return new ItemStack(item, count);
	}

	/** Some mods make ordinary tools wear out after a few uses. */
	public static ItemStack lasting(String name) {
		ItemStack stack = item(name, 1);
		if (stack.isItemStackDamageable()) {
			stack.setTagCompound(tag("{Unbreakable:1b}"));
		}
		return stack;
	}

	public static NBTTagCompound tag(String data) {
		try {
			return JsonToNBT.getTagFromJson(data);
		} catch (NBTException e) {
			throw new IllegalArgumentException(data, e);
		}
	}

	// ------------------------------------------------------------------ players

	public UUID ownerId() {
		return new UUID(0x1111222233334444L, 0x5000L + number);
	}

	/** The owner of this pen's maids, now standing there. */
	public EntityPlayerMP owner(int dx, int dz) {
		return player(ownerId(), "Owner" + number, dx, dz);
	}

	public EntityPlayerMP stranger(int dx, int dz) {
		return player(new UUID(0x1111222233334444L, 0x9000L + number), "Stranger" + number, dx, dz);
	}

	private EntityPlayerMP player(UUID id, String name, int dx, int dz) {
		FakePlayer player = FakePlayerFactory.get(world, new GameProfile(id, name));
		if (player.connection == null) {
			new NetHandlerPlayServer(world.getMinecraftServer(), new NetworkManager(EnumPacketDirection.SERVERBOUND), player);
		}
		BlockPos p = at(dx, 0, dz);
		player.setPosition(p.getX() + 0.5, p.getY(), p.getZ() + 0.5);
		player.onGround = true;
		if (!world.playerEntities.contains(player)) {
			world.playerEntities.add(player);
		}
		return player;
	}

	/** @return what is left in his hand */
	public static ItemStack use(EntityPlayerMP player, EntityLittleMaid maid, ItemStack stack) {
		player.setHeldItem(EnumHand.MAIN_HAND, stack);
		maid.processInitialInteract(player, EnumHand.MAIN_HAND);
		ItemStack left = player.getHeldItem(EnumHand.MAIN_HAND);
		player.setHeldItem(EnumHand.MAIN_HAND, ItemStack.EMPTY);
		return left;
	}

	// ------------------------------------------------------------------ looking

	public <T extends Entity> List<T> all(Class<T> type) {
		return world.getEntitiesWithinAABB(type, new AxisAlignedBB(at(-7, -2, -7), at(8, 6, 8)), e -> e.isEntityAlive());
	}

	public int blocks(Predicate<net.minecraft.block.state.IBlockState> which) {
		int count = 0;
		for (BlockPos p : BlockPos.getAllInBox(at(-6, -1, -6), at(6, 3, 6))) {
			if (which.test(world.getBlockState(p))) {
				count++;
			}
		}
		return count;
	}

	public int blocks(Block block) {
		return blocks(state -> state.getBlock() == block);
	}

	public IInventory box(int dx, int dy, int dz) {
		return (IInventory) world.getTileEntity(at(dx, dy, dz));
	}

	public static int count(IInventory inventory, String item) {
		Item wanted = Item.getByNameOrId(item);
		int count = 0;
		for (int i = 0; i < inventory.getSizeInventory(); i++) {
			ItemStack stack = inventory.getStackInSlot(i);
			if (stack.getItem() == wanted) {
				count += stack.getCount();
			}
		}
		return count;
	}

	public int dropped(String item) {
		Item wanted = Item.getByNameOrId(item);
		return all(net.minecraft.entity.item.EntityItem.class).stream().filter(e -> e.getItem().getItem() == wanted)
				.collect(Collectors.summingInt(e -> e.getItem().getCount()));
	}

	void clear() {
		for (Entity entity : world.getEntitiesWithinAABB(Entity.class, new AxisAlignedBB(at(-8, -3, -8), at(9, 30, 9)))) {
			if (entity instanceof FakePlayer) {
				continue;
			}
			entity.setDead();
		}
		world.playerEntities.removeIf(p -> p.getUniqueID().equals(ownerId()) || p.getName().equals("Stranger" + number));
	}

	void label(String text) {
		world.getMinecraftServer().sendMessage(new TextComponentString(text));
	}
}
