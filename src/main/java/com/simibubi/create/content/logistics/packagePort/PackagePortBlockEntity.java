package com.simibubi.create.content.logistics.packagePort;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllDataComponents;
import com.simibubi.create.content.equipment.clipboard.ClipboardContent;
import com.simibubi.create.content.equipment.clipboard.ClipboardEntry;
import com.simibubi.create.content.equipment.clipboard.ClipboardOverrides.ClipboardType;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.blockEntity.behaviour.animatedContainer.AnimatedContainerBehaviour;
import com.simibubi.create.foundation.item.SmartInventory;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Clearable;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.neoforged.neoforge.common.util.FakePlayer;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;

public abstract class PackagePortBlockEntity extends SmartBlockEntity implements MenuProvider, Clearable {
	public boolean acceptsPackages;
	public String addressFilter;
	public @Nullable PackagePortTarget target;
	public SmartInventory inventory;

	protected AnimatedContainerBehaviour<PackagePortMenu> openTracker;

	protected ResourceHandler<ItemResource> itemHandler;

	public PackagePortBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		addressFilter = "";
		acceptsPackages = true;
		inventory = new SmartInventory(18, this) {
			@Override
			public boolean isValid(int index, ItemResource resource) {
				return PackageItem.isPackage(resource.toStack(1));
			}
		};
		itemHandler = new PackagePortAutomationInventoryWrapper(inventory, this);
	}

	public boolean isBackedUp() {
		for (int i = 0; i < inventory.getSlots(); i++)
			if (inventory.getStackInSlot(i)
				.isEmpty())
				return false;
		return true;
	}

	public void filterChanged() {
		if (target != null) {
			target.deregister(this, level, worldPosition);
			target.register(this, level, worldPosition);
		}
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		if (target != null)
			target.register(this, level, worldPosition);
	}

	public @Nullable String getFilterString() {
		return acceptsPackages ? addressFilter : null;
	}

	@Override
	protected void write(ValueOutput output, boolean clientPacket) {
		super.write(output, clientPacket);
		output.storeNullable("Target", PackagePortTarget.CODEC, target);
		output.putString("AddressFilter", addressFilter);
		output.putBoolean("AcceptsPackages", acceptsPackages);
		inventory.serialize(output.child("Inventory"));
	}

	@Override
	protected void read(ValueInput input, boolean clientPacket) {
		super.read(input, clientPacket);
		inventory.deserialize(input.childOrEmpty("Inventory"));
		target = input.read("Target", PackagePortTarget.CODEC)
			.orElse(null);
		addressFilter = input.getStringOr("AddressFilter", "");
		acceptsPackages = input.getBooleanOr("AcceptsPackages", true);
	}

	@Override
	public void clearContent() {
		inventory.clearContent();
	}

	@Override
	public void destroy() {
		if (target != null)
			target.deregister(this, level, worldPosition);
		super.destroy();
		for (int i = 0; i < inventory.getSlots(); i++)
			drop(inventory.getStackInSlot(i));
	}

	public void drop(ItemStack box) {
		if (box.isEmpty())
			return;
		Block.popResource(level, worldPosition, box);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(openTracker = new AnimatedContainerBehaviour<>(this, PackagePortMenu.class));
		openTracker.onOpenChanged(this::onOpenChange);
	}

	protected abstract void onOpenChange(boolean open);

	public InteractionResult use(@Nullable Player player) {
		if (player == null || player.isCrouching() || player instanceof FakePlayer)
			return InteractionResult.TRY_WITH_EMPTY_HAND;
		ItemStack mainHandItem = player.getMainHandItem();
		boolean clipboard = mainHandItem.is(AllBlocks.CLIPBOARD.get()
			.asItem());

		if (level.isClientSide()) {
			if (!clipboard)
				onOpenedManually();
			return InteractionResult.SUCCESS;
		}

		if (clipboard) {
			addAddressToClipboard(player, mainHandItem);
			return InteractionResult.SUCCESS;
		}

		player.openMenu(this, worldPosition);
		return InteractionResult.SUCCESS;
	}

	protected void onOpenedManually() {}

	private void addAddressToClipboard(Player player, ItemStack mainHandItem) {
		if (addressFilter == null || addressFilter.isBlank())
			return;

		ClipboardContent clipboard = mainHandItem.getOrDefault(AllDataComponents.CLIPBOARD_CONTENT.get(), ClipboardContent.EMPTY);
		List<List<ClipboardEntry>> list = ClipboardEntry.readAll(clipboard);
		for (List<ClipboardEntry> page : list) {
			for (ClipboardEntry entry : page) {
				String existing = entry.text.getString();
				if (existing.equals("#" + addressFilter) || existing.equals("# " + addressFilter))
					return;
			}
		}

		List<ClipboardEntry> page = null;

		for (List<ClipboardEntry> freePage : list) {
			if (freePage.size() > 11)
				continue;
			page = freePage;
			break;
		}

		if (page == null) {
			page = new ArrayList<>();
			list.add(page);
		}

		page.add(new ClipboardEntry(false, Component.literal("#" + addressFilter)));
		player.sendOverlayMessage(CreateLang.translate("clipboard.address_added", addressFilter)
			.component());

		clipboard = clipboard.setPages(list)
			.setType(ClipboardType.WRITTEN);
		mainHandItem.set(AllDataComponents.CLIPBOARD_CONTENT.get(), clipboard);
	}

	@Override
	public Component getDisplayName() {
		return Component.empty();
	}

	@Override
	public AbstractContainerMenu createMenu(int containerId, Inventory playerInventory, Player player) {
		return PackagePortMenu.create(containerId, playerInventory, this);
	}

	public int getComparatorOutput() {
		return com.simibubi.create.foundation.item.ItemHelper.calcRedstoneFromInventory(inventory);
	}
}
