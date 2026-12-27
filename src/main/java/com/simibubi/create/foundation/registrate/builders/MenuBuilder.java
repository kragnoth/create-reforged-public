package com.simibubi.create.foundation.registrate.builders;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.foundation.registrate.AbstractRegistrate;
import com.simibubi.create.foundation.registrate.RegistrateClient;
import com.simibubi.create.foundation.registrate.util.entry.MenuEntry;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;

public class MenuBuilder<T extends AbstractContainerMenu, SC extends Screen & MenuAccess<T>, P>
	extends AbstractBuilder<MenuType<?>, MenuType<T>, P, MenuBuilder<T, SC, P>> {

	public interface ForgeMenuFactory<T extends AbstractContainerMenu> {
		T create(MenuType<T> type, int windowId, Inventory inventory, @Nullable RegistryFriendlyByteBuf buffer);
	}

	public interface ScreenFactory<T extends AbstractContainerMenu, SC extends Screen & MenuAccess<T>> {
		SC create(T menu, Inventory inventory, Component title);
	}

	private final ForgeMenuFactory<T> factory;
	private final Supplier<ScreenFactory<T, SC>> screenFactory;

	public MenuBuilder(AbstractRegistrate<?> owner, P parent, String name, ForgeMenuFactory<T> factory,
		Supplier<ScreenFactory<T, SC>> screenFactory) {
		super(owner, parent, name, Registries.MENU);
		this.factory = factory;
		this.screenFactory = screenFactory;
	}

	@Override
	protected MenuType<T> createEntry(ResourceKey<MenuType<?>> key) {
		MenuEntry<T> entry = createEntryWrapper(key);
		return IMenuTypeExtension
			.create((windowId, inventory, buffer) -> factory.create(entry.get(), windowId, inventory, buffer));
	}

	@Override
	protected MenuEntry<T> createEntryWrapper(ResourceKey<MenuType<?>> key) {
		return new MenuEntry<>(key);
	}

	@Override
	public MenuEntry<T> register() {
		MenuEntry<T> entry = (MenuEntry<T>) super.register();
		if (FMLEnvironment.getDist()
			.isClient())
			RegistrateClient.registerScreen(getOwner(), entry, screenFactory);
		return entry;
	}

}
