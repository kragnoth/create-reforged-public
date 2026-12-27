package com.simibubi.create.foundation.utility;

@Deprecated
public class Lang {
	public static String asId(String name) {
		return net.createmod.catnip.api.lang.Lang.asId(name);
	}

	public static String nonPluralId(String name) {
		return net.createmod.catnip.api.lang.Lang.nonPluralId(name);
	}

	public static LangBuilder builder(String namespace) {
		return new LangBuilder(namespace);
	}
}
