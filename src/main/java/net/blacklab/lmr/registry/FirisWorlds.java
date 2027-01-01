package net.blacklab.lmr.registry;

import net.blacklab.lmr.LittleMaidReengaged;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraft.util.datafix.FixTypes;
import net.minecraft.util.datafix.IFixableData;
import net.minecraftforge.common.util.ModFixs;
import net.minecraftforge.event.RegistryEvent;
import net.minecraftforge.fml.common.FMLCommonHandler;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.registry.EntityEntry;
import net.minecraftforge.fml.common.registry.VillagerRegistry.VillagerProfession;

/** Two kinds of entity in worlds of Firis's Patch that the game would delete, because it does not know their kind or job. */
public class FirisWorlds implements IFixableData {

	private static final String DROPPED_ITEM = LittleMaidReengaged.DOMAIN + ":entityitem_antidamage";
	private static final String MAID_BROKER = LittleMaidReengaged.DOMAIN + ":maid_broker";

	public static void register() {
		FirisWorlds fix = new FirisWorlds();
		ModFixs fixes = FMLCommonHandler.instance().getDataFixer().init(LittleMaidReengaged.DOMAIN, fix.getFixVersion());
		fixes.registerFix(FixTypes.ENTITY, fix);
	}

	@Override
	public int getFixVersion() {
		return 1;
	}

	@Override
	public NBTTagCompound fixTagCompound(NBTTagCompound entity) {
		if (DROPPED_ITEM.equals(entity.getString("id"))) {
			entity.setString("id", "minecraft:item");
			entity.setBoolean("Invulnerable", true);
			entity.setInteger("Lifespan", Integer.MAX_VALUE);
		} else if (MAID_BROKER.equals(entity.getString("ProfessionName"))) {
			// Librarians wear the same. What he sells is saved with him and stays.
			entity.setString("ProfessionName", "minecraft:librarian");
			entity.setInteger("Profession", 1);
		}
		return entity;
	}

	/** They are handled above, so there is nothing to ask the player. */
	@SubscribeEvent
	public void onMissingEntities(RegistryEvent.MissingMappings<EntityEntry> event) {
		ignoreOurs(event);
	}

	@SubscribeEvent
	public void onMissingProfessions(RegistryEvent.MissingMappings<VillagerProfession> event) {
		ignoreOurs(event);
	}

	private static <T extends net.minecraftforge.registries.IForgeRegistryEntry<T>> void ignoreOurs(RegistryEvent.MissingMappings<T> event) {
		for (RegistryEvent.MissingMappings.Mapping<T> missing : event.getAllMappings()) {
			if (missing.key.getNamespace().equals(LittleMaidReengaged.DOMAIN)) {
				missing.ignore();
			}
		}
	}
}
