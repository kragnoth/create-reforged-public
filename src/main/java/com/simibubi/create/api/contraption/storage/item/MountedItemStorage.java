package com.simibubi.create.api.contraption.storage.item;

import java.util.Objects;
import java.util.OptionalInt;
import java.util.function.Consumer;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.mojang.serialization.Codec;
import com.simibubi.create.compat.sophisticatedcore.SophisticatedCoreCompat;
import com.simibubi.create.foundation.item.DualItemHandler;
import com.simibubi.create.foundation.item.ItemHandlerResourceAdapter;
import com.simibubi.create.api.contraption.storage.item.menu.MountedStorageMenus;
import com.simibubi.create.content.contraptions.Contraption;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.NbtOps;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.RegistryOps;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureTemplate.StructureBlockInfo;
import net.minecraft.world.phys.Vec3;

import net.neoforged.neoforge.items.IItemHandlerModifiable;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public abstract class MountedItemStorage implements DualItemHandler {
	public static final Codec<MountedItemStorage> CODEC = MountedItemStorageType.CODEC.dispatch(
		storage -> storage.type, type -> type.codec
	);

	@SuppressWarnings("deprecation")
	public static final StreamCodec<RegistryFriendlyByteBuf, MountedItemStorage> STREAM_CODEC = StreamCodec.of(
		(b, t) -> b.writeWithCodec(RegistryOps.create(NbtOps.INSTANCE, b.registryAccess()), CODEC, t),
		b -> b.readWithCodecTrusted(RegistryOps.create(NbtOps.INSTANCE, b.registryAccess()), CODEC)
	);

	public final MountedItemStorageType<? extends MountedItemStorage> type;

	final OldItemOverrides old = OldItemOverrides.of(this);
	private @Nullable ItemHandlerResourceAdapter oldMethods;

	protected MountedItemStorage(MountedItemStorageType<?> type) {
		this.type = Objects.requireNonNull(type);
	}

	ResourceHandler<ItemResource> oldMethods() {
		ResourceHandler<ItemResource> handler = SophisticatedCoreCompat.handlerOf(this);
		if (handler != null)
			return handler;
		if (oldMethods == null)
			oldMethods = new ItemHandlerResourceAdapter(this);
		return oldMethods;
	}

	public final ResourceHandler<ItemResource> resourceHandler() {
		return old.hidden() ? new OldOverridesView(this) : this;
	}

	@Override
	@SuppressWarnings("deprecation")
	public int size() {
		return getSlots();
	}

	@Override
	public ItemResource getResource(int index) {
		return oldMethods().getResource(index);
	}

	@Override
	public long getAmountAsLong(int index) {
		return oldMethods().getAmountAsLong(index);
	}

	@Override
	public long getCapacityAsLong(int index, ItemResource resource) {
		return oldMethods().getCapacityAsLong(index, resource);
	}

	@Override
	@SuppressWarnings("deprecation")
	public boolean isValid(int index, ItemResource resource) {
		return isItemValid(index, resource.toStack());
	}

	@Override
	@SuppressWarnings("deprecation")
	public void set(int index, ItemResource resource, int amount) {
		setStackInSlot(index, resource.toStack(amount));
	}

	@Override
	public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return oldMethods().insert(index, resource, amount, transaction);
	}

	@Override
	public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
		return oldMethods().extract(index, resource, amount, transaction);
	}

	public abstract void unmount(Level level, BlockState state, BlockPos pos, @Nullable BlockEntity be);

	public boolean handleInteraction(ServerPlayer player, Contraption contraption, StructureBlockInfo info) {
		ServerLevel level = player.level();
		BlockPos localPos = info.pos();
		Vec3 localPosVec = Vec3.atCenterOf(localPos);
		Predicate<Player> stillValid = p -> {
			Vec3 currentPos = contraption.entity.toGlobalVector(localPosVec, 0);
			return this.isMenuValid(player, contraption, currentPos);
		};
		Component menuName = this.getMenuName(info, contraption);
		IItemHandlerModifiable handler = this.getHandlerForMenu(info, contraption);
		Consumer<Player> onClose = p -> {
			Vec3 newPos = contraption.entity.toGlobalVector(localPosVec, 0);
			this.playClosingSound(level, newPos);
		};

		OptionalInt id = player.openMenu(this.createMenuProvider(menuName, handler, stillValid, onClose));
		if (id.isPresent()) {
			Vec3 globalPos = contraption.entity.toGlobalVector(localPosVec, 0);
			this.playOpeningSound(level, globalPos);
			return true;
		} else {
			return false;
		}
	}

	protected IItemHandlerModifiable getHandlerForMenu(StructureBlockInfo info, Contraption contraption) {
		return this;
	}

	protected boolean isMenuValid(ServerPlayer player, Contraption contraption, Vec3 pos) {
		return contraption.entity.isAlive() && player.distanceToSqr(pos) < (8 * 8);
	}

	protected Component getMenuName(StructureBlockInfo info, Contraption contraption) {
		MutableComponent blockName = info.state().getBlock().getName();
		return CreateLang.translateDirect("contraptions.moving_container", blockName);
	}

	@Nullable
	protected MenuProvider createMenuProvider(Component name, IItemHandlerModifiable handler,
											  Predicate<Player> stillValid, Consumer<Player> onClose) {
		return MountedStorageMenus.createGeneric(name, handler, stillValid, onClose);
	}

	protected void playOpeningSound(ServerLevel level, Vec3 pos) {
		level.playSound(
			null, BlockPos.containing(pos),
			SoundEvents.BARREL_OPEN, SoundSource.BLOCKS,
			0.75f, 1f
		);
	}

	protected void playClosingSound(ServerLevel level, Vec3 pos) {
	}
}
