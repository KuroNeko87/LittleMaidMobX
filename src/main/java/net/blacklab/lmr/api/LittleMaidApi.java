package net.blacklab.lmr.api;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

import net.blacklab.lmr.api.job.MaidJob;
import net.blacklab.lmr.registry.Addons;
import net.blacklab.lmr.registry.MaidRecord;
import net.blacklab.lmr.registry.MaidRegistry;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * For other mods. What is in the package {@code api} stays as it is in later versions of LittleMaidMobX; everything else may change.
 * <p>
 * Register everything in {@code preInit} or {@code init}, on both sides. Names have the ID of your mod in front, such as
 * {@code mymod:beekeeper}. Events are in {@link net.blacklab.lmr.api.event.EventLMRE}.
 */
public final class LittleMaidApi {

	/** Rises when something is added. */
	public static final int VERSION = 1;

	private LittleMaidApi() {}

	/**
	 * A new job. She gets it when she holds one of its tools, unless the tool belongs to one of the jobs of LittleMaidMobX.
	 * Her save has its name. If your mod is removed, she keeps the name, follows her owner, and has the job again when the mod is back.
	 */
	public static void registerJob(MaidJob job) {
		Addons.addJob(job);
	}

	/**
	 * Whether maids attack this kind of creature, as long as their owner has not decided otherwise.
	 * Without this, monsters are attacked, and all others only if they attack first.
	 */
	public static void setDefaultTarget(ResourceLocation creature, MaidTarget target) {
		Addons.setDefaultTarget(creature, target);
	}

	/**
	 * Something a player can tell one of his maids, for example with a button, see
	 * {@link net.blacklab.lmr.api.client.LittleMaidClientApi}. It runs on the server, and only if she is his maid, alive, and near him.
	 */
	public static void registerAction(ResourceLocation name, MaidAction action) {
		Addons.addAction(name, action);
	}

	/** All maids of a player, also those who are far away. On the server only. */
	public static Collection<MaidInfo> maidsOf(World world, UUID owner) {
		if (world.isRemote) {
			throw new IllegalStateException("Only the server knows all maids");
		}
		List<MaidInfo> maids = new ArrayList<>();
		for (MaidRecord record : MaidRegistry.of(world).all()) {
			if (owner.equals(record.owner)) {
				maids.add(new MaidInfo(record));
			}
		}
		return maids;
	}

	public static Collection<MaidInfo> maidsOf(EntityPlayer owner) {
		return maidsOf(owner.world, owner.getUniqueID());
	}
}
