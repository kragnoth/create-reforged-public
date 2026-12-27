package com.simibubi.create.content.equipment.blueprint;

import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.item.crafting.PlacementInfo;
import java.util.List;

import com.simibubi.create.AllDataComponents;
import com.simibubi.create.AllItems;
import com.simibubi.create.content.logistics.filter.AttributeFilterWhitelistMode;
import com.simibubi.create.content.logistics.item.filter.attribute.ItemAttribute.ItemAttributeEntry;
import com.simibubi.create.content.logistics.item.filter.attribute.attributes.InTagAttribute;
import com.simibubi.create.foundation.item.ItemHelper;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.decoration.HangingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.level.Level;

import net.neoforged.neoforge.items.ItemStackHandler;

public class BlueprintItem extends Item {

	public BlueprintItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult useOn(UseOnContext ctx) {
		Direction face = ctx.getClickedFace();
		Player player = ctx.getPlayer();
		ItemStack stack = ctx.getItemInHand();
		BlockPos pos = ctx.getClickedPos()
			.relative(face);

		if (player != null && !player.mayUseItemAt(pos, face, stack))
			return InteractionResult.FAIL;

		Level world = ctx.getLevel();
		HangingEntity hangingentity = new BlueprintEntity(world, pos, face, face.getAxis()
			.isHorizontal() ? Direction.DOWN : ctx.getHorizontalDirection());
		TypedEntityData<EntityType<?>> customData = stack.get(DataComponents.ENTITY_DATA);

		if (customData != null)
			EntityType.updateCustomEntityTag(world, player, hangingentity, customData);
		if (!hangingentity.survives())
			return InteractionResult.CONSUME;
		if (!world.isClientSide()) {
			hangingentity.playPlacementSound();
			world.addFreshEntity(hangingentity);
		}

		stack.shrink(1);
		return InteractionResult.SUCCESS;
	}

	public static void assignCompleteRecipe(Level level, ItemStackHandler inv, Recipe<?> recipe) {
		for (int i = 0; i < 9; i++)
			inv.setStackInSlot(i, ItemStack.EMPTY);
		inv.setStackInSlot(9, recipe.display()
			.stream()
			.findFirst()
			.map(display -> display.result()
				.resolveForFirstStack(SlotDisplayContext.fromLevel(level)))
			.orElse(ItemStack.EMPTY));

		PlacementInfo info = recipe.placementInfo();
		int width = recipe instanceof ShapedRecipe shaped ? shaped.getWidth() : 3;
		for (int i = 0; i < info.slotsToIngredientIndex()
			.size(); i++) {
			int ingredient = info.slotsToIngredientIndex()
				.getInt(i);
			int slot = i / width * 3 + i % width;
			if (ingredient != PlacementInfo.EMPTY_SLOT && slot < 9)
				inv.setStackInSlot(slot, convertIngredientToFilter(info.ingredients()
					.get(ingredient)));
		}
	}

	private static ItemStack convertIngredientToFilter(Ingredient ingredient) {
		if (!ingredient.isCustom() && ingredient.getValues()
			.unwrapKey()
			.isPresent()) {
			ItemStack filterItem = new ItemStack(AllItems.ATTRIBUTE_FILTER.get());
			filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_WHITELIST_MODE.get(),
				AttributeFilterWhitelistMode.WHITELIST_DISJ);
			filterItem.set(AllDataComponents.ATTRIBUTE_FILTER_MATCHED_ATTRIBUTES.get(),
				List.of(new ItemAttributeEntry(new InTagAttribute(ingredient.getValues()
					.unwrapKey()
					.get()), false)));
			return filterItem;
		}

		List<ItemStack> accepted = ingredient.items()
			.map(ItemStack::new)
			.toList();
		if (accepted.isEmpty() || accepted.size() > 18)
			return ItemStack.EMPTY;
		if (accepted.size() == 1)
			return accepted.get(0);

		ItemStack result = new ItemStack(AllItems.FILTER.get());
		ItemStackHandler filterItems = AllItems.FILTER.get()
			.getFilterItemHandler(result);
		for (int i = 0; i < accepted.size(); i++)
			filterItems.setStackInSlot(i, accepted.get(i));
		result.set(AllDataComponents.FILTER_ITEMS.get(), ItemHelper.containerContentsFromHandler(filterItems));
		return result;
	}

}
