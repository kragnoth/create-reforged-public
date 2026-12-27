package com.simibubi.create.foundation.item.render;

import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.foundation.lib.render.CachedBuffers;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.rendertype.RenderType;
import net.minecraft.client.renderer.special.SpecialModelRenderer;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.cuboid.ItemTransforms;
import net.minecraft.core.component.DataComponents;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.client.event.RegisterItemModelsEvent;

public class PartialItemModel implements ItemModel {

	@FunctionalInterface
	public interface PartsRenderer {
		void render(Frame frame, PoseStack ms);
	}

	public record Frame(ItemStack stack, ItemDisplayContext context, @Nullable LivingEntity holder,
		SubmitNodeCollector collector, int light, int overlay) {

		public boolean firstPerson() {
			return context.firstPerson();
		}

		public void part(Partial partial, PoseStack ms) {
			part(partial, ms, light, null);
		}

		public void part(Partial partial, PoseStack ms, int light, @Nullable RenderType type) {
			ms.pushPose();
			ms.translate(-.5f, -.5f, -.5f);
			var buffer = CachedBuffers.partial(partial, Blocks.AIR.defaultBlockState())
				.light(light)
				.overlay(overlay);
			if (type == null)
				buffer.submit(ms, collector);
			else
				buffer.submit(ms, collector, type);
			ms.popPose();
		}
	}

	private final ItemModel base;
	private final ItemTransforms transforms;
	private final Special special;

	private PartialItemModel(ItemModel base, ItemTransforms transforms, PartsRenderer renderer) {
		this.base = base;
		this.transforms = transforms;
		this.special = new Special(renderer);
	}

	public static void register(RegisterItemModelsEvent event, Identifier type, PartsRenderer renderer) {
		event.register(type, codec(renderer));
	}

	public static void applyTransform(ItemStack stack, ItemDisplayContext context, PoseStack ms) {
		Identifier id = stack.get(DataComponents.ITEM_MODEL);
		if (id == null || !(Minecraft.getInstance()
			.getModelManager()
			.getItemModel(id) instanceof PartialItemModel model))
			return;
		model.transforms.getTransform(context)
			.apply(context.leftHand(), ms.last());
		ms.translate(.5f, .5f, .5f);
	}

	@Override
	public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
		ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
		output.appendModelIdentityElement(this);
		base.update(output, item, resolver, displayContext, level, owner, seed);
		output.setAnimated();
		ItemStackRenderState.LayerRenderState layer = output.newLayer();
		layer.setItemTransform(transforms.getTransform(displayContext));
		layer.setupSpecialModel(special,
			new Argument(item, displayContext, owner == null ? null : owner.asLivingEntity()));
	}

	private record Argument(ItemStack stack, ItemDisplayContext context, @Nullable LivingEntity holder) {
	}

	private record Special(PartsRenderer renderer) implements SpecialModelRenderer<Argument> {

		@Override
		public void submit(@Nullable Argument argument, PoseStack ms, SubmitNodeCollector collector, int light,
			int overlay, boolean hasFoil, int outlineColor) {
			if (argument == null)
				return;
			ms.pushPose();
			ms.translate(.5f, .5f, .5f);
			renderer.render(
				new Frame(argument.stack, argument.context, argument.holder, collector, light, overlay), ms);
			ms.popPose();
		}

		@Override
		public void getExtents(Consumer<Vector3fc> output) {
		}

		@Override
		public @Nullable Argument extractArgument(ItemStack stack) {
			return null;
		}
	}

	private static MapCodec<Unbaked> codec(PartsRenderer renderer) {
		MapCodec<Unbaked>[] self = new MapCodec[1];
		self[0] = Identifier.CODEC.fieldOf("model")
			.xmap(model -> new Unbaked(model, renderer, self), Unbaked::model);
		return self[0];
	}

	public record Unbaked(Identifier model, PartsRenderer renderer, MapCodec<Unbaked>[] codec)
		implements ItemModel.Unbaked {

		@Override
		public MapCodec<Unbaked> type() {
			return codec[0];
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			resolver.markDependency(model);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
			ItemModel base =
				new CuboidItemModelWrapper.Unbaked(model, Optional.empty(), List.of()).bake(context, transformation);
			return new PartialItemModel(base, context.blockModelBaker()
				.getModel(model)
				.getTopTransforms(), renderer);
		}
	}

}
