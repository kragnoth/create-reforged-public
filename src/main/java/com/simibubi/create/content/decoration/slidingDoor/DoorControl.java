package com.simibubi.create.content.decoration.slidingDoor;


import net.createmod.catnip.api.data.codec.stream.CatnipStreamCodecBuilders;
import io.netty.buffer.ByteBuf;
import net.minecraft.core.Direction;
import net.minecraft.network.codec.StreamCodec;


public enum DoorControl {

	ALL, NORTH, EAST, SOUTH, WEST, NONE;

	public static final StreamCodec<ByteBuf, DoorControl> STREAM_CODEC = CatnipStreamCodecBuilders.ofEnum(DoorControl.class);

	public boolean matches(Direction doorDirection) {
		return switch (this) {
		case ALL -> true;
		case NORTH -> doorDirection == Direction.NORTH;
		case EAST -> doorDirection == Direction.EAST;
		case SOUTH -> doorDirection == Direction.SOUTH;
		case WEST -> doorDirection == Direction.WEST;
		default -> false;
		};
	}


}
