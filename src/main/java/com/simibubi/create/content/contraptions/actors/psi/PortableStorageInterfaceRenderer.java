package com.simibubi.create.content.contraptions.actors.psi;

import net.minecraft.world.phys.AABB;
import net.minecraft.world.level.block.Blocks;
import java.util.function.Consumer;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;

import com.simibubi.create.AllPartialModels.Partial;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.foundation.lib.nbt.NBTHelper;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.phys.Vec3;

public class PortableStorageInterfaceRenderer
	implements BlockEntityRenderer<PortableStorageInterfaceBlockEntity, PortableStorageInterfaceRenderer.State> {

	public static class State extends BlockEntityRenderState {
		BlockState psi = Blocks.AIR.defaultBlockState();
		boolean lit;
		float progress;
	}

	public PortableStorageInterfaceRenderer(BlockEntityRendererProvider.Context context) {}

	@Override
	public State createRenderState() {
		return new State();
	}

	@Override
	public void extractRenderState(PortableStorageInterfaceBlockEntity be, State state, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.psi = be.getBlockState();
		state.lit = be.isConnected();
		state.progress = be.getExtensionDistance(partialTicks);
	}

	@Override
	public AABB getRenderBoundingBox(PortableStorageInterfaceBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(2);
	}

	@Override
	public void submit(State state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		render(state.psi, state.lit, state.progress, null, null, sbb -> sbb.light(state.lightCoords)
			.submit(ms, collector));
	}

	static void render(BlockState blockState, boolean lit, float progress, PoseStack.@Nullable Pose local,
		@Nullable BlockPos localPos, 		Consumer<SuperByteBuffer> drawCallback) {
		SuperByteBuffer middle = CachedBuffers.partial(getMiddleForState(blockState, lit), blockState);
		SuperByteBuffer top = CachedBuffers.partial(getTopForState(blockState), blockState);

		if (local != null) {
			middle.transform(local)
				.translate(localPos);
			top.transform(local)
				.translate(localPos);
		}
		Direction facing = blockState.getValue(PortableStorageInterfaceBlock.FACING);
		rotateToFacing(middle, facing);
		rotateToFacing(top, facing);
		middle.translate(0, progress * 0.5f + 0.375f, 0);
		top.translate(0, progress, 0);

		drawCallback.accept(middle);
		drawCallback.accept(top);
	}

	private static void rotateToFacing(SuperByteBuffer buffer, Direction facing) {
		buffer.center()
			.rotateYDegrees(AngleHelper.horizontalAngle(facing))
			.rotateXDegrees(facing == Direction.UP ? 0 : facing == Direction.DOWN ? 180 : 90)
			.uncenter();
	}

	static PortableStorageInterfaceBlockEntity getTargetPSI(MovementContext context) {
		String _workingPos_ = PortableStorageInterfaceMovement._workingPos_;
		if (!context.data.contains(_workingPos_))
			return null;

		BlockPos pos = NBTHelper.readBlockPos(context.data, _workingPos_);
		BlockEntity blockEntity = context.world.getBlockEntity(pos);
		if (!(blockEntity instanceof PortableStorageInterfaceBlockEntity psi))
			return null;

		if (!psi.isTransferring())
			return null;
		return psi;
	}

	static Partial getMiddleForState(BlockState state, boolean lit) {
		if (state.is(AllBlocks.PORTABLE_FLUID_INTERFACE.get()))
			return lit ? AllPartialModels.PORTABLE_FLUID_INTERFACE_MIDDLE_POWERED
				: AllPartialModels.PORTABLE_FLUID_INTERFACE_MIDDLE;
		return lit ? AllPartialModels.PORTABLE_STORAGE_INTERFACE_MIDDLE_POWERED
			: AllPartialModels.PORTABLE_STORAGE_INTERFACE_MIDDLE;
	}

	static Partial getTopForState(BlockState state) {
		if (state.is(AllBlocks.PORTABLE_FLUID_INTERFACE.get()))
			return AllPartialModels.PORTABLE_FLUID_INTERFACE_TOP;
		return AllPartialModels.PORTABLE_STORAGE_INTERFACE_TOP;
	}

}
