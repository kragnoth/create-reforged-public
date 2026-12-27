package com.simibubi.create.api.boiler;

import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.Function;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.registry.SimpleRegistry;
import com.simibubi.create.content.fluids.tank.BoilerHeaters;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateHolder;

@FunctionalInterface
public interface BoilerHeater {
	int PASSIVE_HEAT = 0;
	int NO_HEAT = -1;

	BoilerHeater PASSIVE = BoilerHeaters::passive;
	BoilerHeater BLAZE_BURNER = BoilerHeaters::blazeBurner;

	Registry REGISTRY = new Registry();

	static float findHeat(Level level, BlockPos pos, BlockState state) {
		BoilerHeater heater = REGISTRY.get(state);
		return heater != null ? heater.getHeat(level, pos, state) : NO_HEAT;
	}

	float getHeat(Level level, BlockPos pos, BlockState state);

	final class Registry implements SimpleRegistry<Block, BoilerHeater> {
		private final Map<Block, BoilerHeater> map = new ConcurrentHashMap<>();
		private final List<Function<Block, @Nullable BoilerHeater>> providers = new CopyOnWriteArrayList<>();

		@Override
		public void register(Block block, BoilerHeater heater) {
			if (map.putIfAbsent(block, heater) != null)
				throw new IllegalArgumentException("Boiler heater already registered for " + block);
		}

		public void registerProvider(Function<Block, @Nullable BoilerHeater> provider) {
			providers.add(0, provider);
		}

		@Override
		public void registerProvider(Provider<Block, BoilerHeater> provider) {
			providers.add(0, provider);
			provider.onRegister(this::invalidate);
		}

		@Override
		public void invalidate() {}

		@Override
		public @Nullable BoilerHeater get(Block block) {
			BoilerHeater heater = map.get(block);
			if (heater != null)
				return heater;
			for (Function<Block, @Nullable BoilerHeater> provider : providers) {
				heater = provider.apply(block);
				if (heater != null)
					return heater;
			}
			return null;
		}

		@Override
		public @Nullable BoilerHeater get(StateHolder<Block, ?> state) {
			if (state instanceof BlockState blockState)
				return get(blockState);
			throw new IllegalArgumentException("Unsupported state holder: " + state.getClass());
		}

		public @Nullable BoilerHeater get(BlockState state) {
			return get(state.getBlock());
		}
	}
}
