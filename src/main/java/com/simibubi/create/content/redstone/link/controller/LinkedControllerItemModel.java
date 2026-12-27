package com.simibubi.create.content.redstone.link.controller;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

import org.joml.Matrix4f;
import org.joml.Matrix4fc;
import org.joml.Vector3fc;
import org.jspecify.annotations.Nullable;

import com.google.common.base.Suppliers;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllItems;
import com.simibubi.create.Create;
import com.simibubi.create.content.redstone.link.controller.LinkedControllerClientHandler.Mode;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.block.dispatch.BlockModelRotation;
import net.minecraft.client.renderer.item.CuboidItemModelWrapper;
import net.minecraft.client.renderer.item.ItemModel;
import net.minecraft.client.renderer.item.ItemModelResolver;
import net.minecraft.client.renderer.item.ItemStackRenderState;
import net.minecraft.client.renderer.item.ModelRenderProperties;
import net.minecraft.client.resources.model.ModelBaker;
import net.minecraft.client.resources.model.ResolvableModel;
import net.minecraft.client.resources.model.ResolvedModel;
import net.minecraft.client.resources.model.geometry.QuadCollection;
import net.minecraft.client.resources.model.sprite.TextureSlots;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ItemOwner;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;

public class LinkedControllerItemModel implements ItemModel {

	private static final Identifier BASE = Create.asResource("item/linked_controller/item");
	private static final Identifier POWERED = Create.asResource("item/linked_controller/powered");
	private static final Identifier BUTTON = Create.asResource("item/linked_controller/button");

	private static final float[][] BUTTON_OFFSETS = { { 2, 8 }, { 6, 8 }, { 4, 10 }, { 4, 6 }, { 3, 3 }, { 5, 3 } };

	static final LerpedFloat equipProgress = LerpedFloat.linear()
		.startWithValue(0);
	static final List<LerpedFloat> buttons = new ArrayList<>(6);

	static {
		for (int i = 0; i < 6; i++)
			buttons.add(LerpedFloat.linear()
				.startWithValue(0));
	}

	private static @Nullable Lectern lectern;

	private record Lectern(boolean active, boolean renderDepression) {
	}

	private record Part(QuadCollection quads, Supplier<Vector3fc[]> extents) {
		static Part bake(ModelBaker baker, Identifier id) {
			ResolvedModel model = baker.getModel(id);
			TextureSlots slots = model.getTopTextureSlots();
			QuadCollection quads = model.bakeTopGeometry(slots, baker, BlockModelRotation.IDENTITY);
			return new Part(quads, Suppliers.memoize(() -> CuboidItemModelWrapper.computeExtents(quads.getAll())));
		}
	}

	private final Part base;
	private final Part powered;
	private final Part button;
	private final ModelRenderProperties properties;
	private final Matrix4fc transformation;

	private LinkedControllerItemModel(Part base, Part powered, Part button, ModelRenderProperties properties,
		Matrix4fc transformation) {
		this.base = base;
		this.powered = powered;
		this.button = button;
		this.properties = properties;
		this.transformation = transformation;
	}

	static void tick() {
		if (Minecraft.getInstance()
			.isPaused())
			return;

		boolean active = LinkedControllerClientHandler.MODE != Mode.IDLE;
		equipProgress.chase(active ? 1 : 0, .2f, Chaser.EXP);
		equipProgress.tickChaser();

		if (!active)
			return;

		for (int i = 0; i < buttons.size(); i++) {
			LerpedFloat lerpedFloat = buttons.get(i);
			lerpedFloat.chase(LinkedControllerClientHandler.currentlyPressed.contains(i) ? 1 : 0, .4f, Chaser.EXP);
			lerpedFloat.tickChaser();
		}
	}

	static void resetButtons() {
		for (LerpedFloat button : buttons)
			button.startWithValue(0);
	}

	public static void updateInLectern(ItemModelResolver resolver, ItemStackRenderState output, ItemStack stack,
		@Nullable ClientLevel level, boolean active, boolean renderDepression) {
		lectern = new Lectern(active, renderDepression);
		try {
			resolver.updateForTopItem(output, stack, ItemDisplayContext.NONE, level, null, 0);
		} finally {
			lectern = null;
		}
	}

	@Override
	public void update(ItemStackRenderState output, ItemStack item, ItemModelResolver resolver,
		ItemDisplayContext displayContext, @Nullable ClientLevel level, @Nullable ItemOwner owner, int seed) {
		float pt = AnimationTickHolder.getPartialTicks();
		Matrix4f frame = new Matrix4f();
		boolean active;
		boolean renderDepression;

		Lectern inLectern = lectern;
		if (inLectern != null) {
			active = inLectern.active;
			renderDepression = inLectern.renderDepression;
		} else {
			Minecraft mc = Minecraft.getInstance();
			LocalPlayer player = mc.player;
			active = false;
			if (player != null) {
				boolean rightHanded = mc.options.mainHand()
					.get() == HumanoidArm.RIGHT;
				ItemDisplayContext mainHand =
					rightHanded ? ItemDisplayContext.FIRST_PERSON_RIGHT_HAND : ItemDisplayContext.FIRST_PERSON_LEFT_HAND;
				ItemDisplayContext offHand =
					rightHanded ? ItemDisplayContext.FIRST_PERSON_LEFT_HAND : ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
				boolean noControllerInMain = !player.getMainHandItem()
					.is(AllItems.LINKED_CONTROLLER.get());

				if (displayContext == mainHand || (displayContext == offHand && noControllerInMain)) {
					float equip = equipProgress.getValue(pt);
					int handModifier = displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND ? -1 : 1;
					frame.translate(0, equip / 4, equip / 4 * handModifier)
						.rotateY((float) Math.toRadians(equip * -30 * handModifier))
						.rotateZ((float) Math.toRadians(equip * -30));
					if (equip > 0)
						output.setAnimated();
					active = true;
				}

				if (displayContext == ItemDisplayContext.GUI) {
					if (item == player.getMainHandItem())
						active = true;
					if (item == player.getOffhandItem() && noControllerInMain)
						active = true;
				}
			}
			active &= LinkedControllerClientHandler.MODE != Mode.IDLE;
			renderDepression = true;
		}

		output.appendModelIdentityElement(this);
		addLayer(output, active ? powered : base, displayContext, frame);
		if (!active)
			return;

		output.setAnimated();
		float s = 1 / 16f;
		float b = s * -.75f;
		for (int i = 0; i < BUTTON_OFFSETS.length; i++) {
			float depression = renderDepression ? b * buttons.get(i)
				.getValue(pt) : 0;
			Matrix4f at = new Matrix4f(frame).translate(BUTTON_OFFSETS[i][0] * s, depression, BUTTON_OFFSETS[i][1] * s);
			addLayer(output, button, displayContext, at);
		}
	}

	private void addLayer(ItemStackRenderState output, Part part, ItemDisplayContext displayContext, Matrix4f centred) {
		ItemStackRenderState.LayerRenderState layer = output.newLayer();
		layer.setExtents(part.extents);
		layer.setLocalTransform(new Matrix4f().translate(.5f, .5f, .5f)
			.mul(centred)
			.translate(-.5f, -.5f, -.5f)
			.mul(transformation));
		properties.applyToLayer(layer, displayContext);
		layer.prepareQuadList()
			.addAll(part.quads.getAll());
	}

	public record Unbaked() implements ItemModel.Unbaked {
		public static final MapCodec<Unbaked> MAP_CODEC = MapCodec.unit(new Unbaked());

		@Override
		public MapCodec<Unbaked> type() {
			return MAP_CODEC;
		}

		@Override
		public void resolveDependencies(ResolvableModel.Resolver resolver) {
			resolver.markDependency(BASE);
			resolver.markDependency(POWERED);
			resolver.markDependency(BUTTON);
		}

		@Override
		public ItemModel bake(ItemModel.BakingContext context, Matrix4fc transformation) {
			ModelBaker baker = context.blockModelBaker();
			ResolvedModel baseModel = baker.getModel(BASE);
			ModelRenderProperties properties =
				ModelRenderProperties.fromResolvedModel(baker, baseModel, baseModel.getTopTextureSlots());
			return new LinkedControllerItemModel(Part.bake(baker, BASE), Part.bake(baker, POWERED),
				Part.bake(baker, BUTTON), properties, transformation);
		}
	}
}
