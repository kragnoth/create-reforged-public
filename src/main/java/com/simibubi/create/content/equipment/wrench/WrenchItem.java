package com.simibubi.create.content.equipment.wrench;

import com.simibubi.create.Create;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class WrenchItem extends Item {

	public static final TagKey<Block> WRENCH_PICKUP = TagKey.create(Registries.BLOCK, Create.asResource("wrench_pickup"));

	public WrenchItem(Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
		Player player = context.getPlayer();
		if (player == null || !player.mayBuild())
			return InteractionResult.PASS;

		BlockState state = context.getLevel()
			.getBlockState(context.getClickedPos());
		Block block = state.getBlock();

		if (!(block instanceof IWrenchable actor)) {
			if (player.isShiftKeyDown() && canWrenchPickup(state))
				return onItemUseOnOther(context);
			return InteractionResult.PASS;
		}

		if (player.isShiftKeyDown())
			return actor.onSneakWrenched(state, context);
		return actor.onWrenched(state, context);
	}

	private boolean canWrenchPickup(BlockState state) {
		return state.is(WRENCH_PICKUP);
	}

	private InteractionResult onItemUseOnOther(UseOnContext context) {
		Player player = context.getPlayer();
		Level world = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BlockState state = world.getBlockState(pos);
		if (!(world instanceof ServerLevel serverLevel))
			return InteractionResult.SUCCESS;
		if (player != null && !player.isCreative())
			Block.getDrops(state, serverLevel, pos, world.getBlockEntity(pos), player, context.getItemInHand())
				.forEach(itemStack -> player.getInventory()
					.placeItemBackInInventory(itemStack));
		state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, true);
		world.destroyBlock(pos, false);
		IWrenchable.playRemoveSound(world, pos);
		return InteractionResult.SUCCESS;
	}

}
