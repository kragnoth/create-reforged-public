package com.simibubi.create.foundation.utility;

import java.util.ArrayList;
import java.util.List;

import com.simibubi.create.Create;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class CreateLang {

	public static LangBuilder builder() {
		return new LangBuilder(Create.ID);
	}

	public static LangBuilder translate(String langKey, Object... args) {
		return builder().translate(langKey, args);
	}

	public static MutableComponent translateDirect(String key, Object... args) {
		return Component.translatable(Create.ID + "." + key, LangBuilder.resolveBuilders(args));
	}

	public static List<Component> translatedOptions(String prefix, String... keys) {
		List<Component> result = new ArrayList<>(keys.length);
		for (String key : keys)
			result.add(translateDirect(prefix + "." + key));
		return result;
	}

	public static LangBuilder text(String text) {
		return builder().text(text);
	}

	public static LangBuilder number(double d) {
		return builder().number(d);
	}

}
