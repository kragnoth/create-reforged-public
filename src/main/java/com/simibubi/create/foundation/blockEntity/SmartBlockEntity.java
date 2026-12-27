package com.simibubi.create.foundation.blockEntity;

import com.simibubi.create.content.fluids.PipeModelData;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.api.schematic.requirement.SpecialBlockEntityItemRequirement;
import com.simibubi.create.api.schematic.nbt.PartialSafeNBT;
import net.createmod.ponder.api.client.VirtualBlockEntity;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.api.event.BlockEntityBehaviourEvent;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.advancement.CreateAdvancement;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.utility.IInteractionChecker;

import it.unimi.dsi.fastutil.objects.Reference2ObjectArrayMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.model.data.ModelData;

public abstract class SmartBlockEntity extends BlockEntity
	implements PartialSafeNBT, IInteractionChecker, SpecialBlockEntityItemRequirement, VirtualBlockEntity {

	private final Map<BehaviourType<?>, BlockEntityBehaviour> behaviours = new Reference2ObjectArrayMap<>();
	private boolean initialized = false;
	private boolean firstNbtRead = true;
	private boolean writingClientPacket = false;
	protected int lazyTickRate;
	protected int lazyTickCounter;
	private boolean chunkUnloaded;
	private boolean virtualMode;

	public SmartBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		setLazyTickRate(10);

		ArrayList<BlockEntityBehaviour> list = new ArrayList<>();
		addBehaviours(list);
		list.forEach(b -> behaviours.put(b.getType(), b));
	}

	@Override
	public void markVirtual() {
		virtualMode = true;
	}

	@Override
	public boolean isVirtual() {
		return virtualMode;
	}

	public abstract void addBehaviours(List<BlockEntityBehaviour> behaviours);

	public void addBehavioursDeferred(List<BlockEntityBehaviour> behaviours) {}

	public void setLazyTickRate(int slowTickRate) {
		this.lazyTickRate = slowTickRate;
		this.lazyTickCounter = slowTickRate;
	}

	public void lazyTick() {}

	public void initialize() {
		if (firstNbtRead) {
			firstNbtRead = false;
			NeoForge.EVENT_BUS.post(new BlockEntityBehaviourEvent(this, behaviours));
		}

		forEachBehaviour(BlockEntityBehaviour::initialize);
		lazyTick();
	}

	public void tick() {
		if (!initialized && hasLevel()) {
			initialize();
			initialized = true;
		}

		if (lazyTickCounter-- <= 0) {
			lazyTickCounter = lazyTickRate;
			lazyTick();
		}

		forEachBehaviour(BlockEntityBehaviour::tick);
	}

	protected void write(ValueOutput output, boolean clientPacket) {
		forEachBehaviour(tb -> tb.write(output, clientPacket));
	}

	protected void read(ValueInput input, boolean clientPacket) {
		if (firstNbtRead) {
			firstNbtRead = false;
			ArrayList<BlockEntityBehaviour> list = new ArrayList<>();
			addBehavioursDeferred(list);
			list.forEach(b -> behaviours.put(b.getType(), b));
			NeoForge.EVENT_BUS.post(new BlockEntityBehaviourEvent(this, behaviours));
		}
		forEachBehaviour(tb -> tb.read(input, clientPacket));
	}

	@Override
	public void writeSafe(ValueOutput output) {
		super.saveAdditional(output);
		forEachBehaviour(tb -> {
			if (tb.isSafeNBT())
				tb.writeSafe(output);
		});
	}

	@Override
	public ItemRequirement getRequiredItems(BlockState state) {
		return getAllBehaviours().stream()
			.reduce(ItemRequirement.NONE, (r, b) -> r.union(b.getRequiredItems()), (r, r1) -> r.union(r1));
	}

	@Override
	protected final void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		write(output, writingClientPacket);
	}

	@Override
	protected final void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		read(input, level != null && level.isClientSide());
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		writingClientPacket = true;
		try {
			return saveWithoutMetadata(registries);
		} finally {
			writingClientPacket = false;
		}
	}

	@Override
	public ModelData getModelData() {
		PipeModelData data = PipeModelData.of(this);
		return data == null ? super.getModelData() : ModelData.builder()
			.with(PipeModelData.PROPERTY, data)
			.build();
	}

	public void sendData() {
		if (level == null || level.isClientSide())
			return;
		setChanged();
		BlockState state = getBlockState();
		level.sendBlockUpdated(getBlockPos(), state, state, Block.UPDATE_CLIENTS);
	}

	public void notifyUpdate() {
		setChanged();
		sendData();
	}

	@Override
	public void onChunkUnloaded() {
		super.onChunkUnloaded();
		chunkUnloaded = true;
	}

	@Override
	public void setRemoved() {
		super.setRemoved();
		if (!chunkUnloaded)
			remove();
		invalidate();
	}

	public void invalidate() {
		forEachBehaviour(BlockEntityBehaviour::unload);
	}

	public void remove() {}

	public void destroy() {
		forEachBehaviour(BlockEntityBehaviour::destroy);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		destroy();
	}

	@SuppressWarnings("unchecked")
	public <T extends BlockEntityBehaviour> @Nullable T getBehaviour(BehaviourType<T> type) {
		return (T) behaviours.get(type);
	}

	public void forEachBehaviour(Consumer<BlockEntityBehaviour> action) {
		getAllBehaviours().forEach(action);
	}

	public Collection<BlockEntityBehaviour> getAllBehaviours() {
		return behaviours.values();
	}

	public void attachBehaviourLate(BlockEntityBehaviour behaviour) {
		behaviours.put(behaviour.getType(), behaviour);
		behaviour.blockEntity = this;
		behaviour.initialize();
	}

	public void removeBehaviour(BehaviourType<?> type) {
		BlockEntityBehaviour remove = behaviours.remove(type);
		if (remove != null) {
			remove.unload();
		}
	}

	public void registerAwardables(List<BlockEntityBehaviour> behaviours, CreateAdvancement... advancements) {
		for (BlockEntityBehaviour behaviour : behaviours) {
			if (behaviour instanceof AdvancementBehaviour ab) {
				ab.add(advancements);
				return;
			}
		}
		behaviours.add(new AdvancementBehaviour(this, advancements));
	}

	public void award(CreateAdvancement advancement) {
		AdvancementBehaviour behaviour = getBehaviour(AdvancementBehaviour.TYPE);
		if (behaviour != null)
			behaviour.awardPlayer(advancement);
	}

	public void awardIfNear(CreateAdvancement advancement, int range) {
		AdvancementBehaviour behaviour = getBehaviour(AdvancementBehaviour.TYPE);
		if (behaviour != null)
			behaviour.awardPlayerIfNear(advancement, range);
	}

	public boolean isChunkUnloaded() {
		return chunkUnloaded;
	}

	@Override
	public boolean canPlayerUse(Player player) {
		if (level != null && level.getBlockEntity(worldPosition) == this) {
			return player.isWithinBlockInteractionRange(worldPosition, 8);
		}

		return false;
	}

	@SuppressWarnings("deprecation")
	public void refreshBlockState() {
		if (level != null)
			setBlockState(level.getBlockState(getBlockPos()));
	}

}
