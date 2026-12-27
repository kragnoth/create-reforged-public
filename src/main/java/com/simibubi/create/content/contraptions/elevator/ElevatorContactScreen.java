package com.simibubi.create.content.contraptions.elevator;

import java.util.Arrays;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.content.decoration.slidingDoor.DoorControl;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.gui.AllIcons;
import com.simibubi.create.foundation.gui.widget.IconButton;
import com.simibubi.create.foundation.gui.widget.Label;
import com.simibubi.create.foundation.gui.widget.ScrollInput;
import com.simibubi.create.foundation.gui.widget.SelectionScrollInput;
import com.simibubi.create.foundation.lib.gui.AbstractSimiScreen;
import com.simibubi.create.foundation.utility.CreateLang;
import net.createmod.catnip.api.lang.Lang;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;

public class ElevatorContactScreen extends AbstractSimiScreen {

	private final AllGuiTextures background;

	private EditBox shortNameInput;
	private EditBox longNameInput;
	private IconButton confirm;

	private String shortName;
	private String longName;
	private DoorControl doorControl;

	private final BlockPos pos;

	public static void open(ElevatorContactBlockEntity be, Player player) {
		if (player instanceof LocalPlayer)
			Minecraft.getInstance()
				.setScreen(new ElevatorContactScreen(be.getBlockPos(), be.shortName, be.longName, be.doorControls.mode));
	}

	public ElevatorContactScreen(BlockPos pos, String prevShortName, String prevLongName, DoorControl prevDoorControl) {
		super(CreateLang.translateDirect("elevator_contact.title"));
		this.pos = pos;
		this.doorControl = prevDoorControl;
		background = AllGuiTextures.ELEVATOR_CONTACT;
		this.shortName = prevShortName;
		this.longName = prevLongName;
	}

	@Override
	public void init() {
		setWindowSize(background.getWidth() + 30, background.getHeight());
		super.init();

		int x = guiLeft;
		int y = guiTop;

		confirm = new IconButton(x + 200, y + 58, AllIcons.I_CONFIRM);
		confirm.withCallback(this::confirm);
		addRenderableWidget(confirm);

		shortNameInput = editBox(33, 30, 4);
		shortNameInput.setValue(shortName);
		centerInput(x);
		shortNameInput.setResponder(s -> {
			shortName = s;
			centerInput(x);
		});
		shortNameInput.setFocused(true);
		setFocused(shortNameInput);
		shortNameInput.setHighlightPos(0);

		longNameInput = editBox(63, 140, 30);
		longNameInput.setValue(longName);
		longNameInput.setResponder(s -> longName = s);

		addDoorControlWidget(x + 58, y + 57);
	}

	private void addDoorControlWidget(int x, int y) {
		DoorControl playerFacing = DoorControl.NONE;
		Entity cameraEntity = Minecraft.getInstance().getCameraEntity();
		if (cameraEntity != null) {
			Direction direction = cameraEntity.getDirection();
			if (direction == Direction.EAST)
				playerFacing = DoorControl.EAST;
			if (direction == Direction.WEST)
				playerFacing = DoorControl.WEST;
			if (direction == Direction.NORTH)
				playerFacing = DoorControl.NORTH;
			if (direction == Direction.SOUTH)
				playerFacing = DoorControl.SOUTH;
		}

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

	private int centerInput(int x) {
		int centeredX = x + (shortName.isEmpty() ? 34 : 36 - font.width(shortName) / 2);
		shortNameInput.setX(centeredX);
		return centeredX;
	}

	private EditBox editBox(int x, int width, int chars) {
		EditBox editBox = new EditBox(font, guiLeft + x, guiTop + 30, width, 10, CommonComponents.EMPTY);
		editBox.setTextColor(-1);
		editBox.setTextColorUneditable(-1);
		editBox.setBordered(false);
		editBox.setMaxLength(chars);
		editBox.setFocused(false);
		addRenderableWidget(editBox);
		return editBox;
	}

	@Override
	protected void renderWindow(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		int x = guiLeft;
		int y = guiTop;

		background.render(graphics, x, y);

		FormattedCharSequence title = this.title.getVisualOrderText();
		graphics.text(font, title, x + (background.getWidth() - 8) / 2 - font.width(title) / 2, y + 6, 0xFF2F3738,
			false);

		graphics.item(new ItemStack(AllBlocks.ELEVATOR_CONTACT.get()), x + background.getWidth() + 8,
			y + background.getHeight() - 40);
	}

	@Override
	protected void renderWindowForeground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTicks) {
		super.renderWindowForeground(graphics, mouseX, mouseY, partialTicks);
		MutableComponent rmbToEdit = CreateLang.translate("gui.schedule.lmb_edit")
			.style(ChatFormatting.DARK_GRAY)
			.style(ChatFormatting.ITALIC)
			.component();
		int x = guiLeft;
		int y = guiTop;
		if (inside(mouseX, mouseY, x + 21, y + 23, 30, 18))
			graphics.setComponentTooltipForNextFrame(font, List.of(CreateLang.translate("elevator_contact.floor_identifier")
				.color(0x5391E1)
				.component(), rmbToEdit), mouseX, mouseY);
		else if (inside(mouseX, mouseY, x + 57, y + 23, 147, 18))
			graphics.setComponentTooltipForNextFrame(font, List.of(CreateLang.translate("elevator_contact.floor_description")
				.color(0x5391E1)
				.component(), CreateLang.translate("crafting_blueprint.optional")
					.style(ChatFormatting.GRAY)
					.component(), rmbToEdit), mouseX, mouseY);
	}

	private static boolean inside(int mouseX, int mouseY, int x, int y, int w, int h) {
		return mouseX >= x && mouseY >= y && mouseX < x + w && mouseY < y + h;
	}

	@Override
	public boolean mouseClicked(MouseButtonEvent click, boolean doubled) {
		boolean consumed = super.mouseClicked(click, doubled);

		if (!shortNameInput.isFocused()) {
			int length = shortNameInput.getValue()
				.length();
			shortNameInput.setHighlightPos(length);
			shortNameInput.setCursorPosition(length);
		}

		if (!consumed && click.x() > guiLeft + 22 && click.y() > guiTop + 24 && click.x() < guiLeft + 50
			&& click.y() < guiTop + 40) {
			setFocused(shortNameInput);
			shortNameInput.setFocused(true);
			return true;
		}

		return consumed;
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (input.key() == GLFW.GLFW_KEY_ENTER) {
			confirm();
			return true;
		}
		if (super.keyPressed(input))
			return true;
		if (input.key() == GLFW.GLFW_KEY_ESCAPE && this.shouldCloseOnEsc()) {
			this.onClose();
			return true;
		}
		return false;
	}

	private void confirm() {
		ClientPacketDistributor.sendToServer(new ElevatorContactEditPacket(pos, shortName, longName, doorControl));
		onClose();
	}

}
