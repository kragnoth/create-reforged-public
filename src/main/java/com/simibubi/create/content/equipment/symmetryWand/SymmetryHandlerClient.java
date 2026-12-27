package com.simibubi.create.content.equipment.symmetryWand;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.symmetryWand.mirror.CrossPlaneMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.EmptyMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.PlaneMirror;
import com.simibubi.create.content.equipment.symmetryWand.mirror.SymmetryMirror;
import com.simibubi.create.foundation.item.render.PartialItemModel;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.LevelRenderer;
import net.minecraft.client.renderer.Sheets;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class SymmetryHandlerClient {

	private static int tickCounter = 0;

	@SubscribeEvent
	static void registerItemModel(RegisterItemModelsEvent event) {
		PartialItemModel.register(event, Create.asResource("wand_of_symmetry"), SymmetryHandlerClient::renderItem);
	}

	private static void renderItem(PartialItemModel.Frame frame, PoseStack ms) {
		float worldTime = AnimationTickHolder.getRenderTime() / 20;
		int maxLight = LightCoordsUtil.FULL_BRIGHT;

		frame.part(AllPartialModels.SYMMETRY_WAND_CORE, ms, maxLight, null);
		frame.part(AllPartialModels.SYMMETRY_WAND_CORE_GLOW, ms, maxLight, Sheets.translucentBlockItemSheet());

		ms.translate(0, Mth.sin(worldTime) * .05f, 0);
		ms.mulPose(Axis.YP.rotationDegrees(worldTime * -10 % 360));
		frame.part(AllPartialModels.SYMMETRY_WAND_BITS, ms, maxLight, Sheets.translucentBlockItemSheet());
	}

	static void openScreen(ItemStack wand, InteractionHand hand) {
		Minecraft.getInstance()
			.setScreen(new SymmetryWandScreen(wand, hand));
	}

	private static Partial getModel(SymmetryMirror mirror) {
		if (mirror instanceof PlaneMirror)
			return AllPartialModels.SYMMETRY_PLANE;
		return mirror instanceof CrossPlaneMirror ? AllPartialModels.SYMMETRY_CROSSPLANE
			: AllPartialModels.SYMMETRY_TRIPLEPLANE;
	}

	private static float getModelAngle(SymmetryMirror mirror) {
		if (mirror instanceof PlaneMirror)
			return mirror.getOrientation() == PlaneMirror.Align.XY ? 0 : 90;
		return mirror instanceof CrossPlaneMirror && mirror.getOrientation() != CrossPlaneMirror.Align.Y ? 45 : 0;
	}

	@SubscribeEvent
	static void onRenderWorld(SubmitCustomGeometryEvent event) {
		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null)
			return;
		Vec3 view = event.getLevelRenderState().cameraRenderState.pos;
		PoseStack ms = event.getPoseStack();

		for (int i = 0; i < Inventory.getSelectionSize(); i++) {
			SymmetryMirror mirror = getActiveMirror(player.getInventory()
				.getItem(i));
			if (mirror == null)
				continue;

			BlockPos pos = BlockPos.containing(mirror.getPosition());
			float yShift = Mth.sin(AnimationTickHolder.getRenderTime() / 16f) / 5f;

			ms.pushPose();
			ms.translate(pos.getX() - view.x(), pos.getY() - view.y() + yShift + .2f, pos.getZ() - view.z());
			ms.translate(.5f, .5f, .5f);
			ms.mulPose(Axis.YP.rotationDegrees(getModelAngle(mirror)));
			ms.translate(-.5f, -.5f, -.5f);
			CachedBuffers.partial(getModel(mirror), Blocks.AIR.defaultBlockState())
				.light(LevelRenderer.getLightCoords(player.level(), pos))
				.submit(ms, event.getSubmitNodeCollector());
			ms.popPose();
		}
	}

	private static SymmetryMirror getActiveMirror(ItemStack stack) {
		if (!stack.is(AllItems.WAND_OF_SYMMETRY.get()) || !SymmetryWandItem.isEnabled(stack))
			return null;
		SymmetryMirror mirror = SymmetryWandItem.getMirror(stack);
		return mirror instanceof EmptyMirror ? null : mirror;
	}

	@SubscribeEvent
	static void onClientTick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.isPaused() || ++tickCounter % 10 != 0)
			return;
		for (int i = 0; i < Inventory.getSelectionSize(); i++) {
			SymmetryMirror mirror = getActiveMirror(mc.player.getInventory()
				.getItem(i));
			if (mirror == null)
				continue;
			RandomSource random = mc.level.getRandom();
			Vec3 pos = mirror.getPosition()
				.add(0.5 + (random.nextDouble() - 0.5) * 0.3, 1 / 4d, 0.5 + (random.nextDouble() - 0.5) * 0.3);
			mc.level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 0, random.nextDouble() / 8f, 0);
		}
	}

	public static void drawEffect(BlockPos from, BlockPos to) {
		ClientLevel level = Minecraft.getInstance().level;
		RandomSource random = level.getRandom();

		Vec3 start = Vec3.atCenterOf(from);
		Vec3 diff = Vec3.atCenterOf(to)
			.subtract(start);
		Vec3 step = diff.normalize()
			.scale(.8f);
		int steps = step.lengthSqr() == 0 ? 0 : (int) (diff.length() / step.length());

		for (int i = 3; i < steps - 1; i++) {
			Vec3 pos = start.add(step.scale(i));
			level.addParticle(new DustParticleOptions(0xFFFFFF, 1), pos.x, pos.y, pos.z, 0,
				random.nextDouble() * -40f, 0);
		}

		Vec3 pos = start.add(step.scale(2));
		level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 0, random.nextDouble() / 32f, 0);
		pos = start.add(step.scale(steps));
		level.addParticle(ParticleTypes.END_ROD, pos.x, pos.y, pos.z, 0, random.nextDouble() / 32f, 0);
	}

}
