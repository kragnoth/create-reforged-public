package com.simibubi.create.foundation.blockEntity.behaviour.filtering;

import com.simibubi.create.AllSoundEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.core.HolderLookup;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.function.Supplier;

import com.simibubi.create.AllItems;
import com.simibubi.create.content.equipment.wrench.WrenchItem;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.content.schematics.requirement.ItemRequirement;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BehaviourType;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueBoxTransform;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsBoard;
import com.simibubi.create.foundation.blockEntity.behaviour.ValueSettingsFormatter;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.utility.CreateLang;
import com.simibubi.create.infrastructure.config.CClient;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.common.Tags;
import net.neoforged.neoforge.fluids.FluidStack;

public class FilteringBehaviour extends BlockEntityBehaviour implements ValueSettingsBehaviour {

	public static final BehaviourType<FilteringBehaviour> TYPE = new BehaviourType<>();

	public MutableComponent customLabel;
	ValueBoxTransform slotPositioning;
	boolean showCount;

	protected FilterItemStack filter;
	public int count;
	public boolean upTo;
	private Predicate<ItemStack> predicate;
	private Consumer<ItemStack> callback;
	private Supplier<Boolean> isActive;
	private Supplier<Boolean> showCountPredicate;

	boolean recipeFilter;
	boolean fluidFilter;

	public FilteringBehaviour(SmartBlockEntity be, ValueBoxTransform slot) {
		super(be);
		filter = FilterItemStack.empty();
		slotPositioning = slot;
		showCount = false;
		callback = stack -> {
		};
		predicate = stack -> true;
		isActive = () -> true;
		count = Item.ABSOLUTE_MAX_STACK_SIZE;
		showCountPredicate = () -> showCount;
		recipeFilter = false;
		fluidFilter = false;
		upTo = true;
	}

	@Override
	public void write(ValueOutput nbt, boolean clientPacket) {
		nbt.store("Filter", ItemStack.OPTIONAL_CODEC, getFilter());
		nbt.putInt("FilterAmount", count);
		nbt.putBoolean("UpTo", upTo);
		super.write(nbt, clientPacket);
	}

	@Override
	public void read(ValueInput nbt, boolean clientPacket) {
		filter = FilterItemStack.of(nbt.read("Filter", ItemStack.OPTIONAL_CODEC)
			.orElse(ItemStack.EMPTY));
		count = nbt.getIntOr("FilterAmount", 0);
		upTo = nbt.getBooleanOr("UpTo", false);

		if (count == 0) {
			upTo = true;
			count = getMaxStackSize();
		}

		super.read(nbt, clientPacket);
	}

	public FilteringBehaviour withCallback(Consumer<ItemStack> filterCallback) {
		callback = filterCallback;
		return this;
	}

	public FilteringBehaviour withPredicate(Predicate<ItemStack> filterPredicate) {
		predicate = filterPredicate;
		return this;
	}

	public FilteringBehaviour forRecipes() {
		recipeFilter = true;
		return this;
	}

	public FilteringBehaviour forFluids() {
		fluidFilter = true;
		return this;
	}

	public FilteringBehaviour onlyActiveWhen(Supplier<Boolean> condition) {
		isActive = condition;
		return this;
	}

	public FilteringBehaviour showCountWhen(Supplier<Boolean> condition) {
		showCountPredicate = condition;
		return this;
	}

	public FilteringBehaviour showCount() {
		showCount = true;
		return this;
	}

	public boolean setFilter(Direction face, ItemStack stack) {
		return setFilter(stack);
	}

	public void setLabel(MutableComponent label) {
		this.customLabel = label;
	}

	public boolean setFilter(ItemStack stack) {
		ItemStack filter = stack.copy();
		if (!filter.isEmpty() && !predicate.test(filter))
			return false;
		this.filter = FilterItemStack.of(filter);
		if (!upTo && !stack.isEmpty())
			count = Math.min(count, stack.getMaxStackSize());
		callback.accept(filter);
		blockEntity.setChanged();
		blockEntity.sendData();
		return true;
	}

	@Override
	public void setValueSettings(Player player, ValueSettings settings, boolean ctrlDown) {
		if (getValueSettings().equals(settings))
			return;
		count = Mth.clamp(settings.value(), 1, getMaxStackSize());
		upTo = settings.row() == 0;
		blockEntity.setChanged();
		blockEntity.sendData();
		playFeedbackSound(this);
	}

	@Override
	public ValueSettings getValueSettings() {
		return new ValueSettings(upTo ? 0 : 1, count == 0 ? getMaxStackSize() : count);
	}

	@Override
	public void destroy() {
		if (filter.isFilterItem()) {
			Vec3 pos = VecHelper.getCenterOf(getPos());
			Level world = getWorld();
			world.addFreshEntity(new ItemEntity(world, pos.x, pos.y, pos.z, getFilter().copy()));
		}
		super.destroy();
	}

	public int getMaxStackSize() {
		return getMaxStackSize(getFilter());
	}

	public int getMaxStackSize(Direction face) {
		return getMaxStackSize(getFilter(face));
	}

	public int getMaxStackSize(ItemStack filter) {
		if (filter.isEmpty())
			return Item.ABSOLUTE_MAX_STACK_SIZE;
		return filter.getMaxStackSize();
	}

	public ItemStack getFilter(Direction side) {
		return getFilter();
	}

	public ItemStack getFilter() {
		return filter.item();
	}

	public boolean isCountVisible() {
		return showCountPredicate.get() && getMaxStackSize() > 1;
	}

	public boolean test(ItemStack stack) {
		return !isActive() || filter.test(blockEntity.getLevel(), stack);
	}

	public boolean test(FluidStack stack) {
		return !isActive() || filter.test(blockEntity.getLevel(), stack);
	}

	@Override
	public BehaviourType<?> getType() {
		return TYPE;
	}

	@Override
	public boolean testHit(Vec3 hit) {
		BlockState state = blockEntity.getBlockState();
		Vec3 localHit = hit.subtract(Vec3.atLowerCornerOf(blockEntity.getBlockPos()));
		return slotPositioning.testHit(getWorld(), getPos(), state, localHit);
	}

	public int getAmount() {
		return count;
	}

	public boolean anyAmount() {
		return count == 0;
	}

	@Override
	public boolean acceptsValueSettings() {
		return isCountVisible();
	}

	@Override
	public boolean isActive() {
		return isActive.get();
	}

	@Override
	public ValueBoxTransform getSlotPositioning() {
		return slotPositioning;
	}

	@Override
	public ValueSettingsBoard createBoard(Player player, BlockHitResult hitResult) {
		int maxAmount = getMaxStackSize(hitResult.getDirection());
		return new ValueSettingsBoard(CreateLang.translateDirect("logistics.filter.extracted_amount"), maxAmount, 16,
			CreateLang.translatedOptions("logistics.filter", "up_to", "exactly"),
			new ValueSettingsFormatter(this::formatValue));
	}

	public MutableComponent formatValue(ValueSettings value) {
		if (value.row() == 0 && value.value() == getMaxStackSize())
			return CreateLang.translateDirect("logistics.filter.any_amount_short");
		return Component.literal(((value.row() == 0) ? "\u2264" : "=") + Math.max(1, value.value()));
	}

	@Override
	public void onShortInteract(Player player, InteractionHand hand, Direction side, BlockHitResult hitResult) {
		Level level = getWorld();
		BlockPos pos = getPos();
		ItemStack itemInHand = player.getItemInHand(hand);
		ItemStack toApply = itemInHand.copy();

		if (!canShortInteract(toApply))
			return;
		if (level.isClientSide())
			return;

		ItemStack current = getFilter(side);
		if (current.getItem() instanceof FilterItem) {
			if (!player.isCreative() || !player.getInventory()
				.contains(stack -> ItemStack.isSameItemSameComponents(stack, current)))
				player.getInventory()
					.placeItemBackInInventory(current.copy());
		}

		if (toApply.getItem() instanceof FilterItem)
			toApply.setCount(1);

		if (!setFilter(side, toApply)) {
			player.sendOverlayMessage(CreateLang.translateDirect("logistics.filter.invalid_item"));
			AllSoundEvents.DENY.playOnServer(level, player.blockPosition());
			return;
		}

		if (!player.isCreative() && toApply.getItem() instanceof FilterItem) {
			if (itemInHand.getCount() == 1)
				player.setItemInHand(hand, ItemStack.EMPTY);
			else
				itemInHand.shrink(1);
		}

		level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, .25f, .1f);
	}

	public boolean canShortInteract(ItemStack toApply) {
		if (toApply.getItem() instanceof WrenchItem || toApply.is(Tags.Items.TOOLS_WRENCH))
			return false;
		if (toApply.is(AllItems.MECHANICAL_ARM.get()))
			return false;
		return true;
	}

	public MutableComponent getLabel() {
		if (customLabel != null)
			return customLabel;
		return CreateLang.translateDirect(
			recipeFilter ? "logistics.recipe_filter" : fluidFilter ? "logistics.fluid_filter" : "logistics.filter");
	}

	public MutableComponent getTip() {
		return CreateLang
			.translateDirect(filter.isEmpty() ? "logistics.filter.click_to_set" : "logistics.filter.click_to_replace");
	}

	public MutableComponent getAmountTip() {
		return CreateLang.translateDirect("logistics.filter.hold_to_set_amount");
	}

	public MutableComponent getCountLabelForValueBox() {
		return Component.literal(isCountVisible() ? upTo && getMaxStackSize() == count ? "*" : String.valueOf(count) : "");
	}

	@Override
	public String getClipboardKey() {
		return "Filtering";
	}

	@Override
	public boolean writeToClipboard(HolderLookup.Provider registries, CompoundTag tag, Direction side) {
		ValueSettingsBehaviour.super.writeToClipboard(registries, tag, side);
		tag.store("Filter", ItemStack.OPTIONAL_CODEC, registries.createSerializationContext(NbtOps.INSTANCE),
			getFilter(side));
		return true;
	}

	@Override
	public boolean readFromClipboard(HolderLookup.Provider registries, CompoundTag tag, Player player, Direction side,
		boolean simulate) {
		if (!mayInteract(player))
			return false;
		boolean upstreamResult = ValueSettingsBehaviour.super.readFromClipboard(registries, tag, player, side, simulate);
		if (!tag.contains("Filter"))
			return upstreamResult;
		if (simulate || getWorld().isClientSide())
			return true;

		ItemStack refund = ItemStack.EMPTY;
		if (getFilter(side).getItem() instanceof FilterItem && !player.isCreative())
			refund = getFilter(side).copy();

		ItemStack copied = tag.read("Filter", ItemStack.OPTIONAL_CODEC,
			registries.createSerializationContext(NbtOps.INSTANCE))
			.orElse(ItemStack.EMPTY);

		if (copied.getItem() instanceof FilterItem filterType && !player.isCreative()) {
			if (refund.getItem() != filterType && !takeFilter(player, filterType, true)
				&& !takeFilter(player, filterType, false)) {
				player.sendOverlayMessage(CreateLang.translate("logistics.filter.requires_item_in_inventory",
					copied.getHoverName()
						.copy()
						.withStyle(ChatFormatting.WHITE))
					.style(ChatFormatting.RED)
					.component());
				player.level()
					.playSound(null, player.blockPosition(), AllSoundEvents.DENY.get(), SoundSource.BLOCKS, 1, 0.5f);
				return false;
			}
			if (!refund.isEmpty() && refund.getItem() != filterType)
				player.getInventory()
					.placeItemBackInInventory(refund);
			setFilter(side, copied);
			return true;
		}

		if (!refund.isEmpty())
			player.getInventory()
				.placeItemBackInInventory(refund);
		return setFilter(side, copied);
	}

	private static boolean takeFilter(Player player, Item type, boolean blank) {
		for (int i = 0; i < player.getInventory()
			.getContainerSize(); i++) {
			ItemStack stack = player.getInventory()
				.getItem(i);
			if (stack.getItem() != type || stack.isComponentsPatchEmpty() != blank)
				continue;
			stack.shrink(1);
			return true;
		}
		return false;
	}

	public boolean isRecipeFilter() {
		return recipeFilter;
	}

	@Override
	public int netId() {
		return 1;
	}

	public float getRenderDistance() {
		return CClient.filterItemRenderDistance();
	}

	@Override
	public boolean isSafeNBT() {
		return true;
	}

	@Override
	public ItemRequirement getRequiredItems() {
		if (filter.isFilterItem() && getFilter().getItem() instanceof FilterItem filterItem)
			return new ItemRequirement(new ItemRequirement.PartialStrictNbtStackRequirement(getFilter(),
				ItemRequirement.ItemUseType.CONSUME, filterItem.getComponentTypes()));
		return ItemRequirement.NONE;
	}

}
