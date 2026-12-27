package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.armor.BacktankItem;
import com.simibubi.create.foundation.advancement.AllAdvancements;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.SmithingMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.ItemEnchantments;

@Mixin(SmithingMenu.class)
public class SmithingMenuMixin {
	@Inject(method = "onTake", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/inventory/ResultContainer;awardUsedRecipes(Lnet/minecraft/world/entity/player/Player;Ljava/util/List;)V"))
	private void create$awardAdvancementWhenTrimmingCardboardArmor(Player player, ItemStack stack, CallbackInfo ci) {
		if (stack.is(AllItems.CARDBOARD_HELMET.get()) ||
			stack.is(AllItems.CARDBOARD_CHESTPLATE.get()) ||
			stack.is(AllItems.CARDBOARD_LEGGINGS.get()) ||
			stack.is(AllItems.CARDBOARD_BOOTS.get())) {
			AllAdvancements.CARDBOARD_ARMOR_TRIM.awardTo(player);
		}
	}

	@Inject(method = "createResult", at = @At("RETURN"))
	private void create$preventUnbreakingOnBacktanks(CallbackInfo ci) {
		SmithingMenu menu = (SmithingMenu) (Object) this;
		ItemStack result = menu.getSlot(menu.getResultSlot())
			.getItem();
		if (!(result.getItem() instanceof BacktankItem))
			return;
		ItemEnchantments.Mutable enchantments = new ItemEnchantments.Mutable(
			result.getOrDefault(DataComponents.ENCHANTMENTS, ItemEnchantments.EMPTY));
		enchantments.removeIf(enchantment -> !result.supportsEnchantment(enchantment));
		result.set(DataComponents.ENCHANTMENTS, enchantments.toImmutable());
	}
}
