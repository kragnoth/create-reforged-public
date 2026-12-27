package com.simibubi.create.foundation.utility;

import net.minecraft.world.level.block.state.properties.SlabType;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.VineBlock;
import net.minecraft.world.level.block.MultifaceBlock;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Item;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.level.storage.TagValueOutput;
import net.minecraft.world.level.storage.TagValueInput;
import net.minecraft.world.level.block.BaseRailBlock;
import net.minecraft.util.ProblemReporter;
import net.minecraft.tags.FluidTags;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.RegistryAccess;
import net.createmod.catnip.api.nbt.NBTProcessors;
import com.simibubi.create.foundation.blockEntity.IMultiBlockEntityContainer;
import com.simibubi.create.foundation.blockEntity.IMergeableBE;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.api.schematic.state.SchematicStateFilterRegistry.StateFilter;
import com.simibubi.create.api.schematic.state.SchematicStateFilterRegistry;
import com.simibubi.create.api.schematic.state.SchematicStateFilter;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry.SafeNbtWriter;
import com.simibubi.create.api.schematic.nbt.SafeNbtWriterRegistry;
import com.simibubi.create.api.schematic.nbt.PartialSafeNBT;
import com.simibubi.create.AllTags;
import com.simibubi.create.AllBlocks;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;

import com.simibubi.create.content.processing.burner.BlazeBurnerBlock;
import com.simibubi.create.content.processing.burner.BlazeBurnerBlock.HeatLevel;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.LevelEvent;
import net.minecraft.world.level.block.CampfireBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.stats.Stats;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.world.attribute.EnvironmentAttributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.IceBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.gamerules.GameRules;
import net.minecraft.world.level.material.FluidState;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.level.BlockDropsEvent;
import net.neoforged.neoforge.event.level.block.BreakBlockEvent;

public class BlockHelper {

	public static BlockState copyProperties(BlockState fromState, BlockState toState) {
		for (Property<?> property : fromState.getProperties())
			toState = copyProperty(property, fromState, toState);
		return toState;
	}

	private static <T extends Comparable<T>> BlockState copyProperty(Property<T> property, BlockState fromState,
		BlockState toState) {
		if (fromState.hasProperty(property) && toState.hasProperty(property))
			return toState.setValue(property, fromState.getValue(property));
		return toState;
	}

	public static boolean isNotUnheated(BlockState state) {
		if (state.is(BlockTags.CAMPFIRES) && state.hasProperty(CampfireBlock.LIT))
			return state.getValue(CampfireBlock.LIT);
		if (state.hasProperty(BlazeBurnerBlock.HEAT_LEVEL))
			return state.getValue(BlazeBurnerBlock.HEAT_LEVEL) != HeatLevel.NONE;
		return true;
	}

	public static boolean extinguishFire(Level world, @Nullable Player player, BlockPos pos, Direction dir) {
		pos = pos.relative(dir);
		if (world.getBlockState(pos)
			.getBlock() == Blocks.FIRE) {
			world.levelEvent(player, LevelEvent.SOUND_EXTINGUISH_FIRE, pos, 0);
			world.removeBlock(pos, false);
			return true;
		} else {
			return false;
		}
	}

	public static InteractionResult invokeUse(BlockState state, Level level, Player player, InteractionHand hand,
		BlockHitResult ray) {
		InteractionResult itemResult = state.useItemOn(player.getItemInHand(hand), level, player, hand, ray);
		if (itemResult.consumesAction())
			return itemResult;

		if (itemResult == InteractionResult.TRY_WITH_EMPTY_HAND && hand == InteractionHand.MAIN_HAND) {
			InteractionResult result = state.useWithoutItem(level, player, ray);
			if (result.consumesAction())
				return result;
		}

		return InteractionResult.PASS;
	}


	public static void destroyBlock(Level world, BlockPos pos, float effectChance) {
		destroyBlock(world, pos, effectChance, stack -> Block.popResource(world, pos, stack));
	}

	public static void destroyBlock(Level world, BlockPos pos, float effectChance,
		Consumer<ItemStack> droppedItemCallback) {
		destroyBlockAs(world, pos, null, ItemStack.EMPTY, effectChance, droppedItemCallback);
	}

	public static void destroyBlockAs(Level level, BlockPos pos, @Nullable Player player, ItemStack usedTool,
		float effectChance, Consumer<ItemStack> droppedItemCallback) {
		FluidState fluidState = level.getFluidState(pos);
		BlockState state = level.getBlockState(pos);

		if (level.getRandom().nextFloat() < effectChance)
			level.levelEvent(LevelEvent.PARTICLES_DESTROY_BLOCK, pos, Block.getId(state));
		BlockEntity blockEntity = state.hasBlockEntity() ? level.getBlockEntity(pos) : null;

		if (player != null) {
			BreakBlockEvent event = new BreakBlockEvent(level, pos, state, player);
			NeoForge.EVENT_BUS.post(event);
			if (event.isCanceled())
				return;

			usedTool.mineBlock(level, state, pos, player);
			player.awardStat(Stats.BLOCK_MINED.get(state.getBlock()));
		}

		if (level instanceof ServerLevel serverLevel && serverLevel.getGameRules()
			.get(GameRules.BLOCK_DROPS) && !level.restoringBlockSnapshots && (player == null || !player.isCreative())) {
			List<ItemStack> drops = Block.getDrops(state, serverLevel, pos, blockEntity, player, usedTool);

			BlockDropsEvent event =
				new BlockDropsEvent(serverLevel, pos, state, blockEntity, new ArrayList<>(), player, usedTool);
			NeoForge.EVENT_BUS.post(event);
			if (!event.isCanceled()) {
				if (event.getDroppedExperience() > 0)
					state.getBlock()
						.popExperience(serverLevel, pos, event.getDroppedExperience());
			}

			for (ItemStack itemStack : drops)
				droppedItemCallback.accept(itemStack);

			if (state.getBlock() instanceof IceBlock
				&& !EnchantmentHelper.hasTag(usedTool, EnchantmentTags.PREVENTS_ICE_MELTING)) {
				if (!level.environmentAttributes()
					.getValue(EnvironmentAttributes.WATER_EVAPORATES, pos)) {
					BlockState below = level.getBlockState(pos.below());
					if (below.blocksMotion() || below.liquid())
						fluidState = IceBlock.meltsInto()
							.getFluidState();
				}
			}

			state.spawnAfterBreak(serverLevel, pos, ItemStack.EMPTY, false);
		}

		level.setBlockAndUpdate(pos, fluidState.createLegacyBlock());
	}

	private BlockHelper() {}

	private static final List<IntegerProperty> COUNT_STATES =
		List.of(BlockStateProperties.EGGS, BlockStateProperties.PICKLES, BlockStateProperties.CANDLES);

	public static int findAndRemoveInInventory(BlockState block, Player player, int amount) {
		Item required = getRequiredItem(block).getItem();
		boolean needsTwo = block.hasProperty(BlockStateProperties.SLAB_TYPE)
			&& block.getValue(BlockStateProperties.SLAB_TYPE) == SlabType.DOUBLE;
		if (needsTwo)
			amount *= 2;
		for (IntegerProperty property : COUNT_STATES)
			if (block.hasProperty(property))
				amount *= block.getValue(property);
		if (block.getBlock() instanceof MultifaceBlock || block.getBlock() instanceof VineBlock) {
			int faces = 0;
			for (Direction face : Direction.values()) {
				BooleanProperty property = PipeBlock.PROPERTY_BY_DIRECTION.get(face);
				if (block.hasProperty(property) && block.getValue(property))
					faces++;
			}
			amount += Math.max(faces - 1, 0);
		}

		Inventory inventory = player.getInventory();
		int found = takeFromSlot(inventory, inventory.getSelectedSlot(), required, amount);
		for (int i = 0; i < inventory.getContainerSize() && found < amount; i++)
			found += takeFromSlot(inventory, i, required, amount - found);

		if (needsTwo) {
			if (found % 2 != 0)
				inventory.add(new ItemStack(required));
			found /= 2;
		}
		return found;
	}

	private static int takeFromSlot(Inventory inventory, int slot, Item required, int amount) {
		ItemStack stack = inventory.getItem(slot);
		if (stack.isEmpty() || !stack.is(required))
			return 0;
		int taken = Math.min(stack.getCount(), amount);
		inventory.setItem(slot, stack.copyWithCount(stack.getCount() - taken));
		return taken;
	}

	public static ItemStack getRequiredItem(BlockState state) {
		ItemStack stack = new ItemStack(state.getBlock());
		return stack.is(Items.FARMLAND) || stack.is(Items.DIRT_PATH) ? new ItemStack(Items.DIRT) : stack;
	}

	public static BlockState setZeroAge(BlockState blockState) {
		if (blockState.hasProperty(BlockStateProperties.AGE_1))
			return blockState.setValue(BlockStateProperties.AGE_1, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_2))
			return blockState.setValue(BlockStateProperties.AGE_2, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_3))
			return blockState.setValue(BlockStateProperties.AGE_3, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_4))
			return blockState.setValue(BlockStateProperties.AGE_4, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_5))
			return blockState.setValue(BlockStateProperties.AGE_5, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_7))
			return blockState.setValue(BlockStateProperties.AGE_7, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_15))
			return blockState.setValue(BlockStateProperties.AGE_15, 0);
		if (blockState.hasProperty(BlockStateProperties.AGE_25))
			return blockState.setValue(BlockStateProperties.AGE_25, 0);
		if (blockState.hasProperty(BlockStateProperties.LEVEL_HONEY))
			return blockState.setValue(BlockStateProperties.LEVEL_HONEY, 0);
		if (blockState.hasProperty(BlockStateProperties.HATCH))
			return blockState.setValue(BlockStateProperties.HATCH, 0);
		if (blockState.hasProperty(BlockStateProperties.STAGE))
			return blockState.setValue(BlockStateProperties.STAGE, 0);
		if (blockState.is(BlockTags.CAULDRONS))
			return Blocks.CAULDRON.defaultBlockState();
		if (blockState.hasProperty(BlockStateProperties.LEVEL_COMPOSTER))
			return blockState.setValue(BlockStateProperties.LEVEL_COMPOSTER, 0);
		if (blockState.hasProperty(BlockStateProperties.EXTENDED))
			return blockState.setValue(BlockStateProperties.EXTENDED, false);
		return blockState;
	}

	public static boolean noCollisionInSpace(BlockGetter reader, BlockPos pos) {
		return reader.getBlockState(pos)
			.getCollisionShape(reader, pos)
			.isEmpty();
	}

	private static void placeRailWithoutUpdate(Level world, BlockState state, BlockPos target) {
		world.setBlock(target, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SKIP_ON_PLACE);
		world.neighborChanged(target, world.getBlockState(target.below())
			.getBlock(), null);
	}

	public static @Nullable CompoundTag prepareBlockEntityData(Level level, BlockState blockState,
		@Nullable BlockEntity blockEntity) {
		CompoundTag data = null;
		if (blockEntity == null)
			return null;
		RegistryAccess access = level.registryAccess();
		SafeNbtWriter writer = SafeNbtWriterRegistry.REGISTRY.get(blockEntity.getType());
		if (AllTags.AllBlockTags.SAFE_NBT.matches(blockState)) {
			data = blockEntity.saveWithFullMetadata(access);
		} else if (writer != null) {
			data = new CompoundTag();
			writer.writeSafe(blockEntity, data, access);
		} else if (blockEntity instanceof PartialSafeNBT safeNbtBE) {
			TagValueOutput output = TagValueOutput.createWithContext(ProblemReporter.DISCARDING, access);
			safeNbtBE.writeSafe(output);
			data = output.buildResult();
		}

		return NBTProcessors.process(blockState, blockEntity, data, true);
	}

	public static void placeSchematicBlock(Level world, BlockState state, BlockPos target, ItemStack stack,
										   @Nullable CompoundTag data) {
		Block block = state.getBlock();
		BlockEntity existingBlockEntity = world.getBlockEntity(target);
		boolean alreadyPlaced = false;

		StateFilter filter = SchematicStateFilterRegistry.REGISTRY.get(state);
		if (filter != null) {
			state = filter.filterStates(existingBlockEntity, state);
		} else if (block instanceof SchematicStateFilter schematicStateFilter) {
			state = schematicStateFilter.filterStates(existingBlockEntity, state);
		}

		if (state.hasProperty(BlockStateProperties.EXTENDED))
			state = state.setValue(BlockStateProperties.EXTENDED, Boolean.FALSE);
		if (state.hasProperty(BlockStateProperties.WATERLOGGED))
			state = state.setValue(BlockStateProperties.WATERLOGGED, Boolean.FALSE);

		if (block == Blocks.COMPOSTER) {
			state = Blocks.COMPOSTER.defaultBlockState();
		} else if (state.is(BlockTags.CAULDRONS)) {
			state = Blocks.CAULDRON.defaultBlockState();
		} else {
			state = setZeroAge(state);
		}

		if (world.environmentAttributes()
			.getValue(EnvironmentAttributes.WATER_EVAPORATES, target) && state.getFluidState().is(FluidTags.WATER)) {
			int i = target.getX();
			int j = target.getY();
			int k = target.getZ();
			world.playSound(null, target, SoundEvents.FIRE_EXTINGUISH, SoundSource.BLOCKS, 0.5F,
				2.6F + (world.getRandom()
					.nextFloat() - world.getRandom()
					.nextFloat()) * 0.8F);

			for (int l = 0; l < 8; ++l) {
				world.addParticle(ParticleTypes.LARGE_SMOKE, i + Math.random(), j + Math.random(), k + Math.random(),
					0.0D, 0.0D, 0.0D);
			}
			Block.dropResources(state, world, target);
			return;
		}

		if (alreadyPlaced) {
		} else if (state.getBlock() instanceof BaseRailBlock) {
			placeRailWithoutUpdate(world, state, target);
		} else if (state.is(AllBlocks.BELT.get())) {
			world.setBlock(target, state, Block.UPDATE_CLIENTS);
		} else {
			world.setBlock(target, state, Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE);
		}

		if (data != null) {
			if (existingBlockEntity instanceof IMergeableBE mergeable) {
				BlockEntity loaded = BlockEntity.loadStatic(target, state, data, world.registryAccess());
				if (loaded != null) {
					if (existingBlockEntity.getType()
						.equals(loaded.getType())) {
						mergeable.accept(loaded);
						return;
					}
				}
			}
			BlockEntity blockEntity = world.getBlockEntity(target);
			if (blockEntity != null) {
				data.putInt("x", target.getX());
				data.putInt("y", target.getY());
				data.putInt("z", target.getZ());
				if (blockEntity instanceof KineticBlockEntity kbe)
					kbe.warnOfMovement();
				if (blockEntity instanceof IMultiBlockEntityContainer imbe)
					if (!imbe.isController())
						data.store("Controller", BlockPos.CODEC, imbe.getController());
				blockEntity.loadWithComponents(
					TagValueInput.create(ProblemReporter.DISCARDING, world.registryAccess(), data));
			}
		}

		try {
			state.getBlock()
				.setPlacedBy(world, target, state, null, stack);
		} catch (Exception ignored) {
		}
	}
}
