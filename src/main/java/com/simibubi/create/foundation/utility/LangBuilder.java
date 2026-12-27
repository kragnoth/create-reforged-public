package com.simibubi.create.foundation.utility;

import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.entity.player.Player;

public class LangBuilder {

	private final String namespace;
	private @Nullable MutableComponent component;

	public LangBuilder(String namespace) {
		this.namespace = namespace;
	}

	public LangBuilder space() {
		return text(" ");
	}

	public LangBuilder newLine() {
		return text("\n");
	}

	public LangBuilder translate(String langKey, Object... args) {
		return add(Component.translatable(namespace + "." + langKey, resolveBuilders(args)));
	}

	public static Object[] resolveBuilders(Object[] args) {
		for (int i = 0; i < args.length; i++)
			if (args[i] instanceof LangBuilder builder)
				args[i] = builder.component();
		return args;
	}

	public LangBuilder text(String literalText) {
		return add(Component.literal(literalText));
	}

	public LangBuilder text(ChatFormatting format, String literalText) {
		return add(Component.literal(literalText)
			.withStyle(format));
	}

	public LangBuilder text(int color, String literalText) {
		return add(Component.literal(literalText)
			.withColor(color));
	}

	public LangBuilder add(LangBuilder otherBuilder) {
		return add(otherBuilder.component());
	}

	public LangBuilder number(double d) {
		return text(formatNumber(d));
	}

	public LangBuilder add(Component customComponent) {
		MutableComponent copy = customComponent.copy();
		if (component == null)
			component = copy;
		else
			component.append(copy);
		return this;
	}

	public LangBuilder style(ChatFormatting... styles) {
		assertComponent();
		component = component.withStyle(styles);
		return this;
	}

	public LangBuilder color(int color) {
		assertComponent();
		component = component.withColor(color);
		return this;
	}

	public MutableComponent component() {
		assertComponent();
		return component;
	}

	public String string() {
		return component().getString();
	}

	public void sendStatus(Player player) {
		player.sendOverlayMessage(component());
	}

	public void sendChat(Player player) {
		player.sendSystemMessage(component());
	}

	public void forGoggles(List<? super MutableComponent> tooltip) {
		forGoggles(tooltip, 0);
	}

	public void forGoggles(List<? super MutableComponent> tooltip, int indents) {
		tooltip.add(Component.literal(" ".repeat(4 + indents))
			.append(component()));
	}

	public void addTo(List<? super MutableComponent> tooltip) {
		tooltip.add(component());
	}

	private void assertComponent() {
		if (component == null)
			throw new IllegalStateException("No components were added to builder");
	}

	public static String formatNumber(double d) {
		NumberFormat format = NumberFormat.getInstance(Locale.getDefault());
		format.setMaximumFractionDigits(2);
		format.setMinimumFractionDigits(0);
		format.setGroupingUsed(true);
		return format.format(d);
	}

}
