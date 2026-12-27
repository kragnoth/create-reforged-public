package com.simibubi.create.content.equipment.zapper;

import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.phys.Vec3;

public abstract class ShootGadgetPacket implements CustomPacketPayload {
	public final Vec3 location;
	public final InteractionHand hand;
	public final boolean self;

	public ShootGadgetPacket(Vec3 location, InteractionHand hand, boolean self) {
		this.location = location;
		this.hand = hand;
		this.self = self;
	}

	protected abstract void handleAdditional();

	protected abstract ShootableGadgetRenderHandler getHandler();

	public void handle() {
		ShootableGadgetRenderHandler.handle(this);
	}
}
