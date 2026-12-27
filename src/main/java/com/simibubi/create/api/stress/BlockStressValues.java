package com.simibubi.create.api.stress;

import java.util.function.Consumer;
import java.util.function.DoubleSupplier;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.Block;

public class BlockStressValues {
	public static final SimpleRegistry<Block, DoubleSupplier> IMPACTS = SimpleRegistry.create();
	public static final SimpleRegistry<Block, DoubleSupplier> CAPACITIES = SimpleRegistry.create();

	public static final SimpleRegistry<Block, GeneratedRpm> RPM = SimpleRegistry.create();

	public static double getImpact(Block block) {
		DoubleSupplier supplier = IMPACTS.get(block);
		return supplier != null ? supplier.getAsDouble()
			: AllConfigs.getStressImpact(BuiltInRegistries.BLOCK.getKey(block));
	}

	public static double getCapacity(Block block) {
		DoubleSupplier supplier = CAPACITIES.get(block);
		return supplier != null ? supplier.getAsDouble()
			: AllConfigs.getStressCapacity(BuiltInRegistries.BLOCK.getKey(block));
	}

	public static Consumer<Block> setGeneratorSpeed(int value) {
		return setGeneratorSpeed(value, false);
	}

	public static Consumer<Block> setGeneratorSpeed(int value, boolean mayGenerateLess) {
		return block -> RPM.register(block, new GeneratedRpm(value, mayGenerateLess));
	}

	public static void registerDefaults() {
		setGeneratorSpeed(256, true).accept(AllBlocks.CREATIVE_MOTOR.get());
		setGeneratorSpeed(8).accept(AllBlocks.WATER_WHEEL.get());
		setGeneratorSpeed(4).accept(AllBlocks.LARGE_WATER_WHEEL.get());
		setGeneratorSpeed(32).accept(AllBlocks.HAND_CRANK.get());
		setGeneratorSpeed(32).accept(AllBlocks.COPPER_VALVE_HANDLE.get());
		AllBlocks.DYED_VALVE_HANDLES.values()
			.forEach(handle -> setGeneratorSpeed(32).accept(handle.get()));
		setGeneratorSpeed(64, true).accept(AllBlocks.STEAM_ENGINE.get());
		setGeneratorSpeed(16, true).accept(AllBlocks.WINDMILL_BEARING.get());
	}

	public record GeneratedRpm(int value, boolean mayGenerateLess) {
	}

	private BlockStressValues() {
		throw new AssertionError("This class should not be instantiated");
	}
}
