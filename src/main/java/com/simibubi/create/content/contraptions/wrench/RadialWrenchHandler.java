package com.simibubi.create.content.contraptions.wrench;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllKeys;
import com.simibubi.create.Create;

import net.createmod.catnip.api.client.gui.ScreenOpener;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.level.GameType;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.InputEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class RadialWrenchHandler {

	public static int COOLDOWN = 0;

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		clientTick();
	}

	@SubscribeEvent
	static void onKey(InputEvent.Key event) {
		onInput(InputConstants.getKey(event.getKeyEvent()), event.getAction() != GLFW.GLFW_RELEASE);
	}

	@SubscribeEvent
	static void onMouseButton(InputEvent.MouseButton.Pre event) {
		onInput(InputConstants.Type.MOUSE.getOrCreate(event.getButton()), event.getAction() != GLFW.GLFW_RELEASE);
	}

	public static void clientTick() {
		if (COOLDOWN > 0 && !AllKeys.ROTATE_MENU.isPressed())
			COOLDOWN--;
	}

	private static void onInput(InputConstants.Key key, boolean pressed) {
		if (!pressed)
			return;

		Minecraft mc = Minecraft.getInstance();
		if (mc.screen != null)
			return;

		if (!AllKeys.ROTATE_MENU.getKeybind()
			.isActiveAndMatches(key))
			return;

		if (COOLDOWN > 0)
			return;

		if (mc.gameMode == null || mc.gameMode.getPlayerMode() == GameType.SPECTATOR)
			return;

		LocalPlayer player = mc.player;
		if (player == null)
			return;

		Level level = player.level();

		if (!player.getMainHandItem()
			.is(AllItems.WRENCH.get()))
			return;

		if (!(mc.hitResult instanceof BlockHitResult blockHitResult))
			return;

		BlockState state = level.getBlockState(blockHitResult.getBlockPos());

		RadialWrenchMenu.tryCreateFor(state, blockHitResult.getBlockPos(), level)
			.ifPresent(ScreenOpener::open);
	}

}
