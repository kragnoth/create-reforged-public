package com.simibubi.create.foundation.utility;

import java.util.ArrayList;
import java.util.List;

import org.lwjgl.glfw.GLFW;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;

public class ControlsUtil {

	private static List<KeyMapping> standardControls;

	public static List<KeyMapping> getControls() {
		if (standardControls == null) {
			Options gameSettings = Minecraft.getInstance().options;
			standardControls = new ArrayList<>(6);
			standardControls.add(gameSettings.keyUp);
			standardControls.add(gameSettings.keyDown);
			standardControls.add(gameSettings.keyLeft);
			standardControls.add(gameSettings.keyRight);
			standardControls.add(gameSettings.keyJump);
			standardControls.add(gameSettings.keyShift);
		}
		return standardControls;
	}

	public static boolean isActuallyPressed(KeyMapping kb) {
		InputConstants.Key key = kb.getKey();
		long window = Minecraft.getInstance()
			.getWindow()
			.handle();
		if (key.getType() == InputConstants.Type.MOUSE)
			return GLFW.glfwGetMouseButton(window, key.getValue()) == GLFW.GLFW_PRESS;
		return key.getValue() != InputConstants.UNKNOWN.getValue() && GLFW.glfwGetKey(window, key.getValue()) == GLFW.GLFW_PRESS;
	}
}
