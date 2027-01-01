package net.blacklab.lmr.util;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Modifier;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Set;
import java.util.TreeMap;
import java.util.UUID;
import java.util.stream.Collectors;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.registry.TargetSettings;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityList;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.item.EntityArmorStand;
import net.minecraft.entity.monster.IMob;
import net.minecraft.item.Item;
import net.minecraft.server.MinecraftServer;
import net.blacklab.lmr.registry.Addons;
import net.minecraft.world.World;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;

/**
 * Identification friend or foe: whom the maids of a player may fight.
 * <p>
 * A rule is a number. Its lowest two bits say when she attacks, the others forbid something. The name of an entry is that
 * of the creature, and for maids and pets also whose they are. What a player changes is saved with the world, see
 * {@link TargetSettings}. His file in the folder "config" holds the same choices for worlds to come, and the items he registered.
 */
public class IFF {

	/** She may attack first. */
	public static final int iff_Enemy = 0;
	/** She only fights back. */
	public static final int iff_Unknown = 1;
	/** She never attacks. */
	public static final int iff_Friendry = 2;

	private static final int ATTACK = 3;
	public static final int NO_MELEE = 4;
	public static final int NO_RANGED = 8;
	/** She keeps her distance, so she does not fight it hand to hand either. */
	public static final int KEEP_AWAY = 16;

	/** Her master's own maids. */
	public static final String CONTRACT = ":Contract";
	/** Her master's own pets. The spelling is that of the old files. */
	public static final String PET = ":Taim";
	public static final String OTHERS = ":Others";
	private static final String[] SUFFIXES = {CONTRACT, PET, OTHERS};
	private static final String TRIGGER = "triggerWeapon";

	/** From the file littleMaidMob.iff, which changes the defaults. */
	public static Map<String, Integer> DefaultIFF = new TreeMap<String, Integer>();

	private static Map<String, EntityEntry> entries;
	/** Whose file has been read for the items he registered. */
	private static final Set<UUID> itemsRead = new HashSet<>();

	// ------------------------------------------------------------------ names

	/** Without the part that says whose maid or animal it is. */
	public static String baseName(String name) {
		for (String suffix : SUFFIXES) {
			if (name.endsWith(suffix)) {
				return name.substring(0, name.length() - suffix.length());
			}
		}
		return name;
	}

	/** Every living creature of the game and of all mods, by the name used in the rules. */
	public static synchronized Map<String, EntityEntry> creatures() {
		if (entries == null) {
			entries = new TreeMap<>();
			for (EntityEntry entry : ForgeRegistries.ENTITIES) {
				Class<? extends Entity> type = entry.getEntityClass();
				if (type != null && EntityLivingBase.class.isAssignableFrom(type) && !Modifier.isAbstract(type.getModifiers())) {
					entries.put(entry.getName(), entry);
				}
			}
		}
		return entries;
	}

	/** All names for which there can be a rule. */
	public static Set<String> knownNames() {
		Set<String> names = new HashSet<>();
		creatures().forEach((name, entry) -> {
			names.add(name);
			if (EntityLittleMaid.class.isAssignableFrom(entry.getEntityClass())) {
				names.add(name + CONTRACT);
				names.add(name + OTHERS);
			} else if (IEntityOwnable.class.isAssignableFrom(entry.getEntityClass())) {
				names.add(name + PET);
				names.add(name + OTHERS);
			}
		});
		return names;
	}

	/** Null for players and for things that have no name. */
	private static String nameOf(UUID player, Entity entity) {
		String name = EntityList.getEntityString(entity);
		if (name == null) {
			return null;
		}
		if (entity instanceof EntityLittleMaid) {
			EntityLittleMaid maid = (EntityLittleMaid) entity;
			return !maid.isContract() ? name : name + (maid.getMaidMasterUUID().equals(player) ? CONTRACT : OTHERS);
		}
		if (entity instanceof IEntityOwnable) {
			UUID owner = ((IEntityOwnable) entity).getOwnerId();
			return owner == null ? name : name + (owner.equals(player) ? PET : OTHERS);
		}
		return name;
	}

	// ------------------------------------------------------------------ rules

	public static boolean isRule(int rule) {
		return rule >= 0 && rule <= (ATTACK | NO_MELEE | NO_RANGED | KEEP_AWAY) && (rule & ATTACK) <= iff_Friendry;
	}

	/** Monsters are enemies. Her master's maids and pets, and the maids of others, are friends. */
	public static int defaultOf(String name) {
		Integer fromFile = DefaultIFF.get(name);
		if (fromFile != null) {
			return fromFile;
		}
		EntityEntry entry = creatures().get(baseName(name));
		if (entry != null && entry.getRegistryName() != null && name.equals(baseName(name))) {
			Integer fromMod = Addons.defaultTarget(entry.getRegistryName());
			if (fromMod != null) {
				return fromMod;
			}
		}
		return entry == null ? iff_Unknown : defaultOf(entry.getEntityClass(), name.substring(baseName(name).length()));
	}

	static int defaultOf(Class<? extends Entity> type, String suffix) {
		if (IMob.class.isAssignableFrom(type)) {
			return iff_Enemy;
		}
		if (EntityArmorStand.class.isAssignableFrom(type) || suffix.equals(CONTRACT) || suffix.equals(PET)
				|| suffix.equals(OTHERS) && EntityLittleMaid.class.isAssignableFrom(type)) {
			return iff_Friendry;
		}
		return iff_Unknown;
	}

	/** @param player may be null: then only the defaults count */
	public static int getRule(UUID player, String name, World world) {
		Integer rule = player == null || world.isRemote ? null : TargetSettings.of(world).player(player).get(name);
		return rule != null ? rule : defaultOf(name);
	}

	public static int getRule(UUID player, Entity entity) {
		if (!(entity instanceof EntityLivingBase)) {
			return LittleMaidReengaged.cfg_Aggressive ? iff_Enemy : iff_Friendry;
		}
		String name = nameOf(player, entity);
		return name == null ? iff_Friendry : getRule(player, name, entity.world);
	}

	public static boolean keepsAway(UUID player, World world) {
		return player != null && TargetSettings.of(world).player(player).values().stream().anyMatch(rule -> (rule & KEEP_AWAY) != 0);
	}

	/** When she attacks: {@link #iff_Enemy}, {@link #iff_Unknown} or {@link #iff_Friendry}. */
	public static int getIFF(UUID pUsername, Entity entity) {
		return getRule(pUsername, entity) & ATTACK;
	}

	public static int getIFF(UUID pUsername, String entityname, World world) {
		return getRule(pUsername, entityname, world) & ATTACK;
	}

	// ------------------------------------------------------------------ files

	/** At the start of the game. The choices of the players themselves are read with the world. */
	public static void loadIFFs() {
		MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
		if (server == null) {
			DefaultIFF.putAll(read(new File(FileList.dirMinecraft, "config/littleMaidMob.iff"), null));
		}
	}

	private static File fileOf(UUID player) {
		return FMLCommonHandler.instance().getMinecraftServerInstance().getFile("config/littleMaidMob_" + player + ".iff");
	}

	/** The items he registered for her jobs belong to him and not to a world. */
	public static void readItems(UUID player) {
		if (itemsRead.add(player)) {
			read(fileOf(player), player);
		}
	}

	/** His choices from an older version, or from his last world. */
	public static Map<String, Integer> readFile(UUID player) {
		itemsRead.add(player);
		return read(fileOf(player), player);
	}

	private static Map<String, Integer> read(File file, UUID player) {
		Map<String, Integer> rules = new TreeMap<>();
		if (!file.isFile()) {
			return rules;
		}
		try {
			for (String line : new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8).split("\\R")) {
				int sign = line.indexOf('=');
				if (sign <= 0 || line.trim().endsWith("=")) {
					continue;
				}
				String name = line.substring(0, sign);
				String value = line.substring(sign + 1).trim();
				if (name.startsWith(TRIGGER)) {
					TriggerSelect.appendTriggerItem(player, name.substring(TRIGGER.length()), value);
					continue;
				}
				Integer rule = parse(value);
				if (rule == null) {
					LittleMaidReengaged.LOGGER.warn("{}: \"{}\" is ignored", file.getName(), line);
				} else {
					rules.put(name, rule);
				}
			}
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.error("{} cannot be read", file.getName(), e);
		}
		return rules;
	}

	/** One number, as in 8.0.1.66, or that number and what is forbidden, for example "0,8". */
	static Integer parse(String value) {
		String[] parts = value.split(",");
		try {
			int attack = Integer.parseInt(parts[0].trim());
			int forbidden = parts.length > 1 ? Integer.parseInt(parts[1].trim()) : 0;
			int rule = attack | forbidden;
			if (attack < iff_Enemy || attack > iff_Friendry) {
				return iff_Unknown;
			}
			return isRule(rule) && (forbidden & ATTACK) == 0 ? rule : attack;
		} catch (NumberFormatException e) {
			return null;
		}
	}

	static String format(int rule) {
		int forbidden = rule & ~ATTACK;
		return forbidden == 0 ? String.valueOf(rule) : (rule & ATTACK) + "," + forbidden;
	}

	/** Server side. The old file is complete or stays as it was. */
	public static void saveIFF(UUID player) {
		MinecraftServer server = FMLCommonHandler.instance().getMinecraftServerInstance();
		StringBuilder text = new StringBuilder();
		for (Entry<Integer, List<Item>> items : TriggerSelect.getUserTrigger(player).entrySet()) {
			text.append(TRIGGER).append(TriggerSelect.selector.get(items.getKey())).append('=')
					.append(items.getValue().stream().map(item -> Item.REGISTRY.getNameForObject(item).toString()).collect(Collectors.joining(",")))
					.append("\r\n");
		}
		TargetSettings.of(server.getEntityWorld()).player(player)
				.forEach((name, rule) -> text.append(name).append('=').append(format(rule)).append("\r\n"));
		Path file = fileOf(player).toPath();
		try {
			Path fresh = file.resolveSibling(file.getFileName() + ".tmp");
			Files.createDirectories(file.getParent());
			Files.write(fresh, text.toString().getBytes(StandardCharsets.UTF_8));
			try {
				Files.move(fresh, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
			} catch (AtomicMoveNotSupportedException e) {
				Files.move(fresh, file, StandardCopyOption.REPLACE_EXISTING);
			}
		} catch (IOException e) {
			LittleMaidReengaged.LOGGER.error("{} cannot be written", file.getFileName(), e);
		}
	}
}
