package net.blacklab.lmr.util.manager;

import java.lang.reflect.Modifier;
import java.util.Collections;
import java.util.List;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.pack.PackFile;
import net.blacklab.lmr.pack.PackLibrary;

/** Finds classes by a part of their name: in this mod, in other mods, and in packs the player has allowed. */
public abstract class ManagerBase {

	protected abstract String getPreFix();
	/**
	 * 追加処理の本体
	 */
	protected abstract boolean append(Class pclass);


	protected void load() {
		for (PackFile pack : PackLibrary.packs()) {
			List<String> classes = pack.classes(Collections.singletonList(getPreFix()));
			if (classes.isEmpty()) {
				continue;
			}
			if (!PackLibrary.mayRun(pack)) {
				LittleMaidReengaged.LOGGER.warn("{} adds {}, but it may not run. Allow it in the list of packs, or on a server in config/littlemaidmobx/pack-trust.json",
						pack.name, getPreFix());
				continue;
			}
			for (String entry : classes) {
				try {
					Class<?> type = pack.loadClass(entry);
					if (!Modifier.isAbstract(type.getModifiers())) {
						append(type);
					}
				} catch (Exception | LinkageError e) {
					pack.problem(entry + " cannot be used: " + e);
				}
			}
		}
	}

}
