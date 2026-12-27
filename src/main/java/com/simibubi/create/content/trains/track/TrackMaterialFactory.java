package com.simibubi.create.content.trains.track;

import java.util.function.Supplier;
import java.util.stream.Stream;

import org.jspecify.annotations.Nullable;


import com.simibubi.create.AllPartialModels.Partial;
import com.simibubi.create.foundation.lib.platform.CatnipServices;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.level.ItemLike;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.neoforge.common.Tags.Items;

public class TrackMaterialFactory {
	private final Identifier id;
	private String langName;
	private Supplier<Supplier<? extends TrackBlock>> trackBlock;
	private @Nullable Ingredient sleeperIngredient = null;
	private @Nullable Ingredient railsIngredient = null;
	private Identifier particle;
	private TrackMaterial.TrackType trackType = TrackMaterial.TrackType.STANDARD;

	private TrackMaterial.TrackType.@Nullable TrackBlockFactory customFactory = null;

	private TrackMaterial.TrackModelHolder modelHolder;
	private Partial tieModel;
	private Partial leftSegmentModel;
	private Partial rightSegmentModel;

	public TrackMaterialFactory(Identifier id) {
		this.id = id;
	}

	public static TrackMaterialFactory make(Identifier id) {
		return new TrackMaterialFactory(id);
	}

	public TrackMaterialFactory lang(String langName) {
		this.langName = langName;
		return this;
	}

	public TrackMaterialFactory block(Supplier<Supplier<? extends TrackBlock>> trackBlock) {
		this.trackBlock = trackBlock;
		return this;
	}

	public TrackMaterialFactory defaultModels() {
		if (CatnipServices.PLATFORM.getEnv().isClient())
			this.modelHolder = TrackMaterial.TrackModelHolder.DEFAULT;
		return this;
	}

	public TrackMaterialFactory sleeper(Ingredient sleeperIngredient) {
		this.sleeperIngredient = sleeperIngredient;
		return this;
	}

	public TrackMaterialFactory sleeper(ItemLike... items) {
		this.sleeperIngredient = Ingredient.of(items);
		return this;
	}

	public TrackMaterialFactory rails(Ingredient railsIngredient) {
		this.railsIngredient = railsIngredient;
		return this;
	}

	public TrackMaterialFactory rails(ItemLike... items) {
		this.railsIngredient = Ingredient.of(items);
		return this;
	}

	public TrackMaterialFactory noRecipeGen() {
		this.railsIngredient = null;
		this.sleeperIngredient = null;
		return this;
	}

	public TrackMaterialFactory particle(Identifier particle) {
		this.particle = particle;
		return this;
	}

	public TrackMaterialFactory trackType(TrackMaterial.TrackType trackType) {
		this.trackType = trackType;
		return this;
	}

	public TrackMaterialFactory standardModels() {
		if (CatnipServices.PLATFORM.getEnv().isClient()) {
			String namespace = id.getNamespace();
			String prefix = "block/track/" + id.getPath() + "/";
			tieModel = Partial.of(Identifier.fromNamespaceAndPath(namespace, prefix + "tie"));
			leftSegmentModel = Partial.of(Identifier.fromNamespaceAndPath(namespace, prefix + "segment_left"));
			rightSegmentModel = Partial.of(Identifier.fromNamespaceAndPath(namespace, prefix + "segment_right"));
		}
		return this;
	}

	public TrackMaterialFactory customModels(Supplier<Supplier<Partial>> tieModel, Supplier<Supplier<Partial>> leftSegmentModel, Supplier<Supplier<Partial>> rightSegmentModel) {
		if (CatnipServices.PLATFORM.getEnv().isClient()) {
			this.tieModel = tieModel.get().get();
			this.leftSegmentModel = leftSegmentModel.get().get();
			this.rightSegmentModel = rightSegmentModel.get().get();
		}
		return this;
	}

	public TrackMaterialFactory customBlockFactory(TrackMaterial.TrackType.TrackBlockFactory factory) {
		this.customFactory = factory;
		return this;
	}

	public TrackMaterial build() {
		assert trackBlock != null;
		assert langName != null;
		assert particle != null;
		assert trackType != null;
		assert id != null;
		if (CatnipServices.PLATFORM.getEnv().isClient()) {
			assert modelHolder != null;
			if (tieModel != null || leftSegmentModel != null || rightSegmentModel != null) {
				assert tieModel != null && leftSegmentModel != null && rightSegmentModel != null;
				modelHolder = new TrackMaterial.TrackModelHolder(tieModel, leftSegmentModel, rightSegmentModel);
			}
		}
		return new TrackMaterial(id, langName, trackBlock, particle, sleeperIngredient, railsIngredient, trackType, () -> () -> modelHolder, customFactory);
	}
}
