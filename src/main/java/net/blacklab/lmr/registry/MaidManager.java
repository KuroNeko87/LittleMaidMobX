package net.blacklab.lmr.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.network.EnumPacketMode;
import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.network.MaidList;
import net.blacklab.lmr.util.helper.CommonHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.text.TextComponentTranslation;
import net.minecraft.world.DimensionType;
import net.minecraft.world.WorldServer;
import net.minecraftforge.common.DimensionManager;

/**
 * The server's side of the Maid Manager. It tells a player about his own maids and passes on what he wants from them.
 * It never loads a chunk or a dimension: whoever is not in the world cannot be reached.
 */
public final class MaidManager {

	/** Ticks between two answers to the same player. */
	private static final int PAUSE = 5;
	/** Who is this close need not be brought. */
	private static final double NEAR_SQ = 5D * 5D;
	private static final Map<EntityPlayer, Long> answered = new WeakHashMap<>();

	private MaidManager() {}

	// ------------------------------------------------------------------ the list

	public static void sendList(EntityPlayer player) {
		long now = System.nanoTime() / 50_000_000L;
		Long last = answered.get(player);
		if (last != null && now - last < PAUSE) {
			return;
		}
		answered.put(player, now);
		UUID owner = CommonHelper.getPlayerUUID(player);
		List<MaidList.Entry> list = new ArrayList<>();
		for (MaidRecord record : MaidRegistry.of(player.world).all()) {
			if (owner.equals(record.owner) && record.state != MaidState.RELEASED) {
				list.add(entry(record, player));
			}
		}
		for (byte[] part : MaidList.write(list, LittleMaidReengaged.cfg_callMaids)) {
			LMRNetwork.sendToClient(EnumPacketMode.CLIENT_MAIDS, player, part);
		}
	}

	/** Null if she is not in the world now. */
	private static EntityLittleMaid find(MaidRecord record) {
		WorldServer world = DimensionManager.getWorld(record.dimension);
		Entity entity = world == null ? null : world.getEntityFromUuid(record.maid);
		return entity instanceof EntityLittleMaid && !entity.isDead ? (EntityLittleMaid) entity : null;
	}

	private static MaidList.Entry entry(MaidRecord record, EntityPlayer player) {
		EntityLittleMaid maid = find(record);
		String dimension = dimensionName(record.dimension);
		if (maid != null) {
			return new MaidList.Entry(record.maid, maid.getName(), record.state, maid.getModelNameMain(), maid.getColor(),
					maid.getMaidModeString(maid.getMaidModeInt()), maid.getMovement(), maid.isMaidWait(), !maid.isContractEX(),
					maid.getHealth(), maid.getMaxHealth(), record.dimension, dimension, new BlockPos(maid), 0);
		}
		// What she did when she left is in her last copy.
		NBTTagCompound last = record.copy != null ? record.copy : new NBTTagCompound();
		int movement = !last.getBoolean("Freedom") ? EntityLittleMaid.MOVE_ESCORT : last.getBoolean("Tracer") ? EntityLittleMaid.MOVE_TRACER : EntityLittleMaid.MOVE_FREEDOM;
		long ticks = Math.max(0, player.world.getTotalWorldTime() - record.seen);
		MaidState state = record.state == MaidState.LOADED ? MaidState.UNLOADED : record.state;
		return new MaidList.Entry(record.maid, record.name, state, record.look, record.color, last.getString("Mode"), movement,
				last.getBoolean("Wait"), last.hasKey("LimitCount") && last.getInteger("LimitCount") <= 0, record.health, 0F,
				record.dimension, dimension, record.position, (int) Math.min(Integer.MAX_VALUE, Math.max(1, ticks / 20)));
	}

	private static String dimensionName(int dimension) {
		DimensionType type = DimensionManager.isDimensionRegistered(dimension) ? DimensionManager.getProviderType(dimension) : null;
		return type == null ? String.valueOf(dimension) : type.getName();
	}

	// ------------------------------------------------------------------ what the owner wants

	public static void act(EntityPlayer owner, UUID id, int action) {
		if (action == MaidList.CALL_ALL || action == MaidList.CALL_EVERYONE) {
			callAll(owner, action == MaidList.CALL_EVERYONE);
			return;
		}
		MaidRecord record = MaidRegistry.of(owner.world).get(id);
		EntityLittleMaid maid = record == null ? null : find(record);
		if (maid == null || !hears(maid, owner)) {
			return;
		}
		switch (action) {
		case MaidList.OPEN:
			if (maid.mayBeChangedBy(owner)) {
				maid.displayGUIMaidInventory(owner);
			}
			break;
		case MaidList.WAIT:
			if (maid.isContractEX()) {
				maid.setMaidWait(true);
			}
			break;
		case MaidList.FOLLOW:
			if (maid.isContractEX()) {
				maid.setMaidWait(false);
			}
			break;
		case MaidList.CALL:
			if (LittleMaidReengaged.cfg_callMaids && !call(maid, owner)) {
				owner.sendMessage(new TextComponentTranslation("littleMaidMob.chat.manager.cannot", maid.getDisplayName()));
			}
			break;
		default:
			break;
		}
	}

	private static boolean hears(EntityLittleMaid maid, EntityPlayer owner) {
		return maid.world == owner.world && owner.isEntityAlive() && maid.isEntityAlive() && maid.isMaidContractOwner(owner);
	}

	private static void callAll(EntityPlayer owner, boolean freeOnesToo) {
		if (!LittleMaidReengaged.cfg_callMaids) {
			return;
		}
		int came = 0;
		int stayed = 0;
		UUID player = CommonHelper.getPlayerUUID(owner);
		for (MaidRecord record : new ArrayList<>(MaidRegistry.of(owner.world).all())) {
			EntityLittleMaid maid = player.equals(record.owner) ? find(record) : null;
			if (maid == null || !hears(maid, owner) || maid.isFreedom() && !freeOnesToo) {
				continue;
			}
			if (call(maid, owner)) {
				came++;
			} else {
				stayed++;
			}
		}
		owner.sendMessage(new TextComponentTranslation(stayed == 0 ? "littleMaidMob.chat.manager.came" : "littleMaidMob.chat.manager.camenotall", came, stayed));
	}

	/** She stops what she does, comes and follows him. False if she is on strike, on a lead or riding, or if there is no room. */
	private static boolean call(EntityLittleMaid maid, EntityPlayer owner) {
		if (!maid.isContractEX() || maid.getLeashed() || maid.isRiding() || maid.isBeingRidden()
				|| maid.getDistanceSq(owner) > NEAR_SQ && !maid.aiTeleport.bringTo(owner)) {
			return false;
		}
		if (maid.isFreedom()) {
			maid.changeMovement(owner, EntityLittleMaid.MOVE_ESCORT);
		}
		maid.clearTilePosAll();
		maid.setMaidWait(false);
		return true;
	}
}
