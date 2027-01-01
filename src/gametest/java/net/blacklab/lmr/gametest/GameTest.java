package net.blacklab.lmr.gametest;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

import net.blacklab.lmr.rules.Preset;

/** One test in the running game. */
final class GameTest {

	/** What goes on after the first tick. */
	interface Going {
		/** @return true when the test has passed. Throws if it has failed */
		boolean done(int tick);

		/** What to say when the time is over. */
		default String state() {
			return "";
		}
	}

	final String id;
	final String text;
	final Preset preset;
	final int seconds;
	private final Function<Pen, Going> start;

	/** What is in the pen is left there when the test is over. */
	boolean stays;
	Pen pen;
	Going going;
	int ticks;
	String failure;
	boolean finished;

	GameTest(Preset preset, String id, String text, int seconds, Function<Pen, Going> start) {
		this.preset = preset;
		this.id = id;
		this.text = text;
		this.seconds = seconds;
		this.start = start;
	}

	void start(Pen pen) {
		this.pen = pen;
		guarded(() -> going = start.apply(pen));
		if (going == null) {
			finished = true;
		}
	}

	void tick() {
		ticks++;
		guarded(() -> {
			if (going.done(ticks)) {
				finished = true;
			} else if (ticks >= seconds * 20) {
				throw new AssertionError("not done after " + seconds + " seconds. " + going.state());
			}
		});
	}

	private void guarded(Runnable part) {
		try {
			part.run();
		} catch (Throwable t) {
			finished = true;
			failure = t instanceof AssertionError ? t.getMessage() : t.toString();
			if (!(t instanceof AssertionError)) {
				GameTests.LOG.error("{} {}", id, text, t);
			}
		}
	}

	// ------------------------------------------------------------------ kinds

	/** Passes as soon as this is so. */
	static Going until(BooleanSupplier condition, Supplier<Object> state) {
		return new Going() {
			@Override
			public boolean done(int tick) {
				return condition.getAsBoolean();
			}

			@Override
			public String state() {
				return String.valueOf(state.get());
			}
		};
	}

	/** Passes if this is so all the time. */
	static Going always(int seconds, BooleanSupplier condition, String otherwise) {
		return tick -> {
			Check.that(condition.getAsBoolean(), otherwise + ", after " + tick / 20 + " seconds");
			return tick >= seconds * 20;
		};
	}

	/** Looks once, later. */
	static Going after(int seconds, Runnable check) {
		return tick -> {
			if (tick < seconds * 20) {
				return false;
			}
			check.run();
			return true;
		};
	}
}
