package com.simibubi.create.content.redstone.nixieTube;

import com.simibubi.create.foundation.advancement.AllAdvancements;
import java.lang.ref.WeakReference;
import java.util.List;
import java.util.Optional;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkBlock;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.createmod.catnip.api.data.Couple;
import com.simibubi.create.foundation.utility.DynamicComponent;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

public class NixieTubeBlockEntity extends SmartBlockEntity {

	private static final Couple<String> EMPTY = Couple.create("", "");

	private int redstoneStrength;
	private Optional<DynamicComponent> customText;
	private int nixieIndex;
	private Couple<String> displayedStrings;

	private WeakReference<SignalBlockEntity> cachedSignalTE;
	public @Nullable SignalState signalState;

	public NixieTubeBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
		customText = Optional.empty();
		redstoneStrength = 0;
		cachedSignalTE = new WeakReference<>(null);
	}

	@Override
	public void tick() {
		super.tick();
		if (!level.isClientSide())
			return;

		signalState = null;
		SignalBlockEntity signalBlockEntity = cachedSignalTE.get();

		if (signalBlockEntity == null || signalBlockEntity.isRemoved()) {
			Direction facing = NixieTubeBlock.getFacing(getBlockState());
			BlockEntity blockEntity = level.getBlockEntity(worldPosition.relative(facing.getOpposite()));
			if (blockEntity instanceof SignalBlockEntity signal) {
				signalState = signal.getState();
				cachedSignalTE = new WeakReference<>(signal);
			}
			return;
		}

		signalState = signalBlockEntity.getState();
	}

	@Override
	public void initialize() {
		super.initialize();
		if (level.isClientSide())
			updateDisplayedStrings();
	}


	public boolean reactsToRedstone() {
		return customText.isEmpty();
	}

	public Couple<String> getDisplayedStrings() {
		if (displayedStrings == null)
			return EMPTY;
		return displayedStrings;
	}

	public MutableComponent getFullText() {
		return customText.map(DynamicComponent::get)
			.orElse(Component.literal("" + redstoneStrength));
	}

	public void updateRedstoneStrength(int signalStrength) {
		clearCustomText();
		redstoneStrength = signalStrength;
		DisplayLinkBlock.notifyGatherers(level, worldPosition);
		notifyUpdate();
	}

	public void displayCustomText(Component text, int nixiePositionInRow) {
		if (text == null)
			return;
		if (nixieIndex == nixiePositionInRow && customText.filter(d -> d.sameAs(text))
			.isPresent())
			return;

		DynamicComponent component = customText.orElseGet(DynamicComponent::new);
		component.displayCustomText(level, worldPosition, text);
		customText = Optional.of(component);
		nixieIndex = nixiePositionInRow;
		DisplayLinkBlock.notifyGatherers(level, worldPosition);
		notifyUpdate();
	}

	public void displayEmptyText(int nixiePositionInRow) {
		displayCustomText(Component.empty(), nixiePositionInRow);
	}

	public void updateDisplayedStrings() {
		customText.map(DynamicComponent::resolve)
			.ifPresentOrElse(
				fullText -> displayedStrings =
					Couple.create(charOrEmpty(fullText, nixieIndex * 2), charOrEmpty(fullText, nixieIndex * 2 + 1)),
				() -> displayedStrings = Couple.create(redstoneStrength < 10 ? "0" : "1",
					String.valueOf(redstoneStrength % 10)));
	}

	public void clearCustomText() {
		nixieIndex = 0;
		customText = Optional.empty();
	}

	public int getRedstoneStrength() {
		return redstoneStrength;
	}


	@Override
	protected void read(ValueInput nbt, boolean clientPacket) {
		super.read(nbt, clientPacket);

		DynamicComponent component = new DynamicComponent();
		component.read(nbt);
		if (component.isValid()) {
			customText = Optional.of(component);
			nixieIndex = nbt.getIntOr("CustomTextIndex", 0);
		} else {
			clearCustomText();
			redstoneStrength = nbt.getIntOr("RedstoneStrength", 0);
		}
		if (clientPacket || isVirtual())
			updateDisplayedStrings();
	}

	@Override
	protected void write(ValueOutput nbt, boolean clientPacket) {
		super.write(nbt, clientPacket);

		if (customText.isPresent()) {
			nbt.putInt("CustomTextIndex", nixieIndex);
			customText.get()
				.write(nbt);
		} else
			nbt.putInt("RedstoneStrength", redstoneStrength);
	}

	private String charOrEmpty(String string, int index) {
		return string.length() <= index ? " " : string.substring(index, index + 1);
	}

	@Override
	public void addBehaviours(List<BlockEntityBehaviour> behaviours) {}

}
