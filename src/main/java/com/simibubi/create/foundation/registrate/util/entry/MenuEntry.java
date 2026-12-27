package com.simibubi.create.foundation.registrate.util.entry;

import net.minecraft.resources.ResourceKey;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

public class MenuEntry<T extends AbstractContainerMenu> extends RegistryEntry<MenuType<?>, MenuType<T>> {

	public MenuEntry(ResourceKey<MenuType<?>> key) {
		super(key);
	}

}
