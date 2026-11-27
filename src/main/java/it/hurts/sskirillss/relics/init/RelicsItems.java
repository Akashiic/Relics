package it.hurts.sskirillss.relics.init;

import cpw.mods.fml.common.registry.GameRegistry;
import it.hurts.sskirillss.relics.items.ItemBase;
import net.minecraft.item.Item;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Item registry. Names match upstream so translation keys, textures and config paths line up.
 */
public class RelicsItems {
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    // PORT-TODO: register items as they are ported (upstream order is kept below).
    // relic_experience_bottle, golden_tooth, pet_bone, raw_meatball, cooked_meatball,
    // leafy_mantle, springy_boot, kinetic_belt, reflective_necklace, jellyfish_necklace, midnight_mantle,
    // roller_skate, chorus_staff, clot_of_time, piglin_mask, chef_hat, cut_glass_boot, rider_flute,
    // ring_of_the_seven_deadly_sins, sphere_of_self_sacrifice, hunting_belt, experience_disperser,
    // glitchy_mantle, ghostly_mantle, shield_of_retaliation, astral_satchel

    public static void register() {
    }

    private static <T extends ItemBase> T register(String name, Supplier<T> factory) {
        var item = factory.get();

        item.setRegistryName(name);

        GameRegistry.registerItem(item, name);
        ITEMS.put(name, item);

        return item;
    }

    @Nullable
    public static Item get(String name) {
        return ITEMS.get(name);
    }

    public static Map<String, Item> getItems() {
        return Collections.unmodifiableMap(ITEMS);
    }
}
