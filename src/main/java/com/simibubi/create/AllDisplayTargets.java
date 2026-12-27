package com.simibubi.create;

import java.util.Map;
import java.util.function.Supplier;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.api.registry.CreateRegistries;
import com.simibubi.create.content.redstone.displayLink.target.DisplayBoardTarget;
import com.simibubi.create.content.redstone.displayLink.target.LecternDisplayTarget;
import com.simibubi.create.content.redstone.displayLink.target.NixieTubeDisplayTarget;
import com.simibubi.create.content.redstone.displayLink.target.SignDisplayTarget;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AllDisplayTargets {
	public static final DeferredRegister<DisplayTarget> REGISTER =
		DeferredRegister.create(CreateRegistries.DISPLAY_TARGET, Create.ID);

	public static final DeferredHolder<DisplayTarget, SignDisplayTarget> SIGN =
		REGISTER.register("sign", SignDisplayTarget::new);
	public static final DeferredHolder<DisplayTarget, LecternDisplayTarget> LECTERN =
		REGISTER.register("lectern", LecternDisplayTarget::new);
	public static final DeferredHolder<DisplayTarget, DisplayBoardTarget> DISPLAY_BOARD =
		REGISTER.register("display_board", DisplayBoardTarget::new);
	public static final DeferredHolder<DisplayTarget, NixieTubeDisplayTarget> NIXIE_TUBE =
		REGISTER.register("nixie_tube", NixieTubeDisplayTarget::new);

	public static final Map<String, Supplier<? extends DisplayTarget>> LEGACY_NAMES = Map.of(
		"sign_display_target", SIGN,
		"lectern_display_target", LECTERN,
		"display_board_target", DISPLAY_BOARD,
		"nixie_tube_target", NIXIE_TUBE
	);

	public static void registerDefaults() {
		DisplayTarget.BY_BLOCK_ENTITY.register(BlockEntityType.SIGN, SIGN.get());
		DisplayTarget.BY_BLOCK_ENTITY.register(BlockEntityType.LECTERN, LECTERN.get());
		DisplayTarget.BY_BLOCK_ENTITY.register(AllBlockEntityTypes.NIXIE_TUBE.get(), NIXIE_TUBE.get());
		DisplayTarget.BY_BLOCK.register(AllBlocks.DISPLAY_BOARD.get(), DISPLAY_BOARD.get());
	}

	public static void register(IEventBus modEventBus) {
		REGISTER.register(modEventBus);
	}
}
