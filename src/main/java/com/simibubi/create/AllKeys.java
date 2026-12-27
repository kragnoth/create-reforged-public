package com.simibubi.create;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyModifier;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public enum AllKeys {
	TOOL_MENU("toolmenu", GLFW.GLFW_KEY_LEFT_ALT),
	TOOLBELT("toolbelt", GLFW.GLFW_KEY_LEFT_ALT),
	ACTIVATE_TOOL("", GLFW.GLFW_KEY_LEFT_CONTROL),
	ROTATE_MENU("rotate_menu", GLFW.GLFW_KEY_UNKNOWN),
	;

	private static final KeyMapping.Category CATEGORY = new KeyMapping.Category(Create.asResource("main"));

	private KeyMapping keybind;
	private final String description;
	private final int key;
	private final boolean modifiable;

	AllKeys(String description, int defaultKey) {
		this.description = Create.ID + ".keyinfo." + description;
		this.key = defaultKey;
		this.modifiable = !description.isEmpty();
	}

	@SubscribeEvent
	public static void register(RegisterKeyMappingsEvent event) {
		event.registerCategory(CATEGORY);
		for (AllKeys key : values()) {
			if (!key.modifiable)
				continue;
			key.keybind = new KeyMapping(key.description, key.key, CATEGORY);
			event.register(key.keybind);
		}
	}

	public KeyMapping getKeybind() {
		return keybind;
	}

	public boolean isPressed() {
		if (!modifiable)
			return isKeyDown(key);
		return keybind.isDown();
	}

	public String getBoundKey() {
		return keybind.getTranslatedKeyMessage()
			.getString()
			.toUpperCase();
	}

	public boolean doesModifierAndCodeMatch(int code) {
		KeyModifier modifier = keybind.getKeyModifier();
		return code == keybind.getKey()
			.getValue()
			&& (modifier == KeyModifier.NONE || KeyModifier.getActiveModifiers()
				.contains(modifier));
	}

	public static boolean isKeyDown(int key) {
		if (key == InputConstants.UNKNOWN.getValue())
			return false;
		return InputConstants.isKeyDown(Minecraft.getInstance()
			.getWindow(), key);
	}

	public static boolean ctrlDown() {
		return Minecraft.getInstance()
			.hasControlDown();
	}

	public static boolean shiftDown() {
		return Minecraft.getInstance()
			.hasShiftDown();
	}

	public static boolean altDown() {
		return Minecraft.getInstance()
			.hasAltDown();
	}
}
