package net.blacklab.lmr.util;

import java.util.Locale;

/** What the player typed in a search box: several words, in any order, in any part of any text. */
public final class SearchText {

	private final String[] words;

	public SearchText(String typed) {
		String text = simple(typed).trim();
		words = text.isEmpty() ? new String[0] : text.split("\\s+");
	}

	public boolean matches(String... texts) {
		StringBuilder all = new StringBuilder();
		for (String text : texts) {
			if (text != null) {
				all.append(simple(text)).append('\n');
			}
		}
		for (String word : words) {
			if (all.indexOf(word) < 0) {
				return false;
			}
		}
		return true;
	}

	/** Names use _ where people type a space. The wide space is that of a Japanese keyboard. */
	private static String simple(String text) {
		return text.toLowerCase(Locale.ROOT).replace('_', ' ').replace('\u3000', ' ');
	}
}
