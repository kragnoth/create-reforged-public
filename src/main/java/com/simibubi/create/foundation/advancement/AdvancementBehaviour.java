package com.simibubi.create.foundation.advancement;

import java.util.Collections;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.event.level.BlockEvent;

@EventBusSubscriber(modid = Create.ID)
public class AdvancementBehaviour extends BlockEntityBehaviour {

	public static final BehaviourType<AdvancementBehaviour> TYPE = new BehaviourType<>();

	private @Nullable UUID playerId;
	private final Set<CreateAdvancement> advancements;

	public AdvancementBehaviour(SmartBlockEntity be, CreateAdvancement... advancements) {
		super(be);
		this.advancements = new HashSet<>();
		add(advancements);
	}

	public void add(CreateAdvancement... advancements) {
		Collections.addAll(this.advancements, advancements);
	}

	public boolean isOwnerPresent() {
		return playerId != null;
	}

	public void setPlayer(UUID id) {
		Player player = getWorld().getPlayerByUUID(id);
		if (player == null)
			return;
		playerId = id;
		removeAwarded();
		blockEntity.setChanged();
	}

	@Override
	public void initialize() {
		super.initialize();
		removeAwarded();
	}

	private void removeAwarded() {
		Player player = getPlayer();
		if (player == null)
			return;
		advancements.removeIf(c -> c.isAlreadyAwardedTo(player));
		if (advancements.isEmpty()) {
			playerId = null;
			blockEntity.setChanged();
		}
	}

	public void awardPlayerIfNear(CreateAdvancement advancement, int maxDistance) {
		Player player = getPlayer();
		if (player == null)
			return;
		if (player.distanceToSqr(Vec3.atCenterOf(getPos())) > maxDistance * maxDistance)
			return;
		award(advancement, player);
	}

	public void awardPlayer(CreateAdvancement advancement) {
		Player player = getPlayer();
		if (player == null)
			return;
		award(advancement, player);
	}

	private void award(CreateAdvancement advancement, Player player) {
		if (!advancements.contains(advancement))
			return;
		advancement.awardTo(player);
		removeAwarded();
	}

	private @Nullable Player getPlayer() {
		if (playerId == null || getWorld() == null || getWorld().isClientSide())
			return null;
		return getWorld().getPlayerByUUID(playerId);
	}

	@Override
	public void write(ValueOutput output, boolean clientPacket) {
		super.write(output, clientPacket);
		if (playerId != null)
			output.store("Owner", UUIDUtil.CODEC, playerId);
	}

	@Override
	public void read(ValueInput input, boolean clientPacket) {
		super.read(input, clientPacket);
		playerId = input.read("Owner", UUIDUtil.CODEC)
			.orElse(null);
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}

	public static void tryAward(@Nullable BlockGetter reader, BlockPos pos, CreateAdvancement advancement) {
		if (reader == null)
			return;
		AdvancementBehaviour behaviour = BlockEntityBehaviour.get(reader, pos, AdvancementBehaviour.TYPE);
		if (behaviour != null)
			behaviour.awardPlayer(advancement);
	}

	public static void setPlacedBy(BlockGetter level, BlockPos pos, @Nullable Entity placer) {
		if (!(placer instanceof ServerPlayer) || placer instanceof FakePlayer)
			return;
		AdvancementBehaviour behaviour = BlockEntityBehaviour.get(level, pos, TYPE);
		if (behaviour != null)
			behaviour.setPlayer(placer.getUUID());
	}

	@SubscribeEvent(priority = EventPriority.LOWEST)
	static void onBlockPlaced(BlockEvent.EntityPlaceEvent event) {
		setPlacedBy(event.getLevel(), event.getPos(), event.getEntity());
	}

}
