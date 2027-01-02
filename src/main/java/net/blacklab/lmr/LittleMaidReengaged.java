package net.blacklab.lmr;

import net.minecraft.item.ItemBlock;
import net.minecraft.block.material.Material;
import net.minecraft.block.Block;
import net.blacklab.lmr.registry.Addons;
import net.blacklab.lmr.registry.FirisWorlds;
import net.blacklab.lmr.inventory.OtherChest;
import net.blacklab.lmr.item.ItemFromFiris;
import java.io.File;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Random;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import net.blacklab.lmr.achievements.AchievementsLMRE;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.event.EventHookLMRE;
import net.blacklab.lmr.item.ItemMaidPorter;
import net.blacklab.lmr.item.ItemMaidSpawnEgg;
import net.blacklab.lmr.item.ItemMaidContract;
import net.blacklab.lmr.item.ItemMaidTotem;
import net.blacklab.lmr.item.ItemTriggerRegisterKey;
import net.blacklab.lmr.network.GuiHandler;
import net.blacklab.lmr.network.LMRNetwork;
import net.blacklab.lmr.network.ProxyCommon;
import net.blacklab.lmr.pack.PackLibrary;
import net.blacklab.lmr.util.DevMode;
import net.blacklab.lmr.util.FileList;
import net.blacklab.lmr.registry.CommandMaids;
import net.blacklab.lmr.registry.RegistryEvents;
import net.blacklab.lmr.rules.Rules;
import net.blacklab.lmr.util.IFF;
import net.blacklab.lmr.util.SettingsFile;
import net.blacklab.lmr.util.helper.CommonHelper;
import net.blacklab.lmr.util.manager.EntityModeManager;
import net.blacklab.lmr.util.manager.ModelManager;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.crafting.IRecipe;
import net.minecraft.item.crafting.Ingredient;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.biome.Biome;
import net.minecraftforge.common.BiomeDictionary;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.Loader;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.common.Mod.EventHandler;
import net.minecraftforge.fml.common.Mod.Instance;
import net.minecraftforge.fml.common.ModContainer;
import net.minecraftforge.fml.common.SidedProxy;
import net.minecraftforge.fml.common.event.FMLInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPostInitializationEvent;
import net.minecraftforge.fml.common.event.FMLPreInitializationEvent;
import net.minecraftforge.fml.common.event.FMLServerStartingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.network.NetworkRegistry;
import net.minecraftforge.fml.common.registry.EntityRegistry;
import net.minecraftforge.fml.common.registry.ForgeRegistries;
import net.minecraftforge.fml.common.registry.GameRegistry;
import net.minecraftforge.registries.IForgeRegistry;
import net.minecraftforge.fml.relauncher.Side;
import net.minecraftforge.fml.relauncher.SideOnly;

@Mod(
		modid = LittleMaidReengaged.DOMAIN,
		name = LittleMaidReengaged.NAME,
		version = LittleMaidReengaged.VERSION,
		acceptedMinecraftVersions=LittleMaidReengaged.ACCEPTED_MCVERSION,
		dependencies = LittleMaidReengaged.DEPENDENCIES,
		guiFactory = "net.blacklab.lmr.client.gui.PackScreenFactory")
public class LittleMaidReengaged {

	public static final String DOMAIN = "lmreengaged";
	public static final String NAME = "LittleMaidMobX";
	public static final String VERSION = "8.3.0";
	public static final String ACCEPTED_MCVERSION = "[1.12.2]";
	public static final int VERSION_CODE = 1;
	public static final String DEPENDENCIES = "required-after:forge@[1.12.2-14.23.0.2517,)";

	/*
	 * public static String[] cfg_comment = {
	 * "spawnWeight = Relative spawn weight. The lower the less common. 10=pigs. 0=off"
	 * , "spawnLimit = Maximum spawn count in the World.",
	 * "minGroupSize = Minimum spawn group count.",
	 * "maxGroupSize = Maximum spawn group count.",
	 * "canDespawn = It will despawn, if it lets things go. ",
	 * "checkOwnerName = At local, make sure the name of the owner. ",
	 * "enableSpawnEgg = Enable LMM SpawnEgg Recipe. ",
	 * "VoiceDistortion = LittleMaid Voice distortion.",
	 * "defaultTexture = Default selected Texture Packege. Null is Random",
	 * "DebugMessage = Print Debug Massages.",
	 * "DeathMessage = Print Death Massages.", "Dominant = Spawn Anywhere.",
	 * "Aggressive = true: Will be hostile, false: Is a pacifist",
	 * "IgnoreItemList = aaa, bbb, ccc: Items little maid to ignore",
	 * "AchievementID = used Achievement index.(0 = Disable)",
	 * "UniqueEntityId = UniqueEntityId(0 is AutoAssigned. max 255)" };
	 */

	// @MLProp(info="Relative spawn weight. The lower the less common. 10=pigs. 0=off")
	public static int cfg_spawnWeight = 5;
	// @MLProp(info="Maximum spawn count in the World.")
	public static int cfg_spawnLimit = 20;
	// @MLProp(info="Minimum spawn group count.")
	public static int cfg_minGroupSize = 1;
	// @MLProp(info="Maximum spawn group count.")
	public static int cfg_maxGroupSize = 3;
	// @MLProp(info="It will despawn, if it lets things go. ")
	public static boolean cfg_canDespawn = false;
	// @MLProp(info="At local, make sure the name of the owner. ")
	public static boolean cfg_checkOwnerName = false;
	/** Client: her inventory looks as her model pack wants it. */
	public static boolean cfg_packInventory = false;
	// @MLProp(info="Enable LMM SpawnEgg Recipe. ")
	public static boolean cfg_enableSpawnEgg = true;

	// @MLProp(info="LittleMaid Voice distortion.")
	public static boolean cfg_VoiceDistortion = false;
	/** Without a voice pack, maids speak with the voice in the mod. */
	public static boolean cfg_ownVoice = true;

	// @MLProp(info="Print Debug Massages.")
	public static boolean cfg_PrintDebugMessage = false;
	// @MLProp(info="Print Death Massages.")
	public static boolean cfg_DeathMessage = true;
	// @MLProp(info="Spawn Anywhere.")
	public static boolean cfg_Dominant = false;
	// アルファブレンド
	public static boolean cfg_isModelAlphaBlend = false;
	// 野生テクスチャ
	public static boolean cfg_isFixedWildMaid = false;

	// LivingSoundRate
	public static float cfg_voiceRate = 0.1f;

	// @MLProp(info="true: AlphaBlend(request power), false: AlphaTest(more fast)")
	// public static boolean AlphaBlend = true;
	// @MLProp(info="true: Will be hostile, false: Is a pacifist")
	public static boolean cfg_Aggressive = true;
	public static int cfg_maidOverdriveDelay = 64;
	/** No more animals of a kind near her than this. */
	public static int cfg_breedLimit = 10;
	/** Minutes. */
	public static int cfg_welcomeAfter = 20;

	@SidedProxy(clientSide = "net.blacklab.lmr.network.ProxyClient", serverSide = "net.blacklab.lmr.network.ProxyCommon")
	public static ProxyCommon proxy;

	@Instance(DOMAIN)
	public static LittleMaidReengaged instance;

	/** Everything of this mod, in one tab of creative mode. */
	public static final CreativeTabs TAB = new CreativeTabs(DOMAIN) {
		@Override
		@SideOnly(Side.CLIENT)
		public ItemStack createIcon() {
			return new ItemStack(spawnEgg);
		}
	};

	// Item
	public static ItemMaidSpawnEgg spawnEgg;
	public static ItemTriggerRegisterKey registerKey;
	public static ItemMaidPorter maidPorter;
	public static ItemMaidTotem maidTotem;
	public static ItemMaidContract maidContract;

	/** The items of Firis's Patch, and its sugar box. */
	public static final List<Item> fromFiris = new ArrayList<>();

	/** For problems a player or server owner should see. {@link #Debug} is for developers. */
	public static final Logger LOGGER = LogManager.getLogger(NAME);

	public static void Debug(String pText, Object... pVals) {
		// デバッグメッセージ
		if (cfg_PrintDebugMessage || DevMode.DEVELOPMENT_DEBUG_MODE) {
			System.out.println(String.format("littleMaidMob-" + pText, pVals));
		}
	}

	public static void Debug(boolean isRemote, String format, Object... pVals) {
		Debug("Side=%s; ".concat(format), isRemote, pVals);
	}

	/** Name of the settings file. It stays as it was, so that existing settings are kept. */
	public String getName() {
		return "LittleMaidReengaged";
	}

	public static Random randomSoundChance;

	@EventHandler
	public void preInit(FMLPreInitializationEvent evt) {
		List<File> mods = new ArrayList<File>();
		for (ModContainer mod : Loader.instance().getModList()) {
			if (mod.getSource() != null) {
				mods.add(mod.getSource());
			}
		}
		long start = System.nanoTime();
		PackLibrary.load(evt.getSourceFile(), mods, FileList.dirMinecraft, evt.getModConfigurationDirectory());
		long read = System.nanoTime();
		ModelManager.instance.loadTextures();
		LOGGER.info("{} packs read in {} ms, models made in {} ms", PackLibrary.packs().size() - 1, (read - start) / 1_000_000, (System.nanoTime() - read) / 1_000_000);
		// ロード
		if (CommonHelper.isClient) {
			// テクスチャパックの構築
//			MMM_TextureManager.loadTextures();
//			MMM_StabilizerManager.loadStabilizer();
			// テクスチャインデックスの構築
			Debug("Localmode: InitTextureList.");
			ModelManager.instance.initTextureList(true);
		} else {
			ModelManager.instance.loadTextureServer();
		}

		// FileManager.setSrcPath(evt.getSourceFile());
		// MMM_cfg_init();

		// MMMLibのRevisionチェック
		// MMM_Helper.checkRevision("6");
		// MMM_cfg_checkConfig(this.getClass());

		randomSoundChance = new Random();

		// Config
		// エラーチェックのため試験的にimportしない形にしてみる
		SettingsFile cfg = new SettingsFile();
		File cfgFile = new File(evt.getModConfigurationDirectory(), getName() + ".cfg");
		try {
			cfg.load(cfgFile);
		} catch (IOException e) {
			e.printStackTrace();
		}
		Rules.load(cfg, cfgFile);
		cfg_Aggressive = cfg.getBoolean("Aggressive", true);
		cfg.setComment("canDespawn", "Whether a LittleMaid(no-contract) can despawn.");
		cfg_canDespawn = cfg.getBoolean("canDespawn", false);
		cfg.setComment("checkOwnerName", "Recommended to keep 'true'. If 'true', on SMP, each player can tame his/her own maids.");
		cfg_checkOwnerName = cfg.getBoolean("checkOwnerName", true);
		cfg.setComment("DeathMessage", "Print chat message when your maid dies.");
		cfg_DeathMessage = cfg.getBoolean("DeathMessage", true);
		cfg.setComment("VoiceDistortion", "If 'true', voices distorts like as vanila mobs.");
		cfg_VoiceDistortion = cfg.getBoolean("VoiceDistortion", false);
		cfg.setComment("BuiltInVoice", "Without a voice pack, maids speak with the voice in the mod, by Amitaro. If 'false', they make the sounds of the game.");
		cfg_ownVoice = cfg.getBoolean("BuiltInVoice", true);
		cfg_Dominant = cfg.getBoolean("Dominant", false);
		cfg.setComment("enableSpawnEgg", "If 'true', you can use a recipe of LittleMaid SpawnEgg.");
		cfg_enableSpawnEgg = cfg.getBoolean("enableSpawnEgg", true);
		cfg.setComment("maxGroupSize", "This config adjusts LittleMaids spawning.");
		cfg_maxGroupSize = cfg.getInt("maxGroupSize", 3);
		cfg.setComment("minGroupSize", "This config adjusts LittleMaids spawning.");
		cfg_minGroupSize = cfg.getInt("minGroupSize", 1);
		cfg.setComment("spawnLimit", "This config adjusts LittleMaids spawning.");
		cfg_spawnLimit = cfg.getInt("spawnLimit", 20);
		cfg.setComment("spawnWeight", "This config adjusts LittleMaids spawning.");
		cfg_spawnWeight = cfg.getInt("spawnWeight", 5);
		cfg.setComment("PrintDebugMessage", "Output messages for debugging to log. Usually this should be 'false'.");
		cfg_PrintDebugMessage = cfg.getBoolean("PrintDebugMessage", false);
		cfg.setComment("isModelAlphaBlend", "If 'false', alpha-blend of textures is disabled.");
		cfg_isModelAlphaBlend = cfg.getBoolean("isModelAlphaBlend", true);
		cfg.setComment("isFixedWildMaid", "If 'true', additional textures of LittleMaid(no-contract) will never used.");
		cfg_isFixedWildMaid = cfg.getBoolean("isFixedWildMaid", false);
		cfg.setComment("ModelPackInventory", "If 'true', her inventory uses the picture of her model pack, if it has one.");
		cfg_packInventory = cfg.getBoolean("ModelPackInventory", false);
		cfg_voiceRate = cfg.getFloat("voiceRate", 0.2f);
		cfg.setComment("voiceRate", "Ratio of playing non-force sound");

		cfg.setComment("BreedLimit", "A maid breeds no more animals if there are so many of a kind within 12 blocks.");
		cfg_breedLimit = cfg.getInt("BreedLimit", 10);
		cfg.setComment("WelcomeAfter", "With WelcomeBack: for how many minutes you must have been away. 20 minutes are a day in the game.");
		cfg_welcomeAfter = Math.max(1, cfg.getInt("WelcomeAfter", 20));
		cfg.setComment("ChestBlocks", "Blocks of other mods where a maid may store things, with OtherChests. \"mod:block\" or \"mod:*\". No machines.");
		OtherChest.setBlocks(cfg.getText("ChestBlocks", OtherChest.DEFAULT_BLOCKS));
		cfg_maidOverdriveDelay = cfg.getInt("maidOverdriveDelay", 32);
		if (cfg_maidOverdriveDelay < 1) {
			cfg_maidOverdriveDelay = 1;
		} else if (cfg_maidOverdriveDelay > 128) {
			cfg_maidOverdriveDelay = 128;
		}

		try {
			cfg.save(cfgFile);
		} catch (IOException e) {
			e.printStackTrace();
		}

//		latestVersion = Version.getLatestVersion("http://mc.el-blacklab.net/lmmnxversion.txt", 10000);

		EntityRegistry.registerModEntity(new ResourceLocation(DOMAIN, "LittleMaid"), EntityLittleMaid.class,
				"LittleMaid", 0, instance, 80, 1, true);

		spawnEgg = new ItemMaidSpawnEgg();
		ForgeRegistries.ITEMS.register(spawnEgg);
		if (cfg_enableSpawnEgg) {
			GameRegistry.addShapedRecipe(
					new ResourceLocation(DOMAIN, "spawn_littlemaid_egg"),
					null,
					new ItemStack(spawnEgg, 1),
					new Object[] { "scs", "sbs", " e ", Character.valueOf('s'),
							Items.SUGAR, Character.valueOf('c'),
							new ItemStack(Items.DYE, 1, 3),
							Character.valueOf('b'), Items.SLIME_BALL,
							Character.valueOf('e'), Items.EGG, });
		}

		registerKey = new ItemTriggerRegisterKey();
		ForgeRegistries.ITEMS.register(registerKey);

		GameRegistry.addShapelessRecipe(
			new ResourceLocation(DOMAIN, "registerkey"),
			null,
			new ItemStack(registerKey),
			Ingredient.fromItem(Items.EGG),
			Ingredient.fromItem(Items.SUGAR),
			Ingredient.fromItem(Items.NETHER_WART)
		);

		maidPorter = new ItemMaidPorter();
		ForgeRegistries.ITEMS.register(maidPorter);

		maidTotem = new ItemMaidTotem();
		ForgeRegistries.ITEMS.register(maidTotem);
		maidContract = new ItemMaidContract();
		ForgeRegistries.ITEMS.register(maidContract);
		ForgeRegistries.RECIPES.register(new ItemMaidTotem.Recipe(maidTotem, "dgd", "gag", "dgd", 'd', "gemDiamond", 'g', "ingotGold", 'a', Items.GOLDEN_APPLE));

		Block sugarBox = new Block(Material.PISTON).setHardness(5).setResistance(20).setLightLevel(1)
				.setRegistryName(DOMAIN, "sugar_box").setTranslationKey(DOMAIN + ":sugar_box");
		ForgeRegistries.BLOCKS.register(sugarBox);
		fromFiris.add(new ItemBlock(sugarBox).setRegistryName(sugarBox.getRegistryName()));
		for (ItemFromFiris.Kind kind : ItemFromFiris.Kind.values()) {
			fromFiris.add(new ItemFromFiris(kind));
		}
		fromFiris.forEach(ForgeRegistries.ITEMS::register);

		// アイテムスロット更新用のパケット
		LMRNetwork.init(DOMAIN);

		// Register model and renderer
		proxy.rendererRegister();
		proxy.registerResources();
	}

	@EventHandler
	public void init(FMLInitializationEvent event) {
		NetworkRegistry.INSTANCE.registerGuiHandler(instance, new GuiHandler());

		proxy.registerClientEvents();

		MinecraftForge.EVENT_BUS.register(new EventHookLMRE());
		MinecraftForge.EVENT_BUS.register(new RegistryEvents());
		MinecraftForge.EVENT_BUS.register(new FirisWorlds());
		FirisWorlds.register();
	}

	// public static ProxyClient.CountThread countThread;

	@EventHandler
	public void postInit(FMLPostInitializationEvent evt) {
		// カンマ区切りのアイテム名のリストを配列にして設定
		// "aaa, bbb,ccc  " -> "aaa" "bbb" "ccc"

		// デフォルトモデルの設定
		// MMM_TextureManager.instance.setDefaultTexture(LMM_EntityLittleMaid.class,
		// MMM_TextureManager.instance.getTextureBox("default_Orign"));

		// Dominant
		Biome[] biomeList = null;

		if (cfg_spawnWeight > 0) {
			Iterator<Biome> biomeIterator = Biome.REGISTRY.iterator();
			while(biomeIterator.hasNext()) {
				Biome biome = biomeIterator.next();

				if(biome != null &&
						(
								(BiomeDictionary.hasType(biome, BiomeDictionary.Type.HOT) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.COLD) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.WET) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.DRY) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.SAVANNA) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.CONIFEROUS) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.LUSH) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.MUSHROOM) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.FOREST) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.PLAINS) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.SANDY) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.SNOWY) ||
										BiomeDictionary.hasType(biome, BiomeDictionary.Type.BEACH))
								)
						)
				{
					EntityRegistry.addSpawn(EntityLittleMaid.class, cfg_spawnWeight, cfg_minGroupSize, cfg_maxGroupSize, EnumCreatureType.CREATURE, biome);
					Debug("Registering maids to spawn in " + biome.getRegistryName());
				}
			}
		}

		// モードリストを構築
		Addons.close();
		EntityModeManager.loadEntityMode();
		EntityModeManager.showLoadedModes();
		if (proxy.looksAreComplete()) {
			PackLibrary.report();
		}

		// IFFのロード
		IFF.loadIFFs();

	}


	@EventHandler
	public void serverStarting(FMLServerStartingEvent event) {
		event.registerServerCommand(new CommandMaids());
	}
}
