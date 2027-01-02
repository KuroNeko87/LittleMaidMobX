package net.blacklab.lmr.network;

import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import net.minecraft.util.ResourceLocation;
import net.blacklab.lmr.registry.Addons;
import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.item.ItemMaidContract;
import net.blacklab.lmr.registry.MaidManager;
import net.blacklab.lmr.registry.TargetSettings;
import net.blacklab.lmr.rules.Rule;
import net.blacklab.lmr.util.IFF;
import net.blacklab.lmr.util.helper.CommonHelper;
import net.blacklab.lmr.util.helper.NetworkHelper;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.network.simpleimpl.SimpleNetworkWrapper;
import net.minecraftforge.fml.relauncher.Side;

/**
 * Messages between the player's game and the server.
 * <p>
 * The server trusts nothing it receives. Every message about a maid passes {@link EntityLittleMaid#mayBeChangedBy}
 * first, and a message that makes no sense is ignored.
 */
public class LMRNetwork {

	private static final int CHANNEL = 2;
	private static final int MAX_MODEL_NAME = 256;

	private static SimpleNetworkWrapper INSTANCE;

	public static void init(String ch) {
		INSTANCE = NetworkRegistry.INSTANCE.newSimpleChannel(ch);

		INSTANCE.registerMessage(LMRMessageHandler.class, LMRMessage.class, 0, Side.SERVER);
		INSTANCE.registerMessage(LMRMessageHandler.class, LMRMessage.class, 0, Side.CLIENT);
	}

	// ------------------------------------------------------------------ sending

	private static LMRMessage message(EnumPacketMode mode, byte[] contents) {
		byte[] data = new byte[contents.length + 1];
		data[0] = mode.modeByte;
		System.arraycopy(contents, 0, data, 1, contents.length);
		return new LMRMessage(CHANNEL, data);
	}

	private static byte[] withId(EntityLittleMaid maid, byte[] contents) {
		byte[] data = new byte[contents.length + 4];
		NetworkHelper.setIntToPacket(data, 0, maid.getEntityId());
		System.arraycopy(contents, 0, data, 4, contents.length);
		return data;
	}

	public static void sendToServer(EnumPacketMode mode, byte[] contents) {
		INSTANCE.sendToServer(message(mode, contents));
	}

	public static void sendToServerWithEntityID(EnumPacketMode mode, EntityLittleMaid maid, byte[] contents) {
		sendToServer(mode, withId(maid, contents));
	}

	public static void sendToClient(EnumPacketMode mode, EntityPlayer player, byte[] contents) {
		// A fake player of another mod has no connection.
		if (player instanceof EntityPlayerMP && ((EntityPlayerMP) player).connection != null) {
			INSTANCE.sendTo(message(mode, contents), (EntityPlayerMP) player);
		}
	}

	public static void sendToClientWithEntityID(EnumPacketMode mode, EntityPlayer player, EntityLittleMaid maid, byte[] contents) {
		sendToClient(mode, player, withId(maid, contents));
	}

	/** To every player who can see her. */
	public static void sendToTracking(EnumPacketMode mode, EntityLittleMaid maid, byte[] contents) {
		INSTANCE.sendToAllTracking(message(mode, withId(maid, contents)), maid);
	}

	/** What a player must know to draw and hear her: her models, the visible layers of her armour and her voice. Colour is sent by the game. */
	public static void sendLook(EntityLittleMaid maid, EntityPlayer player) {
		sendToClientWithEntityID(EnumPacketMode.SYNC_MODEL, player, maid, modelContents(0, maid.getModelNameMain()));
		sendToClientWithEntityID(EnumPacketMode.SYNC_MODEL, player, maid, modelContents(1, maid.getModelNameArmor()));
		for (int piece = 0; piece < 4; piece++) {
			if (!maid.getModelNameArmor(piece).equals(maid.getModelNameArmor())) {
				sendToClientWithEntityID(EnumPacketMode.SYNC_MODEL, player, maid, modelContents(2 + piece, maid.getModelNameArmor(piece)));
			}
		}
		sendToClientWithEntityID(EnumPacketMode.SYNC_VOICE, player, maid, maid.getVoice().getBytes(StandardCharsets.UTF_8));
		if (!maid.getCreature().isEmpty()) {
			sendToClientWithEntityID(EnumPacketMode.SYNC_CREATURE, player, maid, maid.getCreature().getBytes(StandardCharsets.UTF_8));
		}
		sendToClientWithEntityID(EnumPacketMode.SYNC_ARMORFLAG, player, maid, new byte[] {(byte) maid.getMaidArmorVisible()});
		sendProtectedSlots(maid, player);
	}

	public static byte[] modelContents(int part, String name) {
		return withFirstByte(part, name);
	}

	/** One byte, then a text. */
	public static byte[] withFirstByte(int first, String text) {
		byte[] name = text.getBytes(StandardCharsets.UTF_8);
		byte[] contents = new byte[name.length + 1];
		contents[0] = (byte) first;
		System.arraycopy(name, 0, contents, 1, name.length);
		return contents;
	}

	private static String text(byte[] contents, int from) {
		return new String(contents, from, contents.length - from, StandardCharsets.UTF_8);
	}

	// ------------------------------------------------------------------ receiving

	public static EntityLittleMaid getLittleMaid(byte[] data, int index, World world) {
		Entity entity = world == null ? null : world.getEntityByID(NetworkHelper.getIntFromPacket(data, index));
		return entity instanceof EntityLittleMaid ? (EntityLittleMaid) entity : null;
	}

	/** On the server's game thread. */
	static void onServerCustomPayload(EntityPlayer sender, LMRMessage message) {
		EnumPacketMode mode = EnumPacketMode.getEnumPacketMode(message.data[0]);
		if (mode == null || !mode.toServer) {
			return;
		}
		try {
			if (mode.withEntity) {
				EntityLittleMaid maid = getLittleMaid(message.data, 1, sender.world);
				if (maid != null && maid.mayBeChangedBy(sender)) {
					changeMaid(mode, sender, maid, Arrays.copyOfRange(message.data, 5, message.data.length));
				} else {
					LittleMaidReengaged.Debug("%s from %s was refused", mode, sender.getName());
				}
			} else {
				changeOwnList(mode, sender, Arrays.copyOfRange(message.data, 1, message.data.length));
			}
		} catch (IndexOutOfBoundsException e) {
			LittleMaidReengaged.Debug("%s from %s is too short", mode, sender.getName());
		}
	}

	private static boolean isName(String name) {
		return name.length() <= MAX_MODEL_NAME && name.chars().noneMatch(Character::isISOControl);
	}

	private static void setModel(EntityLittleMaid maid, int part, String name) {
		if (part == 0) {
			maid.setTextureNameMain(name);
		} else if (part == 1) {
			maid.setTextureNameArmor(name);
		} else if (part >= 2 && part < 6) {
			maid.setTextureNameArmor(part - 2, name);
		}
	}

	private static void changeMaid(EnumPacketMode mode, EntityPlayer owner, EntityLittleMaid maid, byte[] contents) {
		switch (mode) {
		case SYNC_MODEL:
			String name = text(contents, 1);
			if (!name.isEmpty() && isName(name)) {
				setModel(maid, contents[0], name);
			}
			break;
		case SYNC_VOICE:
			String voice = text(contents, 0);
			if (isName(voice) && !voice.equals(maid.getVoice())) {
				maid.setVoice(voice);
				sendToTracking(EnumPacketMode.SYNC_VOICE, maid, contents);
			}
			break;
		case SYNC_CREATURE:
			String creature = text(contents, 0);
			if (creature.isEmpty() || Rule.CREATURES.isOn() && maid.canChangeModel() && isName(creature) && EntityLittleMaid.mayLookLike(creature)) {
				maid.setCreature(creature);
				sendToTracking(EnumPacketMode.SYNC_CREATURE, maid, contents);
			}
			break;
		case SYNC_ARMORFLAG:
			maid.setMaidArmorVisible(contents[0]);
			sendToTracking(EnumPacketMode.SYNC_ARMORFLAG, maid, new byte[] {(byte) maid.getMaidArmorVisible()});
			break;
		case SYNC_EXPBOOST:
			maid.setExpBooster(NetworkHelper.getIntFromPacket(contents, 0));
			// The server may have allowed less.
			maid.sendExpBoost(owner);
			break;
		case SERVER_DECREMENT_DYE:
			dye(owner, maid, contents[0]);
			break;
		case SERVER_CHAMGE_FREEDOM:
			maid.changeMovement(owner, contents[0]);
			break;
		case SERVER_AGGRESSIVE:
			maid.setAggressive(contents[0] == 1);
			break;
		case SERVER_ADDON:
			String action = text(contents, 0);
			if (isName(action)) {
				Addons.run(maid, owner, action);
			}
			break;
		case SERVER_CONTRACT:
			ItemMaidContract.make(owner, maid);
			break;
		case SYNC_PROTECTED:
			maid.maidInventory.setProtectedSlots(NetworkHelper.getIntFromPacket(contents, 0));
			sendProtectedSlots(maid, owner);
			break;
		default:
			break;
		}
	}

	/** One dye for one change of colour. No dye, no change. Free in creative mode, or if the rules say so. */
	private static void dye(EntityPlayer owner, EntityLittleMaid maid, int color) {
		if (color < 0 || color > 15 || color == maid.getColor()) {
			return;
		}
		if (Rule.DYES.isOn() && !owner.capabilities.isCreativeMode) {
			ItemStack dye = findDye(owner, 15 - color);
			if (dye.isEmpty()) {
				return;
			}
			dye.shrink(1);
		}
		maid.setColor(color);
	}

	private static ItemStack findDye(EntityPlayer owner, int damage) {
		for (int slot = 0; slot < owner.inventory.getSizeInventory(); slot++) {
			ItemStack stack = owner.inventory.getStackInSlot(slot);
			if (stack.getItem() == Items.DYE && stack.getItemDamage() == damage) {
				return stack;
			}
		}
		return ItemStack.EMPTY;
	}

	/** The list of the sender. There is no way to name another player's list. */
	private static void changeOwnList(EnumPacketMode mode, EntityPlayer sender, byte[] contents) {
		UUID player = CommonHelper.getPlayerUUID(sender);
		switch (mode) {
		case SERVER_CHANGE_TARGETS:
			Set<String> known = IFF.knownNames();
			for (TargetList.Entry entry : TargetList.read(contents)) {
				int rule = entry.rule() == TargetList.AS_DEFAULT ? IFF.defaultOf(entry.name()) : entry.rule();
				if (known.contains(entry.name()) && IFF.isRule(rule)) {
					TargetSettings.of(sender.world).set(player, entry.name(), rule);
				}
			}
			IFF.saveIFF(player);
			break;
		case SERVER_REQUEST_TARGETS:
			List<TargetList.Entry> list = new ArrayList<>();
			for (String name : IFF.knownNames()) {
				list.add(new TargetList.Entry(name, IFF.getRule(player, name, sender.world), IFF.defaultOf(name)));
			}
			for (byte[] part : TargetList.write(list)) {
				sendToClient(EnumPacketMode.CLIENT_TARGETS, sender, part);
			}
			break;
		case SERVER_REQUEST_MAIDS:
			MaidManager.sendList(sender);
			break;
		case SERVER_MAID_ACTION:
			if (contents.length == 17) {
				ByteBuffer wish = ByteBuffer.wrap(contents);
				int action = wish.get();
				MaidManager.act(sender, new UUID(wish.getLong(), wish.getLong()), action);
			}
			break;
		default:
			break;
		}
	}

	/** @param maid null for all */
	public static void sendAction(EntityLittleMaid maid, ResourceLocation action) {
		sendToServerWithEntityID(EnumPacketMode.SERVER_ADDON, maid, action.toString().getBytes(StandardCharsets.UTF_8));
	}

	public static void sendMaidAction(int action, UUID maid) {
		ByteBuffer wish = ByteBuffer.allocate(17).put((byte) action);
		wish.putLong(maid == null ? 0 : maid.getMostSignificantBits()).putLong(maid == null ? 0 : maid.getLeastSignificantBits());
		sendToServer(EnumPacketMode.SERVER_MAID_ACTION, wish.array());
	}

	public static void sendProtectedSlots(EntityLittleMaid maid, EntityPlayer owner) {
		byte[] slots = new byte[4];
		NetworkHelper.setIntToPacket(slots, 0, maid.maidInventory.getProtectedSlots());
		sendToClientWithEntityID(EnumPacketMode.SYNC_PROTECTED, owner, maid, slots);
	}

	/** On the client's game thread. */
	public static void onClientSync(EnumPacketMode mode, EntityLittleMaid maid, byte[] contents) {
		switch (mode) {
		case SYNC_MODEL:
			setModel(maid, contents[0], text(contents, 1));
			break;
		case SYNC_VOICE:
			maid.setVoice(text(contents, 0));
			break;
		case SYNC_CREATURE:
			maid.setCreature(text(contents, 0));
			break;
		case SYNC_ARMORFLAG:
			maid.setMaidArmorVisible(contents[0]);
			break;
		case SYNC_EXPBOOST:
			maid.setExpBooster(NetworkHelper.getIntFromPacket(contents, 0));
			break;
		case SYNC_PROTECTED:
			maid.maidInventory.setProtectedSlots(NetworkHelper.getIntFromPacket(contents, 0));
			break;
		default:
			break;
		}
	}
}
