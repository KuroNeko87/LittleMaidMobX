package net.blacklab.lmr.util;

import java.io.File;

import net.minecraftforge.fml.relauncher.FMLInjectionData;

/** Folders of the game. Packs are found by {@link net.blacklab.lmr.pack.PackLibrary}. */
public class FileList {

	public static final File dirMinecraft = (File) FMLInjectionData.data()[6];
	public static final File dirMods = new File(dirMinecraft, "mods");
	public static final File dirModsVersion = new File(dirMods, (String) FMLInjectionData.data()[4]);
}
