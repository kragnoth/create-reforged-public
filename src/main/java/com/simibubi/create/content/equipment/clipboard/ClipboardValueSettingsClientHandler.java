package com.simibubi.create.content.equipment.clipboard;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.Create;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsClient;
import com.simibubi.create.foundation.lib.outliner.Outliner;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShapeRenderer;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.ExtractBlockOutlineRenderStateEvent;
import net.neoforged.neoforge.client.event.SubmitCustomGeometryEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class ClipboardValueSettingsClientHandler {

	private static @Nullable BlockPos outlined;

	@SubscribeEvent
	static void clientTick(ClientTickEvent.Post event) {
		outlined = null;
		Minecraft mc = Minecraft.getInstance();
		if (mc.level == null || mc.player == null || mc.player.isSpectator())
			return;
		if (!(mc.hitResult instanceof BlockHitResult target) || target.getType() != HitResult.Type.BLOCK)
			return;
		if (!mc.player.getMainHandItem()
			.is(AllBlocks.CLIPBOARD.asItem()))
			return;
		BlockPos pos = target.getBlockPos();
		if (!(mc.level.getBlockEntity(pos) instanceof SmartBlockEntity smartBE))
			return;

		if (smartBE instanceof ClipboardBlockEntity) {
			outlined = pos;
			ValueSettingsClient.INSTANCE.showHoverTip(List.of(CreateLang.translateDirect("clipboard.actions"),
				CreateLang.translateDirect("clipboard.copy_other_clipboard", Component.keybind("key.use"))));
			return;
		}

		List<ClipboardCloneable> cloneables = new ArrayList<>();
		for (BlockEntityBehaviour behaviour : smartBE.getAllBehaviours())
			if (behaviour instanceof ClipboardCloneable cc)
				cloneables.add(cc);
		if (smartBE instanceof ClipboardCloneable cc)
			cloneables.add(cc);

		boolean canCopy = cloneables.stream()
			.anyMatch(cc -> cc.writeToClipboard(mc.level.registryAccess(), new CompoundTag(), target.getDirection()));
		if (canCopy)
			outlined = pos;

		ClipboardContent content = mc.player.getMainHandItem()
			.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT.get(), ClipboardContent.EMPTY);
		CompoundTag copied = content.copiedValues()
			.orElse(null);
		boolean canPaste = copied != null && cloneables.stream()
			.anyMatch(cc -> cc.readFromClipboard(mc.level.registryAccess(),
				copied.getCompoundOrEmpty(cc.getClipboardKey()), mc.player, target.getDirection(), true));

		if (!canCopy && !canPaste)
			return;

		List<MutableComponent> tip = new ArrayList<>();
		tip.add(CreateLang.translateDirect("clipboard.actions"));
		if (canCopy)
			tip.add(CreateLang.translateDirect("clipboard.to_copy", Component.keybind("key.use")));
		if (canPaste)
			tip.add(CreateLang.translateDirect("clipboard.to_paste", Component.keybind("key.attack")));
		ValueSettingsClient.INSTANCE.showHoverTip(tip);
	}

	@SubscribeEvent
	static void hideVanillaBlockSelection(ExtractBlockOutlineRenderStateEvent event) {
		if (outlined != null)
			event.setCanceled(true);
	}

	@SubscribeEvent
	static void drawCustomBlockSelection(SubmitCustomGeometryEvent event) {
		Minecraft mc = Minecraft.getInstance();
		if (outlined == null || mc.level == null || mc.options.hideGui)
			return;
		VoxelShape shape = mc.level.getBlockState(outlined)
			.getShape(mc.level, outlined);
		if (shape.isEmpty())
			return;
		PoseStack ms = event.getPoseStack();
		ms.pushPose();
		ms.translate(Vec3.atLowerCornerOf(outlined)
			.subtract(event.getLevelRenderState().cameraRenderState.pos));
		event.getSubmitNodeCollector()
			.submitCustomGeometry(ms, RenderTypes.lines(), (pose, buffer) -> {
				PoseStack local = new PoseStack();
				local.last()
					.set(pose);
				ShapeRenderer.renderShape(local, buffer, shape, 0, 0, 0, 0x66FFFFFF, Outliner.LINE_PIXELS);
			});
		ms.popPose();
	}

}
