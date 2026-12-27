package com.simibubi.create.content.fluids.pipes;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.api.equipment.goggles.IHaveGoggleInformation;
import com.simibubi.create.content.fluids.FlowSource;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.fluids.FluidTransportBehaviour;
import com.simibubi.create.content.fluids.OpenEndedPipe;
import com.simibubi.create.content.fluids.PipeConnection;
import com.simibubi.create.content.fluids.pipes.StraightPipeBlockEntity.StraightPipeFluidTransportBehaviour;
import com.simibubi.create.content.fluids.tank.FluidTankBlockEntity;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.processing.basin.BasinBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.filtering.FilteringBehaviour;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.api.data.Iterate;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.math.BlockFace;
import net.createmod.catnip.api.math.VecHelper;
import dev.engine_room.flywheel.lib.transform.TransformStack;

import org.jspecify.annotations.Nullable;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Clearable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;

public class SmartFluidPipeBlockEntity extends SmartBlockEntity implements Clearable, IHaveGoggleInformation {
	private FilteringBehaviour filter;

	public SmartFluidPipeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(new SmartPipeBehaviour(this));
		behaviours.add(filter = new SmartPipeFilteringBehaviour(this).forFluids()
			.withCallback(this::onFilterChanged));
		registerAwardables(behaviours, FluidPropagator.getSharedTriggers());
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level != null && !level.isClientSide())
			FluidPropagator.propagateChangedPipe(level, pos, state);
	}

	@Override
	public void clearContent() {
		filter.setFilter(ItemStack.EMPTY);
	}

	private void onFilterChanged(ItemStack newFilter) {
		if (!level.isClientSide())
			FluidPropagator.propagateChangedPipe(level, worldPosition, getBlockState());
	}

	public void warnIfFilterMatchesNoFluid(Player player) {
		if (player instanceof FakePlayer || !FilterItemStack.of(filter.getFilter())
			.matchesNoFluid(level))
			return;
		CreateLang.translate("logistics.fluid_filter.matches_no_fluid")
			.style(ChatFormatting.RED)
			.sendStatus(player);
	}

	@Override
	public boolean addToGoggleTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		ItemStack stack = filter.getFilter();
		if (stack.isEmpty())
			return false;

		CreateLang.translate("gui.goggles.fluid_filter")
			.forGoggles(tooltip);
		CreateLang.builder()
			.add(stack.getHoverName())
			.style(ChatFormatting.GRAY)
			.forGoggles(tooltip, 1);
		if (stack.getItem() instanceof FilterItem filterItem)
			for (Component line : filterItem.makeSummary(stack))
				CreateLang.builder()
					.add(line)
					.forGoggles(tooltip, 1);

		FluidStack blocked = getBlockedFluid();
		if (!blocked.isEmpty())
			CreateLang.translate("gui.goggles.fluid_filter.blocked", blocked.getHoverName())
				.style(ChatFormatting.RED)
				.forGoggles(tooltip);
		return true;
	}

	private FluidStack getBlockedFluid() {
		FluidTransportBehaviour pipe = getBehaviour(FluidTransportBehaviour.TYPE);
		FluidStack blocked = FluidStack.EMPTY;
		for (Direction side : Iterate.directionsInAxis(SmartFluidPipeBlock.getPipeAxis(getBlockState()))) {
			PipeConnection connection = pipe.getConnection(side);
			if (connection == null)
				continue;
			if (connection.hasFlow())
				return FluidStack.EMPTY;
			if (connection.getPressure()
				.getFirst() == 0)
				continue;
			FlowSource source = getVisibleSource(side);
			if (source == null)
				continue;
			source.manageSource(level, this);
			if (!source.provideFluid(fluid -> !fluid.isEmpty() && filter.test(fluid))
				.isEmpty())
				return FluidStack.EMPTY;
			if (blocked.isEmpty())
				blocked = source.provideFluid(fluid -> !fluid.isEmpty() && !filter.test(fluid));
		}
		return blocked;
	}

	private @Nullable FlowSource getVisibleSource(Direction side) {
		BlockFace face = new BlockFace(worldPosition, side);
		if (FluidPropagator.isOpenEnd(level, worldPosition, side))
			return new OpenEndedPipe(face);
		if (!FluidPropagator.hasFluidCapability(level, face.getConnectedPos(), side.getOpposite()))
			return new FlowSource.OtherPipe(face);
		BlockEntity container = level.getBlockEntity(face.getConnectedPos());
		if (container instanceof FluidTankBlockEntity || container instanceof BasinBlockEntity)
			return new SyncedContainer(face);
		return null;
	}

	private class SyncedContainer extends FlowSource {
		private final BlockFace face;

		SyncedContainer(BlockFace face) {
			super(face);
			this.face = face;
		}

		@Override
		public @Nullable ResourceHandler<FluidResource> provideHandler() {
			return level.getCapability(Capabilities.Fluid.BLOCK, face.getConnectedPos(), face.getOppositeFace());
		}

		@Override
		public boolean isEndpoint() {
			return true;
		}
	}

	private static class SmartPipeFilteringBehaviour extends FilteringBehaviour {
		private final SmartFluidPipeBlockEntity pipe;

		SmartPipeFilteringBehaviour(SmartFluidPipeBlockEntity pipe) {
			super(pipe, new SmartPipeFilterSlot());
			this.pipe = pipe;
		}

		@Override
		public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hitResult) {
			FilterItemStack previous = filter;
			super.onShortInteract(player, hand, side, hitResult);
			if (filter != previous)
				pipe.warnIfFilterMatchesNoFluid(player);
		}
	}

	class SmartPipeBehaviour extends StraightPipeFluidTransportBehaviour {
		public SmartPipeBehaviour(SmartBlockEntity be) {
			super(be);
		}

		@Override
		public boolean canPullFluidFrom(FluidStack fluid, BlockState state, Direction direction) {
			if (fluid.isEmpty() || filter != null && filter.test(fluid))
				return super.canPullFluidFrom(fluid, state, direction);
			return false;
		}

		@Override
		public boolean canHaveFlowToward(BlockState state, Direction direction) {
			return state.getBlock() instanceof SmartFluidPipeBlock
				&& SmartFluidPipeBlock.getPipeAxis(state) == direction.getAxis();
		}
	}

	static class SmartPipeFilterSlot extends ValueBoxTransform {
		@Override
		public Vec3 getLocalOffset(LevelAccessor level, BlockPos pos, BlockState state) {
			AttachFace face = state.getValue(SmartFluidPipeBlock.FACE);
			float y = face == AttachFace.CEILING ? 0.55f : face == AttachFace.WALL ? 11.4f : 15.45f;
			float z = face == AttachFace.CEILING ? 4.6f : face == AttachFace.WALL ? 0.55f : 4.625f;
			return VecHelper.rotateCentered(VecHelper.voxelSpace(8, y, z), angleY(state), Axis.Y);
		}

		@Override
		public float getScale() {
			return super.getScale() * 1.02f;
		}

		@Override
		public void rotate(LevelAccessor level, BlockPos pos, BlockState state, PoseStack ms) {
			AttachFace face = state.getValue(SmartFluidPipeBlock.FACE);
			TransformStack.of(ms)
				.rotateYDegrees(angleY(state))
				.rotateXDegrees(face == AttachFace.CEILING ? -45 : 45);
		}

		protected float angleY(BlockState state) {
			AttachFace face = state.getValue(SmartFluidPipeBlock.FACE);
			float horizontalAngle = AngleHelper.horizontalAngle(state.getValue(SmartFluidPipeBlock.FACING));
			if (face == AttachFace.WALL)
				horizontalAngle += 180;
			return horizontalAngle;
		}
	}
}
