package com.simibubi.create.foundation.registrate;

import java.util.function.Function;
import java.util.function.Supplier;

import com.simibubi.create.foundation.registrate.builders.MenuBuilder.ScreenFactory;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

public class RegistrateClient {

	public static <T extends Entity> void registerEntityRenderer(AbstractRegistrate<?> owner,
		Supplier<EntityType<T>> type, Supplier<Function<EntityRendererProvider.Context, EntityRenderer<T, ?>>> renderer) {
		owner.addModListener(bus -> bus.addListener((EntityRenderersEvent.RegisterRenderers event) -> event
			.registerEntityRenderer(type.get(), renderer.get()::apply)));
	}

	public static <T extends AbstractContainerMenu, SC extends Screen & MenuAccess<T>> void registerScreen(
		AbstractRegistrate<?> owner, Supplier<MenuType<T>> type, Supplier<ScreenFactory<T, SC>> screen) {
		owner.addModListener(bus -> bus
			.addListener((RegisterMenuScreensEvent event) -> event.register(type.get(), screen.get()::create)));
	}

}
