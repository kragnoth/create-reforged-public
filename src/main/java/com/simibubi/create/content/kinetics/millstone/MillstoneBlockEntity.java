package com.simibubi.create.content.kinetics.millstone;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllRecipeTypes;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.belt.behaviour.DirectBeltInputBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.recipe.CreateRecipeAccess;
import com.simibubi.create.foundation.sound.SoundScapes;
import com.simibubi.create.foundation.sound.SoundScapes.AmbienceGroup;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemStackTemplate;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.CombinedResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.ResourceHandlerUtil;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.item.ItemStacksResourceHandler;
import net.neoforged.neoforge.transfer.transaction.TransactionContext;

public class MillstoneBlockEntity extends KineticBlockEntity {

	public final MillstoneInventory inputInv;
	public final MillstoneInventory outputInv;
	public final ResourceHandler<ItemResource> capability;
	public int timer;
	private @Nullable MillingRecipe lastRecipe;

	public MillstoneBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		inputInv = new MillstoneInventory(1);
		outputInv = new MillstoneInventory(9);
		capability = new MillstoneInventoryHandler();
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(new DirectBeltInputBehaviour(this));
		super.addBehaviours(behaviours);
		registerAwardables(behaviours, AllAdvancements.MILLSTONE);
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, AllBlockEntityTypes.MILLSTONE.get(),
			(be, context) -> be.capability);
	}

	@Override
	public void tickAudio() {
		super.tickAudio();

		if (getSpeed() == 0)
			return;
		if (inputInv.getAmountAsInt(0) == 0)
			return;

		float pitch = Mth.clamp((Math.abs(getSpeed()) / 256f) + .45f, .85f, 1f);
		SoundScapes.play(AmbienceGroup.MILLING, worldPosition, pitch);
	}

	@Override
	public void tick() {
		super.tick();

		if (getSpeed() == 0)
			return;
		if (isOutputFull())
			return;

		if (timer > 0) {
			timer -= getProcessingSpeed();
			if (level.isClientSide()) {
				spawnParticles();
				return;
			}
			if (timer <= 0)
				process();
			return;
		}

		if (inputInv.getAmountAsInt(0) == 0)
			return;

		SingleRecipeInput inventoryIn = new SingleRecipeInput(inputInv.getStack(0));
		if (lastRecipe == null || !lastRecipe.matches(inventoryIn, level)) {
			Optional<MillingRecipe> recipe = findRecipe(inventoryIn);
			if (recipe.isEmpty()) {
				timer = 100;
				sendData();
			} else {
				lastRecipe = recipe.get();
				timer = lastRecipe.getProcessingDuration();
				sendData();
			}
			return;
		}

		timer = lastRecipe.getProcessingDuration();
		sendData();
	}

	private boolean isOutputFull() {
		for (int i = 0; i < outputInv.size(); i++)
			if (outputInv.getAmountAsInt(i) >= 64)
				return true;
		return false;
	}

	private Optional<MillingRecipe> findRecipe(SingleRecipeInput input) {
		if (level == null)
			return Optional.empty();
		return CreateRecipeAccess.byType(level, AllRecipeTypes.MILLING.<MillingRecipe>type())
			.stream()
			.map(RecipeHolder::value)
			.filter(r -> r.matches(input, level))
			.findFirst();
	}

	private void process() {
		SingleRecipeInput inventoryIn = new SingleRecipeInput(inputInv.getStack(0));

		if (lastRecipe == null || !lastRecipe.matches(inventoryIn, level)) {
			Optional<MillingRecipe> recipe = findRecipe(inventoryIn);
			if (recipe.isEmpty())
				return;
			lastRecipe = recipe.get();
		}

		ItemStack stackInSlot = inputInv.getStack(0);
		ItemStackTemplate craftingRemainingItem = stackInSlot.getCraftingRemainder();
		inputInv.setStack(0, stackInSlot.copyWithCount(stackInSlot.getCount() - 1));
		for (ItemStack stack : lastRecipe.rollResults(lastRecipe.getRollableResults(), level.getRandom()))
			insertStacked(outputInv, stack);
		if (craftingRemainingItem != null)
			insertStacked(outputInv, craftingRemainingItem.create());
		award(AllAdvancements.MILLSTONE);

		sendData();
		setChanged();
	}

	private static void insertStacked(ResourceHandler<ItemResource> handler, ItemStack stack) {
		if (stack.isEmpty())
			return;
		ResourceHandlerUtil.insertStacking(handler, ItemResource.of(stack), stack.getCount(), null);
	}

	public void spawnParticles() {
		ItemStack stackInSlot = inputInv.getStack(0);
		if (stackInSlot.isEmpty() || level == null)
			return;

		ItemParticleOption data = new ItemParticleOption(ParticleTypes.ITEM, ItemStackTemplate.fromNonEmptyStack(stackInSlot));
		float angle = level.getRandom()
			.nextFloat() * 360;
		Vec3 offset = rotateY(new Vec3(0, 0, 0.5f), angle);
		Vec3 target = rotateY(offset, getSpeed() > 0 ? 25 : -25);

		Vec3 center = offset.add(Vec3.atCenterOf(worldPosition));
		float r = 1 / 128f;
		target = target.subtract(offset)
			.add((level.getRandom()
				.nextFloat() - .5f) * 2 * r, (level.getRandom()
					.nextFloat() - .5f) * 2 * r,
				(level.getRandom()
					.nextFloat() - .5f) * 2 * r);
		level.addParticle(data, center.x, center.y, center.z, target.x, target.y, target.z);
	}

	private static Vec3 rotateY(Vec3 vec, float degrees) {
		return VecHelper.rotate(vec, degrees, Direction.Axis.Y);
	}

	@Override
	public void preRemoveSideEffects(BlockPos pos, BlockState state) {
		super.preRemoveSideEffects(pos, state);
		if (level == null || level.isClientSide())
			return;
		for (MillstoneInventory inv : List.of(inputInv, outputInv))
			for (int i = 0; i < inv.size(); i++)
				Containers.dropItemStack(level, pos.getX(), pos.getY(), pos.getZ(), inv.getStack(i));
	}

	@Override
	protected void write(ValueOutput compound, boolean clientPacket) {
		compound.putInt("Timer", timer);
		inputInv.serialize(compound.child("InputInventory"));
		outputInv.serialize(compound.child("OutputInventory"));
		super.write(compound, clientPacket);
	}

	@Override
	protected void read(ValueInput compound, boolean clientPacket) {
		timer = compound.getIntOr("Timer", 0);
		inputInv.deserialize(compound.childOrEmpty("InputInventory"));
		outputInv.deserialize(compound.childOrEmpty("OutputInventory"));
		super.read(compound, clientPacket);
	}

	public int getProcessingSpeed() {
		return Mth.clamp((int) Math.abs(getSpeed() / 16f), 1, 512);
	}

	private boolean canProcess(ItemStack stack) {
		SingleRecipeInput inventoryIn = new SingleRecipeInput(stack);
		if (lastRecipe != null && lastRecipe.matches(inventoryIn, level))
			return true;
		return findRecipe(inventoryIn).isPresent();
	}

	public List<ItemStack> takeContents(boolean outputs, boolean input) {
		List<ItemStack> taken = new ArrayList<>();
		if (outputs)
			for (int i = 0; i < outputInv.size(); i++) {
				taken.add(outputInv.getStack(i));
				outputInv.setStack(i, ItemStack.EMPTY);
			}
		if (input) {
			taken.add(inputInv.getStack(0));
			inputInv.setStack(0, ItemStack.EMPTY);
		}
		taken.removeIf(ItemStack::isEmpty);
		return taken;
	}

	public boolean hasOutput() {
		for (int i = 0; i < outputInv.size(); i++)
			if (!outputInv.getStack(i)
				.isEmpty())
				return true;
		return false;
	}

	public class MillstoneInventory extends ItemStacksResourceHandler {

		public MillstoneInventory(int size) {
			super(size);
		}

		public ItemStack getStack(int index) {
			return stacks.get(index)
				.copy();
		}

		public void setStack(int index, ItemStack stack) {
			set(index, ItemResource.of(stack), stack.isEmpty() ? 0 : stack.getCount());
		}

		@Override
		protected void onContentsChanged(int index, ItemStack previousContents) {
			setChanged();
			if (level != null && !level.isClientSide())
				sendData();
		}
	}

	private class MillstoneInventoryHandler extends CombinedResourceHandler<ItemResource> {

		MillstoneInventoryHandler() {
			super(inputInv, outputInv);
		}

		private boolean isOutput(int index) {
			return getHandlerFromIndex(getHandlerIndex(index)) == outputInv;
		}

		@Override
		public boolean isValid(int index, ItemResource resource) {
			if (isOutput(index))
				return false;
			return canProcess(resource.toStack()) && super.isValid(index, resource);
		}

		@Override
		public int insert(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (isOutput(index) || !isValid(index, resource))
				return 0;
			return super.insert(index, resource, amount, transaction);
		}

		@Override
		public int insert(ItemResource resource, int amount, TransactionContext transaction) {
			return insert(0, resource, amount, transaction);
		}

		@Override
		public int extract(int index, ItemResource resource, int amount, TransactionContext transaction) {
			if (!isOutput(index))
				return 0;
			return super.extract(index, resource, amount, transaction);
		}

		@Override
		public int extract(ItemResource resource, int amount, TransactionContext transaction) {
			int extracted = 0;
			for (int index = 0; index < size() && extracted < amount; index++)
				extracted += extract(index, resource, amount - extracted, transaction);
			return extracted;
		}
	}

}
