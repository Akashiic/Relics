package it.hurts.sskirillss.relics.client.model;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsItems;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.MinecraftForgeClient;

/**
 * The relics drawn in 3D in the hand (upstream's {@code *_3d} item models). The variant follows the icon the item
 * already picks for its state ({@code _flawless}, the Clot of Time's {@code enabled}, the Rider Flute's {@code full}).
 */
public final class RelicItemModels {
    private RelicItemModels() {
    }

    public static void register() {
        register(RelicsItems.CHORUS_STAFF.get(), "chorus_staff");
        register(RelicsItems.SHIELD_OF_RETALIATION.get(), "shield_of_retaliation");
        register(RelicsItems.ASTRAL_SATCHEL.get(), "astral_satchel");
        register(RelicsItems.SPHERE_OF_SELF_SACRIFICE.get(), "sphere_of_self_sacrifice");

        MinecraftForgeClient.registerItemRenderer(RelicsItems.CLOT_OF_TIME.get(), new JsonItemRenderer(stack -> {
            var icon = iconName(stack);

            return model("clot_of_time_3d_" + (icon.contains("_enabled") ? "enabled" : "disabled") + flawless(icon));
        }));

        MinecraftForgeClient.registerItemRenderer(RelicsItems.RIDER_FLUTE.get(), new JsonItemRenderer(stack -> {
            var icon = iconName(stack);

            return model("rider_flute" + (icon.contains("_full") ? "_full" : "") + "_3d" + flawless(icon));
        }));
    }

    private static void register(Item item, String name) {
        MinecraftForgeClient.registerItemRenderer(item, new JsonItemRenderer(stack -> model(name + "_3d" + flawless(iconName(stack)))));
    }

    private static String iconName(ItemStack stack) {
        var icon = stack.getItem().getIconIndex(stack);

        return icon == null ? "" : icon.getIconName();
    }

    private static String flawless(String icon) {
        return icon.contains("flawless") ? "_flawless" : "";
    }

    private static ResourceLocation model(String name) {
        return new ResourceLocation(Relics.MODID, "item/" + name);
    }
}
