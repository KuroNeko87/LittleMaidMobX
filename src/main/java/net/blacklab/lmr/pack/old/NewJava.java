package net.blacklab.lmr.pack.old;

import java.lang.invoke.CallSite;
import java.lang.invoke.ConstantCallSite;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * For packs made with a newer Java than that of the game. Since Java 9, a class asks the system to join texts for it, which
 * Java 8 does not know. Such a call comes here instead.
 */
public final class NewJava {

	/** In the pattern of a text: the next value, and the next constant. */
	private static final char VALUE = '\u0001';
	private static final char CONSTANT = '\u0002';

	private NewJava() {}

	/** As StringConcatFactory of Java 9, with the same names. */
	public static CallSite makeConcatWithConstants(MethodHandles.Lookup lookup, String name, MethodType type, String pattern, Object... constants)
			throws ReflectiveOperationException {
		MethodHandle join = MethodHandles.lookup().findStatic(NewJava.class, "join", MethodType.methodType(String.class, String.class, Object[].class, Object[].class));
		return new ConstantCallSite(MethodHandles.insertArguments(join, 0, pattern, constants)
				.asCollector(Object[].class, type.parameterCount()).asType(type));
	}

	public static CallSite makeConcat(MethodHandles.Lookup lookup, String name, MethodType type) throws ReflectiveOperationException {
		StringBuilder pattern = new StringBuilder();
		for (int i = 0; i < type.parameterCount(); i++) {
			pattern.append(VALUE);
		}
		return makeConcatWithConstants(lookup, name, type, pattern.toString());
	}

	static String join(String pattern, Object[] constants, Object[] values) {
		StringBuilder text = new StringBuilder();
		int constant = 0;
		int value = 0;
		for (char sign : pattern.toCharArray()) {
			if (sign == VALUE) {
				text.append(values[value++]);
			} else if (sign == CONSTANT) {
				text.append(constants[constant++]);
			} else {
				text.append(sign);
			}
		}
		return text.toString();
	}
}
