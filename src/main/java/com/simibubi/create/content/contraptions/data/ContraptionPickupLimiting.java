package com.simibubi.create.content.contraptions.data;

import io.netty.buffer.Unpooled;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;

public class ContraptionPickupLimiting {
	public static final int NBT_LIMIT = NbtAccounter.DEFAULT_NBT_QUOTA;
	public static final int BUFFER = 20_000;
	public static final int LIMIT = NBT_LIMIT - BUFFER;

	public static boolean isTooLargeForPickup(Tag data) {
		return nbtSize(data) > LIMIT;
	}

	private static long nbtSize(Tag data) {
		FriendlyByteBuf test = new FriendlyByteBuf(Unpooled.buffer());
		try {
			test.writeNbt(data);
			NbtAccounter sizeTracker = NbtAccounter.unlimitedHeap();
			test.readNbt(sizeTracker);
			return sizeTracker.getUsage();
		} finally {
			test.release();
		}
	}
}
