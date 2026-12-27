package com.simibubi.create.api.event;

import java.util.Map;
import java.util.function.Consumer;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.Event;

public class BlockEntityBehaviourEvent extends Event {
	private final SmartBlockEntity smartBlockEntity;
	private final Map<BehaviourType<?>, BlockEntityBehaviour> behaviours;

	public BlockEntityBehaviourEvent(SmartBlockEntity blockEntity, Map<BehaviourType<?>, BlockEntityBehaviour> behaviours) {
		smartBlockEntity = blockEntity;
		this.behaviours = behaviours;
	}

	public <T extends SmartBlockEntity> void forType(BlockEntityType<T> type, Consumer<T> action) {
		if (smartBlockEntity.getType() == type) {
			action.accept((T) smartBlockEntity);
		}
	}

	public void attach(BlockEntityBehaviour behaviour) {
		behaviours.put(behaviour.getType(), behaviour);
	}

	public BlockEntityBehaviour remove(BehaviourType<?> type) {
		return behaviours.remove(type);
	}

}
