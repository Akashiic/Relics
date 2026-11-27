package it.hurts.sskirillss.relics.utils;

import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

/**
 * Item registry helpers (1.7.10 replacement for {@code BuiltInRegistries.ITEM}).
 */
public final class ItemUtils {
    private ItemUtils() {
    }

    /**
     * @return the registry id ({@code modid:name}) of an item; {@code minecraft:air} for unregistered items
     */
    public static ResourceLocation getId(Item item) {
        var name = item == null ? null : Item.itemRegistry.getNameForObject(item);

        return new ResourceLocation(name == null ? "minecraft:air" : name);
    }

    public static ResourceLocation getId(ItemStack stack) {
        return getId(stack == null ? null : stack.getItem());
    }

    @Nullable
    public static Item getItem(ResourceLocation id) {
        return (Item) Item.itemRegistry.getObject(id.toString());
    }

    public static boolean isEmpty(@Nullable ItemStack stack) {
        return stack == null || stack.getItem() == null || stack.stackSize <= 0;
    }
}
