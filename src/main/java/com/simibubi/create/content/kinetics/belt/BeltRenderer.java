package com.simibubi.create.content.kinetics.belt;

import org.joml.Quaternionf;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.AllSpriteShifts;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityRenderer;
import com.simibubi.create.content.kinetics.belt.transport.BeltInventory;
import com.simibubi.create.content.kinetics.belt.transport.TransportedItemStack;
import net.createmod.catnip.api.math.AngleHelper;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.lib.render.CachedBuffers;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import com.simibubi.create.foundation.lib.render.SuperByteBuffer;
import net.createmod.catnip.api.data.Iterate;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.blockentity.state.BlockEntityRenderState;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.feature.ModelFeatureRenderer;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.core.Vec3i;
import net.minecraft.util.Mth;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class BeltRenderer implements BlockEntityRenderer<BeltBlockEntity, BeltRenderer.BeltRenderState> {

	private final ItemModelResolver itemModelResolver;

	public BeltRenderer(BlockEntityRendererProvider.Context context) {
		this.itemModelResolver = context.itemModelResolver();
	}

	@Override
	public AABB getRenderBoundingBox(BeltBlockEntity be) {
		AABB box = new AABB(be.getBlockPos());
		return be.isController() ? box.inflate(be.beltLength + 1) : box;
	}

	public static class ItemEntry {
		public final ItemStackRenderState item = new ItemStackRenderState();
		public float x, y, z;
		public float slopeAngle;
		public boolean onSlope;
		public boolean upright;
		public boolean box;
		public float uprightYRot;
		public int angle;
		public int count;
		public int light;
		public double worldX, worldY, worldZ;
	}

	public static class BeltRenderState extends BlockEntityRenderState {
		public boolean visualized;
		public boolean valid;
		public BlockState belt;
		public float speed;
		public float renderTime;
		public @Nullable DyeColor color;
		public boolean hasPulley;
		public Direction.Axis axis = Direction.Axis.Y;
		public float pulleyAngle;
		public int tint = -1;
		public boolean covered;
		public final List<ItemEntry> items = new ArrayList<>();
		public float itemStartX, itemStartY, itemStartZ;
		public boolean slopeAlongX;
	}

	@Override
	public BeltRenderState createRenderState() {
		return new BeltRenderState();
	}

	@Override
	public void extractRenderState(BeltBlockEntity be, BeltRenderState state, float partialTicks, Vec3 cameraPosition,
		ModelFeatureRenderer.@Nullable CrumblingOverlay breakProgress) {
		BlockEntityRenderer.super.extractRenderState(be, state, partialTicks, cameraPosition, breakProgress);
		state.visualized = KineticBlockEntityRenderer.hasVisual(be);
		BlockState blockState = be.getBlockState();
		state.valid = blockState.getBlock() instanceof BeltBlock;
		if (!state.valid)
			return;
		state.belt = blockState;
		state.speed = be.getSpeed();
		state.tint = be.effects.tint();
		state.renderTime = KineticBlockEntityRenderer.getRenderTime(be.getLevel(), partialTicks);
		state.color = be.color.orElse(null);
		state.hasPulley = be.hasPulley();
		state.covered = blockState.getValue(BeltBlock.CASING) && be.covered;
		state.axis = KineticBlockEntityRenderer.getRotationAxisOf(be);
		state.pulleyAngle = KineticBlockEntityRenderer.getAngleForBe(be, be.getBlockPos(), state.axis, partialTicks);
		extractItems(be, state, partialTicks, cameraPosition);
	}

	private void extractItems(BeltBlockEntity be, BeltRenderState state, float partialTicks, Vec3 cameraPosition) {
		state.items.clear();
		if (!be.isController() || be.beltLength == 0)
			return;
		BeltInventory inventory = be.getInventory();
		if (inventory == null)
			return;

		Direction beltFacing = be.getBeltFacing();
		Vec3i directionVec = beltFacing.getUnitVec3i();
		Vec3 beltStartOffset = Vec3.atLowerCornerOf(directionVec)
			.scale(-.5)
			.add(.5, 15 / 16f, .5);
		state.itemStartX = (float) beltStartOffset.x;
		state.itemStartY = (float) beltStartOffset.y;
		state.itemStartZ = (float) beltStartOffset.z;
		BeltSlope slope = be.getBlockState()
			.getValue(BeltBlock.SLOPE);
		int verticality = slope == BeltSlope.DOWNWARD ? -1 : slope == BeltSlope.UPWARD ? 1 : 0;
		state.slopeAlongX = beltFacing.getAxis() == Direction.Axis.X;

		List<TransportedItemStack> all = new ArrayList<>(inventory.getTransportedItems());
		if (inventory.getLazyClientItem() != null)
			all.add(inventory.getLazyClientItem());

		Minecraft mc = Minecraft.getInstance();
		Frustum frustum = be.getLevel() == mc.level ? mc.gameRenderer.getMainCamera()
			.getCullFrustum() : null;

		BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
		for (TransportedItemStack transported : all) {
			if (transported.stack.isEmpty())
				continue;
			float offset = Mth.lerp(partialTicks, transported.prevBeltPosition, transported.beltPosition);
			float sideOffset = Mth.lerp(partialTicks, transported.prevSideOffset, transported.sideOffset);
			if (be.getSpeed() == 0) {
				offset = transported.beltPosition;
				sideOffset = transported.sideOffset;
			}

			float verticalMovement = offset < .5 ? 0 : verticality * (Math.min(offset, be.beltLength - .5f) - .5f);
			Vec3 offsetVec = Vec3.atLowerCornerOf(directionVec)
				.scale(offset)
				.add(0, verticalMovement, 0);

			boolean alongX = beltFacing.getClockWise()
				.getAxis() == Direction.Axis.X;
			if (!alongX)
				sideOffset *= -1;

			Vec3 itemPos = beltStartOffset.add(Vec3.atLowerCornerOf(be.getBlockPos()))
				.add(offsetVec);
			if (frustum != null && shouldCullItem(itemPos.x, itemPos.y, itemPos.z, frustum))
				continue;

			ItemEntry entry = new ItemEntry();
			entry.x = (float) offsetVec.x + (alongX ? sideOffset : 0);
			entry.y = (float) offsetVec.y;
			entry.z = (float) offsetVec.z + (alongX ? 0 : sideOffset);
			entry.onSlope = slope != BeltSlope.HORIZONTAL && Mth.clamp(offset, .5f, be.beltLength - .5f) == offset;
			boolean tiltForward = (slope == BeltSlope.DOWNWARD
				^ beltFacing.getAxisDirection() == AxisDirection.POSITIVE) == (beltFacing.getAxis() == Direction.Axis.Z);
			entry.slopeAngle = entry.onSlope ? tiltForward ? -45 : 45 : 0;

			int segment = (int) Math.floor(offset);
			int rise = Mth.clamp(segment, 0, be.beltLength - 1) * verticality;
			mutablePos.set(be.getBlockPos())
				.move(directionVec.getX() * segment, rise, directionVec.getZ() * segment);
			entry.light = LevelRenderer.getLightCoords(be.getLevel(), mutablePos);

			entry.upright = BeltHelper.isItemUpright(transported.stack);
			if (entry.upright) {
				Vec3 diff = BeltHelper.getVectorForOffset(be, offset)
					.subtract(cameraPosition);
				entry.uprightYRot = (float) (Mth.atan2(diff.x, diff.z) + Math.PI);
			}
			entry.angle = transported.angle;
			entry.box = PackageItem.isPackage(transported.stack);
			entry.worldX = itemPos.x;
			entry.worldY = itemPos.y;
			entry.worldZ = itemPos.z;
			entry.count = itemPos.distanceTo(cameraPosition) < 16
				? Mth.log2(Math.max(transported.stack.getCount(), 1)) / 2
				: 0;
			itemModelResolver.updateForTopItem(entry.item, transported.stack, ItemDisplayContext.FIXED, be.getLevel(),
				null, transported.angle);
			state.items.add(entry);
		}
	}

	private static void submitItems(BeltRenderState state, PoseStack ms, SubmitNodeCollector collector,
		Frustum frustum) {
		if (state.items.isEmpty())
			return;
		ms.pushPose();
		ms.translate(state.itemStartX, state.itemStartY, state.itemStartZ);
		for (ItemEntry entry : state.items) {
			if (shouldCullItem(entry.worldX, entry.worldY, entry.worldZ, frustum))
				continue;
			submitItem(entry, state.slopeAlongX, ms, collector);
		}
		ms.popPose();
	}

	private static boolean shouldCullItem(double x, double y, double z, Frustum frustum) {
		return !frustum.isVisible(new AABB(x - .25, y - .25, z - .25, x + .25, y + .25, z + .25));
	}

	private static void submitItem(ItemEntry entry, boolean slopeAlongX, PoseStack ms, SubmitNodeCollector collector) {
		ms.pushPose();
		ms.translate(0, entry.angle / 512f / 64f, 0);
		ms.translate(entry.x, entry.y, entry.z);

		boolean blockItem = entry.item.usesBlockLight();
		boolean renderUpright = entry.upright;
		Random r = new Random(entry.angle);

		if (!renderUpright)
			ms.mulPose((slopeAlongX ? Axis.ZP : Axis.XP).rotationDegrees(entry.slopeAngle));
		if (entry.onSlope)
			ms.translate(0, 1 / 8f, 0);

		if (renderUpright) {
			ms.mulPose(Axis.YP.rotation(entry.uprightYRot));
			ms.translate(0, 3 / 32d, 1 / 16f);
		}

		for (int i = 0; i <= entry.count; i++) {
			ms.pushPose();
			ms.mulPose(Axis.YP.rotationDegrees(entry.angle));
			if (!blockItem && !renderUpright) {
				ms.translate(0, -.09375, 0);
				ms.mulPose(Axis.XP.rotationDegrees(90));
			}
			if (blockItem && !entry.box)
				ms.translate(r.nextFloat() * .0625f * i, 0, r.nextFloat() * .0625f * i);
			if (entry.box) {
				ms.translate(0, 4 / 16f, 0);
				ms.scale(1.5f, 1.5f, 1.5f);
			} else
				ms.scale(.5f, .5f, .5f);
			entry.item.submit(ms, collector, entry.light, OverlayTexture.NO_OVERLAY, 0);
			ms.popPose();

			if (!renderUpright) {
				if (!blockItem)
					ms.mulPose(Axis.YP.rotationDegrees(10));
				ms.translate(0, blockItem ? 1 / 64d : 1 / 16d, 0);
			} else
				ms.translate(0, 0, -1 / 16f);
		}

		ms.popPose();
	}

	@Override
	public void submit(BeltRenderState state, PoseStack ms, SubmitNodeCollector collector, CameraRenderState camera) {
		if (!state.valid)
			return;
		submitItems(state, ms, collector, camera.cullFrustum);

		BlockState blockState = state.belt;
		BeltSlope beltSlope = blockState.getValue(BeltBlock.SLOPE);
		Direction facing = blockState.getValue(BeltBlock.HORIZONTAL_FACING);
		int light = state.lightCoords;

		boolean diagonal = beltSlope.isDiagonal();
		boolean sideways = beltSlope == BeltSlope.SIDEWAYS;

		if (!state.visualized) {
			PoseStack localTransforms = new PoseStack();
			localTransforms.rotateAround(rotation(blockState), .5f, .5f, .5f);

			for (boolean bottom : Iterate.trueAndFalse) {
				SuperByteBuffer beltBuffer = CachedBuffers.partial(getBeltPartial(blockState, bottom), blockState)
					.light(light);

				SpriteShiftEntry spriteShift = getSpriteShiftEntry(state.color, diagonal, bottom);

				float speed = state.speed;
				if (speed != 0 || state.color != null) {
					float spriteSize = spriteShift.getTarget()
						.getV1()
						- spriteShift.getTarget()
							.getV0();
					double scroll =
						scrollDirection(blockState) * speed * state.renderTime / (31.5 * 16) + (bottom ? 0.5 : 0.0);
					scroll = scroll - Math.floor(scroll);
					beltBuffer.shiftUVScrolling(spriteShift, (float) (scroll * spriteSize * scrollSize(diagonal)));
				}

				beltBuffer.transform(localTransforms)
					.submit(ms, collector);

				if (diagonal)
					break;
			}
		}

		if (state.covered && !state.visualized) {
			boolean coverAlongX = facing.getAxis() == Direction.Axis.X;
			CachedBuffers.partial(coverAlongX ? AllPartialModels.ANDESITE_BELT_COVER_X
				: AllPartialModels.ANDESITE_BELT_COVER_Z, blockState)
				.light(light)
				.submit(ms, collector);
		}

		if (state.hasPulley && !state.visualized) {
			Direction dir = sideways ? Direction.UP : facing.getClockWise();
			SuperByteBuffer pulley = CachedBuffers.partial(AllPartialModels.BELT_PULLEY, blockState)
				.rotateCentered(state.pulleyAngle, state.axis)
				.center();
			if (dir.getAxis() == Direction.Axis.X)
				pulley.rotateYDegrees(90);
			if (dir.getAxis() == Direction.Axis.Y)
				pulley.rotateXDegrees(90);
			pulley.rotateXDegrees(90)
				.uncenter()
				.light(light)
				.color(state.tint)
				.submit(ms, collector);
		}
	}

	static Quaternionf rotation(BlockState blockState) {
		BeltSlope slope = blockState.getValue(BeltBlock.SLOPE);
		boolean sideways = slope == BeltSlope.SIDEWAYS;
		return new Quaternionf()
			.rotationY(Mth.DEG_TO_RAD * (AngleHelper.horizontalAngle(blockState.getValue(BeltBlock.HORIZONTAL_FACING))
				+ (slope == BeltSlope.UPWARD ? 180 : 0) + (sideways ? 270 : 0)))
			.rotateZ(sideways ? Mth.HALF_PI : 0)
			.rotateX(!slope.isDiagonal() && slope != BeltSlope.HORIZONTAL ? Mth.HALF_PI : 0);
	}

	static int scrollDirection(BlockState blockState) {
		BeltSlope slope = blockState.getValue(BeltBlock.SLOPE);
		Direction facing = blockState.getValue(BeltBlock.HORIZONTAL_FACING);
		boolean alongX = facing.getAxis() == Direction.Axis.X;
		boolean diagonal = slope.isDiagonal();
		boolean sideways = slope == BeltSlope.SIDEWAYS;
		boolean reversed = diagonal && (slope == BeltSlope.DOWNWARD ^ alongX) || !sideways && !diagonal && alongX
			|| sideways && facing.getAxisDirection() == AxisDirection.NEGATIVE;
		return facing.getAxisDirection()
			.getStep() * (reversed ? -1 : 1);
	}

	static float scrollSize(boolean diagonal) {
		return diagonal ? 3f / 8f : 0.5f;
	}

	static Partial getBeltPartial(BlockState blockState, boolean bottom) {
		BeltSlope slope = blockState.getValue(BeltBlock.SLOPE);
		BeltPart part = blockState.getValue(BeltBlock.PART);
		boolean flipped = slope == BeltSlope.DOWNWARD || slope == BeltSlope.VERTICAL
			&& blockState.getValue(BeltBlock.HORIZONTAL_FACING)
				.getAxisDirection() == AxisDirection.POSITIVE;
		return getBeltPartial(slope.isDiagonal(), part == (flipped ? BeltPart.END : BeltPart.START),
			part == (flipped ? BeltPart.START : BeltPart.END), bottom);
	}

	public static SpriteShiftEntry getSpriteShiftEntry(@Nullable DyeColor color, boolean diagonal, boolean bottom) {
		if (color != null) {
			return (diagonal ? AllSpriteShifts.DYED_DIAGONAL_BELTS
				: bottom ? AllSpriteShifts.DYED_OFFSET_BELTS : AllSpriteShifts.DYED_BELTS).get(color);
		} else
			return diagonal ? AllSpriteShifts.BELT_DIAGONAL
				: bottom ? AllSpriteShifts.BELT_OFFSET : AllSpriteShifts.BELT;
	}

	public static Partial getBeltPartial(boolean diagonal, boolean start, boolean end, boolean bottom) {
		if (diagonal) {
			if (start)
				return AllPartialModels.BELT_DIAGONAL_START;
			if (end)
				return AllPartialModels.BELT_DIAGONAL_END;
			return AllPartialModels.BELT_DIAGONAL_MIDDLE;
		} else if (bottom) {
			if (start)
				return AllPartialModels.BELT_START_BOTTOM;
			if (end)
				return AllPartialModels.BELT_END_BOTTOM;
			return AllPartialModels.BELT_MIDDLE_BOTTOM;
		} else {
			if (start)
				return AllPartialModels.BELT_START;
			if (end)
				return AllPartialModels.BELT_END;
			return AllPartialModels.BELT_MIDDLE;
		}
	}

}
