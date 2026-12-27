package com.simibubi.create.foundation.ponder;

import org.jspecify.annotations.Nullable;

import com.google.gson.JsonElement;
import com.mojang.serialization.JsonOps;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;

import net.createmod.ponder.api.client.element.MinecartElement.MinecartConstructor;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.ComponentSerialization;
import net.minecraft.util.ProblemReporter;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.vehicle.minecart.AbstractMinecart;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.storage.TagValueOutput;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public final class PonderSupport {
	private PonderSupport() {}

	public static Tag save(ItemStack stack, HolderLookup.Provider registries) {
		return ItemStack.OPTIONAL_CODEC.encodeStart(registries.createSerializationContext(NbtOps.INSTANCE), stack)
			.getOrThrow();
	}

	public static ListTag saveList(ItemStack stack, HolderLookup.Provider registries) {
		ListTag list = new ListTag();
		list.add(save(stack, registries));
		return list;
	}

	public static Tag save(TransportedItemStack stack, HolderLookup.Provider registries) {
		TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, registries);
		stack.write(output);
		return output.buildResult();
	}

	public static String toJson(Component component, HolderLookup.Provider registries) {
		JsonElement json = ComponentSerialization.CODEC
			.encodeStart(registries.createSerializationContext(JsonOps.INSTANCE), component)
			.getOrThrow();
		return json.toString();
	}

	public static void fill(BlockEntity be, FluidStack stack) {
		ResourceHandler<FluidResource> handler = handler(be);
		if (handler == null)
			return;
		try (Transaction transaction = Transaction.openRoot()) {
			handler.insert(FluidResource.of(stack), stack.getAmount(), transaction);
			transaction.commit();
		}
	}

	public static void drain(BlockEntity be, int amount) {
		ResourceHandler<FluidResource> handler = handler(be);
		if (handler == null)
			return;
		try (Transaction transaction = Transaction.openRoot()) {
			for (int i = 0; i < handler.size(); i++) {
				FluidResource resource = handler.getResource(i);
				if (resource.isEmpty())
					continue;
				handler.extract(i, resource, amount, transaction);
				break;
			}
			transaction.commit();
		}
	}

	private static @Nullable ResourceHandler<FluidResource> handler(BlockEntity be) {
		return be.getLevel() == null ? null
			: be.getLevel().getCapability(Capabilities.Fluid.BLOCK, be.getBlockPos(), null);
	}

	public static MinecartConstructor cart(EntityType<? extends AbstractMinecart> type) {
		return (level, x, y, z) -> {
			AbstractMinecart cart = type.create(level, EntitySpawnReason.COMMAND);
			cart.setPos(x, y, z);
			cart.xo = x;
			cart.yo = y;
			cart.zo = z;
			return cart;
		};
	}
}
