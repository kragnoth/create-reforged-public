package com.simibubi.create.content.equipment.hats;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.Create;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfo;
import com.simibubi.create.content.trains.schedule.hat.TrainHatInfoReloadListener;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.model.EntityModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.util.Mth;
import net.minecraft.util.context.ContextKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.PlayerModelType;
import net.minecraft.world.level.block.Blocks;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.renderstate.RegisterRenderStateModifiersEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class CreateHatArmorLayer<S extends LivingEntityRenderState, M extends EntityModel<? super S>>
	extends RenderLayer<S, M> {

	private record Hat(Partial model, TrainHatInfo info) {}

	private static final ContextKey<Hat> HAT = new ContextKey<>(Create.asResource("hat"));

	public CreateHatArmorLayer(RenderLayerParent<S, M> renderer) {
		super(renderer);
	}

	@Override
	public void submit(PoseStack ms, SubmitNodeCollector collector, int light, S state, float yRot, float xRot) {
		Hat hat = state.getRenderData(HAT);
		if (hat == null)
			return;

		TrainHatInfo info = hat.info();
		List<ModelPart> partsToHead = getPartsToHead(info, getParentModel().root());

		ms.pushPose();
		partsToHead.forEach(part -> part.translateAndRotate(ms));

		ModelPart.Cube cube = getCube(partsToHead.get(partsToHead.size() - 1), info.cubeIndex());
		if (cube != null) {
			ms.translate(info.offset().x / 16.0F, (cube.minY - cube.maxY + info.offset().y) / 16.0F,
				info.offset().z / 16.0F);
			float max = (float) (Math.max(cube.maxX - cube.minX, cube.maxZ - cube.minZ) / 8.0F * info.scale());
			ms.scale(max, max, max);
		}

		ms.scale(1, -1, -1);
		ms.translate(0, -2.25F / 16.0F, 0);
		ms.mulPose(Axis.XP.rotationDegrees(-8.5F));
		CachedBuffers.partial(hat.model(), Blocks.AIR.defaultBlockState())
			.disableDiffuse()
			.light(light)
			.submit(ms, collector);
		ms.popPose();
	}

	private static List<ModelPart> getPartsToHead(TrainHatInfo info, ModelPart root) {
		List<String[]> paths = new ArrayList<>();
		root.visit(new PoseStack(), (pose, path, index, cube) -> {
			if (!path.isEmpty())
				paths.add(path.substring(1)
					.split("/"));
		});

		List<String> chain = new ArrayList<>();
		if (info.part()
			.isEmpty()) {
			if (root.hasChild("head_parts"))
				chain.add("head_parts");
		} else {
			for (String name : info.part()
				.split("/"))
				descend(paths, chain, name);
		}
		if (chain.isEmpty() && !descend(paths, chain, "head"))
			descend(paths, chain, "body");

		List<ModelPart> parts = new ArrayList<>();
		parts.add(root);
		ModelPart part = root;
		for (String name : chain) {
			part = part.getChild(name);
			parts.add(part);
		}
		return parts;
	}

	private static boolean descend(List<String[]> paths, List<String> chain, String name) {
		String[] best = null;
		int depth = Integer.MAX_VALUE;
		for (String[] path : paths) {
			if (path.length <= chain.size() || !startsWith(path, chain))
				continue;
			for (int i = chain.size(); i < path.length && i < depth; i++) {
				if (path[i].equals(name)) {
					best = path;
					depth = i;
				}
			}
		}
		if (best == null)
			return false;
		for (int i = chain.size(); i <= depth; i++)
			chain.add(best[i]);
		return true;
	}

	private static boolean startsWith(String[] path, List<String> chain) {
		for (int i = 0; i < chain.size(); i++)
			if (!path[i].equals(chain.get(i)))
				return false;
		return true;
	}

	private static ModelPart.@Nullable Cube getCube(ModelPart part, int index) {
		if (part.isEmpty())
			return null;
		List<ModelPart.Cube> cubes = new ArrayList<>();
		part.visit(new PoseStack(), (pose, path, i, cube) -> {
			if (path.isEmpty())
				cubes.add(cube);
		});
		return cubes.isEmpty() ? null : cubes.get(Mth.clamp(index, 0, cubes.size() - 1));
	}


	@SubscribeEvent
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static void addLayers(EntityRenderersEvent.AddLayers event) {
		for (PlayerModelType skin : event.getSkins()) {
			AvatarRenderer<?> renderer = event.getPlayerRenderer(skin);
			if (renderer != null)
				renderer.addLayer(new CreateHatArmorLayer(renderer));
		}
		for (EntityType<?> type : event.getEntityTypes()) {
			EntityRenderer<?, ?> renderer = event.getRenderer(type);
			if (renderer instanceof LivingEntityRenderer living)
				living.addLayer(new CreateHatArmorLayer(living));
		}
	}

	@SubscribeEvent
	@SuppressWarnings({ "unchecked", "rawtypes" })
	public static void extract(RegisterRenderStateModifiersEvent event) {
		event.registerEntityModifier((Class) LivingEntityRenderer.class,
			(Entity entity, EntityRenderState state) -> {
				if (!(entity instanceof LivingEntity living))
					return;
				Partial hat = EntityHats.getHatFor(living);
				if (hat != null)
					state.setRenderData(HAT, new Hat(hat, TrainHatInfoReloadListener.getHatInfoFor(living)));
			});
	}

}
