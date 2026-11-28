package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.items.PetBoneItem;
import it.hurts.sskirillss.relics.items.relics.feet.CutGlassBootItem;
import it.hurts.sskirillss.relics.api.relics.RelicComponent;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.utils.component.DataComponentType;

import java.util.LinkedHashMap;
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

    public static final DataComponentType<Integer> PIGLIN_MASK_STACKS = construct("piglin_mask/stacks", Codec.INT);
    public static final DataComponentType<Integer> PIGLIN_MASK_DURATION = construct("piglin_mask/duration", Codec.INT);

    public static final DataComponentType<Integer> CHORUS_STAFF_CHARGE = construct("chorus_staff/charge", Codec.INT);
    public static final DataComponentType<Boolean> CHORUS_STAFF_SAFE_FALL = construct("chorus_staff/safe_fall", Codec.BOOL);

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
