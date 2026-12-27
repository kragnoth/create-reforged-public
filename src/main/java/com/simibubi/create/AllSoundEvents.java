package com.simibubi.create;

import java.util.ArrayList;
import java.util.List;

import org.jspecify.annotations.Nullable;

import net.minecraft.core.Vec3i;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public class AllSoundEvents {

	public static final DeferredRegister<SoundEvent> SOUNDS = DeferredRegister.create(Registries.SOUND_EVENT, Create.ID);

	public static final DeferredHolder<SoundEvent, SoundEvent> SANDING_SHORT = register("sanding_short");
	public static final DeferredHolder<SoundEvent, SoundEvent> SANDING_LONG = register("sanding_long");

	public static final DeferredHolder<SoundEvent, SoundEvent> STEAM = register("steam");
	public static final SoundEntry DENY = register("deny", SoundSource.PLAYERS, part(1f, .5f));
	public static final SoundEntry CONFIRM = register("confirm", SoundSource.PLAYERS, part(.5f, .8f));

	public static final SoundEntry SAW_ACTIVATE_WOOD = register("saw_activate_wood", SoundSource.BLOCKS, part(.75f, 1.5f));
	public static final SoundEntry SAW_ACTIVATE_STONE = register("saw_activate_stone", SoundSource.BLOCKS, part(.125f, 1.25f));
	public static final SoundEntry CRANKING = register("cranking", SoundSource.BLOCKS, part(.075f, .5f), part(.025f, .5f));
	public static final DeferredHolder<SoundEvent, SoundEvent> SLIME_ADDED = register("slime_added");
	public static final SoundEntry CONTRAPTION_ASSEMBLE = register("contraption_assemble", SoundSource.BLOCKS, part(.5f, .5f), part(.045f, .74f));
	public static final SoundEntry CONTRAPTION_DISASSEMBLE = register("contraption_disassemble", SoundSource.BLOCKS, part(.35f, .75f));
	public static final SoundEntry CONTROLLER_CLICK = register("controller_click", SoundSource.BLOCKS, part(.35f, 1f));
	public static final DeferredHolder<SoundEvent, SoundEvent> CONTROLLER_PUT = register("controller_put");
	public static final DeferredHolder<SoundEvent, SoundEvent> CONTROLLER_TAKE = register("controller_take");
	public static final DeferredHolder<SoundEvent, SoundEvent> CLIPBOARD_CHECKMARK = register("clipboard_check");
	public static final DeferredHolder<SoundEvent, SoundEvent> CLIPBOARD_ERASE = register("clipboard_erase");
	public static final DeferredHolder<SoundEvent, SoundEvent> FWOOMP = register("fwoomp");
	public static final SoundEntry POTATO_HIT = register("potato_hit", SoundSource.PLAYERS, part(.75f, .75f), part(.75f, 1.25f));
	public static final SoundEntry SCHEMATICANNON_FINISH = register("schematicannon_finish", SoundSource.BLOCKS, part(1f, .7f));
	public static final SoundEntry SCHEMATICANNON_LAUNCH_BLOCK = register("schematicannon_launch_block", SoundSource.BLOCKS, part(.1f, 1.1f));
	public static final DeferredHolder<SoundEvent, SoundEvent> DESK_BELL_USE = register("desk_bell");
	public static final DeferredHolder<SoundEvent, SoundEvent> HAUNTED_BELL_CONVERT = register("haunted_bell_convert");
	public static final SoundEntry PACKAGE_POP = register("package_pop", SoundSource.BLOCKS, part(.75f, 1f), part(.25f, 1.15f));
	public static final SoundEntry PACKAGER = register("packager", SoundSource.BLOCKS, part(.5f, .75f));
	public static final DeferredHolder<SoundEvent, SoundEvent> HAUNTED_BELL_USE = register("haunted_bell_use");
	public static final DeferredHolder<SoundEvent, SoundEvent> PECULIAR_BELL_USE = register("peculiar_bell_use");
	public static final SoundEntry CRAFTER_CLICK = register("crafter_click", SoundSource.BLOCKS, part(.25f, 1f), part(.125f, 1f));
	public static final SoundEntry CRAFTER_CRAFT = register("crafter_craft", SoundSource.BLOCKS, part(.125f, .75f));
	public static final DeferredHolder<SoundEvent, SoundEvent> WHISTLE_CHIFF = register("chiff");
	public static final DeferredHolder<SoundEvent, SoundEvent> WHISTLE_HIGH = register("whistle_high");
	public static final DeferredHolder<SoundEvent, SoundEvent> WHISTLE_LOW = register("whistle_low");
	public static final DeferredHolder<SoundEvent, SoundEvent> WHISTLE_MEDIUM = register("whistle");
	public static final SoundEntry SCROLL_VALUE = register("scroll_value", SoundSource.PLAYERS, part(.124f, 1f));
	public static final DeferredHolder<SoundEvent, SoundEvent> STOCK_LINK = register("stock_link");
	public static final DeferredHolder<SoundEvent, SoundEvent> STOCK_TICKER_REQUEST = register("stock_ticker_request");
	public static final DeferredHolder<SoundEvent, SoundEvent> STOCK_TICKER_TRADE = register("stock_ticker_trade");
	public static final SoundEntry ITEM_HATCH = register("item_hatch", SoundSource.BLOCKS, part(.25f, 1.4f), part(.75f, 1.15f));

	public static final DeferredHolder<SoundEvent, SoundEvent> CARDBOARD_SWORD = register("cardboard_bonk");

	public static final SoundEntry FROGPORT_OPEN = register("frogport_open", SoundSource.BLOCKS, part(1f, 2f));
	public static final DeferredHolder<SoundEvent, SoundEvent> FROGPORT_CLOSE = register("frogport_close");
	public static final DeferredHolder<SoundEvent, SoundEvent> FROGPORT_CATCH = register("frogport_catch");
	public static final DeferredHolder<SoundEvent, SoundEvent> FROGPORT_DEPOSIT = register("frogport_deposit");
	public static final DeferredHolder<SoundEvent, SoundEvent> CONFIRM_2 = register("confirm_2");
	public static final DeferredHolder<SoundEvent, SoundEvent> TRAIN = register("train"), TRAIN2 = register("train2"),
		TRAIN3 = register("train3"), WHISTLE_TRAIN = register("whistle_train"),
		WHISTLE_TRAIN_LOW = register("whistle_train_low"), WHISTLE_TRAIN_MANUAL = register("whistle_train_manual"),
		WHISTLE_TRAIN_MANUAL_END = register("whistle_train_manual_end"),
		WHISTLE_TRAIN_MANUAL_LOW = register("whistle_train_manual_low"),
		WHISTLE_TRAIN_MANUAL_LOW_END = register("whistle_train_manual_low_end");

	public static final SoundEntry DEPOT_SLIDE = register("depot_slide", SoundSource.BLOCKS, part(.125f, 1.5f));
	public static final SoundEntry DEPOT_PLOP = register("depot_plop", SoundSource.BLOCKS, part(.25f, 1.25f));
	public static final SoundEntry FUNNEL_FLAP = register("funnel_flap", SoundSource.BLOCKS, part(.125f, 1.5f), part(.0425f, .75f));
	public static final SoundEntry MECHANICAL_PRESS_ACTIVATION = register("mechanical_press_activation", SoundSource.BLOCKS, part(.125f, 1f), part(.5f, 1f));
	public static final SoundEntry MECHANICAL_PRESS_ACTIVATION_ON_BELT = register("mechanical_press_activation_belt", SoundSource.BLOCKS, part(.75f, 1f), part(.15f, .75f));
	public static final SoundEntry MIXING = register("mixing", SoundSource.BLOCKS, part(.125f, .5f), part(.125f, .5f));
	public static final SoundEntry WORLDSHAPER_PLACE = register("worldshaper_place", SoundSource.PLAYERS, part(1f, 1f));
	public static final SoundEntry WRENCH_ROTATE = register("wrench_rotate", SoundSource.BLOCKS, part(.25f, 1.25f));
	public static final SoundEntry WRENCH_REMOVE = register("wrench_remove", SoundSource.BLOCKS, part(.25f, .75f), part(.25f, .75f));
	public static final SoundEntry COPPER_ARMOR_EQUIP = register("copper_armor_equip", SoundSource.PLAYERS, part(1f, 1f));
	public static final SoundEntry BLAZE_MUNCH = register("blaze_munch", SoundSource.BLOCKS, part(.5f, 1f));
	public static final SoundEntry CRUSHING_1 = register("crushing_1", SoundSource.BLOCKS, part(1f, 1f));
	public static final SoundEntry CRUSHING_2 = register("crushing_2", SoundSource.BLOCKS, part(1f, 1f));
	public static final SoundEntry CRUSHING_3 = register("crushing_3", SoundSource.BLOCKS, part(1f, 1f));
	public static final DeferredHolder<SoundEvent, SoundEvent> COGS = register("cogs");
	public static final DeferredHolder<SoundEvent, SoundEvent> SPOUTING = register("spout");

	private static DeferredHolder<SoundEvent, SoundEvent> register(String name) {
		return SOUNDS.register(name, () -> SoundEvent.createVariableRangeEvent(Create.asResource(name)));
	}

	private static SoundEntry register(String name, SoundSource category, SoundPart... parts) {
		List<DeferredHolder<SoundEvent, SoundEvent>> events = new ArrayList<>();
		for (int i = 0; i < parts.length; i++)
			events.add(register(i == 0 ? name : name + "_compounded_" + i));
		return new SoundEntry(events, category, List.of(parts));
	}

	private static SoundPart part(float volume, float pitch) {
		return new SoundPart(volume, pitch);
	}

	public static void register(IEventBus modEventBus) {
		SOUNDS.register(modEventBus);
	}

	public record SoundPart(float volume, float pitch) {
	}

	public static class SoundEntry extends DeferredHolder<SoundEvent, SoundEvent> {

		private final List<DeferredHolder<SoundEvent, SoundEvent>> events;
		private final SoundSource category;
		private final List<SoundPart> parts;

		private SoundEntry(List<DeferredHolder<SoundEvent, SoundEvent>> events, SoundSource category,
			List<SoundPart> parts) {
			super(events.getFirst()
				.getKey());
			this.events = events;
			this.category = category;
			this.parts = parts;
		}

		public void playOnServer(Level world, Vec3i pos) {
			playOnServer(world, pos, 1, 1);
		}

		public void playOnServer(Level world, Vec3i pos, float volume, float pitch) {
			play(world, null, pos, volume, pitch);
		}

		public void playFrom(Entity entity, float volume, float pitch) {
			if (!entity.isSilent())
				play(entity.level(), null, entity.blockPosition(), volume, pitch);
		}

		public void play(Level world, @Nullable Player entity, Vec3i pos, float volume, float pitch) {
			play(world, entity, Vec3.atCenterOf(pos), volume, pitch);
		}

		public void play(Level world, @Nullable Player entity, Vec3 pos, float volume, float pitch) {
			for (int i = 0; i < parts.size(); i++) {
				SoundPart part = parts.get(i);
				world.playSound(entity, pos.x, pos.y, pos.z, events.get(i)
					.get(), category, part.volume() * volume, part.pitch() * pitch);
			}
		}

		public void playAt(Level world, Vec3i pos, float volume, float pitch, boolean fade) {
			playAt(world, Vec3.atCenterOf(pos), volume, pitch, fade);
		}

		public void playAt(Level world, Vec3 pos, float volume, float pitch, boolean fade) {
			for (int i = 0; i < parts.size(); i++) {
				SoundPart part = parts.get(i);
				world.playLocalSound(pos.x, pos.y, pos.z, events.get(i)
					.get(), category, part.volume() * volume, part.pitch() * pitch, fade);
			}
		}

	}

}
