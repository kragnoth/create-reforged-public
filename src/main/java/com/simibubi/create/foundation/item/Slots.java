package com.simibubi.create.foundation.item;

import java.util.function.Predicate;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.fluid.FluidUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemUtil;
import net.neoforged.neoforge.transfer.transaction.Transaction;
import net.neoforged.neoforge.transfer.IndexModifier;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

@SuppressWarnings("deprecation")
public final class Slots {
    private Slots() {
    }

    public static Transaction open() {
        return Transaction.open(Transaction.getCurrentOpenedTransaction());
    }

    @SuppressWarnings("unchecked")
    public static ResourceHandler<ItemResource>[] arrayItemResource(int n) {
        return (ResourceHandler<ItemResource>[]) new ResourceHandler[n];
    }


    public static int slots(ResourceHandler<ItemResource> h) {
        return h.size();
    }

    public static ItemStack stack(ResourceHandler<ItemResource> h, int slot) {
        return ItemUtil.getStack(h, slot);
    }

    public static ItemStack insert(ResourceHandler<ItemResource> h, int slot, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = open()) {
            int in = h.insert(slot, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return in >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - in);
        }
    }

    public static ItemStack extract(ResourceHandler<ItemResource> h, int slot, int amount, boolean simulate) {
        ItemResource res = h.getResource(slot);
        if (res.isEmpty() || amount <= 0) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = open()) {
            int out = h.extract(slot, res, amount, tx);
            if (!simulate) {
                tx.commit();
            }
            return out <= 0 ? ItemStack.EMPTY : res.toStack(out);
        }
    }

    @SuppressWarnings("unchecked")
    public static void set(ResourceHandler<ItemResource> h, int slot, ItemResource resource, int amount) {
        if (h instanceof IndexModifier<?> modifier) {
            ((IndexModifier<ItemResource>) modifier).set(slot, resource, amount);
            return;
        }
        try (Transaction tx = open()) {
            ItemResource present = h.getResource(slot);
            if (!present.isEmpty()) {
                h.extract(slot, present, h.getAmountAsInt(slot), tx);
            }
            if (amount > 0) {
                h.insert(slot, resource, amount, tx);
            }
            tx.commit();
        }
    }

    public static ItemStack insert(ResourceHandler<ItemResource> h, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = open()) {
            int in = h.insert(ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return in >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - in);
        }
    }

    public static ItemStack insertStacked(ResourceHandler<ItemResource> h, ItemStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return ItemStack.EMPTY;
        }
        try (Transaction tx = open()) {
            int in = insertStacked(h, ItemResource.of(stack), stack.getCount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return in >= stack.getCount() ? ItemStack.EMPTY : stack.copyWithCount(stack.getCount() - in);
        }
    }

    public static int insertStacked(ResourceHandler<ItemResource> h, ItemResource resource, int amount, TransactionContext tx) {
        if (!resource.toStack().isStackable()) {
            return h.insert(resource, amount, tx);
        }
        int in = 0;
        for (int slot = 0; slot < h.size() && in < amount; slot++) {
            if (resource.equals(h.getResource(slot))) {
                in += h.insert(slot, resource, amount - in, tx);
            }
        }
        for (int slot = 0; slot < h.size() && in < amount; slot++) {
            if (h.getResource(slot).isEmpty()) {
                in += h.insert(slot, resource, amount - in, tx);
            }
        }
        return in;
    }

    public static ItemStack extractOne(ResourceHandler<ItemResource> h, Predicate<ItemStack> test, boolean simulate) {
        for (int slot = 0; slot < h.size(); slot++) {
            ItemResource resource = h.getResource(slot);
            if (resource.isEmpty() || !resource.test(test)) {
                continue;
            }
            ItemStack extracted = extract(h, slot, 1, simulate);
            if (!extracted.isEmpty()) {
                return extracted;
            }
        }
        return ItemStack.EMPTY;
    }

    public static void set(net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler h, int slot, ItemStack stack) {
        h.set(slot, stack.isEmpty() ? ItemResource.EMPTY : ItemResource.of(stack), stack.getCount());
    }

    public static int limit(ResourceHandler<ItemResource> h, int slot) {
        return (int) Math.min(Integer.MAX_VALUE, h.getCapacityAsLong(slot, h.getResource(slot)));
    }

    public static boolean valid(ResourceHandler<ItemResource> h, int slot, ItemStack stack) {
        return !stack.isEmpty() && h.isValid(slot, ItemResource.of(stack));
    }


    public static int tanks(ResourceHandler<FluidResource> h) {
        return h.size();
    }

    public static FluidStack fluid(ResourceHandler<FluidResource> h, int tank) {
        return FluidUtil.getStack(h, tank);
    }

    public static int capacity(ResourceHandler<FluidResource> h, int tank) {
        return (int) Math.min(Integer.MAX_VALUE, h.getCapacityAsLong(tank, h.getResource(tank)));
    }

    public static boolean valid(ResourceHandler<FluidResource> h, int tank, FluidStack stack) {
        return !stack.isEmpty() && h.isValid(tank, FluidResource.of(stack));
    }

    public static int fill(ResourceHandler<FluidResource> h, FluidStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return 0;
        }
        try (Transaction tx = open()) {
            int in = h.insert(FluidResource.of(stack), stack.getAmount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return in;
        }
    }

    public static FluidStack drain(ResourceHandler<FluidResource> h, FluidStack stack, boolean simulate) {
        if (stack.isEmpty()) {
            return FluidStack.EMPTY;
        }
        FluidResource res = FluidResource.of(stack);
        try (Transaction tx = open()) {
            int out = h.extract(res, stack.getAmount(), tx);
            if (!simulate) {
                tx.commit();
            }
            return out <= 0 ? FluidStack.EMPTY : res.toStack(out);
        }
    }

    public static FluidStack drain(ResourceHandler<FluidResource> h, int amount, boolean simulate) {
        for (int i = 0; i < h.size() && amount > 0; i++) {
            FluidResource res = h.getResource(i);
            if (res.isEmpty()) {
                continue;
            }
            try (Transaction tx = open()) {
                int out = h.extract(res, amount, tx);
                if (out > 0) {
                    if (!simulate) {
                        tx.commit();
                    }
                    return res.toStack(out);
                }
            }
        }
        return FluidStack.EMPTY;
    }


    public static int stored(EnergyHandler h) {
        return h.getAmountAsInt();
    }

    public static int maxStored(EnergyHandler h) {
        return h.getCapacityAsInt();
    }

    public static int receive(EnergyHandler h, int amount, boolean simulate) {
        if (amount <= 0) {
            return 0;
        }
        try (Transaction tx = open()) {
            int in = h.insert(amount, tx);
            if (!simulate) {
                tx.commit();
            }
            return in;
        }
    }

    public static int extract(EnergyHandler h, int amount, boolean simulate) {
        if (amount <= 0) {
            return 0;
        }
        try (Transaction tx = open()) {
            int out = h.extract(amount, tx);
            if (!simulate) {
                tx.commit();
            }
            return out;
        }
    }

    public static boolean canReceive(EnergyHandler h) {
        return receive(h, 1, true) > 0 || h.getAmountAsLong() >= h.getCapacityAsLong() && h.getCapacityAsLong() > 0;
    }

    public static boolean canExtract(EnergyHandler h) {
        return extract(h, 1, true) > 0;
    }
}
