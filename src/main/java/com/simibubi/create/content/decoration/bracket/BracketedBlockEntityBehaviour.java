package com.simibubi.create.content.decoration.bracket;

import java.util.Optional;
import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.fluids.pipes.FluidPipeBlock;
import com.simibubi.create.content.contraptions.StructureTransform;
import com.simibubi.create.content.fluids.FluidPropagator;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class BracketedBlockEntityBehaviour extends BlockEntityBehaviour {

	public static final BehaviourType<BracketedBlockEntityBehaviour> TYPE = new BehaviourType<>();

	private @Nullable BlockState bracket;
	private boolean reRender;
	private final Predicate<BlockState> pred;

	public BracketedBlockEntityBehaviour(SmartBlockEntity be) {
		this(be, state -> true);
	}

	public BracketedBlockEntityBehaviour(SmartBlockEntity be, Predicate<BlockState> pred) {
		super(be);
		this.pred = pred;
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}

	public void applyBracket(BlockState state) {
		this.bracket = state;
		reRender = true;
		blockEntity.notifyUpdate();
		Level level = getWorld();
		if (level.isClientSide())
			return;
		blockEntity.getBlockState()
			.updateNeighbourShapes(level, getPos(), 3);
	}

	public void transformBracket(StructureTransform transform) {
		if (bracket != null)
			applyBracket(transform.apply(bracket));
	}

	public @Nullable BlockState removeBracket(boolean inOnReplacedContext) {
		if (bracket == null)
			return null;
		BlockState removed = bracket;
		Level level = getWorld();
		if (!level.isClientSide())
			level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, getPos(), Block.getId(bracket));
		bracket = null;
		reRender = true;
		if (inOnReplacedContext) {
			blockEntity.sendData();
			return removed;
		}
		blockEntity.notifyUpdate();
		if (!level.isClientSide())
			blockEntity.getBlockState()
				.updateNeighbourShapes(level, getPos(), 3);
		return removed;
	}

	@Override
	public void destroy() {
		Level level = getWorld();
		if (bracket == null || level == null || level.isClientSide())
			return;
		BlockState removed = bracket;
		bracket = null;
		Block.popResource(level, getPos(), new ItemStack(removed.getBlock()));
	}

	public boolean isBracketPresent() {
		return bracket != null;
	}

	public boolean isBracketValid(BlockState bracketState) {
		return bracketState.getBlock() instanceof BracketBlock;
	}

	public @Nullable BlockState getBracket() {
		return bracket;
	}

	public boolean canHaveBracket() {
		return pred.test(blockEntity.getBlockState());
	}

	@Override
	public void write(ValueOutput output, boolean clientPacket) {
		if (bracket != null && isBracketValid(bracket))
			output.store("Bracket", BlockState.CODEC, bracket);
		if (clientPacket && reRender) {
			output.putBoolean("Redraw", true);
			reRender = false;
		}
		super.write(output, clientPacket);
	}

	@Override
	public void read(ValueInput input, boolean clientPacket) {
		BlockState previous = bracket;
		bracket = input.read("Bracket", BlockState.CODEC)
			.filter(this::isBracketValid)
			.orElse(null);
		if (clientPacket && getWorld() != null && (previous != bracket || input.getBooleanOr("Redraw", false)))
			redraw();
		super.read(input, clientPacket);
	}

	private void redraw() {
		if (!blockEntity.isVirtual())
			blockEntity.requestModelDataUpdate();
		getWorld().sendBlockUpdated(getPos(), blockEntity.getBlockState(), blockEntity.getBlockState(), 16);
	}

	public static boolean tryRemoveBracket(UseOnContext context) {
		Level level = context.getLevel();
		BlockPos pos = context.getClickedPos();
		BracketedBlockEntityBehaviour behaviour = BlockEntityBehaviour.get(level, pos, TYPE);
		if (behaviour == null || !behaviour.isBracketPresent())
			return false;
		BlockState removed = behaviour.removeBracket(false);
		if (level.isClientSide() || removed == null)
			return true;

		Player player = context.getPlayer();
		if (player != null && !player.isCreative())
			player.getInventory()
				.placeItemBackInInventory(new ItemStack(removed.getBlock()));

		BlockState state = level.getBlockState(pos);
		if (state.getBlock() instanceof FluidPipeBlock pipe) {
			Direction.Axis axis = FluidPropagator.getStraightPipeAxis(state);
			Direction preferred = axis == null ? Direction.UP : Direction.fromAxisAndDirection(axis,
				Direction.AxisDirection.POSITIVE);
			BlockState updated = pipe.updateBlockState(state, preferred, null, level, pos);
			if (updated != state)
				level.setBlockAndUpdate(pos, updated);
		}
		return true;
	}

	public static Optional<BracketedBlockEntityBehaviour> of(@Nullable BlockEntity be) {
		return Optional.ofNullable(BlockEntityBehaviour.get(be, TYPE));
	}

	@Override
	public ItemRequirement getRequiredItems() {
		return isBracketPresent() ? ItemRequirement.of(bracket, null) : ItemRequirement.NONE;
	}

	@Override
	public boolean isSafeNBT() {
		return true;
	}

}
