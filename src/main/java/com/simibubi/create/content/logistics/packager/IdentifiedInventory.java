package com.simibubi.create.content.logistics.packager;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.packager.InventoryIdentifier;

import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public record IdentifiedInventory(@Nullable InventoryIdentifier identifier, ResourceHandler<ItemResource> handler) {
}
