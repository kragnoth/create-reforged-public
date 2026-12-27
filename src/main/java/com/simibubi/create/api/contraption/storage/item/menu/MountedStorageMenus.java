package com.simibubi.create.api.contraption.storage.item.menu;

import com.simibubi.create.foundation.item.ItemHandlerResourceAdapter;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Container;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ChestMenu;
import net.minecraft.world.inventory.DispenserMenu;
import net.minecraft.world.inventory.MenuConstructor;
import net.minecraft.world.inventory.MenuType;

import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ResourceHandlerSlot;

public class MountedStorageMenus {
	public static final List<MenuType<?>> GENERIC_CHEST_MENUS = List.of(
		MenuType.GENERIC_9x1, MenuType.GENERIC_9x2, MenuType.GENERIC_9x3,
		MenuType.GENERIC_9x4, MenuType.GENERIC_9x5, MenuType.GENERIC_9x6
	);

	@Nullable
	public static MenuProvider createGeneric(Component menuName, IItemHandlerModifiable handler,
											 Predicate<Player> stillValid, Consumer<Player> onClose) {
		int rows = handler.getSlots() / 9;
		if (rows < 1 || rows > 6)
			return null;

		if (handler.getSlots() % 9 != 0)
			return null;

		MenuType<?> type = GENERIC_CHEST_MENUS.get(rows - 1);
		Container wrapper = new StorageInteractionWrapper(handler, stillValid, onClose);
		MenuConstructor constructor = (id, inv, player) -> withResourceSlots(new ChestMenu(type, id, inv, wrapper, rows), handler);
		return new SimpleMenuProvider(constructor, menuName);
	}

	@Nullable
	public static MenuProvider createGeneric9x9(Component name, IItemHandlerModifiable handler,
												Predicate<Player> stillValid, Consumer<Player> onClose) {
		if (handler.getSlots() != 9)
			return null;

		Container wrapper = new StorageInteractionWrapper(handler, stillValid, onClose);
		MenuConstructor constructor = (id, inv, player) -> withResourceSlots(new DispenserMenu(id, inv, wrapper), handler);
		return new SimpleMenuProvider(constructor, name);
	}

	@SuppressWarnings("unchecked")
	private static <T extends AbstractContainerMenu> T withResourceSlots(T menu, IItemHandlerModifiable handler) {
		ResourceHandler<ItemResource> resources = ItemHandlerResourceAdapter.of(handler);
		if (!(resources instanceof IndexModifier<?>))
			return menu;
		IndexModifier<ItemResource> modifier = (IndexModifier<ItemResource>) resources;
		for (int i = 0; i < resources.size(); i++) {
			Slot slot = menu.slots.get(i);
			ResourceHandlerSlot replacement = new ResourceHandlerSlot(resources, modifier, i, slot.x, slot.y);
			replacement.index = slot.index;
			menu.slots.set(i, replacement);
		}
		return menu;
	}
}
