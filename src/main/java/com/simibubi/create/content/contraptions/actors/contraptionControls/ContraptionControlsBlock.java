package com.simibubi.create.content.contraptions.actors.contraptionControls;

import org.jspecify.annotations.Nullable;
import net.minecraft.world.level.redstone.Orientation;
import com.mojang.serialization.MapCodec;
import com.simibubi.create.AllBlockEntityTypes;
import net.createmod.catnip.api.math.VoxelShaper;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.shapes.Shapes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.content.contraptions.actors.trainControls.ControlsBlock;
import com.simibubi.create.foundation.block.IBE;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

import org.jetbrains.annotations.NotNull;

public class ContraptionControlsBlock extends ControlsBlock implements IBE<ContraptionControlsBlockEntity> {

	private static final VoxelShaper LOCAL_CONTRAPTION_CONTROLS = VoxelShaper.forHorizontal(Shapes.or(Block.box(0, 0, 6, 2, 16, 16), Block.box(14, 0, 6, 16, 16, 16), Block.box(0, 0, 14, 16, 16, 16), Block.box(0, 0, 6, 16, 12, 16), Block.box(0, 0, 4, 16, 2, 16)), Direction.NORTH);
	private static final VoxelShaper LOCAL_CONTRAPTION_CONTROLS_COLLISION = VoxelShaper.forHorizontal(Shapes.or(Block.box(0, 0, 6, 2, 16, 16), Block.box(14, 0, 6, 16, 16, 16), Block.box(0, 0, 14, 16, 16, 16), Block.box(0, 0, 7, 16, 12, 16)), Direction.NORTH);

	public static final MapCodec<ContraptionControlsBlock> CODEC = simpleCodec(ContraptionControlsBlock::new);

	public ContraptionControlsBlock(Properties pProperties) {
		super(pProperties);
	}

	@Override
	protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
		return onBlockEntityUse(level, pos, cte -> {
			cte.pressButton();
			if (!level.isClientSide()) {
				cte.disabled = !cte.disabled;
				cte.notifyUpdate();
				ContraptionControlsBlockEntity.sendStatus(player, cte.filtering.getFilter(), !cte.disabled);
				AllSoundEvents.CONTROLLER_CLICK.playOnServer(cte.getLevel(), cte.getBlockPos(), 1, cte.disabled ? 0.8f : 1.5f);
			}
			return InteractionResult.SUCCESS;
		});
	}

	@Override
	public void neighborChanged(BlockState pState, Level pLevel, BlockPos pPos, Block pBlock, @Nullable Orientation orientation, boolean pIsMoving) {
		withBlockEntityDo(pLevel, pPos, ContraptionControlsBlockEntity::updatePoweredState);
	}

	@Override
	public VoxelShape getShape(BlockState pState, BlockGetter pLevel, BlockPos pPos, CollisionContext pContext) {
		return LOCAL_CONTRAPTION_CONTROLS.get(pState.getValue(FACING));
	}
	
	@Override
	public VoxelShape getCollisionShape(BlockState pState, BlockGetter pLevel, BlockPos pPos,
		CollisionContext pContext) {
		return LOCAL_CONTRAPTION_CONTROLS_COLLISION.get(pState.getValue(FACING));
	}

	@Override
	public Class<ContraptionControlsBlockEntity> getBlockEntityClass() {
		return ContraptionControlsBlockEntity.class;
	}

	@Override
	public BlockEntityType<? extends ContraptionControlsBlockEntity> getBlockEntityType() {
		return AllBlockEntityTypes.CONTRAPTION_CONTROLS.get();
	}

	@Override
	protected @NotNull MapCodec<? extends HorizontalDirectionalBlock> codec() {
		return CODEC;
	}
}
