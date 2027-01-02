package net.blacklab.lmr.entity;

import java.util.Map;
import java.util.WeakHashMap;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.nbt.NBTTagCompound;

/** When a maid last had her employer near her, and whether she still has to welcome him back. */
public class WelcomeBack {

	/** So near, he is at home, also if she does not see him. */
	static final double HOME = 32D;
	/** So near, and in sight, she welcomes him. */
	static final double GREETING = 10D;
	/** Ticks between two maids, so that they do not all speak at once. */
	private static final int PAUSE = 30;
	private static final Map<EntityPlayer, Long> NEXT = new WeakHashMap<>();

	private static final String TIME = "lastNear";
	private static final String CLOCK = "lastNearClock";
	private static final String DUE = "welcome";

	/** Time of the world, which does not stop where nobody is. Below zero: she has never had him near. */
	private long time = -1L;
	/** Time outside of the game. A world for one player stops with him. */
	private long clock;
	private boolean due;

	/** He is near. */
	public void near(long now, long clockNow, int minutes) {
		if (time >= 0L && (now - time >= minutes * 1200L || clockNow - clock >= minutes * 60000L)) {
			due = true;
		}
		time = now;
		clock = clockNow;
	}

	public boolean isDue() {
		return due;
	}

	public void done() {
		due = false;
	}

	/** For a new employer. */
	public void reset() {
		time = -1L;
		due = false;
	}

	/** One after another: true for the maid whose turn it is. */
	static boolean isTurn(EntityPlayer player, long now) {
		Long next = NEXT.get(player);
		if (next != null && now < next && next - now <= PAUSE) {
			return false;
		}
		NEXT.put(player, now + PAUSE);
		return true;
	}

	public void write(NBTTagCompound tag) {
		if (time >= 0L) {
			tag.setLong(TIME, time);
			tag.setLong(CLOCK, clock);
		}
		if (due) {
			tag.setBoolean(DUE, true);
		}
	}

	public void read(NBTTagCompound tag) {
		time = tag.hasKey(TIME, 99) ? tag.getLong(TIME) : -1L;
		clock = tag.getLong(CLOCK);
		due = tag.getBoolean(DUE);
	}
}
