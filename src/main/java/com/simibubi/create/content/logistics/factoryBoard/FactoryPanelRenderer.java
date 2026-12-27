package com.simibubi.create.content.logistics.factoryBoard;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlockEntity;
import com.simibubi.create.content.redstone.link.RedstoneLinkBlockEntity;
import com.simibubi.create.foundation.blockEntity.renderer.SmartBlockEntityRenderer;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.createmod.catnip.api.theme.Color;

import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class FactoryPanelRenderer extends SmartBlockEntityRenderer<FactoryPanelBlockEntity> {

	private static final RenderType ADDITIVE = RenderTypes.energySwirl(TextureAtlas.LOCATION_BLOCKS, 0, 0);

	private record Bulb(Partial partial, PanelSlot slot, int light, int glow) {}

	private record Segment(Partial partial, PanelSlot slot, float x, float y, float z, int color, boolean animated) {}

	public static class PanelRenderState extends State {
		private final List<Bulb> bulbs = new ArrayList<>();
		private final List<Segment> segments = new ArrayList<>();
		private BlockState blockStateIn;
		private float xRot;
		private float yRot;
	}

	public FactoryPanelRenderer(BlockEntityRendererProvider.Context context) {
		super(context);
	}

	@Override
	public State createRenderState() {
		return new PanelRenderState();
	}

	@Override
	public AABB getRenderBoundingBox(FactoryPanelBlockEntity be) {
		return new AABB(be.getBlockPos()).inflate(8);
	}

	@Override
	public void extractRenderState(FactoryPanelBlockEntity be, State renderState, float partialTicks,
		Vec3 cameraPosition, ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		super.extractRenderState(be, renderState, partialTicks, cameraPosition, breakProgress);
		PanelRenderState state = (PanelRenderState) renderState;
		state.bulbs.clear();
		state.segments.clear();
		state.blockStateIn = be.getBlockState();
		state.xRot = FactoryPanelBlock.getXRot(state.blockStateIn) + Mth.PI / 2;
		state.yRot = FactoryPanelBlock.getYRot(state.blockStateIn);
		if (be.getLevel() == null)
			return;

		for (FactoryPanelBehaviour behaviour : be.panels.values()) {
			if (!behaviour.isActive())
				continue;
			if (behaviour.getAmount() > 0)
				extractBulb(behaviour, state, partialTicks);
			for (FactoryPanelConnection connection : behaviour.targetedBy.values())
				extractPath(behaviour, connection, state, partialTicks);
			for (FactoryPanelConnection connection : behaviour.targetedByLinks.values())
				extractPath(behaviour, connection, state, partialTicks);
		}
	}

	private static void extractBulb(FactoryPanelBehaviour behaviour, PanelRenderState state, float partialTicks) {
		float glow = behaviour.bulb.getValue(partialTicks);
		Partial partial = behaviour.redstonePowered || behaviour.isMissingAddress()
			? AllPartialModels.FACTORY_PANEL_RED_LIGHT
			: AllPartialModels.FACTORY_PANEL_LIGHT;
		int light = glow > 0.125f ? LightCoordsUtil.FULL_BRIGHT : state.lightCoords;
		if (glow < .125f) {
			state.bulbs.add(new Bulb(partial, behaviour.slot, light, -1));
			return;
		}
		glow = (float) (1 - (2 * Math.pow(glow - .75f, 2)));
		glow = Mth.clamp(glow, -1, 1);
		state.bulbs.add(new Bulb(partial, behaviour.slot, light, Math.max(0, (int) (200 * glow))));
	}

	private static void extractPath(FactoryPanelBehaviour behaviour, FactoryPanelConnection connection,
		PanelRenderState state, float partialTicks) {
		List<Direction> path =
			connection.getPath(behaviour.getWorld(), state.blockStateIn, behaviour.getPanelPosition());
		float glow = behaviour.bulb.getValue(partialTicks);

		FactoryPanelSupportBehaviour sbe = FactoryPanelBehaviour.linkAt(behaviour.getWorld(), connection);
		boolean displayLinkMode = sbe != null && sbe.blockEntity instanceof DisplayLinkBlockEntity;
		boolean redstoneLinkMode = sbe != null && sbe.blockEntity instanceof RedstoneLinkBlockEntity;
		boolean pathReversed = sbe != null && !sbe.isOutput();

		int color;
		float yOffset = 0;
		boolean success = connection.success;
		boolean dots = false;

		if (displayLinkMode) {
			color = 0x3C9852;
			dots = true;

		} else if (redstoneLinkMode) {
			color = pathReversed ? (behaviour.count == 0 ? 0x888898 : behaviour.satisfied ? 0xEF0000 : 0x580101)
				: (behaviour.redstonePowered ? 0xEF0000 : 0x580101);
			yOffset = 0.5f;

		} else {
			color = behaviour.getIngredientStatusColor();

			yOffset = 1;
			yOffset += behaviour.promisedSatisfied ? 1 : behaviour.satisfied ? 0 : 2;

			if (!behaviour.redstonePowered && !behaviour.waitingForNetwork && glow > 0 && !behaviour.satisfied) {
				float p = (1 - (1 - glow) * (1 - glow));
				color = Color.mixColors(color, success ? 0xEAF2EC : 0xE5654B, p);
				if (!behaviour.satisfied && !behaviour.promisedSatisfied)
					yOffset += (success ? 1 : 2) * p;
			}
		}

		boolean animated = !displayLinkMode && !redstoneLinkMode && !behaviour.isMissingAddress()
			&& !behaviour.waitingForNetwork && !behaviour.satisfied && !behaviour.redstonePowered;
		float currentX = 0;
		float currentZ = 0;

		for (int i = 0; i < path.size(); i++) {
			Direction direction = path.get(i);

			if (!pathReversed) {
				currentX += direction.getStepX() * .5f;
				currentZ += direction.getStepZ() * .5f;
			}

			boolean isArrowSegment = pathReversed ? i == path.size() - 1 : i == 0;
			Partial partial = (dots ? AllPartialModels.FACTORY_PANEL_DOTTED
				: isArrowSegment ? AllPartialModels.FACTORY_PANEL_ARROWS : AllPartialModels.FACTORY_PANEL_LINES)
					.get(pathReversed ? direction : direction.getOpposite());
			state.segments.add(new Segment(partial, behaviour.slot, currentX,
				(yOffset + (direction.get2DDataValue() % 2) * 0.125f) / 512f, currentZ, 0xFF000000 | color, animated));

			if (pathReversed) {
				currentX += direction.getStepX() * .5f;
				currentZ += direction.getStepZ() * .5f;
			}
		}
	}

	@Override
	public void submit(State renderState, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		super.submit(renderState, ms, collector, camera);
		PanelRenderState state = (PanelRenderState) renderState;

		for (Bulb bulb : state.bulbs) {
			place(bulb.partial, state).translate(bulb.slot.xOffset * .5, 0, bulb.slot.yOffset * .5)
				.light(bulb.light)
				.submit(ms, collector, Sheets.translucentBlockSheet());
			if (bulb.glow >= 0)
				place(bulb.partial, state).translate(bulb.slot.xOffset * .5, 0, bulb.slot.yOffset * .5)
					.light(LightCoordsUtil.FULL_BRIGHT)
					.color(bulb.glow, bulb.glow, bulb.glow, 255)
					.submit(ms, collector, ADDITIVE);
		}

		for (Segment segment : state.segments) {
			SuperByteBuffer connectionSprite = place(segment.partial, state)
				.translate(segment.slot.xOffset * .5 + .25, 0, segment.slot.yOffset * .5 + .25)
				.translate(segment.x, segment.y, segment.z);
			if (segment.animated)
				connectionSprite.shiftUV(AllSpriteShifts.FACTORY_PANEL_CONNECTIONS);
			connectionSprite.color(segment.color)
				.light(state.lightCoords)
				.submit(ms, collector);
		}
	}

	private static SuperByteBuffer place(Partial partial, PanelRenderState state) {
		return CachedBuffers.partial(partial, state.blockStateIn)
			.rotateCentered(state.yRot, Direction.UP)
			.rotateCentered(state.xRot, Direction.EAST)
			.rotateCentered(Mth.PI, Direction.UP);
	}

}
