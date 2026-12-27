package com.simibubi.create.content.logistics.factoryBoard;

import net.minecraft.sounds.SoundSource;
import java.util.UUID;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.logistics.factoryBoard.FactoryPanelBlock.PanelSlot;
import com.simibubi.create.content.logistics.packagerLink.LogisticallyLinkedBlockItem;
import com.simibubi.create.foundation.block.IBE;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.UUIDUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.TypedEntityData;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class FactoryPanelBlockItem extends LogisticallyLinkedBlockItem {

	public FactoryPanelBlockItem(Block pBlock, Properties pProperties) {
		super(pBlock, pProperties);
	}

	@Override
	public InteractionResult place(BlockPlaceContext pContext) {
		ItemStack stack = pContext.getItemInHand();

		if (!isTuned(stack)) {
			pContext.getLevel().playSound(null, pContext.getClickedPos(), AllSoundEvents.DENY.get(), SoundSource.PLAYERS, 1, 0.5f);
			pContext.getPlayer()
				.sendOverlayMessage(CreateLang.translate("factory_panel.tune_before_placing")
					.component());
			return InteractionResult.FAIL;
		}

		return super.place(pContext);
	}

	@Override
	protected boolean updateCustomBlockEntityTag(BlockPos pos, Level level, Player player, ItemStack stack,
		BlockState state) {
		return super.updateCustomBlockEntityTag(pos, level, player, fixCtrlCopiedStack(stack), state);
	}

	public static ItemStack fixCtrlCopiedStack(ItemStack stack) {
		if (isTuned(stack) && networkFromStack(stack) == null) {
			CompoundTag bet = stack.get(DataComponents.BLOCK_ENTITY_DATA)
				.copyTagWithoutId();
			UUID frequency = UUID.randomUUID();

			for (PanelSlot slot : PanelSlot.values()) {
				CompoundTag panelTag = bet.getCompoundOrEmpty(slot.getSerializedName());
				frequency = panelTag.read("Freq", UUIDUtil.CODEC)
					.orElse(frequency);
			}

			bet = new CompoundTag();
			bet.store("Freq", UUIDUtil.CODEC, frequency);

			stack.set(DataComponents.BLOCK_ENTITY_DATA, 
				TypedEntityData.of(((IBE<?>) ((BlockItem) stack.getItem()).getBlock()).getBlockEntityType(), bet));
		}

		return stack;
	}

}
