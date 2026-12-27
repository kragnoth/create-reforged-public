package com.simibubi.create.content.logistics.factoryBoard;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

import org.joml.Vector3f;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelState;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelType;
import net.createmod.catnip.api.math.VecHelper;

import net.createmod.ponder.api.client.level.PonderLevel;
import net.minecraft.client.renderer.block.BlockAndTintGetter;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.resources.model.geometry.BakedQuad;
import net.minecraft.client.resources.model.sprite.Material;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.util.TriState;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ModelEvent;
import net.neoforged.neoforge.client.model.DelegateBlockStateModel;

public class FactoryPanelModel extends DelegateBlockStateModel {

	public FactoryPanelModel(BlockStateModel originalModel) {
		super(originalModel);
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	static class Events {

		@SubscribeEvent
		static void wrapModels(ModelEvent.ModifyBakingResult event) {
			Map<BlockState, BlockStateModel> models = event.getBakingResult()
				.blockStateModels();
			for (BlockState state : AllBlocks.FACTORY_GAUGE.get()
				.getStateDefinition()
				.getPossibleStates())
				models.computeIfPresent(state, (s, model) -> new FactoryPanelModel(model));
		}
	}

	@Override
	public void collectParts(BlockAndTintGetter level, BlockPos pos, BlockState state, RandomSource random,
		List<BlockStateModelPart> parts) {
		boolean ponder = level instanceof PonderLevel;
		for (PanelSlot slot : PanelSlot.values()) {
			BlockStateModelPart panel = getPanel(level, pos, slot);
			if (panel != null)
				parts.add(place(panel, state, slot, ponder));
		}
	}

	@Override
	@BakedQuad.MaterialFlags
	public int materialFlags(BlockAndTintGetter level, BlockPos pos, BlockState state) {
		int flags = super.materialFlags(level, pos, state);
		for (PanelSlot slot : PanelSlot.values()) {
			BlockStateModelPart panel = getPanel(level, pos, slot);
			if (panel != null)
				flags |= panel.materialFlags();
		}
		return flags;
	}

	private static @Nullable BlockStateModelPart getPanel(BlockAndTintGetter level, BlockPos pos, PanelSlot slot) {
		FactoryPanelBehaviour behaviour = FactoryPanelBehaviour.at(level, new FactoryPanelPosition(pos, slot));
		if (behaviour == null)
			return null;
		PanelState panelState = behaviour.count == 0 ? PanelState.PASSIVE : PanelState.ACTIVE;
		PanelType type = behaviour.panelBE().restocker ? PanelType.PACKAGER : PanelType.NETWORK;
		return (panelState == PanelState.PASSIVE
			? type == PanelType.NETWORK ? AllPartialModels.FACTORY_PANEL : AllPartialModels.FACTORY_PANEL_RESTOCKER
			: type == PanelType.NETWORK ? AllPartialModels.FACTORY_PANEL_WITH_BULB
				: AllPartialModels.FACTORY_PANEL_RESTOCKER_WITH_BULB).get();
	}

	private static BlockStateModelPart place(BlockStateModelPart panel, BlockState state, PanelSlot slot,
		boolean ponder) {
		float xRot = Mth.RAD_TO_DEG * FactoryPanelBlock.getXRot(state);
		float yRot = Mth.RAD_TO_DEG * FactoryPanelBlock.getYRot(state);

		Function<Vector3fc, Vector3f> transform = position -> {
			Vec3 vertex = new Vec3(position.x() + slot.xOffset * .5, position.y(), position.z() + slot.yOffset * .5);
			vertex = VecHelper.rotateCentered(vertex, 180, Axis.Y);
			vertex = VecHelper.rotateCentered(vertex, xRot + 90, Axis.X);
			vertex = VecHelper.rotateCentered(vertex, yRot, Axis.Y);
			return vertex.toVector3f();
		};

		List<BakedQuad> quads = new ArrayList<>();
		for (Direction side : Direction.values())
			addQuads(panel.getQuads(side), transform, xRot, yRot, ponder, quads);
		addQuads(panel.getQuads(null), transform, xRot, yRot, ponder, quads);
		return new Part(Collections.unmodifiableList(quads), panel);
	}

	private static void addQuads(List<BakedQuad> template, Function<Vector3fc, Vector3f> transform, float xRot,
		float yRot, boolean ponder, List<BakedQuad> quads) {
		for (BakedQuad quad : template) {
			Vec3 normal = Vec3.atLowerCornerOf(quad.direction()
				.getUnitVec3i());
			normal = VecHelper.rotate(normal, 180, Axis.Y);
			normal = VecHelper.rotate(normal, xRot + 90, Axis.X);
			normal = VecHelper.rotate(normal, yRot, Axis.Y);

			BakedQuad.MaterialInfo info = quad.materialInfo();
			if (ponder)
				info = new BakedQuad.MaterialInfo(info.sprite(), info.layer(), info.itemRenderType(), info.tintIndex(),
					false, info.lightEmission(), info.ambientOcclusion());
			quads.add(new BakedQuad(transform.apply(quad.position0()), transform.apply(quad.position1()),
				transform.apply(quad.position2()), transform.apply(quad.position3()), quad.packedUV0(),
				quad.packedUV1(), quad.packedUV2(), quad.packedUV3(), Direction.getApproximateNearest(normal), info));
		}
	}

	private record Part(List<BakedQuad> quads, BlockStateModelPart template) implements BlockStateModelPart {

		@Override
		public List<BakedQuad> getQuads(@Nullable Direction direction) {
			return direction == null ? quads : List.of();
		}

		@Override
		public boolean useAmbientOcclusion() {
			return template.useAmbientOcclusion();
		}

		@Override
		public TriState ambientOcclusion() {
			return template.ambientOcclusion();
		}

		@Override
		public Material.Baked particleMaterial() {
			return template.particleMaterial();
		}

		@Override
		@BakedQuad.MaterialFlags
		public int materialFlags() {
			return template.materialFlags();
		}
	}

}
