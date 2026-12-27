package com.simibubi.create.content.contraptions.wrench;

import java.util.ArrayList;
import java.util.List;

import org.joml.Vector2f;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.model.CollectedBlockStateModel;

import net.createmod.catnip.api.client.level.SinglePosVirtualBlockGetter;
import net.createmod.catnip.api.client.render.model.BakedModelBufferer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.pip.PictureInPictureRenderer;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.client.renderer.block.dispatch.BlockStateModelPart;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.chunk.ChunkSectionLayer;
import net.minecraft.client.renderer.feature.FeatureRenderDispatcher;
import net.minecraft.client.renderer.state.gui.pip.PictureInPictureRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterPictureInPictureRenderersEvent;

public class RadialWrenchBlockRenderer extends PictureInPictureRenderer<RadialWrenchBlockRenderer.State> {

	private static final int HALF_SIZE = 48;

	public RadialWrenchBlockRenderer(BufferSource bufferSource) {
		super(bufferSource);
	}

	public static void submit(GuiGraphicsExtractor graphics, BlockState state, @Nullable BlockEntity blockEntity,
		Level level, float xRot, float yRot, float blockScale, float partialTicks) {
		BlockEntityRenderState blockEntityState = null;
		BlockStateModel model;
		if (blockEntity == null) {
			model = collectModel(state, null);
		} else {
			Level originalLevel = blockEntity.getLevel();
			BlockState originalState = blockEntity.getBlockState();
			try {
				blockEntity.setLevel(level);
				blockEntity.setBlockState(state);
				blockEntityState = extract(blockEntity, partialTicks);
				model = collectModel(state, blockEntity);
			} finally {
				blockEntity.setBlockState(originalState);
				blockEntity.setLevel(originalLevel);
			}
		}
		Vector2f origin = graphics.pose()
			.transformPosition(0, 0, new Vector2f());
		int x0 = Math.round(origin.x) - HALF_SIZE;
		int y0 = Math.round(origin.y) - HALF_SIZE;
		int x1 = x0 + 2 * HALF_SIZE;
		int y1 = y0 + 2 * HALF_SIZE;
		ScreenRectangle scissor = graphics.peekScissorStack();
		graphics.submitPictureInPictureRenderState(new State(state, model, blockEntityState, xRot, yRot, blockScale, x0, y0,
			x1, y1, scissor, PictureInPictureRenderState.getBounds(x0, y0, x1, y1, scissor)));
	}

	private static BlockStateModel collectModel(BlockState state, @Nullable BlockEntity blockEntity) {
		BlockStateModel model = Minecraft.getInstance()
			.getModelManager()
			.getBlockStateModelSet()
			.get(state);
		RandomSource random = RandomSource.create(42L);
		List<BlockStateModelPart> parts = new ArrayList<>();
		if (state.getRenderShape() == RenderShape.MODEL) {
			if (blockEntity != null) {
				SinglePosVirtualBlockGetter level = SinglePosVirtualBlockGetter.createFullBright();
				level.blockState(state);
				level.blockEntity(blockEntity);
				model.collectParts(level, BlockPos.ZERO, state, random, parts);
			} else {
				model.collectParts(random, parts);
			}
		}
		return new CollectedBlockStateModel(model, parts);
	}

	private static @Nullable BlockEntityRenderState extract(BlockEntity blockEntity, float partialTicks) {
		BlockEntityRenderer<BlockEntity, BlockEntityRenderState> renderer = Minecraft.getInstance()
			.getBlockEntityRenderDispatcher()
			.getRenderer(blockEntity);
		if (renderer == null)
			return null;

		BlockEntityRenderState renderState = renderer.createRenderState();
		renderer.extractRenderState(blockEntity, renderState, partialTicks,
			Vec3.atCenterOf(blockEntity.getBlockPos()), null);
		renderState.lightCoords = LightCoordsUtil.FULL_BRIGHT;
		return renderState;
	}

	@Override
	public Class<State> getRenderStateClass() {
		return State.class;
	}

	@Override
	protected void renderToTexture(State state, PoseStack ms) {
		Minecraft mc = Minecraft.getInstance();
		mc.gameRenderer.getLighting()
			.setupFor(Lighting.Entry.ITEMS_3D);

		float scale = state.blockScale();
		ms.scale(scale, -scale, -scale);
		ms.mulPose(Axis.XP.rotationDegrees(state.xRot()));
		ms.mulPose(Axis.YP.rotationDegrees(state.yRot()));
		ms.translate(-.5f, -.5f, -.5f);

		BlockState blockState = state.blockState();
		SinglePosVirtualBlockGetter level = SinglePosVirtualBlockGetter.createFullBright();
		level.blockState(blockState);
		BakedModelBufferer.bufferModel(state.model(), BlockPos.ZERO, level, blockState, ms,
			(layer, shade) -> bufferSource.getBuffer(layer == ChunkSectionLayer.TRANSLUCENT
				? Sheets.translucentBlockItemSheet()
				: Sheets.cutoutBlockSheet()));
		bufferSource.endBatch();

		if (state.blockEntity() != null) {
			FeatureRenderDispatcher features = mc.gameRenderer.getFeatureRenderDispatcher();
			mc.getBlockEntityRenderDispatcher()
				.submit(state.blockEntity(), ms, features.getSubmitNodeStorage(), new CameraRenderState());
			features.renderAllFeatures();
		}
	}

	@Override
	protected float getTranslateY(int height, int guiScale) {
		return height / 2f;
	}

	@Override
	protected String getTextureLabel() {
		return "create:radial_wrench_block";
	}

	public record State(BlockState blockState, BlockStateModel model, @Nullable BlockEntityRenderState blockEntity, float xRot, float yRot,
		float blockScale, int x0, int y0, int x1, int y1, @Nullable ScreenRectangle scissorArea,
		@Nullable ScreenRectangle bounds) implements PictureInPictureRenderState {
		@Override
		public float scale() {
			return 1;
		}
	}

	@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
	public static final class Registration {
		@SubscribeEvent
		static void register(RegisterPictureInPictureRenderersEvent event) {
			event.register(State.class, RadialWrenchBlockRenderer::new);
		}
	}
}
