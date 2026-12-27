package com.simibubi.create.content.logistics.packagePort.frogport;

import java.util.List;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllItems;
import com.simibubi.create.api.equipment.goggles.IHaveHoveringInformation;
import com.simibubi.create.content.logistics.box.PackageItem;
import com.simibubi.create.content.logistics.box.PackageStyles;
import com.simibubi.create.content.logistics.packagePort.PackagePortBlockEntity;
import com.simibubi.create.content.logistics.packager.PackagerBlockEntity;
import com.simibubi.create.foundation.advancement.AdvancementBehaviour;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import com.simibubi.create.foundation.item.ItemHelper;
import com.simibubi.create.foundation.item.TooltipHelper;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;
import com.simibubi.create.foundation.lib.animation.LerpedFloat.Chaser;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.transfer.ResourceHandler;
import net.neoforged.neoforge.transfer.item.ItemResource;
import net.neoforged.neoforge.transfer.transaction.Transaction;

public class FrogportBlockEntity extends PackagePortBlockEntity implements IHaveHoveringInformation {

	public @Nullable ItemStack animatedPackage;
	public LerpedFloat manualOpenAnimationProgress;
	public LerpedFloat animationProgress;
	public LerpedFloat anticipationProgress;
	public boolean currentlyDepositing;
	public boolean goggles;

	public boolean sendAnticipate;

	public float passiveYaw;

	private boolean failedLastExport;
	private final FrogportSounds sounds;

	private @Nullable ItemStack deferAnimationStart;
	private boolean deferAnimationInward;

	private AdvancementBehaviour advancements;

	public FrogportBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		sounds = new FrogportSounds();
		animationProgress = LerpedFloat.linear();
		anticipationProgress = LerpedFloat.linear();
		manualOpenAnimationProgress = LerpedFloat.linear()
			.startWithValue(0)
			.chase(0, 0.35, Chaser.LINEAR);
		goggles = false;
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {
		behaviours.add(advancements = new AdvancementBehaviour(this, AllAdvancements.FROGPORT));
		super.addBehaviours(behaviours);
	}

	public static void registerCapabilities(RegisterCapabilitiesEvent event) {
		event.registerBlockEntity(Capabilities.Item.BLOCK, AllBlockEntityTypes.PACKAGE_FROGPORT.get(),
			(be, context) -> be.itemHandler);
	}

	public boolean isAnimationInProgress() {
		return animationProgress.getChaseTarget() == 1;
	}

	public AABB renderBounds() {
		AABB bb = new AABB(worldPosition).expandTowards(0, 1, 0);
		if (target != null)
			bb = bb.minmax(new AABB(BlockPos.containing(target.getExactTargetLocation(this, level, worldPosition))))
				.inflate(0.5);
		return bb;
	}

	@Override
	public void lazyTick() {
		super.lazyTick();
		if (level.isClientSide() || isAnimationInProgress())
			return;

		boolean prevFail = failedLastExport;
		tryPushingToAdjacentInventories();
		tryPullingFromOwnAndAdjacentInventories();

		if (failedLastExport != prevFail)
			sendData();
	}

	public void sendAnticipate() {
		if (isAnimationInProgress())
			return;
		for (int i = 0; i < inventory.getSlots(); i++)
			if (inventory.getStackInSlot(i)
				.isEmpty()) {
				sendAnticipate = true;
				sendData();
				return;
			}
	}

	public void anticipate() {
		anticipationProgress.chase(1, 0.1, Chaser.LINEAR);
	}

	@Override
	public void tick() {
		super.tick();

		if (deferAnimationStart != null) {
			startAnimation(deferAnimationStart, deferAnimationInward);
			deferAnimationStart = null;
		}

		if (anticipationProgress.getValue() == 1)
			anticipationProgress.startWithValue(0);

		manualOpenAnimationProgress.updateChaseTarget(openTracker.openCount > 0 ? 1 : 0);
		boolean wasOpen = manualOpenAnimationProgress.getValue() > 0;

		anticipationProgress.tickChaser();
		manualOpenAnimationProgress.tickChaser();

		if (level.isClientSide() && wasOpen && manualOpenAnimationProgress.getValue() == 0)
			sounds.close(level, worldPosition);

		if (!isAnimationInProgress())
			return;

		animationProgress.tickChaser();

		float value = animationProgress.getValue();
		if (currentlyDepositing) {
			if (!level.isClientSide() || isVirtual()) {
				if (value > 0.5 && animatedPackage != null) {
					if (target == null
						|| !target.depositImmediately() && !target.export(level, worldPosition, animatedPackage, false))
						drop(animatedPackage);
					animatedPackage = null;
				}
			} else {
				if (value > 0.7 && animatedPackage != null)
					animatedPackage = null;
				if (animationProgress.getValue(0) < 0.2 && value > 0.2 && target != null) {
					Vec3 v = target.getExactTargetLocation(this, level, worldPosition);
					level.playLocalSound(v.x, v.y, v.z, SoundEvents.CHAIN_STEP, SoundSource.BLOCKS, 0.25f, 1.2f, false);
				}
			}
		}

		if (value < 1)
			return;

		anticipationProgress.startWithValue(0);
		animationProgress.startWithValue(0);
		if (level.isClientSide()) {
			animatedPackage = null;
			return;
		}

		if (!currentlyDepositing && animatedPackage != null
			&& !ItemHelper.insertItemStacked(inventory, animatedPackage.copy(), false)
				.isEmpty())
			drop(animatedPackage);

		animatedPackage = null;
	}

	public void startAnimation(ItemStack box, boolean deposit) {
		if (!PackageItem.isPackage(box))
			return;

		if (deposit && (target == null
			|| target.depositImmediately() && !target.export(level, worldPosition, box.copy(), false)))
			return;

		animationProgress.startWithValue(0);
		animationProgress.chase(1, 0.1, Chaser.LINEAR);
		animatedPackage = box;
		currentlyDepositing = deposit;

		if (level != null && !deposit && !level.isClientSide())
			advancements.awardPlayer(AllAdvancements.FROGPORT);

		if (level != null && level.isClientSide()) {
			sounds.open(level, worldPosition);

			if (currentlyDepositing) {
				sounds.depositPackage(level, worldPosition);

			} else {
				sounds.catchPackage(level, worldPosition);
				if (target != null) {
					Vec3 vec = target.getExactTargetLocation(this, level, worldPosition);
					for (int i = 0; i < 5; i++)
						level.addParticle(new BlockParticleOption(ParticleTypes.BLOCK, AllBlocks.ROPE.get()
							.defaultBlockState()), vec.x, vec.y - level.getRandom()
								.nextFloat() * 0.25, vec.z, 0, 0, 0);
				}
			}
		}

		if (level != null && !level.isClientSide()) {
			level.blockEntityChanged(worldPosition);
			sendData();
		}
	}

	protected void tryPushingToAdjacentInventories() {
		failedLastExport = false;

		boolean empty = true;
		for (int i = 0; i < itemHandler.size(); i++)
			if (!itemHandler.getResource(i)
				.isEmpty())
				empty = false;
		if (empty)
			return;
		ResourceHandler<ItemResource> handler = getAdjacentInventory(Direction.DOWN);
		if (handler == null)
			return;

		for (int i = 0; i < itemHandler.size(); i++) {
			ItemResource resource = itemHandler.getResource(i);
			if (resource.isEmpty())
				continue;
			try (Transaction tx = Transaction.openRoot()) {
				if (itemHandler.extract(i, resource, 1, tx) != 1)
					continue;
				if (ItemHelper.insertItemStacked(handler, resource.toStack(1), tx)
					.isEmpty()) {
					tx.commit();
					level.blockEntityChanged(worldPosition);
				} else
					failedLastExport = true;
			}
		}
	}

	@Override
	protected void onOpenChange(boolean open) {}

	public void tryPullingFromOwnAndAdjacentInventories() {
		if (isAnimationInProgress())
			return;
		if (target == null || !target.export(level, worldPosition, PackageStyles.getDefaultBox(), true))
			return;
		if (tryPullingFrom(inventory, false))
			return;
		ResourceHandler<ItemResource> handler = getAdjacentInventory(Direction.DOWN);
		if (handler != null)
			tryPullingFrom(handler, level.getBlockEntity(worldPosition.below()) instanceof PackagerBlockEntity);
	}

	public boolean tryPullingFrom(ResourceHandler<ItemResource> handler, boolean fromPackager) {
		ItemStack extract = ItemHelper.extract(handler, stack -> {
			if (!PackageItem.isPackage(stack))
				return false;
			String filterString = getFilterString();
			return filterString == null || fromPackager || !PackageItem.matchAddress(stack, filterString);
		}, false);
		if (extract.isEmpty())
			return false;
		startAnimation(extract, true);
		return true;
	}

	protected @Nullable ResourceHandler<ItemResource> getAdjacentInventory(Direction side) {
		BlockEntity blockEntity = level.getBlockEntity(worldPosition.relative(side));
		if (blockEntity == null || blockEntity instanceof FrogportBlockEntity)
			return null;
		return level.getCapability(Capabilities.Item.BLOCK, blockEntity.getBlockPos(), side.getOpposite());
	}

	@Override
	protected void write(ValueOutput output, boolean clientPacket) {
		super.write(output, clientPacket);
		output.putFloat("PlacedYaw", passiveYaw);
		if (animatedPackage != null && !animatedPackage.isEmpty() && isAnimationInProgress()) {
			output.store("AnimatedPackage", ItemStack.CODEC, animatedPackage);
			output.putBoolean("Deposit", currentlyDepositing);
		}
		if (clientPacket && sendAnticipate) {
			sendAnticipate = false;
			output.putBoolean("Anticipate", true);
		}
		if (failedLastExport)
			output.putBoolean("FailedLastExport", true);
		if (goggles)
			output.putBoolean("Goggles", true);
	}

	@Override
	protected void read(ValueInput input, boolean clientPacket) {
		super.read(input, clientPacket);
		passiveYaw = input.getFloatOr("PlacedYaw", 0);
		failedLastExport = input.getBooleanOr("FailedLastExport", false);
		goggles = input.getBooleanOr("Goggles", false);
		if (!clientPacket)
			animatedPackage = null;
		input.read("AnimatedPackage", ItemStack.CODEC)
			.ifPresent(stack -> {
				deferAnimationInward = input.getBooleanOr("Deposit", false);
				deferAnimationStart = stack;
			});
		if (clientPacket && input.getBooleanOr("Anticipate", false))
			anticipate();
	}

	public float getYaw() {
		if (target == null)
			return passiveYaw;
		Vec3 diff = target.getExactTargetLocation(this, level, worldPosition)
			.subtract(Vec3.atCenterOf(worldPosition));
		return (float) (Mth.atan2(diff.x, diff.z) * Mth.RAD_TO_DEG) + 180;
	}

	@Override
	public boolean addToTooltip(List<Component> tooltip, boolean isPlayerSneaking) {
		boolean superTip = IHaveHoveringInformation.super.addToTooltip(tooltip, isPlayerSneaking);
		if (!failedLastExport)
			return superTip;
		TooltipHelper.addHint(tooltip, "hint.blocked_frogport");
		return true;
	}

	@Override
	protected void onOpenedManually() {
		if (level.isClientSide())
			sounds.open(level, worldPosition);
	}

	@Override
	public InteractionResult use(@Nullable Player player) {
		if (player == null)
			return InteractionResult.TRY_WITH_EMPTY_HAND;

		ItemStack mainHandItem = player.getMainHandItem();
		if (!goggles && mainHandItem.is(AllItems.GOGGLES.get())) {
			goggles = true;
			if (!level.isClientSide()) {
				notifyUpdate();
				level.playSound(null, worldPosition, SoundEvents.ARMOR_EQUIP_GOLD.value(), SoundSource.BLOCKS, 0.5f, 1.0f);
			}
			return InteractionResult.SUCCESS;
		}

		return super.use(player);
	}

}
