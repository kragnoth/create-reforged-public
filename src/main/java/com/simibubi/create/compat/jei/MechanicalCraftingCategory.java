package com.simibubi.create.compat.jei;

import java.util.List;
import java.util.Optional;

import com.simibubi.create.content.kinetics.crafter.MechanicalCraftingRecipe;
import com.simibubi.create.foundation.gui.AllGuiTextures;

import mezz.jei.api.constants.VanillaTypes;
import mezz.jei.api.gui.builder.IRecipeLayoutBuilder;
import mezz.jei.api.gui.builder.IRecipeSlotBuilder;
import mezz.jei.api.gui.drawable.IDrawable;
import mezz.jei.api.ingredients.IIngredientRenderer;
import mezz.jei.api.recipe.IFocusGroup;
import mezz.jei.api.recipe.category.AbstractRecipeCategory;
import mezz.jei.api.recipe.types.IRecipeHolderType;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;

import com.simibubi.create.compat.jei.animation.Machines;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
public class MechanicalCraftingCategory extends AbstractRecipeCategory<RecipeHolder<MechanicalCraftingRecipe>> {

	private static final int GRID = 97;

	public MechanicalCraftingCategory(IRecipeHolderType<MechanicalCraftingRecipe> type, IDrawable icon) {
		super(type, Component.translatable("create.recipe.mechanical_crafting"), icon, 177, 107);
	}

	private static float scale(MechanicalCraftingRecipe recipe) {
		return Math.min(1, GRID / (19f * Math.max(recipe.pattern()
			.width(),
			recipe.pattern()
				.height())));
	}

	@Override
	public void setRecipe(IRecipeLayoutBuilder builder, RecipeHolder<MechanicalCraftingRecipe> holder,
		IFocusGroup focuses) {
		MechanicalCraftingRecipe recipe = holder.value();
		int width = recipe.pattern()
			.width();
		int height = recipe.pattern()
			.height();
		float scale = scale(recipe);
		float pitch = 19 * scale;
		int left = 2 + (int) ((GRID - width * pitch) / 2);
		int top = 2 + (int) ((GRID - height * pitch) / 2);

		List<Optional<Ingredient>> ingredients = recipe.pattern()
			.ingredients();
		for (int i = 0; i < ingredients.size(); i++) {
			Optional<Ingredient> ingredient = ingredients.get(i);
			if (ingredient.isEmpty())
				continue;
			IRecipeSlotBuilder slot = builder
				.addInputSlot(left + 1 + (int) (i % width * pitch), top + 1 + (int) (i / width * pitch))
				.add(ingredient.get());
			if (scale < 1)
				slot.setCustomRenderer(VanillaTypes.ITEM_STACK, new ScaledItemRenderer(scale));
			else
				slot.setStandardSlotBackground();
		}

		builder.addOutputSlot(134, 81)
			.setStandardSlotBackground()
			.add(recipe.assemble(null));
	}

	@Override
	public void draw(RecipeHolder<MechanicalCraftingRecipe> holder, IRecipeSlotsView slots, GuiGraphicsExtractor graphics,
		double mouseX, double mouseY) {
		AllGuiTextures.JEI_DOWN_ARROW.render(graphics, 128, 59);
		Machines.crafter(graphics, 129, 25);
		long crafters = holder.value()
			.pattern()
			.ingredients()
			.stream()
			.filter(Optional::isPresent)
			.count();
		graphics.text(Minecraft.getInstance().font, Long.toString(crafters), 142, 39, 0xFFFFFFFF);
	}

	private record ScaledItemRenderer(float scale) implements IIngredientRenderer<ItemStack> {

		@Override
		public void render(GuiGraphicsExtractor graphics, ItemStack stack) {
			graphics.pose()
				.pushMatrix();
			graphics.pose()
				.scale(scale, scale);
			graphics.item(stack, 0, 0);
			graphics.pose()
				.popMatrix();
		}

		@Override
		public List<Component> getTooltip(ItemStack stack, TooltipFlag flag) {
			Minecraft minecraft = Minecraft.getInstance();
			return stack.getTooltipLines(Item.TooltipContext.of(minecraft.level), minecraft.player, flag);
		}

		@Override
		public int getWidth() {
			return Math.max(1, (int) (16 * scale));
		}

		@Override
		public int getHeight() {
			return getWidth();
		}
	}

}
