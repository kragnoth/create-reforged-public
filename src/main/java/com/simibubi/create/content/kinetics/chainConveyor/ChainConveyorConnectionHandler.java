package com.simibubi.create.content.kinetics.chainConveyor;

import com.simibubi.create.content.equipment.blueprint.BlueprintOverlayRenderer;
import org.jspecify.annotations.Nullable;

import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.Create;
import net.createmod.catnip.api.math.VecHelper;
import com.simibubi.create.foundation.lib.outliner.Outliner;
import com.simibubi.create.foundation.utility.CreateLang;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.resources.ResourceKey;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult.Type;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class ChainConveyorConnectionHandler {

	private static @Nullable BlockPos firstPos;
	private static @Nullable ResourceKey<Level> firstDim;

	static void reset() {
		firstPos = null;
		firstDim = null;
	}

	static boolean onRightClick() {
		Minecraft mc = Minecraft.getInstance();
		if (firstPos == null || !isChain(mc.player.getMainHandItem()))
			return false;
		boolean missed = mc.hitResult instanceof BlockHitResult bhr && bhr.getType() != Type.MISS
			&& !(mc.level.getBlockEntity(bhr.getBlockPos()) instanceof ChainLinkBlockEntity);
		if (!mc.player.isShiftKeyDown() && !missed)
			return false;
		reset();
		CreateLang.translate("chain_conveyor.selection_cleared")
			.sendStatus(mc.player);
		return true;
	}

	@SubscribeEvent
	static void onItemUsedOnBlock(PlayerInteractEvent.RightClickBlock event) {
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		if (!level.isClientSide() || !isChain(event.getItemStack())
			|| !(level.getBlockEntity(pos) instanceof ChainLinkBlockEntity clicked))
			return;
		if (!(event.getEntity() instanceof LocalPlayer player) || !player.mayBuild())
			return;

		event.setCanceled(true);
		event.setCancellationResult(InteractionResult.CONSUME);

		if (clicked.isFull()) {
			fail(player, "chain_conveyor.cannot_add_more_connections");
			return;
		}

		if (firstPos == null || firstDim != level.dimension()) {
			firstPos = pos;
			firstDim = level.dimension();
			player.swing(event.getHand());
			return;
		}

		BlockPos from = firstPos;
		reset();
		if (!validate(level, from, pos, player)) {
			level.playSound(player, pos, AllSoundEvents.DENY.get(), SoundSource.BLOCKS, 1, 0.5f);
			return;
		}

		ClientPacketDistributor.sendToServer(new ChainConveyorConnectionPacket(from, pos, true));
		player.sendOverlayMessage(CommonComponents.EMPTY);
		SoundType sound = Blocks.IRON_CHAIN.defaultBlockState()
			.getSoundType();
		level.playSound(player, pos, sound.getPlaceSound(), SoundSource.BLOCKS, (sound.getVolume() + 1.0F) / 2.0F,
			sound.getPitch() * 0.8F);
	}

	private static boolean isChain(ItemStack stack) {
		return stack.is(Items.IRON_CHAIN);
	}

	static void clientTick() {
		if (firstPos == null)
			return;
		Minecraft mc = Minecraft.getInstance();
		LocalPlayer player = mc.player;
		Level level = player.level();

		if (firstDim != level.dimension() || !(level.getBlockEntity(firstPos) instanceof ChainLinkBlockEntity)) {
			reset();
			CreateLang.translate("chain_conveyor.selection_cleared")
				.sendStatus(player);
			return;
		}

		if (!isChain(player.getMainHandItem()) && !isChain(player.getOffhandItem()))
			return;

		ChainLinkBlockEntity first = (ChainLinkBlockEntity) level.getBlockEntity(firstPos);
		BlockPos pos = mc.hitResult instanceof BlockHitResult bhr && bhr.getType() == Type.BLOCK ? bhr.getBlockPos() : null;
		if (pos == null || pos.equals(firstPos) || !(level.getBlockEntity(pos) instanceof ChainLinkBlockEntity second)) {
			highlight(first, 0xFFFFFF, "chain_connect");
			if (firstPos.equals(pos))
				CreateLang.translate("chain_conveyor.select_second")
					.sendStatus(player);
			return;
		}

		boolean success = validate(level, firstPos, pos, player);
		if (success)
			CreateLang.translate("chain_conveyor.valid_connection")
				.style(ChatFormatting.GREEN)
				.sendStatus(player);

		int color = success ? 0x95CD41 : 0xEA5C2B;
		highlight(first, color, "chain_connect");
		highlight(second, color, "chain_connect_to");

		Vec3 from = Vec3.atCenterOf(firstPos);
		Vec3 to = Vec3.atCenterOf(pos);
		Vec3 direction = to.subtract(from)
			.normalize();
		Vec3 aside = direction.cross(axisVector(first.chainAxis()))
			.normalize();
		from = from.add(direction.scale(.5));
		to = to.subtract(direction.scale(.5));
		for (int side = -1; side <= 1; side += 2)
			Outliner.getInstance()
				.showLine("chain_connect_line" + side, from.add(aside.scale(side * first.previewLineRadius())),
					to.add(aside.scale(side * second.previewLineRadius())))
				.lineWidth(1 / 16f)
				.colored(color);
	}

	private static Vec3 axisVector(Axis axis) {
		return Vec3.ZERO.with(axis, 1);
	}

	private static void highlight(ChainLinkBlockEntity be, int color, String key) {
		Vec3 center = Vec3.atCenterOf(be.getBlockPos());
		Axis axis = be.chainAxis();
		Vec3 radius = Vec3.ZERO.with(axis == Axis.Z ? Axis.X : Axis.Z, be.outlineRadius());
		for (int y = -1; y <= 1; y += 2) {
			Vec3 corner = radius.add(axisVector(axis).scale(y * be.outlineHalfHeight()));
			Vec3 prevV = VecHelper.rotate(corner, -22.5, axis)
				.add(center);
			for (int i = 0; i < 8; i++) {
				Vec3 v = VecHelper.rotate(corner, 22.5 + i * 45, axis)
					.add(center);
				Outliner.getInstance()
					.showLine(key + y + i, prevV, v)
					.lineWidth(1 / 16f)
					.colored(color);
				prevV = v;
			}
		}
	}

	private static boolean validate(Level level, BlockPos from, BlockPos pos, Player player) {
		String problem = ChainLinkBlockEntity.linkProblem(level, from, pos);
		if (problem == null && !player.isCreative()) {
			int cost = ChainLinkBlockEntity.getChainCost(pos.subtract(from));
			boolean enough = ChainLinkBlockEntity.getChainsFromInventory(player, cost, true);
			BlueprintOverlayRenderer.displayChainRequirements(player.getMainHandItem()
				.getItem(), cost, enough);
			if (!enough)
				problem = "not_enough_chains";
		}
		return problem == null || fail(player, "chain_conveyor." + problem);
	}

	private static boolean fail(Player player, String message) {
		CreateLang.translate(message)
			.style(ChatFormatting.RED)
			.sendStatus(player);
		return false;
	}

}
