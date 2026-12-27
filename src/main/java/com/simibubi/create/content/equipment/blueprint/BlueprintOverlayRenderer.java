package com.simibubi.create.content.equipment.blueprint;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import org.jspecify.annotations.Nullable;

import com.simibubi.create.Create;
import com.simibubi.create.content.equipment.blueprint.BlueprintEntity.BlueprintSection;
import com.simibubi.create.content.logistics.filter.FilterItem;
import com.simibubi.create.content.logistics.filter.FilterItemStack;
import com.simibubi.create.foundation.gui.AllGuiTextures;
import com.simibubi.create.foundation.lib.animation.AnimationTickHolder;
import net.createmod.catnip.api.data.Pair;

import net.minecraft.ChatFormatting;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.GameType;
import net.minecraft.world.phys.EntityHitResult;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.RegisterGuiLayersEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;
import net.neoforged.neoforge.items.ItemStackHandler;

@EventBusSubscriber(modid = Create.ID, value = Dist.CLIENT)
public class BlueprintOverlayRenderer {

	static boolean active;
	static boolean empty;
	static boolean noOutput;
	static boolean lastSneakState;
	static @Nullable BlueprintSection lastTargetedSection;

	static final Map<ItemStack, ItemStack[]> cachedRenderedFilters = new IdentityHashMap<>();
	static final List<Pair<ItemStack, Boolean>> ingredients = new ArrayList<>();
	static final List<ItemStack> results = new ArrayList<>();
	static boolean resultCraftable = false;
	static com.simibubi.create.content.logistics.tableCloth.@Nullable BlueprintOverlayShopContext shopContext;

	@SubscribeEvent
	static void registerLayer(RegisterGuiLayersEvent event) {
		event.registerAbove(VanillaGuiLayers.HOTBAR, Create.asResource("blueprint"),
			BlueprintOverlayRenderer::renderOverlay);
	}

	@SubscribeEvent
	static void tick(ClientTickEvent.Pre event) {
		Minecraft mc = Minecraft.getInstance();

		BlueprintSection last = lastTargetedSection;
		lastTargetedSection = null;
		active = false;
		shopContext = null;
		noOutput = false;

		if (mc.level == null || mc.player == null || mc.gameMode.getPlayerMode() == GameType.SPECTATOR)
			return;
		if (!(mc.hitResult instanceof EntityHitResult entityRay)
			|| !(entityRay.getEntity() instanceof BlueprintEntity blueprintEntity))
			return;

		BlueprintSection sectionAt = blueprintEntity.getSectionAt(entityRay.getLocation()
			.subtract(blueprintEntity.position()));
		active = true;

		boolean sneak = mc.player.isShiftKeyDown();
		if (sectionAt != last || AnimationTickHolder.getTicks() % 10 == 0 || lastSneakState != sneak)
			rebuild(mc, sectionAt, sneak);
		lastTargetedSection = sectionAt;
		lastSneakState = sneak;
	}

	public static void displayTrackRequirements(com.simibubi.create.content.trains.track.TrackPlacement.PlacementInfo info,
		ItemStack pavementItem) {
		if (active)
			return;
		active = true;
		empty = false;
		noOutput = true;
		ingredients.clear();
		for (int tracks = info.requiredTracks; tracks > 0; tracks -= 64)
			ingredients.add(Pair.of(new ItemStack(info.trackMaterial.getBlock(), Math.min(64, tracks)), info.hasRequiredTracks));
		for (int pavement = info.requiredPavement; pavement > 0; pavement -= 64)
			ingredients.add(Pair.of(pavementItem.copyWithCount(Math.min(64, pavement)), info.hasRequiredPavement));
	}
	public static void displayChainRequirements(Item chainItem, int count, boolean fulfilled) {
		if (active)
			return;
		active = true;
		empty = false;
		noOutput = true;
		ingredients.clear();
		shopContext = null;
		for (int chains = count; chains > 0; chains -= 64)
			ingredients.add(Pair.of(new ItemStack(chainItem, Math.min(64, chains)), fulfilled));
	}

	public static void displayClothShop(com.simibubi.create.content.logistics.tableCloth.TableClothBlockEntity dce,
		int alreadyPurchased, com.simibubi.create.content.logistics.tableCloth.ShoppingListItem.@Nullable ShoppingList list) {
		if (active)
			return;
		prepareCustomOverlay();
		noOutput = false;

		shopContext = new com.simibubi.create.content.logistics.tableCloth.BlueprintOverlayShopContext(false,
			dce.getStockLevelForTrade(list), alreadyPurchased);

		ingredients.add(Pair.of(dce.getPaymentItem()
			.copyWithCount(dce.getPaymentAmount()),
			!dce.getPaymentItem()
				.isEmpty() && shopContext.stockLevel() > shopContext.purchases()));
		for (var entry : dce.requestData.encodedRequest()
			.stacks())
			results.add(entry.stack.copyWithCount(entry.count));
	}

	public static void displayShoppingList(net.createmod.catnip.api.data.Couple<com.simibubi.create.content.logistics.packager.InventorySummary> bakedList) {
		Minecraft mc = Minecraft.getInstance();
		if (active || bakedList == null)
			return;
		prepareCustomOverlay();
		noOutput = false;

		shopContext = new com.simibubi.create.content.logistics.tableCloth.BlueprintOverlayShopContext(true, 1, 0);

		for (var entry : bakedList.getSecond()
			.getStacksByCount()) {
			int present = 0;
			for (int i = 0; i < mc.player.getInventory()
				.getContainerSize(); i++) {
				ItemStack item = mc.player.getInventory()
					.getItem(i);
				if (!item.isEmpty() && ItemStack.isSameItemSameComponents(item, entry.stack))
					present += item.getCount();
			}
			ingredients.add(Pair.of(entry.stack.copyWithCount(entry.count), present >= entry.count));
		}

		for (var entry : bakedList.getFirst()
			.getStacksByCount())
			results.add(entry.stack.copyWithCount(entry.count));
	}

	private static void prepareCustomOverlay() {
		active = true;
		empty = false;
		noOutput = true;
		ingredients.clear();
		results.clear();
		resultCraftable = false;
		shopContext = null;
	}

	private static void renderShopTooltips(GuiGraphicsExtractor graphics, Minecraft mc) {
		if (shopContext == null || shopContext.checkout())
			return;
		List<List<net.minecraft.network.chat.Component>> tooltips = new ArrayList<>();
		for (ItemStack result : results) {
			var lines = result.getTooltipLines(net.minecraft.world.item.Item.TooltipContext.of(mc.level), mc.player,
				net.minecraft.world.item.TooltipFlag.NORMAL);
			if (lines.size() > 1)
				tooltips.add(lines);
		}
		if (tooltips.isEmpty())
			return;
		graphics.setComponentTooltipForNextFrame(mc.font,
			tooltips.get((int) (mc.level.getGameTime() / 40 % tooltips.size())), graphics.guiWidth(), graphics.guiHeight());
	}

	private static void rebuild(Minecraft mc, BlueprintSection sectionAt, boolean sneak) {
		cachedRenderedFilters.clear();
		ingredients.clear();
		results.clear();
		resultCraftable = false;

		ItemStackHandler items = sectionAt.getItems();
		empty = true;
		for (int i = 0; i < 9; i++)
			empty &= items.getStackInSlot(i)
				.isEmpty();
		if (empty)
			return;

		Inventory inventory = mc.player.getInventory();
		int[] taken = new int[inventory.getContainerSize()];
		List<ItemStack> available = new ArrayList<>();
		List<ItemStack> missing = new ArrayList<>();
		ItemStack result = items.getStackInSlot(9)
			.copy();
		int crafts = 0;

		do {
			List<ItemStack> newlyAdded = new ArrayList<>();
			for (int i = 0; i < 9; i++) {
				FilterItemStack requested = FilterItemStack.of(items.getStackInSlot(i));
				if (requested.isEmpty())
					continue;
				ItemStack found = take(mc, inventory, taken, requested);
				if (!found.isEmpty())
					newlyAdded.add(found);
				else if (crafts == 0)
					merge(missing, requested.item()
						.copyWithCount(1));
				else {
					newlyAdded = null;
					break;
				}
			}
			if (newlyAdded == null)
				break;
			newlyAdded.forEach(stack -> merge(available, stack));
			if (!missing.isEmpty())
				break;
			crafts++;
		} while (sneak && !result.isEmpty() && result.getCount() * (crafts + 1) <= result.getMaxStackSize());

		available.forEach(stack -> ingredients.add(Pair.of(stack, true)));
		missing.forEach(stack -> ingredients.add(Pair.of(stack, false)));
		if (result.isEmpty())
			return;
		resultCraftable = crafts > 0;
		results.add(result.copyWithCount(result.getCount() * Math.max(1, crafts)));
	}

	private static ItemStack take(Minecraft mc, Inventory inventory, int[] taken, FilterItemStack requested) {
		for (int slot = 0; slot < taken.length; slot++) {
			ItemStack stack = inventory.getItem(slot);
			if (stack.getCount() <= taken[slot] || !requested.test(mc.level, stack))
				continue;
			taken[slot]++;
			return stack.copyWithCount(1);
		}
		return ItemStack.EMPTY;
	}

	private static void merge(List<ItemStack> stacks, ItemStack stack) {
		for (ItemStack existing : stacks)
			if (ItemStack.isSameItemSameComponents(existing, stack)) {
				existing.grow(stack.getCount());
				return;
			}
		stacks.add(stack);
	}

	private static void renderOverlay(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
		Minecraft mc = Minecraft.getInstance();
		if (mc.options.hideGui || mc.screen != null || !active || empty)
			return;

		int w = 21 * ingredients.size();
		if (!noOutput)
			w += 21 * Math.max(1, results.size()) + 30;

		int x = (graphics.guiWidth() - w) / 2;
		int y = graphics.guiHeight() - 100;

		boolean invalidShop = shopContext != null && (ingredients.isEmpty() || ingredients.get(0)
			.getFirst()
			.isEmpty() || shopContext.stockLevel() == 0);

		if (shopContext != null) {
			graphics.fill(x - 2, y + 1, x + w + 2, y + 20, 0x55_000000);
			AllGuiTextures.TRADE_OVERLAY.render(graphics, graphics.guiWidth() / 2 - 48, y - 19);
			if (shopContext.purchases() > 0) {
				graphics.fakeItem(com.simibubi.create.AllItems.SHOPPING_LIST.toStack(), graphics.guiWidth() / 2 + 20, y - 20);
				graphics.text(mc.font, "x" + shopContext.purchases(), graphics.guiWidth() / 2 + 36, y - 16, 0xff_eeeeee, true);
			}
		}
		for (Pair<ItemStack, Boolean> pair : ingredients) {
			(pair.getSecond() ? AllGuiTextures.HOTSLOT_ACTIVE : AllGuiTextures.HOTSLOT).render(graphics, x, y);
			ItemStack itemStack = pair.getFirst();
			String count = shopContext != null && !shopContext.checkout() || pair.getSecond() ? null
				: ChatFormatting.GOLD.toString() + itemStack.getCount();
			drawItemStack(graphics, mc, x, y, itemStack, count);
			x += 21;
		}

		if (noOutput)
			return;

		x += 5;
		(invalidShop ? AllGuiTextures.HOTSLOT_ARROW_BAD : AllGuiTextures.HOTSLOT_ARROW).render(graphics, x, y + 4);
		x += 25;

		if (results.isEmpty()) {
			AllGuiTextures.HOTSLOT.render(graphics, x, y);
			graphics.fakeItem(new ItemStack(Items.BARRIER), x + 3, y + 3);
			return;
		}
		for (ItemStack result : results) {
			AllGuiTextures slot = resultCraftable ? AllGuiTextures.HOTSLOT_SUPER_ACTIVE : AllGuiTextures.HOTSLOT;
			if (!invalidShop && shopContext != null && shopContext.stockLevel() > shopContext.purchases())
				slot = AllGuiTextures.HOTSLOT_ACTIVE;
			slot.render(graphics, resultCraftable ? x - 1 : x, resultCraftable ? y - 1 : y);
			drawItemStack(graphics, mc, x, y, result, null);
			x += 21;
		}
		renderShopTooltips(graphics, mc);
	}

	private static void drawItemStack(GuiGraphicsExtractor graphics, Minecraft mc, int x, int y, ItemStack itemStack,
		@Nullable String count) {
		if (itemStack.getItem() instanceof FilterItem filterItem) {
			ItemStack[] matching =
				cachedRenderedFilters.computeIfAbsent(itemStack, stack -> filterItem.getFilterItems(stack));
			if (matching.length > 0)
				itemStack = matching[AnimationTickHolder.getTicks() / 10 % matching.length];
		}
		graphics.fakeItem(itemStack, x + 3, y + 3);
		graphics.itemDecorations(mc.font, itemStack, x + 3, y + 3, count);
	}

}
