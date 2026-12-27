package com.simibubi.create.content.logistics.tableCloth;

import java.util.Map;

import com.simibubi.create.AllBlockEntityTypes;
import com.simibubi.create.AllBlocks;
import com.simibubi.create.Create;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.block.dispatch.BlockStateModel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.ModelEvent;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class TableClothClient {

	@SubscribeEvent
	static void registerRenderers(EntityRenderersEvent.RegisterRenderers event) {
		event.registerBlockEntityRenderer(AllBlockEntityTypes.TABLE_CLOTH.get(), TableClothRenderer::new);
	}

	@SubscribeEvent
	static void wrapModels(ModelEvent.ModifyBakingResult event) {
		TableClothModel.reload();
		Map<BlockState, BlockStateModel> models = event.getBakingResult()
			.blockStateModels();
		AllBlocks.allTableCloths()
			.forEach(block -> block.get()
				.getStateDefinition()
				.getPossibleStates()
				.forEach(state -> models.computeIfPresent(state, (s, model) -> new TableClothModel(model))));
	}

	@SubscribeEvent
	static void tick(ClientTickEvent.Post event) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.level != null && mc.player != null && mc.gameMode != null)
			TableClothOverlayRenderer.tick();
	}

}
