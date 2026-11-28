package it.hurts.sskirillss.relics.init;

import cpw.mods.fml.common.registry.GameRegistry;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.items.CookedMeatballItem;
import it.hurts.sskirillss.relics.items.RawMeatballItem;
import it.hurts.sskirillss.relics.items.relics.head.ChefHatItem;
import it.hurts.sskirillss.relics.items.relics.feet.RollerSkateItem;
import it.hurts.sskirillss.relics.items.relics.feet.SpringyBootItem;
import it.hurts.sskirillss.relics.items.relics.feet.CutGlassBootItem;
import it.hurts.sskirillss.relics.items.relics.necklace.ReflectiveNecklaceItem;
import it.hurts.sskirillss.relics.items.relics.head.PiglinMaskItem;
import it.hurts.sskirillss.relics.items.GoldenToothItem;
import it.hurts.sskirillss.relics.items.relics.ChorusStaffItem;
import it.hurts.sskirillss.relics.items.relics.RiderFluteItem;
import it.hurts.sskirillss.relics.items.relics.ring.RingOfTheSevenDeadlySinsItem;
import it.hurts.sskirillss.relics.items.relics.ShieldOfRetaliationItem;
import it.hurts.sskirillss.relics.items.relics.ClotOfTimeItem;
import it.hurts.sskirillss.relics.items.relics.back.LeafyMantleItem;
import it.hurts.sskirillss.relics.items.relics.back.GhostlyMantleItem;
import it.hurts.sskirillss.relics.items.relics.back.GlitchyMantleItem;
import it.hurts.sskirillss.relics.items.relics.back.MidnightMantleItem;
import it.hurts.sskirillss.relics.items.relics.SphereOfSelfSacrifice;
import it.hurts.sskirillss.relics.items.relics.necklace.JellyfishNecklaceItem;
import it.hurts.sskirillss.relics.items.relics.belt.KineticBeltItem;
import it.hurts.sskirillss.relics.items.relics.charm.ExperienceDisperserItem;
import it.hurts.sskirillss.relics.items.PetBoneItem;
import it.hurts.sskirillss.relics.items.relics.belt.HuntingBeltItem;
import net.minecraft.item.Item;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Item registry. Names match upstream so translation keys, textures and config paths line up.
 * Items are registered when this class initialises ({@link #register()} during pre-init).
 */
public class RelicsItems {
    private static final Map<String, Item> ITEMS = new LinkedHashMap<>();

    public static final ItemHolder<RawMeatballItem> RAW_MEATBALL = register("raw_meatball", RawMeatballItem::new);
    public static final ItemHolder<CookedMeatballItem> COOKED_MEATBALL = register("cooked_meatball", CookedMeatballItem::new);

    public static final ItemHolder<ChefHatItem> CHEF_HAT = register("chef_hat", ChefHatItem::new);
    public static final ItemHolder<RollerSkateItem> ROLLER_SKATE = register("roller_skate", RollerSkateItem::new);
    public static final ItemHolder<JellyfishNecklaceItem> JELLYFISH_NECKLACE = register("jellyfish_necklace", JellyfishNecklaceItem::new);
    public static final ItemHolder<KineticBeltItem> KINETIC_BELT = register("kinetic_belt", KineticBeltItem::new);
    public static final ItemHolder<SphereOfSelfSacrifice> SPHERE_OF_SELF_SACRIFICE = register("sphere_of_self_sacrifice", SphereOfSelfSacrifice::new);
    public static final ItemHolder<MidnightMantleItem> MIDNIGHT_MANTLE = register("midnight_mantle", MidnightMantleItem::new);
    public static final ItemHolder<GlitchyMantleItem> GLITCHY_MANTLE = register("glitchy_mantle", GlitchyMantleItem::new);
    public static final ItemHolder<GhostlyMantleItem> GHOSTLY_MANTLE = register("ghostly_mantle", GhostlyMantleItem::new);
    public static final ItemHolder<LeafyMantleItem> LEAFY_MANTLE = register("leafy_mantle", LeafyMantleItem::new);
    public static final ItemHolder<ClotOfTimeItem> CLOT_OF_TIME = register("clot_of_time", ClotOfTimeItem::new);
    public static final ItemHolder<ShieldOfRetaliationItem> SHIELD_OF_RETALIATION = register("shield_of_retaliation", ShieldOfRetaliationItem::new);
    public static final ItemHolder<RingOfTheSevenDeadlySinsItem> RING_OF_THE_SEVEN_DEADLY_SINS = register("ring_of_the_seven_deadly_sins", RingOfTheSevenDeadlySinsItem::new);
    public static final ItemHolder<RiderFluteItem> RIDER_FLUTE = register("rider_flute", RiderFluteItem::new);
    public static final ItemHolder<ChorusStaffItem> CHORUS_STAFF = register("chorus_staff", ChorusStaffItem::new);
    public static final ItemHolder<GoldenToothItem> GOLDEN_TOOTH = register("golden_tooth", GoldenToothItem::new);
    public static final ItemHolder<PiglinMaskItem> PIGLIN_MASK = register("piglin_mask", PiglinMaskItem::new);
    public static final ItemHolder<ReflectiveNecklaceItem> REFLECTIVE_NECKLACE = register("reflective_necklace", ReflectiveNecklaceItem::new);
    public static final ItemHolder<CutGlassBootItem> CUT_GLASS_BOOT = register("cut_glass_boot", CutGlassBootItem::new);
    public static final ItemHolder<SpringyBootItem> SPRINGY_BOOT = register("springy_boot", SpringyBootItem::new);
    public static final ItemHolder<ExperienceDisperserItem> EXPERIENCE_DISPERSER = register("experience_disperser", ExperienceDisperserItem::new);
    public static final ItemHolder<PetBoneItem> PET_BONE = register("pet_bone", PetBoneItem::new);
    public static final ItemHolder<HuntingBeltItem> HUNTING_BELT = register("hunting_belt", HuntingBeltItem::new);

    // PORT-TODO: remaining upstream items, in upstream order:
    // relic_experience_bottle, golden_tooth, pet_bone,
    // leafy_mantle, springy_boot, kinetic_belt, reflective_necklace, jellyfish_necklace, midnight_mantle,
    // roller_skate, chorus_staff, clot_of_time, piglin_mask, cut_glass_boot, rider_flute,
    // ring_of_the_seven_deadly_sins, sphere_of_self_sacrifice, hunting_belt, experience_disperser,
    // glitchy_mantle, ghostly_mantle, shield_of_retaliation, astral_satchel

    public static void register() {
        // Class initialisation performs the registrations above.
    }

    private static <T extends Item> ItemHolder<T> register(String name, Supplier<T> factory) {
        var item = factory.get();

        item.setUnlocalizedName(Relics.MODID + "." + name);
        item.setTextureName(Relics.MODID + ":" + name);

        GameRegistry.registerItem(item, name);
        ITEMS.put(name, item);

        return new ItemHolder<>(name, item);
    }

    @Nullable
    public static Item get(String name) {
        return ITEMS.get(name);
    }

    public static Map<String, Item> getItems() {
        return Collections.unmodifiableMap(ITEMS);
    }

    /**
     * Upstream-shaped holder ({@code RelicsItems.X.get()}).
     */
    public record ItemHolder<T extends Item>(String name, T item) implements Supplier<T> {
        @Override
        public T get() {
            return item;
        }
    }
}
