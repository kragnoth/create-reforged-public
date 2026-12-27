package com.simibubi.create.foundation.blockEntity.behaviour.inventory;

import java.util.concurrent.atomic.AtomicInteger;

public interface VersionedInventory {

	AtomicInteger ID_GENERATOR = new AtomicInteger();

	int getId();

	int getVersion();

	default boolean canExtractFromEverySlot() {
		return false;
	}

}
