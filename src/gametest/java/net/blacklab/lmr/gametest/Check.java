package net.blacklab.lmr.gametest;

import java.util.Objects;

/** What a test may ask for. */
public final class Check {

	private Check() {}

	public static void that(boolean condition, String otherwise) {
		if (!condition) {
			throw new AssertionError(otherwise);
		}
	}

	public static void same(Object expected, Object found, String what) {
		if (!Objects.equals(expected, found)) {
			throw new AssertionError(what + ": expected " + expected + ", found " + found);
		}
	}
}
