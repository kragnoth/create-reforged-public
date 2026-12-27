package com.simibubi.create.content.equipment.tool;

import com.simibubi.create.Create;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ToolMaterial;

public class AllToolMaterials {
	public static final TagKey<Item> REPAIRS_CARDBOARD =
		TagKey.create(Registries.ITEM, Create.asResource("repairs_cardboard_armor"));

	public static final ToolMaterial CARDBOARD =
		new ToolMaterial(BlockTags.INCORRECT_FOR_WOODEN_TOOL, 1, 1, 2, 1, REPAIRS_CARDBOARD);
}
