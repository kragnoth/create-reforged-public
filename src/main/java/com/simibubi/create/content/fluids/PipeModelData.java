package com.simibubi.create.content.fluids;

import java.util.Collections;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.decoration.bracket.BracketedBlockEntityBehaviour;
import com.simibubi.create.content.fluids.FluidTransportBehaviour.AttachmentTypes;
import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;

import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.model.data.ModelProperty;

public record PipeModelData(List<AttachmentTypes> attachments, @Nullable BlockState bracket, boolean encased) {

	public static final ModelProperty<PipeModelData> PROPERTY = new ModelProperty<>();

	private static final List<AttachmentTypes> NO_ATTACHMENTS = Collections.nCopies(6, AttachmentTypes.NONE);
	private static final PipeModelData EMPTY = new PipeModelData(NO_ATTACHMENTS, null, false);

	public static @Nullable PipeModelData of(SmartBlockEntity be) {
		FluidTransportBehaviour transport = be.getBehaviour(FluidTransportBehaviour.TYPE);
		BracketedBlockEntityBehaviour bracketed = be.getBehaviour(BracketedBlockEntityBehaviour.TYPE);
		if (be.getLevel() == null || transport == null && bracketed == null)
			return null;
		BlockState bracket = bracketed == null ? null : bracketed.getBracket();
		if (transport == null)
			return bracket == null ? EMPTY : new PipeModelData(NO_ATTACHMENTS, bracket, false);
		return new PipeModelData(transport.updateRimAttachments(), bracket,
			FluidPipeBlock.shouldDrawCasing(be.getLevel(), be.getBlockPos(), be.getBlockState()));
	}

}
