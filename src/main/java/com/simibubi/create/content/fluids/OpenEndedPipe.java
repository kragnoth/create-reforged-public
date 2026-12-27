package com.simibubi.create.content.fluids;

import com.simibubi.create.AllFluids;

import java.util.function.Predicate;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.fluids.pipes.VanillaFluidTargets;
import com.simibubi.create.foundation.fluid.FluidHelper;
import com.simibubi.create.api.effect.OpenPipeEffectHandler;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.mixin.accessor.FlowingFluidAccessor;
import net.createmod.catnip.api.math.BlockFace;
import com.simibubi.create.infrastructure.config.AllConfigs;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.FluidTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.material.FlowingFluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.fluid.FluidResource;
import net.neoforged.neoforge.transfer.transaction.SnapshotJournal;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class OpenEndedPipe extends FlowSource {

	private @Nullable Level world;
	private final BlockPos pos;
	private final AABB aoe;

	private final OpenEndFluidHandler fluidHandler;
	private final BlockPos outputPos;
	private boolean wasPulling;

	public OpenEndedPipe(BlockFace face) {
		super(face);
		fluidHandler = new OpenEndFluidHandler();
		outputPos = face.getConnectedPos();
		pos = face.getPos();
		AABB box = new AABB(outputPos).expandTowards(0, -1, 0);
		if (face.getFace() == Direction.DOWN)
			box = box.expandTowards(0, -1, 0);
		aoe = box;
	}

	public @Nullable Level getWorld() {
		return world;
	}

	public BlockPos getPos() {
		return pos;
	}

	public BlockPos getOutputPos() {
		return outputPos;
	}

	public AABB getAOE() {
		return aoe;
	}

	@Override
	public void manageSource(Level world, BlockEntity networkBE) {
		this.world = world;
	}

	@Override
	public @Nullable ResourceHandler<FluidResource> provideHandler() {
		return fluidHandler;
	}

	@Override
	public FluidStack provideFluid(Predicate<FluidStack> extractionPredicate) {
		if (!fluidHandler.buffer.isEmpty())
			return super.provideFluid(extractionPredicate);
		FluidStack fromWorld = removeFluidFromSpace(true);
		if (fromWorld.isEmpty())
			return FluidStack.EMPTY;
		FluidStack immediate = fromWorld.copyWithAmount(1);
		return extractionPredicate.test(immediate) ? immediate : FluidStack.EMPTY;
	}

	@Override
	public boolean isEndpoint() {
		return true;
	}

	public void serialize(ValueOutput compound) {
		compound.store("Fluid", FluidStack.OPTIONAL_CODEC, fluidHandler.buffer);
		compound.putBoolean("Pulling", wasPulling);
	}

	public static OpenEndedPipe fromValue(ValueInput compound, BlockPos blockEntityPos, Direction side) {
		OpenEndedPipe oep = new OpenEndedPipe(new BlockFace(blockEntityPos, side));
		oep.fluidHandler.buffer = compound.read("Fluid", FluidStack.OPTIONAL_CODEC)
			.orElse(FluidStack.EMPTY);
		oep.wasPulling = compound.getBooleanOr("Pulling", false);
		return oep;
	}

	private FluidStack removeFluidFromSpace(boolean simulate) {
		FluidStack empty = FluidStack.EMPTY;
		if (world == null)
			return empty;
		if (!world.isLoaded(outputPos))
			return empty;

		BlockState state = world.getBlockState(outputPos);
		FluidState fluidState = state.getFluidState();
		boolean waterlog = state.hasProperty(BlockStateProperties.WATERLOGGED);

		FluidStack drainBlock = VanillaFluidTargets.drainBlock(world, outputPos, state, simulate);
		if (!drainBlock.isEmpty()) {
			if (!simulate && state.hasProperty(BlockStateProperties.LEVEL_HONEY) && drainBlock.getFluid()
				.isSame(AllFluids.HONEY.source.get()))
				AdvancementBehaviour.tryAward(world, pos, AllAdvancements.HONEY_DRAIN);
			return drainBlock;
		}

		if (!waterlog && !state.canBeReplaced())
			return empty;
		if (fluidState.isEmpty() || !fluidState.isSource())
			return empty;

		FluidStack stack = new FluidStack(fluidState.getType(), 1000);

		if (simulate)
			return stack;

		if (FluidHelper.isWater(stack.getFluid()))
			AdvancementBehaviour.tryAward(world, pos, AllAdvancements.WATER_SUPPLY);

		if (waterlog) {
			world.setBlock(outputPos, state.setValue(BlockStateProperties.WATERLOGGED, false), Block.UPDATE_ALL);
			world.scheduleTick(outputPos, Fluids.WATER, 1);
		} else {
			BlockState drained = fluidState.createLegacyBlock();
			if (drained.hasProperty(LiquidBlock.LEVEL))
				drained = drained.setValue(LiquidBlock.LEVEL, 14);
			if (world instanceof ServerLevel serverLevel
				&& drained.getFluidState().getType() instanceof FlowingFluidAccessor flowing
				&& flowing.create$getNewLiquid(serverLevel, outputPos, drained)
					.equals(fluidState))
				return stack;
			world.setBlock(outputPos, drained, Block.UPDATE_ALL);
		}

		return stack;
	}

	private boolean provideFluidToSpace(FluidStack fluid, boolean simulate) {
		if (world == null)
			return false;
		if (!world.isLoaded(outputPos))
			return false;

		BlockState state = world.getBlockState(outputPos);
		FluidState fluidState = state.getFluidState();
		boolean waterlog = state.hasProperty(BlockStateProperties.WATERLOGGED);

		if (!waterlog && !state.canBeReplaced())
			return false;
		if (fluid.isEmpty())
			return false;
		if (!(fluid.getFluid() instanceof FlowingFluid))
			return false;
		if (!FluidHelper.hasBlockState(fluid.getFluid()))
			return true;

		if (!fluidState.isEmpty() && FluidHelper.convertToStill(fluidState.getType()) != fluid.getFluid()) {
			FluidReactions.handlePipeSpillCollision(world, outputPos, fluid.getFluid(), fluidState);
			return false;
		}

		if (fluidState.isSource())
			return false;
		if (waterlog && fluid.getFluid() != Fluids.WATER)
			return false;
		if (simulate)
			return true;

		if (!AllConfigs.pipesPlaceFluidSourceBlocks())
			return true;

		if (world.environmentAttributes()
			.getValue(EnvironmentAttributes.WATER_EVAPORATES, outputPos) && FluidHelper.isTag(fluid, FluidTags.WATER)) {
			int i = outputPos.getX();
			int j = outputPos.getY();
			int k = outputPos.getZ();
			world.playSound(null, i, j, k, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
				2.6F + (world.getRandom()
					.nextFloat()
					- world.getRandom()
						.nextFloat())
					* 0.8F);
			return true;
		}

		if (waterlog) {
			world.setBlock(outputPos, state.setValue(BlockStateProperties.WATERLOGGED, true), Block.UPDATE_ALL);
			world.scheduleTick(outputPos, Fluids.WATER, 1);
			return true;
		}

		world.setBlock(outputPos, fluid.getFluid()
			.defaultFluidState()
			.createLegacyBlock(), Block.UPDATE_ALL);
		return true;
	}

	private record State(FluidStack buffer, boolean drainWorld, FluidStack effect) {
	}

	private class OpenEndFluidHandler implements ResourceHandler<FluidResource> {

		private static final int CAPACITY = 1000;

		FluidStack buffer = FluidStack.EMPTY;
		boolean drainWorld;
		FluidStack effect = FluidStack.EMPTY;
		private final Journal journal = new Journal();

		@Override
		public int size() {
			return 1;
		}

		@Override
		public FluidResource getResource(int index) {
			return FluidResource.of(buffer);
		}

		@Override
		public long getAmountAsLong(int index) {
			return buffer.getAmount();
		}

		@Override
		public long getCapacityAsLong(int index, FluidResource resource) {
			return CAPACITY;
		}

		@Override
		public boolean isValid(int index, FluidResource resource) {
			return true;
		}

		@Override
		public int insert(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (world == null || !world.isLoaded(outputPos) || resource.isEmpty() || amount <= 0)
				return 0;
			OpenPipeEffectHandler effectHandler = OpenPipeEffectHandler.REGISTRY.get(resource.getFluid());
			if (effectHandler != null && !FluidHelper.hasBlockState(resource.getFluid()))
				amount = Math.min(amount, 1);
			FluidStack offered = resource.toStack(amount);
			if (!provideFluidToSpace(offered, true))
				return 0;

			journal.updateSnapshots(transaction);
			if (!buffer.isEmpty() && !resource.matches(buffer))
				buffer = FluidStack.EMPTY;
			wasPulling = false;

			int space = CAPACITY - buffer.getAmount();
			int filled = Math.min(space, amount);
			if (filled <= 0)
				return 0;
			buffer = resource.toStack(buffer.getAmount() + filled);
			if (effectHandler != null)
				effect = resource.matches(effect) ? effect.copyWithAmount(effect.getAmount() + filled)
					: resource.toStack(filled);
			return filled;
		}

		@Override
		public int extract(int index, FluidResource resource, int amount, TransactionContext transaction) {
			if (world == null || !world.isLoaded(outputPos) || resource.isEmpty() || amount <= 0)
				return 0;
			amount = Math.min(amount, CAPACITY);
			wasPulling = true;

			if (!buffer.isEmpty() && resource.matches(buffer)) {
				journal.updateSnapshots(transaction);
				int drained = Math.min(amount, buffer.getAmount());
				buffer = buffer.copyWithAmount(buffer.getAmount() - drained);
				return drained;
			}
			if (drainWorld)
				return 0;

			FluidStack drainedFromWorld = removeFluidFromSpace(true);
			if (drainedFromWorld.isEmpty() || !resource.matches(drainedFromWorld))
				return 0;

			journal.updateSnapshots(transaction);
			drainWorld = true;
			int remainder = drainedFromWorld.getAmount() - amount;
			if (remainder > 0)
				buffer = drainedFromWorld.copyWithAmount(remainder);
			return amount;
		}

		private class Journal extends SnapshotJournal<State> {

			@Override
			protected State createSnapshot() {
				return new State(buffer.copy(), drainWorld, effect.copy());
			}

			@Override
			protected void revertToSnapshot(State snapshot) {
				buffer = snapshot.buffer();
				drainWorld = snapshot.drainWorld();
				effect = snapshot.effect();
			}

			@Override
			protected void onRootCommit(State originalState) {
				if (!effect.isEmpty() && world != null) {
					OpenPipeEffectHandler handler = OpenPipeEffectHandler.REGISTRY.get(effect.getFluid());
					FluidStack exposed = effect;
					effect = FluidStack.EMPTY;
					if (handler != null)
						handler.apply(world, aoe, exposed);
				}
				if (drainWorld) {
					drainWorld = false;
					removeFluidFromSpace(false);
				}
				boolean hasBlockState = FluidHelper.hasBlockState(buffer.getFluid());
				if (!buffer.isEmpty() && (buffer.getAmount() >= CAPACITY || !hasBlockState)) {
					if (provideFluidToSpace(buffer, false))
						buffer = FluidStack.EMPTY;
				}
			}
		}
	}
}
