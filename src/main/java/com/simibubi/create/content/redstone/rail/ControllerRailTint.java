package com.simibubi.create.content.redstone.rail;

import java.util.List;
import java.util.Set;

import com.simibubi.create.AllBlocks;

import net.minecraft.client.color.block.BlockTintSource;
import net.minecraft.world.level.block.RedStoneWireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterColorHandlersEvent;

@EventBusSubscriber(value = Dist.CLIENT)
public class ControllerRailTint {

	@SubscribeEvent
	public static void register(RegisterColorHandlersEvent.BlockTintSources event) {
		event.register(List.of(new BlockTintSource() {
			@Override
			public int color(BlockState state) {
				return RedStoneWireBlock.getColorForPower(state.getValue(ControllerRailBlock.POWER));
			}

			@Override
			public Set<Property<?>> relevantProperties() {
				return Set.of(ControllerRailBlock.POWER);
			}
		}), AllBlocks.CONTROLLER_RAIL.get());
	}

}
