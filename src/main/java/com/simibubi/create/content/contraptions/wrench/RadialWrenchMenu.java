package com.simibubi.create.content.contraptions.wrench;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fStack;
import org.joml.Matrix3x2fc;
import org.jspecify.annotations.Nullable;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllKeys;
import com.simibubi.create.Create;
import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalAxisKineticBlock;
import com.simibubi.create.content.kinetics.base.HorizontalKineticBlock;
import com.simibubi.create.content.kinetics.base.RotatedPillarKineticBlock;
import com.simibubi.create.content.kinetics.transmission.sequencer.SequencedGearshiftBlock;
import com.simibubi.create.content.redstone.DirectedDirectionalBlock;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.gui.AbstractSimiScreen;

import net.createmod.catnip.api.client.gui.UIRenderHelper;
import net.createmod.catnip.api.math.AngleHelper;
import net.createmod.catnip.api.theme.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.navigation.ScreenRectangle;
import net.minecraft.client.gui.render.TextureSetup;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.state.gui.GuiElementRenderState;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.HopperBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class RadialWrenchMenu extends AbstractSimiScreen {

	public static final Map<Property<?>, String> VALID_PROPERTIES = new HashMap<>();

	static {
		registerRotationProperty(RotatedPillarKineticBlock.AXIS, "Axis");
		registerRotationProperty(DirectionalKineticBlock.FACING, "Facing");
		registerRotationProperty(HorizontalAxisKineticBlock.HORIZONTAL_AXIS, "Axis");
		registerRotationProperty(HorizontalKineticBlock.HORIZONTAL_FACING, "Facing");
		registerRotationProperty(HopperBlock.FACING, "Facing");
		registerRotationProperty(DirectedDirectionalBlock.TARGET, "Target");

		registerRotationProperty(SequencedGearshiftBlock.VERTICAL, "Vertical");
	}

	public static final Set<Identifier> BLOCK_BLACKLIST = new HashSet<>();

	static {
		registerBlacklistedBlock(AllBlocks.LARGE_WATER_WHEEL.getId());
		registerBlacklistedBlock(AllBlocks.WATER_WHEEL_STRUCTURAL.getId());
	}

	public static void registerRotationProperty(Property<?> property, String label) {
		VALID_PROPERTIES.putIfAbsent(property, label);
	}

	public static void registerBlacklistedBlock(Identifier location) {
		BLOCK_BLACKLIST.add(location);
	}

	private final BlockState state;
	private final BlockPos pos;
	private final @Nullable BlockEntity blockEntity;
	private final Level level;
	private final NonVisualizationLevel nonVisualizationLevel;
	private final List<Map.Entry<Property<?>, String>> propertiesForState;
	private final int innerRadius = 50;
	private final int outerRadius = 110;

	private int selectedPropertyIndex = 0;
	private List<BlockState> allStates = List.of();
	private String propertyLabel = "";
	private int ticksOpen;
	private int selectedStateIndex = 0;

	public static Optional<RadialWrenchMenu> tryCreateFor(BlockState state, BlockPos pos, Level level) {
		if (BLOCK_BLACKLIST.contains(BuiltInRegistries.BLOCK.getKey(state.getBlock())))
			return Optional.empty();

		var propertiesForState = VALID_PROPERTIES.entrySet()
			.stream()
			.filter(entry -> state.hasProperty(entry.getKey()))
			.toList();

		if (propertiesForState.isEmpty())
			return Optional.empty();

		return Optional.of(new RadialWrenchMenu(state, pos, level, propertiesForState));
	}

	private RadialWrenchMenu(BlockState state, BlockPos pos, Level level,
		List<Map.Entry<Property<?>, String>> properties) {
		this.state = state;
		this.pos = pos;
		this.level = level;
		this.nonVisualizationLevel = new NonVisualizationLevel(level);
		this.blockEntity = level.getBlockEntity(pos);
		this.propertiesForState = properties;

		initForSelectedProperty();
	}

	private void initForSelectedProperty() {
		Map.Entry<Property<?>, String> entry = propertiesForState.get(selectedPropertyIndex);

		allStates = new ArrayList<>();
		cycleAllPropertyValues(state, entry.getKey(), allStates);

		propertyLabel = entry.getValue();
	}

	private void cycleAllPropertyValues(BlockState state, Property<?> property, List<BlockState> states) {
		Optional<? extends Comparable<?>> first = property.getPossibleValues()
			.stream()
			.findFirst();
		if (first.isEmpty())
			return;

		int offset = 0;
		int safety = 100;
		while (safety-- > 0) {
			if (state.getValue(property)
				.equals(first.get())) {
				offset = 99 - safety;
				break;
			}

			state = state.cycle(property);
		}

		safety = 100;
		while (safety-- > 0) {
			if (states.contains(state))
				break;

			states.add(state);

			state = state.cycle(property);
		}

		offset = Mth.clamp(offset, 0, states.size() - 1);
		selectedStateIndex = (offset == 0) ? 0 : (states.size() - offset);
	}

	@Override
	public void tick() {
		ticksOpen++;
		if (!level.getBlockState(pos)
			.is(state.getBlock()))
			minecraft.setScreen(null);
		super.tick();
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		int x = this.width / 2;
		int y = this.height / 2;

		Matrix3x2fStack ms = graphics.pose();

		ms.pushMatrix();
		ms.translate(x, y);

		int mouseOffsetX = mouseX - x;
		int mouseOffsetY = mouseY - y;
		boolean pointing = Mth.length(mouseOffsetX, mouseOffsetY) > innerRadius - 5;
		double theta = Mth.atan2(mouseOffsetX, mouseOffsetY);

		if (pointing) {
			float sectorSize = 360f / allStates.size();

			selectedStateIndex =
				(int) Math.floor(((-AngleHelper.deg(theta) + 180 + sectorSize / 2) % 360) / sectorSize);
		}

		renderRadialSectors(graphics, partialTicks);

		if (pointing)
			renderDirectionIndicator(graphics, theta);

		int textColor = UIRenderHelper.COLOR_TEXT.getFirst()
			.getRGB();

		UIRenderHelper.streak(graphics, 0, 0, 0, 32, 65, Color.BLACK.setAlpha(0.8f));
		UIRenderHelper.streak(graphics, 180, 0, 0, 32, 65, Color.BLACK.setAlpha(0.8f));

		if (selectedPropertyIndex > 0) {
			AllIcons.I_SCROLL.render(graphics, -14, -46);
			AllIcons.I_PRIORITY_HIGH.render(graphics, -1, -46);
			graphics.centeredText(font, propertiesForState.get(selectedPropertyIndex - 1)
				.getValue(), 0, -30, textColor);
		}

		if (selectedPropertyIndex < propertiesForState.size() - 1) {
			AllIcons.I_SCROLL.render(graphics, -14, 30);
			AllIcons.I_PRIORITY_LOW.render(graphics, -1, 30);
			graphics.centeredText(font, propertiesForState.get(selectedPropertyIndex + 1)
				.getValue(), 0, 22, textColor);
		}

		graphics.centeredText(font, "Currently", 0, -13, textColor);
		graphics.centeredText(font, "Changing:", 0, -3, textColor);
		graphics.centeredText(font, propertyLabel, 0, 7, textColor);

		ms.popMatrix();
	}

	private void renderRadialSectors(GuiGraphicsExtractor graphics, float partialTicks) {
		int sectors = allStates.size();
		if (sectors < 2)
			return;

		LocalPlayer player = Minecraft.getInstance().player;
		if (player == null)
			return;

		Matrix3x2fStack ms = graphics.pose();
		float sectorAngle = 360f / sectors;
		int sectorWidth = outerRadius - innerRadius;
		Property<?> property = propertiesForState.get(selectedPropertyIndex)
			.getKey();

		ms.pushMatrix();

		for (int i = 0; i < sectors; i++) {
			Color innerColor = Color.WHITE.setAlpha(0.05f);
			Color outerColor = Color.WHITE.setAlpha(0.3f);
			BlockState blockState = allStates.get(i);

			ms.pushMatrix();

			if (i == selectedStateIndex) {
				innerColor = innerColor.mixWith(new Color(0.8f, 0.8f, 0.2f, 0.2f), 0.5f);
				outerColor = outerColor.mixWith(new Color(0.8f, 0.8f, 0.2f, 0.6f), 0.5f);

				UIRenderHelper.drawRadialSector(graphics, outerRadius + 2, outerRadius + 3, -(sectorAngle / 2 + 90),
					sectorAngle, outerColor, outerColor);
			}

			UIRenderHelper.drawRadialSector(graphics, innerRadius, outerRadius, -(sectorAngle / 2 + 90), sectorAngle,
				innerColor, outerColor);
			Color c = innerColor.copy()
				.setAlpha(0.5f);
			UIRenderHelper.drawRadialSector(graphics, innerRadius - 3, innerRadius - 2, -(sectorAngle / 2 + 90),
				sectorAngle, c, c);

			ms.translate(0, -(sectorWidth / 2f + innerRadius));
			ms.rotate(-i * sectorAngle * Mth.DEG_TO_RAD);

			try {
				RadialWrenchBlockRenderer.submit(graphics, blockState, blockEntity, nonVisualizationLevel,
					player.getXRot(), player.getYRot() + 180, 24, partialTicks);
			} catch (Exception e) {
				Create.LOGGER.warn("Failed to render blockstate in RadialWrenchMenu", e);
				allStates.remove(i);
				selectedStateIndex = 0;
				ms.popMatrix();
				ms.popMatrix();
				return;
			}

			if (i == selectedStateIndex)
				graphics.centeredText(font, blockState.getValue(property)
					.toString(), 0, 15, UIRenderHelper.COLOR_TEXT.getFirst()
						.getRGB());

			ms.popMatrix();

			ms.pushMatrix();
			ms.rotate(sectorAngle / 2 * Mth.DEG_TO_RAD);
			ms.translate(0, -innerRadius - 20);

			UIRenderHelper.angledGradient(graphics, -90, 0, 0, 0.5f, sectorWidth - 10, Color.WHITE.setAlpha(0.5f),
				Color.WHITE.setAlpha(0.15f));
			UIRenderHelper.angledGradient(graphics, 90, 0, 0, 0.5f, 25, Color.WHITE.setAlpha(0.5f),
				Color.WHITE.setAlpha(0.15f));
			ms.popMatrix();

			ms.rotate(sectorAngle * Mth.DEG_TO_RAD);
		}

		ms.popMatrix();
	}

	private void renderDirectionIndicator(GuiGraphicsExtractor graphics, double theta) {
		Matrix3x2fStack ms = graphics.pose();
		ms.pushMatrix();
		ms.rotate((float) -theta);
		ms.translate(0, innerRadius + 3);
		graphics.submitGuiElementRenderState(new DirectionIndicator(new Matrix3x2f(ms), graphics.peekScissorStack()));
		ms.popMatrix();
	}

	private void submitChange() {
		BlockState selectedState = allStates.get(selectedStateIndex);
		if (selectedState != state)
			ClientPacketDistributor.sendToServer(new RadialWrenchMenuSubmitPacket(pos, selectedState));

		onClose();
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
		Color color =
			BACKGROUND_COLOR.scaleAlpha(Math.min(1, (ticksOpen + AnimationTickHolder.getPartialTicks()) / 20f));

		graphics.fillGradient(0, 0, this.width, this.height, color.getRGB(), color.getRGB());
	}

	@Override
	protected void renderWindowBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {}

	@Override
	public boolean keyReleased(KeyEvent event) {
		if (AllKeys.ROTATE_MENU.getKeybind()
			.isActiveAndMatches(InputConstants.getKey(event))) {
			submitChange();
			return true;
		}
		return super.keyReleased(event);
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
		if (event.button() == InputConstants.MOUSE_BUTTON_LEFT) {
			submitChange();
			return true;
		} else if (event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
			onClose();
			return true;
		}

		return super.mouseClicked(event, doubleClick);
	}

	@Override
	public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
		if (propertiesForState.size() < 2)
			return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);

		int indexDelta = (int) Math.round(Math.signum(-scrollY));

		int newIndex = selectedPropertyIndex + indexDelta;
		if (newIndex < 0)
			return false;

		if (newIndex >= propertiesForState.size())
			return false;

		selectedPropertyIndex = newIndex;
		initForSelectedProperty();

		return true;
	}

	@Override
	public void removed() {
		RadialWrenchHandler.COOLDOWN = 2;

		super.removed();
	}

	private record DirectionIndicator(Matrix3x2fc pose, @Nullable ScreenRectangle scissorArea)
		implements GuiElementRenderState {

		private static final float[] OUTLINE = { 5, -5, 3, -4.5f, 0, -4.2f, -3, -4.5f, -5, -5 };
		private static final int CENTER_COLOR = new Color(0.8f, 0.8f, 0.8f, 0.75f).getRGB();
		private static final int EDGE_COLOR = new Color(0.8f, 0.8f, 0.8f, 0.4f).getRGB();

		@Override
		public void buildVertices(VertexConsumer consumer) {
			for (int i = 0; i < OUTLINE.length - 2; i += 2) {
				consumer.addVertexWith2DPose(pose, 0, 0)
					.setColor(CENTER_COLOR);
				consumer.addVertexWith2DPose(pose, OUTLINE[i], OUTLINE[i + 1])
					.setColor(EDGE_COLOR);
				consumer.addVertexWith2DPose(pose, OUTLINE[i + 2], OUTLINE[i + 3])
					.setColor(EDGE_COLOR);
				consumer.addVertexWith2DPose(pose, OUTLINE[i + 2], OUTLINE[i + 3])
					.setColor(EDGE_COLOR);
			}
		}

		@Override
		public RenderPipeline pipeline() {
			return RenderPipelines.GUI;
		}

		@Override
		public TextureSetup textureSetup() {
			return TextureSetup.noTexture();
		}

		@Override
		public ScreenRectangle bounds() {
			ScreenRectangle bounds = new ScreenRectangle(-5, -5, 10, 5).transformMaxBounds(pose);
			return scissorArea != null ? scissorArea.intersection(bounds) : bounds;
		}
	}
}
