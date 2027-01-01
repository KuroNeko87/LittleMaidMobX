package net.blacklab.lmr.registry;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import net.blacklab.lmr.LittleMaidReengaged;
import net.blacklab.lmr.api.MaidAction;
import net.blacklab.lmr.api.MaidTarget;
import net.blacklab.lmr.api.job.MaidJob;
import net.blacklab.lmr.entity.EntityLittleMaid;
import net.blacklab.lmr.util.IFF;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

/** What other mods have registered. They use {@link net.blacklab.lmr.api.LittleMaidApi}. */
public final class Addons {

	private static final List<MaidJob> jobs = new ArrayList<>();
	private static final Map<ResourceLocation, MaidAction> actions = new HashMap<>();
	private static final Map<ResourceLocation, Integer> targets = new HashMap<>();
	private static boolean closed;

	private Addons() {}

	private static void check(ResourceLocation name) {
		if (closed) {
			throw new IllegalStateException(name + " comes too late. Register in preInit or init");
		}
		if (name.getNamespace().equals("minecraft")) {
			throw new IllegalArgumentException(name + " needs the ID of its mod");
		}
	}

	public static void addJob(MaidJob job) {
		check(job.getName());
		for (MaidJob other : jobs) {
			if (other.getName().equals(job.getName())) {
				throw new IllegalArgumentException("Job " + job.getName() + " exists already");
			}
		}
		jobs.add(job);
	}

	public static void addAction(ResourceLocation name, MaidAction action) {
		check(name);
		if (actions.putIfAbsent(name, action) != null) {
			throw new IllegalArgumentException("Action " + name + " exists already");
		}
	}

	public static void setDefaultTarget(ResourceLocation creature, MaidTarget target) {
		if (closed) {
			throw new IllegalStateException(creature + " comes too late. Register in preInit or init");
		}
		targets.put(creature, target == MaidTarget.ATTACK ? IFF.iff_Enemy : target == MaidTarget.NEVER ? IFF.iff_Friendry : IFF.iff_Unknown);
	}

	/** Before the first maid exists. Sorted, because server and client count the jobs by their place. */
	public static void close() {
		closed = true;
		jobs.sort(Comparator.comparing(job -> job.getName().toString()));
		for (MaidJob job : jobs) {
			LittleMaidReengaged.LOGGER.info("Job {} from another mod", job.getName());
		}
	}

	public static List<MaidJob> jobs() {
		return Collections.unmodifiableList(jobs);
	}

	/** Null if no mod has said anything. */
	public static Integer defaultTarget(ResourceLocation creature) {
		return targets.get(creature);
	}

	/** An action that fails must not stop the server. */
	public static void run(EntityLittleMaid maid, EntityPlayer owner, String name) {
		MaidAction action = actions.get(new ResourceLocation(name));
		if (action == null || !maid.isEntityAlive()) {
			return;
		}
		try {
			action.run(maid, owner);
		} catch (RuntimeException | LinkageError e) {
			LittleMaidReengaged.LOGGER.error("Action {} of another mod failed", name, e);
		}
	}
}
