package com.simibubi.create.compat.jei.animation;

import java.util.function.BiConsumer;
import net.minecraft.client.Minecraft;
import com.simibubi.create.foundation.lib.render.SpriteShiftEntry;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;
import com.simibubi.create.AllSpriteShifts;
import java.util.function.Consumer;

import com.mojang.math.Axis;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.deployer.DeployerBlock;
import com.simibubi.create.content.kinetics.saw.SawBlock;
import com.simibubi.create.content.processing.recipe.HeatCondition;
import com.simibubi.create.content.processing.recipe.ProcessingRecipe;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.render.FluidRenderer;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.core.Direction;
import net.minecraft.util.LightCoordsUtil;
import net.minecraft.util.Mth;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.Fluids;
import net.neoforged.neoforge.fluids.FluidStack;

public final class Machines {

	public record Machine<R>(int height, int dx, int y, Backdrop<R> backdrop, BiConsumer<MachineCanvas, R> drawing) {
		public void submit(GuiGraphicsExtractor graphics, int centreX, R recipe) {
			backdrop.draw(graphics, centreX + dx, y, recipe);
			MachineCanvas.submit(graphics, centreX + dx, y, canvas -> drawing.accept(canvas, recipe));
		}
	}

	public interface Backdrop<R> {
		void draw(GuiGraphicsExtractor graphics, int x, int y, R recipe);
	}

	private Machines() {}

	private static <R> Backdrop<R> none() {
		return (g, x, y, r) -> {};
	}

	private static <R> Backdrop<R> shadow(int dx, int dy) {
		return (g, x, y, r) -> AllGuiTextures.JEI_SHADOW.render(g, x + dx, y + dy);
	}

	private static <R extends ProcessingRecipe<?, ?>> Backdrop<RecipeHolder<R>> basinShadow() {
		return (g, x, y, r) -> {
			boolean heated = r.value()
				.getRequiredHeat() != HeatCondition.NONE;
			(heated ? AllGuiTextures.JEI_LIGHT : AllGuiTextures.JEI_SHADOW).render(g, x - 10, y + (heated ? 54 : 34));
		};
	}

	public static <R> Machine<R> press() {
		return new Machine<>(66, -14, 30, shadow(-10, 19), (c, r) -> press(c, false, 0));
	}

	public static <R extends ProcessingRecipe<?, ?>> Machine<RecipeHolder<R>> packing() {
		return new Machine<>(98, -14, 30, basinShadow(), (c, r) -> {
			heater(c, r.value()
				.getRequiredHeat());
			press(c, true, 0);
		});
	}

	public static <R> Machine<R> automaticPacking() {
		return new Machine<>(80, -14, 30, shadow(-10, 34), (c, r) -> press(c, true, 0));
	}

	public static <R extends ProcessingRecipe<?, ?>> Machine<RecipeHolder<R>> mixing() {
		return new Machine<>(98, -15, 30, basinShadow(), (c, r) -> {
			heater(c, r.value()
				.getRequiredHeat());
			mixer(c);
		});
	}

	public static <R> Machine<R> automaticShapeless() {
		return new Machine<>(80, -15, 30, shadow(-10, 34), (c, r) -> mixer(c));
	}

	public static <R> Machine<R> millstone() {
		return new Machine<>(50, -11, 4, shadow(-16, 13), (c, r) -> millstone(c));
	}

	public static <R> Machine<R> crushingWheels() {
		return new Machine<>(46, -31, 33, none(), (c, r) -> crushingWheels(c));
	}

	public static <R> Machine<R> saw() {
		return new Machine<>(52, -14, 4, shadow(-17, 13), (c, r) -> saw(c));
	}

	public static <R> Machine<R> deployer() {
		return new Machine<>(80, -13, 28, shadow(-13, 35), (c, r) -> deployer(c, 0));
	}

	public static <R extends ProcessingRecipe<?, ?>> Machine<RecipeHolder<R>> spout() {
		return new Machine<>(80, -13, 24, shadow(-13, 35), (c, r) -> spout(c, r.value()
			.getFluidIngredients()
			.stream()
			.flatMap(i -> i.ingredient()
				.fluids()
				.stream())
			.findFirst()
			.map(f -> new FluidStack(f, 1000))
			.orElse(FluidStack.EMPTY), 0));
	}

	public static <R extends ProcessingRecipe<?, ?>> Machine<RecipeHolder<R>> drain() {
		return new Machine<>(46, -13, 28, shadow(-13, -3), (c, r) -> drain(c, r.value()
			.getFluidResults()
			.stream()
			.findFirst()
			.orElse(FluidStack.EMPTY)));
	}

	public static <R> Machine<R> fan(Block source) {
		return new Machine<>(50, -20, 30, fanShadow(true), (c, r) -> fan(c, source.defaultBlockState(), Fluids.EMPTY));
	}

	public static <R> Machine<R> fan(Fluid source) {
		return new Machine<>(50, -20, 30, fanShadow(source == Fluids.LAVA), (c, r) -> fan(c, null, source));
	}

	private static <R> Backdrop<R> fanShadow(boolean glowing) {
		return (g, x, y, r) -> {
			AllGuiTextures.JEI_SHADOW.render(g, x - 10, y - 4);
			(glowing ? AllGuiTextures.JEI_LIGHT : AllGuiTextures.JEI_SHADOW).render(g, x + 9, y + 6);
		};
	}

	public static void crafter(GuiGraphicsExtractor graphics, int x, int y) {
		AllGuiTextures.JEI_SHADOW.render(graphics, x - 16, y + 13);
		MachineCanvas.submit(graphics, x, y, c -> {
			c.ms.translate(3, 16, 0);
			c.ms.mulPose(Axis.XP.rotationDegrees(-12.5f));
			c.ms.mulPose(Axis.YP.rotationDegrees(-22.5f));
			c.partial(AllPartialModels.SHAFTLESS_COGWHEEL.get(Direction.UP))
				.rotateBlock(90, 0, angle())
				.scale(22)
				.draw();
			c.block(AllBlocks.MECHANICAL_CRAFTER.get()
				.defaultBlockState())
				.rotateBlock(0, 180, 0)
				.scale(22)
				.draw();
		});
	}


	public static void stepPress(GuiGraphicsExtractor graphics, int x, int index) {
		step(graphics, x + 2.2f, 50, .6f, c -> press(c, false, index));
	}

	public static void stepDeployer(GuiGraphicsExtractor graphics, int x, int index) {
		step(graphics, x + 2, 50, .75f, c -> deployer(c, index));
	}

	public static void stepSpout(GuiGraphicsExtractor graphics, int x, int index, FluidStack fluid) {
		step(graphics, x + 2, 50, .75f, c -> spout(c, fluid, index));
	}

	public static void stepSaw(GuiGraphicsExtractor graphics, int x) {
		step(graphics, x + 7.2f, 69.5f, .6f, Machines::saw);
	}

	private static void step(GuiGraphicsExtractor graphics, float x, float y, float scale,
		Consumer<MachineCanvas> drawing) {
		graphics.pose()
			.pushMatrix();
		graphics.pose()
			.translate(x, y);
		graphics.pose()
			.scale(scale, scale);
		MachineCanvas.submit(graphics, 0, 0, drawing);
		graphics.pose()
			.popMatrix();
	}

	private static float angle() {
		return (AnimationTickHolder.getRenderTime() * 4f) % 360;
	}

	private static float cycle(int index) {
		return ((AnimationTickHolder.getRenderTime() - index * 8) % 30 + 30) % 30;
	}

	private static BlockState shaft(Direction.Axis axis) {
		return AllBlocks.SHAFT.get()
			.defaultBlockState()
			.setValue(BlockStateProperties.AXIS, axis);
	}

	private static BlockState basin() {
		return AllBlocks.BASIN.get()
			.defaultBlockState();
	}

	private static void tilt(MachineCanvas c) {
		c.ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
		c.ms.mulPose(Axis.YP.rotationDegrees(22.5f));
	}

	private static void press(MachineCanvas c, boolean basin, int index) {
		c.ms.pushPose();
		tilt(c);
		float scale = basin ? 23 : 24;
		c.block(shaft(Direction.Axis.Z))
			.rotateBlock(0, 0, angle())
			.scale(scale)
			.draw();
		c.block(AllBlocks.MECHANICAL_PRESS.get()
			.defaultBlockState())
			.scale(scale)
			.draw();
		float cycle = cycle(index);
		float head = cycle < 10 ? -(cycle * cycle * cycle / 1000) : cycle < 15 ? -1 : cycle < 20 ? -1 + (1 - (20 - cycle) / 5) : 0;
		c.partial(AllPartialModels.MECHANICAL_PRESS_HEAD.get(Direction.NORTH))
			.atLocal(0, -head, 0)
			.scale(scale)
			.draw();
		if (basin)
			c.block(basin())
				.atLocal(0, 1.65, 0)
				.scale(scale)
				.draw();
		c.ms.popPose();
	}

	private static void mixer(MachineCanvas c) {
		c.ms.pushPose();
		tilt(c);
		c.partial(AllPartialModels.SHAFTLESS_COGWHEEL.get(Direction.UP))
			.rotateBlock(0, angle() * 2, 0)
			.scale(23)
			.draw();
		c.block(AllBlocks.MECHANICAL_MIXER.get()
			.defaultBlockState())
			.scale(23)
			.draw();
		float animation = (Mth.sin(AnimationTickHolder.getRenderTime() / 32f) + 1) / 5 + .5f;
		c.partial(AllPartialModels.MECHANICAL_MIXER_POLE.get())
			.atLocal(0, animation, 0)
			.scale(23)
			.draw();
		c.partial(AllPartialModels.MECHANICAL_MIXER_HEAD.get())
			.rotateBlock(0, angle() * 4, 0)
			.atLocal(0, animation, 0)
			.scale(23)
			.draw();
		c.block(basin())
			.atLocal(0, 1.65, 0)
			.scale(23)
			.draw();
		c.ms.popPose();
	}

	private static void heater(MachineCanvas c, HeatCondition heat) {
		if (heat == HeatCondition.NONE)
			return;
		boolean seething = heat == HeatCondition.SUPERHEATED;
		c.ms.pushPose();
		c.ms.translate(0, 21, 0);
		tilt(c);
		float offset = (Mth.sin(AnimationTickHolder.getRenderTime() / 16f) + .5f) / 16f;
		c.block(AllBlocks.BLAZE_BURNER.get()
			.defaultBlockState())
			.atLocal(0, 1.65, 0)
			.scale(23)
			.draw();
		c.partial((seething ? AllPartialModels.BLAZE_SUPER : AllPartialModels.BLAZE_ACTIVE).get())
			.atLocal(1, 1.8, 1)
			.rotate(0, 180, 0)
			.scale(23)
			.draw();
		c.partial((seething ? AllPartialModels.BLAZE_BURNER_SUPER_RODS_2 : AllPartialModels.BLAZE_BURNER_RODS_2).get())
			.atLocal(1, 1.7 + offset, 1)
			.rotate(0, 180, 0)
			.scale(23)
			.draw();
		flame(c, seething ? HeatLevel.SEETHING : HeatLevel.KINDLED);
		c.ms.popPose();
	}

	private static void flame(MachineCanvas c, HeatLevel heat) {
		SpriteShiftEntry shift =
			heat == HeatLevel.SEETHING ? AllSpriteShifts.SUPER_BURNER_FLAME : AllSpriteShifts.BURNER_FLAME;
		float spriteWidth = shift.getTarget()
			.getU1()
			- shift.getTarget()
				.getU0();
		float spriteHeight = shift.getTarget()
			.getV1()
			- shift.getTarget()
				.getV0();
		float time = AnimationTickHolder.getRenderTime(Minecraft.getInstance().level);
		float speed = 1 / 32f + 1 / 64f * heat.ordinal();
		double vScroll = speed * time;
		vScroll = (vScroll - Math.floor(vScroll)) * spriteHeight / 2;
		double uScroll = speed * time / 2;
		uScroll = (uScroll - Math.floor(uScroll)) * spriteWidth / 2;
		c.partial(AllPartialModels.BLAZE_BURNER_FLAME.get())
			.scroll(shift, (float) uScroll, (float) vScroll)
			.atLocal(0, 1.8, 0)
			.scale(23)
			.draw();
	}

	private static void millstone(MachineCanvas c) {
		c.ms.translate(-2, 18, 0);
		c.partial(AllPartialModels.MILLSTONE_COG.get())
			.rotateBlock(22.5, angle() * 2, 0)
			.scale(22)
			.draw();
		c.block(AllBlocks.MILLSTONE.get()
			.defaultBlockState())
			.rotateBlock(22.5, 22.5, 0)
			.scale(22)
			.draw();
	}

	private static void crushingWheels(MachineCanvas c) {
		c.ms.mulPose(Axis.YP.rotationDegrees(-22.5f));
		BlockState wheel = AllBlocks.CRUSHING_WHEEL.get()
			.defaultBlockState()
			.setValue(BlockStateProperties.AXIS, Direction.Axis.X);
		c.block(wheel)
			.rotateBlock(0, 90, -angle())
			.scale(22)
			.draw();
		c.block(wheel)
			.rotateBlock(0, 90, angle())
			.atLocal(2, 0, 0)
			.scale(22)
			.draw();
	}

	private static void saw(MachineCanvas c) {
		c.ms.translate(2, 22, 0);
		c.ms.mulPose(Axis.XP.rotationDegrees(-15.5f));
		c.ms.mulPose(Axis.YP.rotationDegrees(22.5f + 90));
		c.block(shaft(Direction.Axis.X))
			.rotateBlock(-angle(), 0, 0)
			.scale(25)
			.draw();
		c.block(AllBlocks.MECHANICAL_SAW.get()
			.defaultBlockState()
			.setValue(SawBlock.FACING, Direction.UP))
			.rotateBlock(0, 0, 0)
			.scale(25)
			.draw();
		c.partial(AllPartialModels.SAW_BLADE_VERTICAL_ACTIVE.get())
			.rotateBlock(0, -90, -90)
			.scale(25)
			.draw();
	}

	private static void deployer(MachineCanvas c, int index) {
		tilt(c);
		c.block(shaft(Direction.Axis.Z))
			.rotateBlock(0, 0, angle())
			.scale(20)
			.draw();
		c.block(AllBlocks.DEPLOYER.get()
			.defaultBlockState()
			.setValue(DeployerBlock.FACING, Direction.DOWN)
			.setValue(DeployerBlock.AXIS_ALONG_FIRST_COORDINATE, false))
			.scale(20)
			.draw();
		float cycle = cycle(index);
		float offset = cycle < 10 ? cycle / 10f : cycle < 20 ? (20 - cycle) / 10f : 0;
		c.ms.pushPose();
		c.ms.translate(0, offset * 17, 0);
		c.partial(AllPartialModels.DEPLOYER_POLE.get())
			.rotateBlock(90, 0, 0)
			.scale(20)
			.draw();
		c.partial(AllPartialModels.DEPLOYER_HAND_HOLDING.get())
			.rotateBlock(90, 0, 0)
			.scale(20)
			.draw();
		c.ms.popPose();
		c.block(AllBlocks.DEPOT.get()
			.defaultBlockState())
			.atLocal(0, 2, 0)
			.scale(20)
			.draw();
	}

	private static void spout(MachineCanvas c, FluidStack fluid, int index) {
		tilt(c);
		c.block(AllBlocks.SPOUT.get()
			.defaultBlockState())
			.scale(20)
			.draw();
		float cycle = cycle(index);
		float squeeze = cycle < 20 ? Mth.sin((float) (cycle / 20f * Math.PI)) * 20 : 0;
		c.ms.pushPose();
		for (AllPartialModels.Partial part : new AllPartialModels.Partial[] { AllPartialModels.SPOUT_TOP,
			AllPartialModels.SPOUT_MIDDLE, AllPartialModels.SPOUT_BOTTOM }) {
			c.partial(part.get())
				.scale(20)
				.draw();
			c.ms.translate(0, -3 * squeeze / 32f, 0);
		}
		c.ms.popPose();
		c.block(AllBlocks.DEPOT.get()
			.defaultBlockState())
			.atLocal(0, 2, 0)
			.scale(20)
			.draw();

		c.ms.pushPose();
		c.ms.scale(1, -1, 1);
		c.ms.scale(16, 16, 16);
		fluid(c, fluid, 3 / 16f, 3 / 16f, 3 / 16f, 17 / 16f, 17 / 16f, 17 / 16f);
		c.ms.popPose();

		float width = squeeze / 128f;
		c.ms.translate(10, 30, 10);
		c.ms.scale(1, -1, 1);
		c.ms.scale(16, 16, 16);
		c.ms.translate(-.5f, 0, -.5f);
		if (width > 0)
			fluid(c, fluid, .5f - width / 2, 0, .5f - width / 2, .5f + width / 2, 2, .5f + width / 2);
	}

	private static void drain(MachineCanvas c, FluidStack fluid) {
		tilt(c);
		c.block(AllBlocks.ITEM_DRAIN.get()
			.defaultBlockState())
			.scale(20)
			.draw();
		c.ms.scale(1, -1, 1);
		c.ms.scale(20, 20, 20);
		fluid(c, fluid, 2 / 16f, 2 / 16f, 2 / 16f, 14 / 16f, 3 / 4f, 14 / 16f);
	}

	private static void fan(MachineCanvas c, BlockState source, Fluid fluid) {
		c.ms.mulPose(Axis.XP.rotationDegrees(-12.5f));
		c.ms.mulPose(Axis.YP.rotationDegrees(22.5f));
		c.partial(AllPartialModels.ENCASED_FAN_INNER.get())
			.rotateBlock(180, 0, angle() * 16)
			.scale(24)
			.draw();
		c.block(AllBlocks.ENCASED_FAN.get()
			.defaultBlockState())
			.rotateBlock(0, 180, 0)
			.scale(24)
			.draw();
		if (source != null) {
			c.block(source)
				.atLocal(0, 0, 2)
				.scale(24)
				.draw();
			return;
		}
		c.ms.pushPose();
		c.ms.scale(24, 24, 24);
		c.ms.translate(0, 0, 2);
		c.ms.scale(1, -1, 1);
		fluid(c, new FluidStack(fluid, 1000), 0, 0, 0, 1, 1, 1);
		c.ms.popPose();
	}

	private static void fluid(MachineCanvas c, FluidStack fluid, float x0, float y0, float z0, float x1, float y1,
		float z1) {
		FluidRenderer.renderFluidBox(fluid, x0, y0, z0, x1, y1, z1, c.ms.last(), c.fluidBuffer(),
			LightCoordsUtil.FULL_BRIGHT);
	}

}
