package com.simibubi.create.compat.jade;

import com.simibubi.create.content.decoration.placard.PlacardBlock;
import com.simibubi.create.content.equipment.armor.BacktankBlock;
import com.simibubi.create.content.equipment.armor.BacktankBlockEntity;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlockEntity;

import net.minecraft.world.level.block.Block;
import snownee.jade.api.IWailaClientRegistration;
import snownee.jade.api.IWailaCommonRegistration;
import snownee.jade.api.IWailaPlugin;
import snownee.jade.api.WailaPlugin;

@WailaPlugin
public class CreateJadePlugin implements IWailaPlugin {

	@Override
	public void register(IWailaCommonRegistration registration) {
		registration.registerBlockDataProvider(BlazeBurnerJadeProvider.INSTANCE, BlazeBurnerBlockEntity.class);
		registration.registerBlockDataProvider(BacktankJadeProvider.INSTANCE, BacktankBlockEntity.class);
	}

	@Override
	public void registerClient(IWailaClientRegistration registration) {
		registration.registerBlockComponent(BlazeBurnerJadeProvider.Client.INSTANCE, BlazeBurnerBlock.class);
		registration.registerBlockComponent(BacktankJadeProvider.Client.INSTANCE, BacktankBlock.class);
		registration.registerBlockComponent(PlacardJadeProvider.INSTANCE, PlacardBlock.class);
		registration.registerBlockComponent(FilterJadeProvider.INSTANCE, Block.class);
	}
}
