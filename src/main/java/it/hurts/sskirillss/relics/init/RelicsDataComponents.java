package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.items.PetBoneItem;
import it.hurts.sskirillss.relics.items.relics.RiderFluteItem;
import it.hurts.sskirillss.relics.items.relics.ring.RingOfTheSevenDeadlySinsItem;
import it.hurts.sskirillss.relics.items.relics.ShieldOfRetaliationItem;
import it.hurts.sskirillss.relics.items.relics.ClotOfTimeItem;
import it.hurts.sskirillss.relics.items.relics.SphereOfSelfSacrifice;
import it.hurts.sskirillss.relics.items.relics.back.GhostlyMantleItem;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.items.relics.feet.CutGlassBootItem;
import it.hurts.sskirillss.relics.api.relics.RelicComponent;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.utils.component.DataComponentType;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Item data stored by Relics. Ids keep the upstream names, so data layout matches 1:1.
 */
public class RelicsDataComponents {
    private static final Map<String, DataComponentType<?>> TYPES = new LinkedHashMap<>();

    // TODO (upstream): rename to "relic" instead of "data"
    public static final DataComponentType<RelicComponent> RELIC = construct("data", RelicComponent.CODEC);

    // Per-relic components are added with their items.
    public static final DataComponentType<Integer> ROLLER_SKATE_DURATION = construct("roller_skate/duration", Codec.INT);

    public static final DataComponentType<Integer> SPRINGY_BOOT_BOUNCE_COOLDOWN = construct("springy_boot/bounce_cooldown", Codec.INT);
    public static final DataComponentType<Boolean> SPRINGY_BOOT_LEAPED = construct("springy_boot/leaped", Codec.BOOL);
    public static final DataComponentType<Integer> SPRINGY_BOOT_LEAPS = construct("springy_boot/leaps", Codec.INT);

    public static final DataComponentType<Map<String, CutGlassBootItem.FluidEntry>> CUT_GLASS_BOOT_FLUIDS = construct("cut_glass_boot/fluids", Codec.unboundedMap(Codec.STRING, CutGlassBootItem.FluidEntry.CODEC));
    public static final DataComponentType<Integer> CUT_GLASS_BOOT_SELECTED_FLUID_INDEX = construct("cut_glass_boot/selected_fluid_index", Codec.INT);
    public static final DataComponentType<Float> CUT_GLASS_BOOT_SPEED_BLEND = construct("cut_glass_boot/speed_blend", Codec.FLOAT);
    public static final DataComponentType<Double> CUT_GLASS_BOOT_SPEED_BONUS = construct("cut_glass_boot/speed_bonus", Codec.DOUBLE);

    public static final DataComponentType<Integer> PIGLIN_MASK_STACKS = construct("piglin_mask/stacks", Codec.INT);
    public static final DataComponentType<Integer> PIGLIN_MASK_DURATION = construct("piglin_mask/duration", Codec.INT);

    public static final DataComponentType<Integer> CHORUS_STAFF_CHARGE = construct("chorus_staff/charge", Codec.INT);
    public static final DataComponentType<Boolean> CHORUS_STAFF_SAFE_FALL = construct("chorus_staff/safe_fall", Codec.BOOL);

    public static final DataComponentType<Boolean> KINETIC_BELT_ACTIVE = construct("kinetic_belt/active", Codec.BOOL);
    public static final DataComponentType<Boolean> KINETIC_BELT_LANDED = construct("kinetic_belt/landed", Codec.BOOL);
    public static final DataComponentType<Integer> KINETIC_BELT_LAST_ELECTRICITY_ID = construct("kinetic_belt/last_electricity_id", Codec.INT);

    public static final DataComponentType<List<String>> JELLYFISH_NECKLACE_AFFECTED_ENTITIES = construct("jellyfish_necklace/affected_entities", Codec.list(Codec.STRING));
    public static final DataComponentType<List<String>> JELLYFISH_NECKLACE_DAMAGED_ENTITIES = construct("jellyfish_necklace/damaged_entities", Codec.list(Codec.STRING));
    public static final DataComponentType<Integer> JELLYFISH_NECKLACE_COOLDOWN = construct("jellyfish_necklace/cooldown", Codec.INT);
    public static final DataComponentType<Integer> JELLYFISH_NECKLACE_DURATION = construct("jellyfish_necklace/duration", Codec.INT);
    public static final DataComponentType<Integer> JELLYFISH_NECKLACE_RINGS = construct("jellyfish_necklace/rings", Codec.INT);

    public static final DataComponentType<List<SphereOfSelfSacrifice.HealingStack>> SPHERE_OF_SELF_SACRIFICE_STACKS = construct("sphere_of_self_sacrifice/stacks", Codec.list(SphereOfSelfSacrifice.HealingStack.CODEC));

    public static final DataComponentType<Integer> LEAFY_MANTLE_PROGRESS = construct("leafy_mantle/progress", Codec.INT);
    public static final DataComponentType<Boolean> LEAFY_MANTLE_HIDING = construct("leafy_mantle/hiding", Codec.BOOL);
    public static final DataComponentType<Integer> LEAFY_MANTLE_INVISIBILITY_COOLDOWN = construct("leafy_mantle/invisibility_cooldown", Codec.INT);

    public static final DataComponentType<Vec3> GHOSTLY_MANTLE_LAST_FOG_POS = construct("ghostly_mantle/last_fog_pos", Vec3.CODEC);
    public static final DataComponentType<Map<String, GhostlyMantleItem.GazeChargeData>> GHOSTLY_MANTLE_GAZE_CHARGES = construct("ghostly_mantle/gaze_charges", Codec.unboundedMap(Codec.STRING, GhostlyMantleItem.GazeChargeData.CODEC));
    public static final DataComponentType<Integer> GHOSTLY_MANTLE_ESCAPE_COOLDOWN = construct("ghostly_mantle/escape_cooldown", Codec.INT);
    public static final DataComponentType<Map<String, Double>> GHOSTLY_MANTLE_REPRISAL_MARKS = construct("ghostly_mantle/reprisal_marks", Codec.unboundedMap(Codec.STRING, Codec.DOUBLE));

    public static final DataComponentType<Double> CLOT_OF_TIME_REWIND_CURSOR = construct("clot_of_time/rewind_cursor", Codec.DOUBLE);
    public static final DataComponentType<Integer> CLOT_OF_TIME_COOLDOWN = construct("clot_of_time/cooldown", Codec.INT);
    public static final DataComponentType<List<ClotOfTimeItem.PathPointData>> CLOT_OF_TIME_PATH = construct("clot_of_time/path", Codec.list(ClotOfTimeItem.PathPointData.CODEC));

    public static final DataComponentType<Integer> MIDNIGHT_MANTLE_PHASE_DURATION = construct("midnight_mantle/duration", Codec.INT);
    public static final DataComponentType<Integer> MIDNIGHT_MANTLE_INVISIBILITY_COOLDOWN = construct("midnight_mantle/invisibility_cooldown", Codec.INT);
    public static final DataComponentType<Integer> MIDNIGHT_MANTLE_STARFALL_COOLDOWN = construct("midnight_mantle/starfall_cooldown", Codec.INT);

    public static final DataComponentType<Integer> SHIELD_OF_RETALIATION_PARRY_TICKS = construct("shield_of_retaliation/parry_ticks", Codec.INT);
    public static final DataComponentType<Integer> SHIELD_OF_RETALIATION_PARRY_DURATION = construct("shield_of_retaliation/parry_duration", Codec.INT);
    public static final DataComponentType<Boolean> SHIELD_OF_RETALIATION_PARRY_SUCCEEDED = construct("shield_of_retaliation/parry_succeeded", Codec.BOOL);
    public static final DataComponentType<Boolean> SHIELD_OF_RETALIATION_MISSED = construct("shield_of_retaliation/missed", Codec.BOOL);
    public static final DataComponentType<Integer> SHIELD_OF_RETALIATION_MISSED_TICKS = construct("shield_of_retaliation/missed_ticks", Codec.INT);
    public static final DataComponentType<Boolean> SHIELD_OF_RETALIATION_RELEASE_LOCKED = construct("shield_of_retaliation/release_locked", Codec.BOOL);
    public static final DataComponentType<List<ShieldOfRetaliationItem.CapturedProjectileData>> SHIELD_OF_RETALIATION_CAPTURED_PROJECTILES = construct("shield_of_retaliation/captured_projectiles", Codec.list(ShieldOfRetaliationItem.CapturedProjectileData.CODEC));
    // 1.7.10 has no item cooldowns: the world time until which the shield cannot be raised again.
    public static final DataComponentType<Long> SHIELD_OF_RETALIATION_COOLDOWN_UNTIL = construct("shield_of_retaliation/cooldown_until", Codec.LONG);
    public static final DataComponentType<Integer> SHIELD_OF_RETALIATION_COOLDOWN_DURATION = construct("shield_of_retaliation/cooldown_duration", Codec.INT);

    public static final DataComponentType<RingOfTheSevenDeadlySinsItem.SlothData> RING_OF_THE_SEVEN_DEADLY_SINS_SLOTH = construct("ring_of_the_seven_deadly_sins/sloth", RingOfTheSevenDeadlySinsItem.SlothData.CODEC);
    public static final DataComponentType<RingOfTheSevenDeadlySinsItem.WrathData> RING_OF_THE_SEVEN_DEADLY_SINS_WRATH = construct("ring_of_the_seven_deadly_sins/wrath", RingOfTheSevenDeadlySinsItem.WrathData.CODEC);
    public static final DataComponentType<Integer> RING_OF_THE_SEVEN_DEADLY_SINS_HURT_TIMER = construct("ring_of_the_seven_deadly_sins/hurt_timer", Codec.INT);

    public static final DataComponentType<List<RiderFluteItem.HorseSlotData>> RIDER_FLUTE_SLOTS = construct("rider_flute/slots", Codec.list(RiderFluteItem.HorseSlotData.CODEC));
    public static final DataComponentType<List<it.hurts.sskirillss.relics.items.AstralSatchelItem.Entry>> ASTRAL_SATCHEL_ENTRIES = construct("astral_satchel/entries", Codec.list(it.hurts.sskirillss.relics.items.AstralSatchelItem.Entry.CODEC));
    public static final DataComponentType<it.hurts.sskirillss.relics.items.AstralSatchelItem.WindowScale> ASTRAL_SATCHEL_WINDOW_SCALE = construct("astral_satchel/window_scale", it.hurts.sskirillss.relics.items.AstralSatchelItem.WindowScale.CODEC);
    public static final DataComponentType<Map<net.minecraft.item.Item, it.hurts.sskirillss.relics.items.AstralSatchelItem.Withdrawal>> ASTRAL_SATCHEL_WITHDRAWALS = construct("astral_satchel/withdrawals", it.hurts.sskirillss.relics.items.AstralSatchelItem.Withdrawal.MAP_CODEC);
    public static final DataComponentType<Vec3> ASTRAL_SATCHEL_RETURN_POSITION = construct("astral_satchel/return_position", Vec3.CODEC);
    public static final DataComponentType<Integer> ASTRAL_SATCHEL_COOLDOWN = construct("astral_satchel/cooldown", Codec.INT);
    public static final DataComponentType<Integer> ASTRAL_SATCHEL_COOLDOWN_DURATION = construct("astral_satchel/cooldown_duration", Codec.INT);
    public static final DataComponentType<Integer> RIDER_FLUTE_SELECTED_SLOT_INDEX = construct("rider_flute/selected_slot_index", Codec.INT);

    public static final DataComponentType<Integer> GLITCHY_MANTLE_STAND_TICKS = construct("glitchy_mantle/stand_ticks", Codec.INT);
    public static final DataComponentType<Boolean> GLITCHY_MANTLE_FORCED_FALL = construct("glitchy_mantle/forced_fall", Codec.BOOL);
    public static final DataComponentType<Boolean> GLITCHY_MANTLE_FORCED_FALL_PENDING = construct("glitchy_mantle/forced_fall_pending", Codec.BOOL);
    public static final DataComponentType<Double> GLITCHY_MANTLE_FORCED_FALL_START_Y = construct("glitchy_mantle/forced_fall_start_y", Codec.DOUBLE);
    public static final DataComponentType<Integer> GLITCHY_MANTLE_PHASE_TICKS = construct("glitchy_mantle/phase_ticks", Codec.INT);
    public static final DataComponentType<Long> GLITCHY_MANTLE_LAST_AIR_TICK = construct("glitchy_mantle/last_air_tick", Codec.LONG);
    public static final DataComponentType<Long> GLITCHY_MANTLE_LAST_PHASE_TICK = construct("glitchy_mantle/last_phase_tick", Codec.LONG);
    public static final DataComponentType<Vec3> GLITCHY_MANTLE_LAST_SAFE_POS = construct("glitchy_mantle/last_safe_pos", Vec3.CODEC);
    public static final DataComponentType<Integer> GLITCHY_MANTLE_ILLUSION_COOLDOWN = construct("glitchy_mantle/illusion_cooldown", Codec.INT);

    public static final DataComponentType<PetBoneItem.PetBoneData> PET_BONE_DATA = construct("pet_bone/data", PetBoneItem.PetBoneData.CODEC);

    public static <T> DataComponentType<T> construct(String name, Codec<T> codec) {
        var type = new DataComponentType<>(name, codec);

        if (TYPES.putIfAbsent(name, type) != null)
            throw new IllegalStateException("Duplicate data component " + name);

        return type;
    }

    public static Map<String, DataComponentType<?>> getTypes() {
        return TYPES;
    }
}
