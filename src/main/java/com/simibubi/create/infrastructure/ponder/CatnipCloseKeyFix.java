package com.simibubi.create.infrastructure.ponder;

import com.simibubi.create.Create;

import net.createmod.catnip.api.client.gui.CatnipScreenExtensions;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.events.ContainerEventHandler;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ScreenEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public final class CatnipCloseKeyFix {
	private CatnipCloseKeyFix() {}

	@SubscribeEvent
	static void onKeyPressed(ScreenEvent.KeyPressed.Pre event) {
		Screen screen = event.getScreen();
		if (!(screen instanceof CatnipScreenExtensions catnip) || !catnip.shouldCloseOnE()
			|| !Minecraft.getInstance().options.keyInventory.matches(event.getKeyEvent()) || isTyping(screen))
			return;
		screen.onClose();
		event.setCanceled(true);
	}

	private static boolean isTyping(Screen screen) {
		GuiEventListener focused = screen.getFocused();
		while (focused instanceof ContainerEventHandler container && container.getFocused() != null)
			focused = container.getFocused();
		return focused instanceof EditBox;
	}
}
