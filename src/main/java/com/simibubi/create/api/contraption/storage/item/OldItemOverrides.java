package com.simibubi.create.api.contraption.storage.item;

import com.simibubi.create.impl.contraption.storage.MethodOverrides;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.transfer.item.ItemResource;

record OldItemOverrides(boolean size, boolean contents, boolean capacity, boolean valid, boolean set, boolean insert, boolean extract,
	boolean hidden) {
	private static final ClassValue<OldItemOverrides> CACHE = new ClassValue<>() {
		@Override
		protected OldItemOverrides computeValue(Class<?> type) {
			try {
				return compare(type);
			} catch (LinkageError e) {
				return new OldItemOverrides(true, true, true, true, true, true, true, false);
			}
		}

		private OldItemOverrides compare(Class<?> type) {
			MethodOverrides methods = new MethodOverrides(type, MountedItemStorage.class, ItemResource.class);
			Class<?>[] slot = MethodOverrides.parameters(int.class);
			Class<?>[] slotAndStack = MethodOverrides.parameters(int.class, ItemStack.class);
			boolean contents = methods.usesOld("getStackInSlot", slot, "getResource", int.class);
			if (contents != methods.usesOld("getStackInSlot", slot, "getAmountAsLong", int.class))
				throw new IllegalStateException(type.getName() + " has to override both getResource and getAmountAsLong");
			boolean insert = methods.usesOldTransfer("insertItem",
				MethodOverrides.parameters(int.class, ItemStack.class, boolean.class), "insert");
			boolean extract = methods.usesOldTransfer("extractItem",
				MethodOverrides.parameters(int.class, int.class, boolean.class), "extract");
			return new OldItemOverrides(methods.usesOld("getSlots", MethodOverrides.parameters(), "size"), contents,
				methods.usesOld("getSlotLimit", slot, "getCapacityAsLong", int.class, ItemResource.class),
				methods.usesOld("isItemValid", slotAndStack, "isValid", int.class, ItemResource.class),
				methods.usesOld("setStackInSlot", slotAndStack, "set", int.class, ItemResource.class, int.class),
				insert, extract,
				contents && methods.nativeOutside(WrapperMountedItemStorage.class, "getResource", int.class)
					|| insert && methods.nativeTransferOutside(WrapperMountedItemStorage.class, "insert")
					|| extract && methods.nativeTransferOutside(WrapperMountedItemStorage.class, "extract"));
		}
	};

	static OldItemOverrides of(MountedItemStorage storage) {
		return CACHE.get(storage.getClass());
	}
}
