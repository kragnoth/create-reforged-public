package com.simibubi.create.content.trains.station;

import com.simibubi.create.Create;

import com.simibubi.create.foundation.item.SmartInventory;
import net.neoforged.neoforge.items.ItemStackHandler;

public class GlobalPackagePort {
	public String address = "";
	public ItemStackHandler offlineBuffer = new ItemStackHandler(18);
	public boolean primed = false;
	private boolean restoring = false;

	public void restoreOfflineBuffer(SmartInventory inventory) {
		if (!primed) return;

		restoring = true;

		for (int slot = 0; slot < offlineBuffer.getSlots(); slot++) {
			inventory.setStackInSlot(slot, offlineBuffer.getStackInSlot(slot));
		}

		restoring = false;
		primed = false;
	}

	public void saveOfflineBuffer(SmartInventory inventory) {
		if (restoring) return;

		for (int slot = 0; slot < inventory.getSlots(); slot++) {
			offlineBuffer.setStackInSlot(slot, inventory.getStackInSlot(slot));
		}

		Create.RAILWAYS.markTracksDirty();
	}
}
