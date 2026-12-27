package com.simibubi.create.content.equipment.clipboard;

import com.mojang.serialization.Codec;
import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import net.createmod.catnip.api.lang.Lang;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.StringRepresentable;

public class ClipboardOverrides {

	public enum ClipboardType implements StringRepresentable {
		EMPTY, WRITTEN, EDITING;

		public static final Codec<ClipboardType> CODEC = StringRepresentable.fromValues(ClipboardType::values);
		public static final StreamCodec<ByteBuf, ClipboardType> STREAM_CODEC =
			CatnipStreamCodecBuilders.ofEnum(ClipboardType.class);

		@Override
		public String getSerializedName() {
			return Lang.asId(name());
		}
	}

}
