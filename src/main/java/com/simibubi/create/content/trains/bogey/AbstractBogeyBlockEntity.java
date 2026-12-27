package com.simibubi.create.content.trains.bogey;

import static com.simibubi.create.content.trains.entity.CarriageBogey.UPSIDE_DOWN_KEY;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.foundation.lib.animation.LerpedFloat;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.game.ClientGamePacketListener;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.resources.Identifier;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.minecraft.world.phys.AABB;

public abstract class AbstractBogeyBlockEntity extends BlockEntity {
	public static final String BOGEY_STYLE_KEY = "BogeyStyle";
	public static final String BOGEY_DATA_KEY = "BogeyData";

	private @Nullable CompoundTag bogeyData;

	public AbstractBogeyBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
		super(type, pos, state);
	}

	public abstract BogeyStyle getDefaultStyle();

	public CompoundTag getBogeyData() {
		if (bogeyData == null || !bogeyData.contains(BOGEY_STYLE_KEY))
			bogeyData = createBogeyData();
		return bogeyData;
	}

	public void setBogeyData(CompoundTag newData) {
		if (!newData.contains(BOGEY_STYLE_KEY))
			newData.store(BOGEY_STYLE_KEY, Identifier.CODEC, getDefaultStyle().id);
		bogeyData = newData;
	}

	public void setBogeyStyle(BogeyStyle style) {
		getBogeyData().store(BOGEY_STYLE_KEY, Identifier.CODEC, style.id);
		markUpdated();
	}

	public BogeyStyle getStyle() {
		CompoundTag data = getBogeyData();
		Identifier currentStyle = data.read(BOGEY_STYLE_KEY, Identifier.CODEC)
			.orElse(getDefaultStyle().id);
		BogeyStyle style = AllBogeyStyles.BOGEY_STYLES.get(currentStyle);
		if (style == null) {
			setBogeyStyle(getDefaultStyle());
			return getStyle();
		}
		return style;
	}

	@Override
	protected void saveAdditional(ValueOutput output) {
		super.saveAdditional(output);
		output.store(BOGEY_DATA_KEY, CompoundTag.CODEC, getBogeyData());
	}

	@Override
	protected void loadAdditional(ValueInput input) {
		super.loadAdditional(input);
		bogeyData = input.read(BOGEY_DATA_KEY, CompoundTag.CODEC)
			.orElse(null);
	}

	@Override
	public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
		return saveWithoutMetadata(registries);
	}

	@Override
	public @Nullable Packet<ClientGamePacketListener> getUpdatePacket() {
		return ClientboundBlockEntityDataPacket.create(this);
	}

	private CompoundTag createBogeyData() {
		CompoundTag nbt = new CompoundTag();
		nbt.store(BOGEY_STYLE_KEY, Identifier.CODEC, getDefaultStyle().id);
		boolean upsideDown = false;
		if (getBlockState().getBlock() instanceof AbstractBogeyBlock<?> bogeyBlock)
			upsideDown = bogeyBlock.isUpsideDown(getBlockState());
		nbt.putBoolean(UPSIDE_DOWN_KEY, upsideDown);
		return nbt;
	}

	public AABB getRenderBoundingBox() {
		return new AABB(getBlockPos()).inflate(2);
	}

	LerpedFloat virtualAnimation = LerpedFloat.angular();

	public float getVirtualAngle(float partialTicks) {
		return virtualAnimation.getValue(partialTicks);
	}

	public void animate(float distanceMoved) {
		BlockState blockState = getBlockState();
		if (!(blockState.getBlock() instanceof AbstractBogeyBlock<?> type))
			return;
		double angleDiff = 360 * distanceMoved / (Math.PI * 2 * type.getWheelRadius());
		double newWheelAngle = (virtualAnimation.getValue() - angleDiff) % 360;
		virtualAnimation.setValue(newWheelAngle);
	}

	private void markUpdated() {
		setChanged();
		Level level = getLevel();
		if (level != null)
			level.sendBlockUpdated(getBlockPos(), getBlockState(), getBlockState(), 3);
	}
}
