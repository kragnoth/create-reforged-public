package com.simibubi.create.content.redstone.displayLink;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.redstone.displayLink.ClickToLinkBlockItem.ClickToLinkData;
import com.simibubi.create.foundation.lib.outliner.Outliner;

import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;

public class ClickToLinkClient {

	private static BlockPos lastShownPos = null;
	private static AABB lastShownAABB = null;

	public static void clientTick() {
		Minecraft mc = Minecraft.getInstance();
		if (mc.player == null || mc.level == null)
			return;
		ItemStack held = mc.player.getMainHandItem();
		if (!(held.getItem() instanceof ClickToLinkBlockItem blockItem))
			return;
		ClickToLinkData data = held.get(AllDataComponents.CLICK_TO_LINK_DATA);
		if (data == null)
			return;

		BlockPos selectedPos = data.selectedPos();
		if (!selectedPos.equals(lastShownPos)) {
			lastShownAABB = blockItem.getSelectionBounds(mc.level, selectedPos);
			lastShownPos = selectedPos;
		}

		Outliner.getInstance()
			.showAABB("target", lastShownAABB)
			.colored(0xffcb74)
			.lineWidth(1 / 16f);
	}

}
