package com.simibubi.create.compat.sophisticatedcore;

import java.lang.reflect.Method;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.storage.item.MountedItemStorage;
import com.simibubi.create.impl.contraption.storage.MethodOverrides;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public final class SophisticatedCoreCompat {
	private static final String STORAGE = "net.p3pp3rf1y.sophisticatedcore.compat.create.MountedStorageBase";

	private static final ClassValue<Optional<Method>> HANDLER = new ClassValue<>() {
		@Override
		protected Optional<Method> computeValue(Class<?> type) {
			Class<?> storage = type;
			while (storage != null && !STORAGE.equals(storage.getName()))
				storage = storage.getSuperclass();
			if (storage == null || MethodOverrides.owner(type, "insertItem", int.class, ItemStack.class, boolean.class) != storage
				|| MethodOverrides.owner(type, "extractItem", int.class, int.class, boolean.class) != storage)
				return Optional.empty();
			try {
				Method method = storage.getDeclaredMethod("getExternalItemHandler");
				if (!ResourceHandler.class.isAssignableFrom(method.getReturnType()))
					return Optional.empty();
				method.setAccessible(true);
				return Optional.of(method);
			} catch (ReflectiveOperationException | RuntimeException e) {
				Create.LOGGER.warn("Could not reach the item handler of {}", type.getName(), e);
				return Optional.empty();
			}
		}
	};

	private SophisticatedCoreCompat() {}

	@SuppressWarnings("unchecked")
	public static @Nullable ResourceHandler<ItemResource> handlerOf(MountedItemStorage storage) {
		Method method = HANDLER.get(storage.getClass())
			.orElse(null);
		if (method == null)
			return null;
		try {
			return (ResourceHandler<ItemResource>) method.invoke(storage);
		} catch (ReflectiveOperationException e) {
			throw new IllegalStateException("Could not get the item handler of " + storage.getClass()
				.getName(), e);
		}
	}
}
