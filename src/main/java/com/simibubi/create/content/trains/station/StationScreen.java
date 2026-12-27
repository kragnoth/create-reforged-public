package com.simibubi.create.content.trains.station;

import net.minecraft.world.item.ItemStack;
import net.createmod.catnip.api.lang.Lang;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;
import net.minecraft.world.entity.Entity;
import java.util.Arrays;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import com.simibubi.create.content.decoration.slidingDoor.SlidingDoorBlocks;
import net.neoforged.fml.ModList;
import net.minecraft.util.ARGB;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.renderer.RenderPipelines;
import org.joml.Matrix3x2fStack;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.function.Consumer;

import com.mojang.blaze3d.platform.InputConstants;
import com.simibubi.create.content.decoration.slidingDoor.DoorControl;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainIconType;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.utility.CreateLang;

import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.Mth;

public class StationScreen extends AbstractStationScreen {

	private EditBox nameBox;
	private EditBox trainNameBox;
	private IconButton newTrainButton;
	private IconButton disassembleTrainButton;
	private IconButton dropScheduleButton;

	private int leavingAnimation;
	private LerpedFloat trainPosition;
	private DoorControl doorControl;

	private ScrollInput colorTypeScroll;
	private int messedWithColors;

	private boolean switchingToAssemblyMode;

	public StationScreen(StationBlockEntity be, GlobalStation station) {
		super(be, station);
		background = AllGuiTextures.STATION;
		leavingAnimation = 0;
		trainPosition = LerpedFloat.linear()
			.startWithValue(0);
		switchingToAssemblyMode = false;
		doorControl = be.doorControls.mode;
	}

	@Override
	protected void init() {
		super.init();
		int x = guiLeft;
		int y = guiTop;

		Consumer<String> onTextChanged;

		onTextChanged = s -> nameBox.setX(nameBoxX(s, nameBox));
		nameBox = new EditBox(new NoShadowFontWrapper(font), x + 23, y + 4, background.getWidth() - 20, 10,
			Component.literal(station.name));
		nameBox.setBordered(false);
		nameBox.setMaxLength(25);
		nameBox.setTextColor(0xFF592424);
		nameBox.setValue(station.name);
		nameBox.setFocused(false);
		nameBox.setResponder(onTextChanged);
		nameBox.setX(nameBoxX(nameBox.getValue(), nameBox));
		addRenderableWidget(nameBox);

		Runnable assemblyCallback = () -> {
			switchingToAssemblyMode = true;
			minecraft.setScreen(new AssemblyScreen(blockEntity, station));
		};

		newTrainButton = new WideIconButton(x + 84, y + 65, AllGuiTextures.I_NEW_TRAIN);
		newTrainButton.withCallback(assemblyCallback);
		addRenderableWidget(newTrainButton);

		disassembleTrainButton = new WideIconButton(x + 94, y + 65, AllGuiTextures.I_DISASSEMBLE_TRAIN);
		disassembleTrainButton.active = false;
		disassembleTrainButton.visible = false;
		disassembleTrainButton.withCallback(assemblyCallback);
		addRenderableWidget(disassembleTrainButton);

		dropScheduleButton = new IconButton(x + 73, y + 65, AllIcons.I_VIEW_SCHEDULE);
		dropScheduleButton.active = false;
		dropScheduleButton.visible = false;
		dropScheduleButton.withCallback(() ->
				ClientPacketDistributor.sendToServer(StationEditPacket.dropSchedule(blockEntity.getBlockPos())));
		addRenderableWidget(dropScheduleButton);

		colorTypeScroll = new ScrollInput(x + 166, y + 17, 22, 14).titled(CreateLang.translateDirect("station.train_map_color"));
		colorTypeScroll.withRange(0, 16);
		colorTypeScroll.withStepFunction(ctx -> colorTypeScroll.standardStep()
			.apply(ctx));
		colorTypeScroll.calling(s -> {
			Train train = displayedTrain.get();
			if (train != null) {
				train.mapColorIndex = s;
				messedWithColors = 10;
			}
		});
		colorTypeScroll.active = colorTypeScroll.visible = false;
		addRenderableWidget(colorTypeScroll);

		onTextChanged = s -> trainNameBox.setX(nameBoxX(s, trainNameBox));
		trainNameBox = new EditBox(font, x + 23, y + 47, background.getWidth() - 75, 10, CommonComponents.EMPTY);
		trainNameBox.setBordered(false);
		trainNameBox.setMaxLength(35);
		trainNameBox.setTextColor(0xFFC6C6C6);
		trainNameBox.setFocused(false);
		trainNameBox.setResponder(onTextChanged);
		trainNameBox.active = false;

		tickTrainDisplay();

		addDoorControlWidget(x + 35, y + 102);
	}

	private void addDoorControlWidget(int x, int y) {
		DoorControl playerFacing = DoorControl.NONE;
		Entity cameraEntity = minecraft.getCameraEntity();
		if (cameraEntity != null)
			playerFacing = switch (cameraEntity.getDirection()) {
			case EAST -> DoorControl.EAST;
			case WEST -> DoorControl.WEST;
			case NORTH -> DoorControl.NORTH;
			case SOUTH -> DoorControl.SOUTH;
			default -> DoorControl.NONE;
			};

		String[] options = Arrays.stream(DoorControl.values())
			.map(v -> Lang.asId(v.name()))
			.toArray(String[]::new);
		Label label = new Label(x + 4, y + 6, Component.empty()).withShadow();
		ScrollInput input = new SelectionScrollInput(x, y, 53, 16)
			.forOptions(CreateLang.translatedOptions("contraption.door_control", options))
			.titled(CreateLang.translateDirect("contraption.door_control"))
			.calling(s -> {
				DoorControl mode = DoorControl.values()[s];
				label.text = CreateLang.translateDirect("contraption.door_control." + Lang.asId(mode.name()) + ".short");
				doorControl = mode;
			})
			.addHint(CreateLang.translateDirect("contraption.door_control.player_facing",
				CreateLang.translateDirect("contraption.door_control." + Lang.asId(playerFacing.name()) + ".short")))
			.setState(doorControl.ordinal());
		input.onChanged();
		addRenderableWidget(input);
		addRenderableWidget(label);
	}

	@Override
	public void tick() {
		tickTrainDisplay();
		if (getFocused() != nameBox) {
			nameBox.setCursorPosition(nameBox.getValue()
				.length());
			nameBox.setHighlightPos(nameBox.getCursorPosition());
		}
		if (getFocused() != trainNameBox || trainNameBox.active == false) {
			trainNameBox.setCursorPosition(trainNameBox.getValue()
				.length());
			trainNameBox.setHighlightPos(trainNameBox.getCursorPosition());
		}

		if (messedWithColors > 0) {
			messedWithColors--;
			if (messedWithColors == 0)
				syncTrainNameAndColor();
		}

		super.tick();

		updateAssemblyTooltip(blockEntity.edgePoint.isOnCurve() ? "no_assembly_curve"
			: !blockEntity.edgePoint.isOrthogonal() ? "no_assembly_diagonal"
			: trainPresent() && !blockEntity.trainCanDisassemble ? "train_not_aligned" : null);
	}

	private void tickTrainDisplay() {
		Train train = displayedTrain.get();

		if (train == null) {
			if (trainNameBox.active) {
				trainNameBox.active = false;
				removeWidget(trainNameBox);
			}

			leavingAnimation = 0;
			newTrainButton.active = blockEntity.edgePoint.isOrthogonal();
			newTrainButton.visible = true;
			colorTypeScroll.visible = false;
			colorTypeScroll.active = false;
			Train imminentTrain = getImminent();

			if (imminentTrain != null) {
				displayedTrain = new WeakReference<>(imminentTrain);
				newTrainButton.active = false;
				newTrainButton.visible = false;
				disassembleTrainButton.active = false;
				disassembleTrainButton.visible = true;
				dropScheduleButton.active = blockEntity.trainHasSchedule;
				dropScheduleButton.visible = true;
				if (mapModsPresent()) {
					colorTypeScroll.setState(imminentTrain.mapColorIndex);
					colorTypeScroll.visible = true;
					colorTypeScroll.active = true;
				}
				trainNameBox.active = true;
				trainNameBox.setValue(imminentTrain.name.getString());
				trainNameBox.setX(nameBoxX(trainNameBox.getValue(), trainNameBox));
				addRenderableWidget(trainNameBox);

				int trainIconWidth = getTrainIconWidth(imminentTrain);
				int targetPos = background.getWidth() / 2 - trainIconWidth / 2;
				if (trainIconWidth > 130)
					targetPos -= trainIconWidth - 130;
				float f = (float) (imminentTrain.navigation.distanceToDestination / 15f);
				if (trainPresent())
					f = 0;
				trainPosition.startWithValue(targetPos - (targetPos + 5) * f);
			}
			return;
		}

		int trainIconWidth = getTrainIconWidth(train);
		int targetPos = background.getWidth() / 2 - trainIconWidth / 2;
		if (trainIconWidth > 130)
			targetPos -= trainIconWidth - 130;

		if (leavingAnimation > 0) {
			colorTypeScroll.visible = false;
			colorTypeScroll.active = false;
			disassembleTrainButton.active = false;
			float f = 1 - (leavingAnimation / 80f);
			trainPosition.setValue(targetPos + f * f * f * (background.getWidth() - targetPos + 5));
			leavingAnimation--;
			if (leavingAnimation > 0)
				return;

			displayedTrain = new WeakReference<>(null);
			disassembleTrainButton.visible = false;
			dropScheduleButton.active = false;
			dropScheduleButton.visible = false;
			return;
		}

		if (getImminent() != train) {
			leavingAnimation = 80;
			return;
		}

		boolean trainAtStation = trainPresent();
		disassembleTrainButton.active =
			trainAtStation && blockEntity.trainCanDisassemble && blockEntity.edgePoint.isOrthogonal();
		dropScheduleButton.active = blockEntity.trainHasSchedule;

		if (blockEntity.trainHasSchedule)
			dropScheduleButton.setToolTip(CreateLang.translateDirect(
				blockEntity.trainHasAutoSchedule ? "station.remove_auto_schedule" : "station.remove_schedule"));
		else
			dropScheduleButton.getToolTip()
				.clear();

		float f = trainAtStation ? 0 : (float) (train.navigation.distanceToDestination / 30f);
		trainPosition.setValue(targetPos - (targetPos + trainIconWidth) * f);
	}

	private int nameBoxX(String s, EditBox nameBox) {
		return guiLeft + background.getWidth() / 2 - (Math.min(font.width(s), nameBox.getWidth()) + 10) / 2;
	}

	private void updateAssemblyTooltip(String key) {
		if (key == null) {
			disassembleTrainButton.setToolTip(CreateLang.translateDirect("station.disassemble_train"));
			newTrainButton.setToolTip(CreateLang.translateDirect("station.create_train"));
			return;
		}
		for (IconButton ib : new IconButton[]{disassembleTrainButton, newTrainButton}) {
			List<Component> toolTip = ib.getToolTip();
			toolTip.clear();
			toolTip.add(CreateLang.translateDirect("station." + key)
				.withStyle(ChatFormatting.GRAY));
			toolTip.add(CreateLang.translateDirect("station." + key + "_1")
				.withStyle(ChatFormatting.GRAY));
		}
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.renderWindow(graphics, mouseX, mouseY, partialTicks);
		int x = guiLeft;
		int y = guiTop;

		String text = nameBox.getValue();

		if (!nameBox.isFocused())
			AllGuiTextures.STATION_EDIT_NAME.render(graphics, nameBoxX(text, nameBox) + font.width(text) + 5, y + 1);

		graphics.item(new ItemStack(SlidingDoorBlocks.TRAIN_DOOR.get()), x + 14, y + 103);

		Train train = displayedTrain.get();
		if (train == null) {
			MutableComponent header = CreateLang.translateDirect("station.idle");
			graphics.text(font, header, x + 97 - font.width(header) / 2, y + 47, 0xFF7A7A7A, false);
			return;
		}

		float position = trainPosition.getValue(partialTicks);

		Matrix3x2fStack ms = graphics.pose();
		ms.pushMatrix();
		ms.translate(position, 0);
		TrainIconType icon = train.icon;
		int offset = 0;

		List<Carriage> carriages = train.carriages;
		for (int i = carriages.size() - 1; i > 0; i--) {
			Carriage carriage = carriages.get(blockEntity.trainBackwards ? carriages.size() - i - 1 : i);
			offset += renderIcon(graphics, icon, carriage.bogeySpacing, x + offset, y + 20, position + offset) + 1;
		}

		offset += renderIcon(graphics, icon, TrainIconType.ENGINE, x + offset, y + 20, position + offset);
		ms.popMatrix();

		AllGuiTextures.STATION_TEXTBOX_TOP.render(graphics, x + 21, y + 42);
		AllGuiTextures.drawStretched(graphics, x + 21, y + 60, 150, 26, AllGuiTextures.STATION_TEXTBOX_MIDDLE);
		AllGuiTextures.STATION_TEXTBOX_BOTTOM.render(graphics, x + 21, y + 86);

		ms.pushMatrix();
		ms.translate(Mth.clamp(position + offset - 13, 25, 159), 0);
		AllGuiTextures.STATION_TEXTBOX_SPEECH.render(graphics, x, y + 38);
		ms.popMatrix();

		text = trainNameBox.getValue();
		if (!trainNameBox.isFocused()) {
			int buttonX = nameBoxX(text, trainNameBox) + font.width(text) + 5;
			AllGuiTextures.STATION_EDIT_TRAIN_NAME.render(graphics, Math.min(buttonX, guiLeft + 156), y + 44);
			if (font.width(text) > trainNameBox.getWidth())
				graphics.text(font, "...", guiLeft + 26, guiTop + 47, 0xFFa6a6a6);
		}

		if (!mapModsPresent())
			return;

		AllGuiTextures sprite = AllGuiTextures.TRAINMAP_SPRITES;
		int trainColorIndex = colorTypeScroll.getState();
		int colorRow = trainColorIndex / 4;
		int colorCol = trainColorIndex % 4;
		int rotation = (AnimationTickHolder.getTicks() / 5) % 8;

		for (int slice = 0; slice < 3; slice++) {
			int row = slice == 0 ? 1 : slice == 2 ? 2 : 3;
			int col = rotation;
			int positionX = colorTypeScroll.getX() + 4;
			int positionY = colorTypeScroll.getY() - 1;
			int sheetX = col * 16 + colorCol * 128;
			int sheetY = row * 16 + colorRow * 64;

			graphics.blit(RenderPipelines.GUI_TEXTURED, sprite.location, positionX, positionY, sheetX, sheetY, 16, 16, sprite.getWidth(), sprite.getHeight());
		}
	}

	private int renderIcon(GuiGraphicsExtractor graphics, TrainIconType icon, int lengthOrEngine, int x, int y,
		float position) {
		float alpha = Math.min(1f, Math.min((position - 10) / 30f, (background.getWidth() - 40 - position) / 30f));
		int width = icon.getIconWidth(lengthOrEngine);
		if (alpha <= 0)
			return width;
		icon.render(lengthOrEngine, graphics, x, y);
		if (alpha >= 1)
			return width;

		int left = Math.max(0, Mth.floor(position));
		int right = Math.min(background.getWidth(), Mth.ceil(position + width));
		Matrix3x2fStack ms = graphics.pose();
		ms.pushMatrix();
		ms.translate(-trainPosition.getValue(AnimationTickHolder.getPartialTicksUI(minecraft.getDeltaTracker())), 0);
		graphics.blit(RenderPipelines.GUI_TEXTURED, background.location, guiLeft + left, y,
			background.getStartX() + left, background.getStartY() + y - guiTop, right - left, 10, 256, 256,
			ARGB.white(1 - alpha));
		ms.popMatrix();
		return width;
	}

	public boolean mapModsPresent() {
		return ModList.get()
			.isLoaded("ftbchunks")
			|| ModList.get()
				.isLoaded("journeymap")
			|| ModList.get()
				.isLoaded("xaeroworldmap");
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		double pMouseX = click.x();
		double pMouseY = click.y();
		if (!nameBox.isFocused() && pMouseY > guiTop && pMouseY < guiTop + 14 && pMouseX > guiLeft
			&& pMouseX < guiLeft + background.getWidth()) {
			nameBox.setFocused(true);
			nameBox.setHighlightPos(0);
			setFocused(nameBox);
			return true;
		}
		if (trainNameBox.active && !trainNameBox.isFocused() && pMouseY > guiTop + 45 && pMouseY < guiTop + 58
			&& pMouseX > guiLeft + 25 && pMouseX < guiLeft + 168) {
			trainNameBox.setFocused(true);
			trainNameBox.setHighlightPos(0);
			setFocused(trainNameBox);
			return true;
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		boolean hitEnter = getFocused() instanceof EditBox
			&& (input.key() == InputConstants.KEY_RETURN || input.key() == InputConstants.KEY_NUMPADENTER);

		if (hitEnter && nameBox.isFocused()) {
			nameBox.setFocused(false);
			syncStationName();
			return true;
		}

		if (hitEnter && trainNameBox.isFocused()) {
			trainNameBox.setFocused(false);
			syncTrainNameAndColor();
			return true;
		}

		return super.keyPressed(input);
	}

	private void syncTrainNameAndColor() {
		Train train = displayedTrain.get();
		if (train != null && !trainNameBox.getValue()
			.equals(train.name.getString()))
			ClientPacketDistributor.sendToServer(new TrainEditPacket.Serverbound(train.id, trainNameBox.getValue(), train.icon.getId(), train.mapColorIndex));
	}

	private void syncStationName() {
		if (!nameBox.getValue()
			.equals(station.name))
			ClientPacketDistributor.sendToServer(
					StationEditPacket.configure(blockEntity.getBlockPos(), false, nameBox.getValue(), doorControl));
	}

	@Override
	public void removed() {
		super.removed();
		if (nameBox == null || trainNameBox == null)
			return;
		ClientPacketDistributor.sendToServer(StationEditPacket.configure(blockEntity.getBlockPos(), switchingToAssemblyMode,
				nameBox.getValue(), doorControl));
		Train train = displayedTrain.get();
		if (train == null)
			return;
		if (!switchingToAssemblyMode)
			ClientPacketDistributor.sendToServer(
					new TrainEditPacket.Serverbound(train.id, trainNameBox.getValue(), train.icon.getId(), train.mapColorIndex));
		else
			blockEntity.imminentTrain = null;
	}

}
