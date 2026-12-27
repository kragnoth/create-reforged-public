package com.simibubi.create.content.fluids;

import com.simibubi.create.AllFluids;
import com.simibubi.create.Create;
import com.simibubi.create.infrastructure.config.CClient;

import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;
import net.neoforged.neoforge.fluids.FluidType;

import org.jspecify.annotations.Nullable;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class FluidFogHandler {

	private static final int HONEY_COLOR = 0xEAAE2F;
	private static final int CHOCOLATE_COLOR = 0x622020;
	private static final float BASE_WATER_FOG = 96.0f;

	private static @Nullable FluidType getFluidAtCamera(Camera camera) {
		ClientLevel level = Minecraft.getInstance().level;
		if (level == null)
			return null;
		BlockPos pos = camera.blockPosition();
		FluidState fluidState = level.getFluidState(pos);
		if (fluidState.isEmpty() || camera.position().y >= pos.getY() + fluidState.getHeight(level, pos))
			return null;
		return fluidState.getFluidType();
	}

	@SubscribeEvent
	public static void modifyFogColor(ViewportEvent.ComputeFogColor event) {
		FluidType fluid = getFluidAtCamera(event.getCamera());
		if (fluid == AllFluids.HONEY.type.get())
			setColor(event, HONEY_COLOR);
		else if (fluid == AllFluids.CHOCOLATE.type.get())
			setColor(event, CHOCOLATE_COLOR);
	}

	private static void setColor(ViewportEvent.ComputeFogColor event, int color) {
		event.setRed((color >> 16 & 0xFF) / 255f);
		event.setGreen((color >> 8 & 0xFF) / 255f);
		event.setBlue((color & 0xFF) / 255f);
	}

	@SubscribeEvent
	public static void modifyFogDistance(ViewportEvent.RenderFog event) {
		FluidType fluid = getFluidAtCamera(event.getCamera());
		if (fluid == AllFluids.HONEY.type.get())
			setDistance(event.getFogData(), 1f / 8f * CClient.honeyTransparencyMultiplier());
		else if (fluid == AllFluids.CHOCOLATE.type.get())
			setDistance(event.getFogData(), 1f / 32f * CClient.chocolateTransparencyMultiplier());
	}

	private static void setDistance(FogData fog, float modifier) {
		if (modifier == 1f)
			return;
		fog.environmentalStart = -8;
		fog.environmentalEnd = BASE_WATER_FOG * modifier;
		fog.skyEnd = fog.environmentalEnd;
		fog.cloudEnd = fog.environmentalEnd;
	}

}
