package net.blacklab.lmr.util.manager;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.lang.reflect.Constructor;
import java.lang.reflect.Modifier;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Random;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.entity.maidmodel.IModelCaps;
import net.blacklab.lmr.entity.maidmodel.IModelEntity;
import net.blacklab.lmr.entity.maidmodel.ModelMultiBase;
import net.blacklab.lmr.entity.maidmodel.TextureBox;
import net.blacklab.lmr.entity.maidmodel.TextureBoxBase;
import net.blacklab.lmr.entity.maidmodel.TextureBoxServer;
import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.pack.PackLibrary;
import net.blacklab.lmr.pack.old.Maid125Model;
import net.blacklab.lmr.util.helper.CommonHelper;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.fml.common.FMLCommonHandler;

public class ModelManager {

	/**
	 * 継承クラスで置き換えることを考慮。
	 */
	public static ModelManager instance = new ModelManager();

	public static String nameTextureIndex = "config/mod_MMM_textureList.cfg";
	public static String defaultModelName = "Orign";

	public static final int tx_oldwild		= 0x10; //16;
	public static final int tx_oldarmor1	= 0x11; //17;
	public static final int tx_oldarmor2	= 0x12; //18;
	public static final int tx_oldeye		= 0x13; //19;
	public static final int tx_gui			= 0x20; //32;
	public static final int tx_wild			= 0x30; //48;
	public static final int tx_armor1		= 0x40; //64;
	public static final int tx_armor2		= 0x50; //80;
	public static final int tx_eye			= 0x60; //96;
	public static final int tx_eyecontract	= 0x60; //96;
	public static final int tx_eyewild		= 0x70; //112;
	public static final int tx_armor1light	= 0x80; //128;
	public static final int tx_armor2light	= 0x90; //144;
	public static String[] armorFilenamePrefix = {"leather","chainmail","iron","diamond","gold"};
	/**
	 * 旧タイプのファイル名
	 */
	protected static String defNames[] = {
		"mob_littlemaid0.png", "mob_littlemaid1.png",
		"mob_littlemaid2.png", "mob_littlemaid3.png",
		"mob_littlemaid4.png", "mob_littlemaid5.png",
		"mob_littlemaid6.png", "mob_littlemaid7.png",
		"mob_littlemaid8.png", "mob_littlemaid9.png",
		"mob_littlemaida.png", "mob_littlemaidb.png",
		"mob_littlemaidc.png", "mob_littlemaidd.png",
		"mob_littlemaide.png", "mob_littlemaidf.png",
		"mob_littlemaidw.png",
		"mob_littlemaid_a00.png", "mob_littlemaid_a01.png"
	};

	/**
	 * ローカルで保持しているモデルのリスト
	 */
	protected Map<String, ModelMultiBase[]> modelMap = new TreeMap<String, ModelMultiBase[]>();
	/** Those for Minecraft 1.2.5, used where no newer model has the name. */
	private final Map<String, ModelMultiBase[]> oldModels = new TreeMap<>();
	/** The models of each pack. A pack's own model comes before one with the same name in another pack. */
	private final Map<PackFile, Map<String, ModelMultiBase[]>> packModels = new LinkedHashMap<>();
	/** The server in a single player game asks for sizes at the same time. */
	private final Set<ModelMultiBase> failedModels = Collections.synchronizedSet(Collections.newSetFromMap(new IdentityHashMap<>()));
	/**
	 * ローカルで保持しているテクスチャパック
	 */
	private List<TextureBox> textures = new ArrayList<TextureBox>();
	/**
	 * サーバー側での管理番号を識別するのに使う、クライアント用。
	 */
	public Map<TextureBox, Integer> textureServerIndex = new HashMap<TextureBox, Integer>();
	/**
	 * サーバー・クライアント間でテクスチャパックの名称リストの同期を取るのに使う、サーバー用。
	 */
	public List<TextureBoxServer> textureServer = new ArrayList<TextureBoxServer>();
	/**
	 * Entity毎にデフォルトテクスチャを参照。
	 * 構築方法はEntityListを参照のこと。
	 */
	protected Map<Class, TextureBox> defaultTextures = new HashMap<Class, TextureBox>();

	protected Map<IModelEntity, int[]> stackGetTexturePack = new HashMap<IModelEntity, int[]>();
	protected Map<IModelEntity, Object[]> stackSetTexturePack = new HashMap<IModelEntity, Object[]>();

	/**
	 * Adds a folder with pictures, and a part of class names that marks models. Before the packs are read.
	 */
	public void addSearch(String pName, String pTextureDir, String pClassPrefix) {
		String folder = PackFile.small(pTextureDir.startsWith("/") ? pTextureDir.substring(1) : pTextureDir);
		if (!PackFile.PICTURE_FOLDERS.contains(folder)) {
			PackFile.PICTURE_FOLDERS.add(folder);
		}
		if (!PackFile.MODEL_CLASSES.contains(pClassPrefix)) {
			PackFile.MODEL_CLASSES.add(pClassPrefix);
		}
	}

	/**
	 * テクスチャ名称の一致する物を返す。
	 */
	public TextureBox getTextureBox(String pName) {
		for (TextureBox ltb : getTextureList()) {
			if (ltb.textureName.equals(pName) && !ltb.isBroken()) {
				return ltb;
			}
		}
		return null;
	}

	public static List<TextureBox> getTextureList()
	{
		return instance.textures;
	}

	/**
	 * 渡されたTextureBoxBaseを判定してTextureBoxを返す。
	 * @param pBoxBase
	 * @return
	 */
	public TextureBox getTextureBox(TextureBoxBase pBoxBase) {
		if (pBoxBase instanceof TextureBox) {
			return (TextureBox)pBoxBase;
		} else if (pBoxBase instanceof TextureBoxServer) {
			return getTextureBox(pBoxBase.textureName);
		}
		return null;
	}

	public TextureBoxServer getTextureBoxServer(String pName) {
		for (TextureBoxServer lbox : textureServer) {
			if (lbox.textureName.equals(pName) && !lbox.isBroken()) {
				return lbox;
			}
		}
		return null;
	}

	public TextureBoxServer getTextureBoxServer(int pIndex) {
//		LittleMaidReengaged.Debug("getTextureBoxServer: %d / %d", pIndex, textureServer.size());
		if (textureServer.size() > pIndex) {
			return textureServer.get(pIndex);
		}
		return null;
	}
	
	/** Finds a model without regard to capitals, first in the pack that has the picture. */
	private ModelMultiBase[] getModel(PackFile pack, String pName) {
		ModelMultiBase[] own = find(packModels.get(pack), pName);
		if (own == null) {
			own = find(modelMap, pName);
		}
		if (own == null && CommonHelper.isClient) {
			own = LittleMaidReengaged.proxy.otherModel(pName);
			if (own != null) {
				modelMap.put(pName, own);
			}
		}
		return own;
	}

	private static ModelMultiBase[] find(Map<String, ModelMultiBase[]> models, String name) {
		if (models != null) {
			for (Entry<String, ModelMultiBase[]> le : models.entrySet()) {
				if (le.getKey().equalsIgnoreCase(name)) {
					return le.getValue();
				}
			}
		}
		return null;
	}

	protected void getArmorPrefix() {
		//1.8検討
		armorFilenamePrefix = new String[]{"leather","chainmail","iron","diamond","gold"};
	}


	public boolean loadTextures() {
		LittleMaidReengaged.Debug("loadTexturePacks.");
		// アーマーのファイル名を識別するための文字列を獲得する
		if (CommonHelper.isClient) {
			getArmorPrefix();
		}

		textures.clear();
		modelMap.clear();
		oldModels.clear();
		packModels.clear();
		defaultTextures.clear();
		for (PackFile pack : PackLibrary.packs()) {
			// A server knows the names of looks. It never runs a pack.
			if (pack.origin == PackFile.Origin.OWN || CommonHelper.isClient && PackLibrary.mayRun(pack)) {
				for (String entry : pack.modelClasses()) {
					addModelClass(pack, entry);
				}
			}
			if (PackLibrary.isUsed(pack)) {
				for (String entry : pack.pictures()) {
					addTextureName(pack, entry);
				}
			}
		}

		for (Entry<String, ModelMultiBase[]> old : oldModels.entrySet()) {
			if (find(modelMap, old.getKey()) == null) {
				modelMap.put(old.getKey(), old.getValue());
			}
		}

		// TODO 実験コード
		buildCrafterTexture();

		// テクスチャパッケージにモデルクラスを紐付け
		ModelMultiBase[] ldm = modelMap.get(defaultModelName);
		if (ldm == null && !modelMap.isEmpty()) {
			ldm = (ModelMultiBase[])modelMap.values().toArray()[0];
		}
		for (TextureBox ltb : textures) {
			if (ltb.modelName.isEmpty()) {
				ltb.setModels(defaultModelName, null, ldm);
			} else {
				ModelMultiBase[] model = getModel(ltb.pack, ltb.modelName);
				if (model != null) {
					ltb.setModels(ltb.modelName, model, ldm);
				} else if (!CommonHelper.isClient) {
					// The clients have the model. Its size is not known here.
					ltb.setModels(ltb.modelName, null, ldm);
				} else if (ltb.pack != null && ltb.getContractColorBits() + ltb.getWildColorBits() > 0) {
					String problem = missingModel(ltb);
					if (problem != null) {
						ltb.pack.problem(problem);
					}
				}
			}
		}
		for (Entry<String, ModelMultiBase[]> le : modelMap.entrySet()) {
			String ls = le.getValue()[0].getUsingTexture();
			if (ls != null) {
				if (getTextureBox(ls + "_" + le.getKey()) == null) {
					TextureBox lbox = null;
					for (TextureBox ltb : textures) {
						if (ltb.packegeName.equals(ls)) {
							lbox = ltb;
							break;
						}
					}
					if (lbox != null) {
						lbox = lbox.duplicate();
						lbox.setModels(le.getKey(), null, le.getValue());
						textures.add(lbox);
					}
				}
			}
		}
		LittleMaidReengaged.Debug("Loaded Texture Lists.(%d)", textures.size());
		for (TextureBox lbox : textures) {
			LittleMaidReengaged.Debug("texture: %s(%s) - hasModel:%b", lbox.textureName, lbox.fileName, lbox.models != null);
		}
		for (int li = textures.size() - 1; li >= 0; li--) {
			TextureBox lbox = textures.get(li);
			if (lbox.models == null) {
				textures.remove(li);
			} else if (lbox.pack != null) {
				lbox.pack.looks++;
			}
		}
		LittleMaidReengaged.Debug("Rebuild Texture Lists.(%d)", textures.size());
		for (TextureBox lbox : textures) {
			if(lbox.getWildColorBits()>0){
				setDefaultTexture(EntityLivingBase.class, lbox);
			}
			LittleMaidReengaged.Debug("texture: %s(%s) - hasModel:%b", lbox.textureName, lbox.fileName, lbox.models != null);
		}

		setDefaultTexture(EntityLivingBase.class, getTextureBox("default_" + defaultModelName));

		return false;
	}

	private static String missingModel(TextureBox box) {
		String name = box.modelName;
		for (PackFile pack : PackLibrary.packs()) {
			if (PackLibrary.isUsed(pack)) {
				for (String entry : pack.modelClasses()) {
					if (modelName(entry).equalsIgnoreCase(name)) {
						if (PackLibrary.mayRun(pack)) {
							// Why it cannot be used is already in the list.
							return pack == box.pack ? null : "Model " + name + " of " + pack.name + " cannot be used";
						}
						return "Model " + name + PackLibrary.WAITS + (pack == box.pack ? "" : " of " + pack.name);
					}
				}
			}
		}
		return "Model " + name + " is not in any pack";
	}

	/** Reads everything again after the player has decided about packs. Not while a world is open. */
	public void reload() {
		loadTextures();
		initTextureList(true);
	}

	public void buildCrafterTexture() {
		// TODO:実験コード標準モデルテクスチャで構築
		TextureBox lbox = new TextureBox("Crafter_Steve", new String[] {"", "", ""});
		lbox.fileName = "";

		// The client makes this picture from the game's own skin, see ClassicSkinTexture.
		lbox.addTexture(0x0c, LittleMaidReengaged.DOMAIN + ":textures/entity/steve_classic.png");
		if (armorFilenamePrefix != null && armorFilenamePrefix.length > 0) {
			for (String ls : armorFilenamePrefix) {
				Map<Integer, ResourceLocation> lmap = new HashMap<Integer, ResourceLocation>();
				lmap.put(tx_armor1, new ResourceLocation(
						(new StringBuilder()).append("textures/models/armor/").append(ls).append("_layer_2.png").toString()));
				lmap.put(tx_armor2, new ResourceLocation(
						(new StringBuilder()).append("textures/models/armor/").append(ls).append("_layer_1.png").toString()));
				lbox.armors.put(ls, lmap);
			}
		}

		textures.add(lbox);
	}


	public boolean loadTextureServer() {
		// サーバー用テクスチャ名称のインデクッスローダー
		// 先ずは手持ちのテクスチャパックを追加する。
		textureServer.clear();
		for (TextureBox lbox : getTextureList()) {
			textureServer.add(new TextureBoxServer(lbox));
		}
		// ファイルからロード
/*
		File lfile = FMLCommonHandler.instance().getMinecraftServerInstance().getFile(nameTextureIndex);
		if (lfile.exists() && lfile.isFile()) {
			try {
				FileReader fr = new FileReader(lfile);
				BufferedReader br = new BufferedReader(fr);
				String ls;

				while ((ls = br.readLine()) != null) {
					String lt[] = ls.split(",");
					if (lt.length >= 7) {
						// ファイルのほうが優先
						MMM_TextureBoxServer lbox = getTextureBoxServer(lt[6]);
						if (lbox == null) {
							lbox = new MMM_TextureBoxServer();
							textureServer.add(lbox);
						}
						lbox.contractColor	= MMM_Helper.getHexToInt(lt[0]);
						lbox.wildColor		= MMM_Helper.getHexToInt(lt[1]);
						lbox.setModelSize(
								Float.valueOf(lt[2]),
								Float.valueOf(lt[3]),
								Float.valueOf(lt[4]),
								Float.valueOf(lt[5]));
						lbox.textureName	= lt[6];
					}
				}

				br.close();
				fr.close();
			} catch (Exception e) {
				e.printStackTrace();
			}

			LittleMaidReengaged.Debug("Loaded ServerBoxList.(%d)", textureServer.size());
			for (int li = 0; li < textureServer.size(); li++) {
				MMM_TextureBoxServer lbox = textureServer.get(li);
				LittleMaidReengaged.Debug("%04d=%s:%04x:%04x", li, lbox.textureName, lbox.contractColor, lbox.wildColor);
			}
			return true;
		}
*/
		return false;
	}

	public void saveTextureServer() {
		// サーバー用テクスチャ名称のインデクッスセーバー
		File lfile = FMLCommonHandler.instance().getMinecraftServerInstance().getFile(nameTextureIndex);
		try {
			FileWriter fw = new FileWriter(lfile);
			BufferedWriter bw = new BufferedWriter(fw);

			for (TextureBoxServer lbox : textureServer) {
				bw.write(String.format(
						"%04x,%04x,%f,%f,%f,%f,%s",
						lbox.getContractColorBits(),
						lbox.getWildColorBits(),
						lbox.getHeight(null),
						lbox.getWidth(null),
						lbox.getYOffset(null),
						lbox.getMountedYOffset(null),
						lbox.textureName));
				bw.newLine();
			}

			bw.close();
			fw.close();
		} catch (Exception e) {
			e.printStackTrace();
		}
	}

	/**
	 * テクスチャインデックスを構築。
	 */
	public void initTextureList(boolean pFlag) {
		LittleMaidReengaged.Debug("Clear TextureBoxServer.");
		textureServerIndex.clear();
		textureServer.clear();
		if (pFlag) {
			int li = 0;
			for (TextureBox lbc : getTextureList()) {
				TextureBoxServer lbs = new TextureBoxServer(lbc);
				textureServer.add(lbs);
				textureServerIndex.put(lbc, li++);
			}
			LittleMaidReengaged.Debug("Rebuild TextureBoxServer(%d).", textureServer.size());
		}
	}

	private static String modelName(String entry) {
		String name = entry.substring(entry.lastIndexOf('/') + 1, entry.length() - ".class".length());
		for (String part : PackFile.MODEL_CLASSES) {
			int at = name.indexOf(part);
			if (at >= 0) {
				return name.substring(at + part.length());
			}
		}
		return name;
	}

	/** Creates a model. One that cannot be created is named in the list of packs, and everything else goes on. */
	private void addModelClass(PackFile pack, String entry) {
		String pn = modelName(entry);
		Map<String, ModelMultiBase[]> own = packModels.computeIfAbsent(pack, key -> new TreeMap<>());
		if (own.containsKey(pn)) {
			return;
		}
		try {
			Class<?> lclass = pack.loadClass(entry);
			if (!ModelMultiBase.class.isAssignableFrom(lclass) || Modifier.isAbstract(lclass.getModifiers())) {
				return;
			}
			ModelMultiBase[] mlm = new ModelMultiBase[3];
			Constructor<?> cm = lclass.getConstructor(float.class);
			mlm[0] = (ModelMultiBase) cm.newInstance(0.0F);
			float[] lsize = mlm[0].getArmorModelsSize();
			mlm[1] = (ModelMultiBase) cm.newInstance(lsize[0]);
			mlm[2] = (ModelMultiBase) cm.newInstance(lsize[1]);
			if (mlm[0] instanceof Maid125Model) {
				// Many packs exist once for 1.2.5 and once for a later version, with the same models. The later ones are better.
				oldModels.putIfAbsent(pn, mlm);
				return;
			}
			own.put(pn, mlm);
			modelMap.putIfAbsent(pn, mlm);
		} catch (Exception | LinkageError e) {
			pack.problem("Model " + pn + " cannot be used: " + reason(e));
			LittleMaidReengaged.LOGGER.debug("Model {} of {}", pn, pack.name, e);
		}
	}

	private static String reason(Throwable error) {
		Throwable cause = error;
		while (cause.getCause() != null && cause.getCause() != cause) {
			cause = cause.getCause();
		}
		return cause.getClass().getSimpleName() + (cause.getMessage() == null ? "" : ": " + cause.getMessage());
	}

	/**
	 * A model has failed while it was drawn or measured. Every look with it is given up until the next start, and maids
	 * who have it get the default look. What is saved about them does not change.
	 */
	public void modelFailed(ModelMultiBase model, Throwable error) {
		failedModels.add(model);
		for (TextureBox box : textures) {
			if (box.isBroken() || !box.uses(model) || box.uses(getDefaultModel())) {
				continue;
			}
			if (box.pack != null) {
				box.pack.problem("Model " + box.modelName + " failed: " + reason(error));
			}
			ModelMultiBase[] other = anotherModel(box.modelName);
			if (other != null) {
				LittleMaidReengaged.LOGGER.warn("The look {} takes its model from another pack", box.textureName, error);
				box.models = other;
				continue;
			}
			box.setBroken();
			LittleMaidReengaged.LOGGER.error("The look {} has failed and is not used any more", box.textureName, error);
		}
	}

	/** Asks a model for a size. Pack models may fail here too. */
	public static float measure(ModelMultiBase model, IModelCaps caps, Measure what) {
		try {
			return what.of(model, caps);
		} catch (RuntimeException | LinkageError e) {
			instance.modelFailed(model, e);
			return what.of(instance.getDefaultModel(), caps);
		}
	}

	/** One with the same name that has not failed. */
	private ModelMultiBase[] anotherModel(String name) {
		for (Map<String, ModelMultiBase[]> models : packModels.values()) {
			ModelMultiBase[] model = find(models, name);
			if (model != null && !failedModels.contains(model[0]) && !failedModels.contains(model[1]) && !failedModels.contains(model[2])) {
				return model;
			}
		}
		return null;
	}

	/** The model that is always there. */
	public ModelMultiBase getDefaultModel() {
		return modelMap.get(defaultModelName)[0];
	}

	public interface Measure {
		float of(ModelMultiBase model, IModelCaps caps);
	}

	private boolean addTextureName(PackFile pack, String entry) {
		String small = PackFile.small(entry);
		for (String folder : PackFile.PICTURE_FOLDERS) {
			int i = entry.lastIndexOf('/');
			if (!small.startsWith(folder) || i < folder.length()) {
				continue;
			}
			// Worlds remember this name, so it keeps its capitals.
			String pn = entry.substring(folder.length(), i).replace('/', '.');
			int lindex = getIndex(small.substring(i));
			if (lindex < 0) {
				return false;
			}
			if (lindex == tx_oldarmor1) {
				lindex = tx_armor1;
			}
			if (lindex == tx_oldarmor2) {
				lindex = tx_armor2;
			}
			if (lindex == tx_oldwild) {
				lindex = tx_wild + 12;
			}
			TextureBox lts = getTextureBox(pn);
			if (lts == null) {
				lts = new TextureBox(pn, new String[] {"littleMaidMob", "/" + folder, ""});
				lts.pack = pack;
				textures.add(lts);
			}
			lts.addTexture(lindex, PackLibrary.location(entry));
			return true;
		}
		return false;
	}

	protected int getIndex(String name) {
		// 名前からインデックスを取り出す
		for (int i = 0; i < defNames.length; i++) {
			if (name.endsWith(defNames[i])) {
				return i;
			}
		}

		Pattern p = Pattern.compile("_([0-9a-f]{1,3})\\.png$");
		Matcher m = p.matcher(name);
		if (m.find()) {
			return Integer.decode("0x" + m.group(1));
		}

		return -1;
	}

	public TextureBox getNextPackege(TextureBox pNowBox, int pColor) {
		// 次のテクスチャパッケージの名前を返す
		boolean f = false;
		TextureBox lreturn = null;
		for (TextureBox ltb : getTextureList()) {
			if (ltb.hasColor(pColor) && !ltb.isBroken()) {
				if (f) {
					return ltb;
				}
				if (lreturn == null) {
					lreturn = ltb;
				}
			}
			if (ltb == pNowBox) {
				f = true;
			}
		}
		return lreturn == null ? null : lreturn;
	}

	public TextureBox getPrevPackege(TextureBox pNowBox, int pColor) {
		// 前のテクスチャパッケージの名前を返す
		TextureBox lreturn = null;
		for (TextureBox ltb : getTextureList()) {
			if (ltb == pNowBox) {
				if (lreturn != null) {
					break;
				}
			}
			if (ltb.hasColor(pColor) && !ltb.isBroken()) {
				lreturn = ltb;
			}
		}
		return lreturn == null ? null : lreturn;
	}

	/**
	 * ローカルで読み込まれているテクスチャパックの数。
	 */
	public int getTextureCount() {
		return getTextureList().size();
	}

	public TextureBox getNextArmorPackege(TextureBox pNowBox) {
		// 次のテクスチャパッケージの名前を返す
		boolean f = false;
		TextureBox lreturn = null;
		for (TextureBox ltb : getTextureList()) {
			if (ltb.hasArmor() && !ltb.isBroken()) {
				if (f) {
					return ltb;
				}
				if (lreturn == null) {
					lreturn = ltb;
				}
			}
			if (ltb == pNowBox) {
				f = true;
			}
		}
		return lreturn;
	}

	public TextureBox getPrevArmorPackege(TextureBox pNowBox) {
		// 前のテクスチャパッケージの名前を返す
		TextureBox lreturn = null;
		for (TextureBox ltb : getTextureList()) {
			if (ltb == pNowBox) {
				if (lreturn != null) {
					break;
				}
			}
			if (ltb.hasArmor() && !ltb.isBroken()) {
				lreturn = ltb;
			}
		}
		return lreturn;
	}

	public String getRandomTextureString(Random pRand) {
		return getRandomTexture(pRand).textureName;
	}

	public TextureBoxServer getRandomTexture(Random pRand) {
		if (textureServer.isEmpty()) {
			return null;
		}
		// 野生色があるものをリストアップ
		List<TextureBoxServer> llist = new ArrayList<TextureBoxServer>();
		for (TextureBoxServer lbox : textureServer) {
			if (lbox.getWildColorBits() > 0 && !lbox.isBroken()) {
				llist.add(lbox);
			}
		}
		return llist.get(pRand.nextInt(llist.size()));
	}

	/**
	 * テクスチャパック名に対応するインデックスを返す。
	 * 基本サーバー用。
	 * @param pEntity
	 * @param pPackName
	 * @return
	 */
	public int getIndexTextureBoxServer(IModelEntity pEntity, String pPackName) {
		for (int li = 0; li < textureServer.size(); li++) {
			if (textureServer.get(li).textureName.equals(pPackName)) {
				return li;
			}
		}
		// 見当たらなかったのでEntityに対応するデフォルトを返す
//		int li = textureServerIndex.get(getDefaultTexture(pEntity));
		TextureBox lbox = getDefaultTexture(pEntity);
		if (lbox != null) {
			pPackName = lbox.textureName;
			for (int li = 0; li < textureServer.size(); li++) {
				if (textureServer.get(li).textureName.equals(pPackName)) {
					return li;
				}
			}
		}
		return 0;
	}

	/**
	 * 指定されたテクスチャパックのサーバー側の管理番号を返す。
	 * @param pBox
	 * @return
	 */
	public int getIndexTextureBoxServerIndex(TextureBox pBox) {
		return textureServerIndex.get(pBox);
	}

	/**
	 * Entityに対応するデフォルトのテクスチャを設定する。
	 */
	public void setDefaultTexture(IModelEntity pEntity, TextureBox pBox) {
		setDefaultTexture(pEntity.getClass(), pBox);
	}
	public void setDefaultTexture(Class pEntityClass, TextureBox pBox) {
		defaultTextures.put(pEntityClass, pBox);
		LittleMaidReengaged.Debug("appendDefaultTexture:%s(%s)",
				pEntityClass.getSimpleName(), pBox == null ? "NULL" : pBox.textureName);
	}

	/**
	 * Entityに対応するデフォルトモデルを返す。
	 */
	public TextureBox getDefaultTexture(IModelEntity pEntity) {
		return getDefaultTexture(pEntity.getClass());
	}
	public TextureBox getDefaultTexture(Class pEntityClass) {
		if (defaultTextures.containsKey(pEntityClass)) {
			return defaultTextures.get(pEntityClass);
		}
		Class lsuper = pEntityClass.getSuperclass();
		if (lsuper != null) {
			TextureBox lbox = getDefaultTexture(lsuper);
			if (lbox != null) {
				setDefaultTexture(pEntityClass, lbox);
			}
			return lbox;
		}
		return null;
	}



	/*
	 * サーバークライアント間でのテクスチャ管理関数群
	 */

}
