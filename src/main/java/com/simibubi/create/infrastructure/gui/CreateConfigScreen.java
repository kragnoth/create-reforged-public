package com.simibubi.create.infrastructure.gui;

import java.util.Arrays;
import java.util.stream.Collectors;

import org.apache.commons.lang3.StringUtils;
import org.jspecify.annotations.Nullable;

import com.electronwill.nightconfig.core.UnmodifiableConfig;
import com.simibubi.create.Create;

import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;

public class CreateConfigScreen extends ConfigurationScreen.ConfigurationSectionScreen {

	private CreateConfigScreen(Screen parent, ModConfig.Type type, ModConfig config, Component title) {
		super(parent, type, config, title);
	}

	private CreateConfigScreen(CreateConfigScreen parent, String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
		super(parent.context, parent, specs.valueMap(), key, values.entrySet(),
			Component.translatable(parent.getTranslationKey(key)));
	}

	public static Screen create(Screen parent) {
		return create(ModList.get()
			.getModContainerById(Create.ID)
			.orElseThrow(), parent);
	}

	public static Screen create(ModContainer container, Screen parent) {
		return new ConfigurationScreen(container, parent, CreateConfigScreen::new);
	}

	@Override
	protected String getTranslationKey(String key) {
		String translationKey = super.getTranslationKey(key);
		return I18n.exists(translationKey) ? translationKey : toHumanReadable(key);
	}

	private static String toHumanReadable(String key) {
		return Arrays.stream(StringUtils.splitByCharacterTypeCamelCase(key.replace('_', ' ')))
			.filter(StringUtils::isNotBlank)
			.map(StringUtils::capitalize)
			.collect(Collectors.joining(" "));
	}

	@Override
	protected @Nullable Element createSection(String key, UnmodifiableConfig specs, UnmodifiableConfig values) {
		Element element = super.createSection(key, specs, values);
		if (element == null)
			return null;
		Button button = Button.builder(element.widget()
			.getMessage(), b -> minecraft.setScreen(sectionCache.computeIfAbsent(key,
				k -> new CreateConfigScreen(this, key, specs, values).rebuild())))
			.tooltip(Tooltip.create(getTooltipComponent(key, null)))
			.width(Button.DEFAULT_WIDTH)
			.build();
		return new Element(element.name(), element.tooltip(), button, false);
	}
}
