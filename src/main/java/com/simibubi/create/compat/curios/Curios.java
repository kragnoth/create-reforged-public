package com.simibubi.create.compat.curios;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllTags;
import com.simibubi.create.content.equipment.armor.BacktankUtil;
import com.simibubi.create.content.equipment.goggles.GogglesItem;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.loading.FMLEnvironment;
import top.theillusivec4.curios.api.CuriosCapability;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

public class Curios {
	public static final String ID = "curios";

	public static void initIfLoaded(IEventBus modEventBus) {
		if (ModList.get()
			.isLoaded(ID))
			init(modEventBus);
	}

	private static List<ItemStack> stacks(LivingEntity entity) {
		ICuriosItemHandler inventory = entity.getCapability(CuriosCapability.INVENTORY);
		if (inventory == null)
			return Collections.emptyList();
		List<ItemStack> stacks = new ArrayList<>();
		for (ICurioStacksHandler stacksHandler : inventory.getCurios()
			.values()) {
			int slots = stacksHandler.getSlots();
			for (int slot = 0; slot < slots; slot++) {
				ItemStack stack = stacksHandler.getStacks()
					.getStackInSlot(slot);
				if (!stack.isEmpty())
					stacks.add(stack);
			}
		}
		return stacks;
	}

	private static void init(IEventBus modEventBus) {
		GogglesItem.addIsWearingPredicate(player -> stacks(player).stream()
			.anyMatch(stack -> stack.is(AllItems.GOGGLES.get())));

		BacktankUtil.addBacktankSupplier(entity -> stacks(entity).stream()
			.filter(AllTags.AllItemTags.PRESSURIZED_AIR_SOURCES::matches)
			.toList());

		if (FMLEnvironment.getDist()
			.isClient())
			CuriosRenderers.init(modEventBus);
	}
}
