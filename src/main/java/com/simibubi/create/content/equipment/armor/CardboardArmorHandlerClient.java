package com.simibubi.create.content.equipment.armor;

import java.util.List;

import com.mojang.blaze3d.vertex.PoseStack;
import com.simibubi.create.AllItems;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.Create;
import com.simibubi.create.content.logistics.box.PackageRenderer;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;

import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.RenderPlayerEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class CardboardArmorHandlerClient {

	private record Box(int id, float yaw, float movement, boolean onGround) {}

	private static final ContextKey<Box> BOX = new ContextKey<>(Create.asResource("cardboard_box"));

	@SubscribeEvent
	public static void clientSetup(FMLClientSetupEvent event) {
		event.enqueueWork(() -> {
			for (var item : List.of(AllItems.CARDBOARD_HELMET, AllItems.CARDBOARD_CHESTPLATE, AllItems.CARDBOARD_LEGGINGS,
				AllItems.CARDBOARD_BOOTS))
				ItemDescription.useKey(item.get(), "item.create.cardboard_armor");
		});
	}

	@SubscribeEvent
	public static void extract(RegisterRenderStateModifiersEvent event) {
		event.registerAvatarEntityModifier(new net.neoforged.neoforge.client.renderstate.AvatarRenderStateModifier() {
			@Override
			public <T extends Avatar & net.minecraft.client.entity.ClientAvatarEntity> void accept(T avatar,
				AvatarRenderState state) {
				state.setRenderData(BOX, null);
				if (!(avatar instanceof Player player) || !CardboardArmorHandler.testForStealth(player))
					return;
				float movement = (float) player.position()
					.subtract(player.xo, player.yo, player.zo)
					.length();
				float yaw = Mth.lerp(state.partialTick, player.yRotO, player.getYRot());
				state.setRenderData(BOX, new Box(player.getId(), yaw, movement, player.onGround()));
			}
		});
	}

	@SubscribeEvent(priority = EventPriority.HIGH)
	public static void playerRendersAsBoxWhenSneaking(RenderPlayerEvent.Pre<?> event) {
		AvatarRenderState state = event.getRenderState();
		Box box = state.getRenderData(BOX);
		if (box == null)
			return;

		List<Partial> packages = AllPartialModels.PACKAGES_TO_HIDE_AS;
		if (packages.isEmpty())
			return;
		event.setCanceled(true);

		PoseStack ms = event.getPoseStack();
		ms.pushPose();

		Vec3 renderOffset = event.getRenderer()
			.getRenderOffset(state);
		ms.translate(0, -renderOffset.y, 0);

		if (box.onGround())
			ms.translate(0, Math.min(
				Math.abs(Mth.cos((AnimationTickHolder.getRenderTime() % 256) / 2.0f)) * -renderOffset.y,
				box.movement() * 5), 0);

		ms.scale(state.scale, state.scale, state.scale);

		Partial model = packages.get(Math.floorMod(box.id() * 31, packages.size()));
		PackageRenderer.renderBox(box.id(), box.yaw(), ms, event.getSubmitNodeCollector(), state.lightCoords, model);
		ms.popPose();
	}

}
