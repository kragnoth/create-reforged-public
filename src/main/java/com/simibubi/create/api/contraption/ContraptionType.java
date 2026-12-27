package com.simibubi.create.api.contraption;

import java.util.function.Supplier;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllContraptionTypes;
import com.simibubi.create.api.registry.CreateBuiltInRegistries;
import com.simibubi.create.content.contraptions.Contraption;

import net.minecraft.resources.Identifier;
import net.minecraft.tags.TagKey;

public final class ContraptionType {
	public final Supplier<? extends Contraption> factory;

	public ContraptionType(Supplier<? extends Contraption> factory) {
		this.factory = factory;
	}

	public boolean is(TagKey<ContraptionType> tag) {
		return CreateBuiltInRegistries.CONTRAPTION_TYPE.wrapAsHolder(this).is(tag);
	}

	@Nullable
	public static Contraption fromType(String typeId) {
		Supplier<ContraptionType> legacy = AllContraptionTypes.BY_LEGACY_NAME.get(typeId);
		if (legacy != null) {
			return legacy.get().factory.get();
		}

		Identifier id = Identifier.tryParse(typeId);
		ContraptionType type = id == null ? null : CreateBuiltInRegistries.CONTRAPTION_TYPE.getValue(id);
		return type == null ? null : type.factory.get();
	}
}
