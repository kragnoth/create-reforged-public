package com.simibubi.create.impl.contraption.storage;

import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public final class MethodOverrides {
	private final Class<?> type;
	private final Class<?> base;
	private final Class<?> resource;

	public MethodOverrides(Class<?> type, Class<?> base, Class<?> resource) {
		this.type = type;
		this.base = base;
		this.resource = resource;
	}

	public boolean usesOld(String oldName, Class<?>[] oldParameters, String nativeName, Class<?>... nativeParameters) {
		Class<?> oldOwner = owner(type, oldName, oldParameters);
		Class<?> nativeOwner = owner(type, nativeName, nativeParameters);
		boolean oldOverridden = base.isAssignableFrom(oldOwner) && oldOwner != base;
		boolean nativeOverridden = nativeOwner != base;
		if (!oldOverridden && !nativeOverridden)
			throw new IllegalStateException(type.getName() + " has to override " + nativeName + " (" + resource.getSimpleName()
				+ " version) or the older " + oldName + " of " + base.getSimpleName());
		return oldOverridden && (!nativeOverridden || nativeOwner != oldOwner && nativeOwner.isAssignableFrom(oldOwner));
	}

	public boolean usesOldTransfer(String oldName, Class<?>[] oldParameters, String nativeName) {
		return usesOld(oldName, oldParameters, nativeName, int.class, resource, int.class, TransactionContext.class);
	}

	public boolean nativeOutside(Class<?> wrapper, String name, Class<?>... parameters) {
		Class<?> owner = owner(type, name, parameters);
		return owner != base && owner != wrapper;
	}

	public boolean nativeTransferOutside(Class<?> wrapper, String name) {
		return nativeOutside(wrapper, name, int.class, resource, int.class, TransactionContext.class);
	}

	public static Class<?> owner(Class<?> type, String name, Class<?>... parameters) {
		try {
			return type.getMethod(name, parameters)
				.getDeclaringClass();
		} catch (NoSuchMethodException e) {
			throw new IllegalStateException(type.getName() + " has no public method " + name, e);
		}
	}

	public static Class<?>[] parameters(Class<?>... parameters) {
		return parameters;
	}
}
