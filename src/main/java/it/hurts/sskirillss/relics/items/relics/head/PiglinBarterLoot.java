package it.hurts.sskirillss.relics.items.relics.head;

import net.minecraft.block.Block;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.init.Blocks;
import net.minecraft.init.Items;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.oredict.OreDictionary;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.function.Function;

/**
 * Piglin bartering (1.16 table, same weights) in 1.7.10 items, for the Piglin Mask's pigmen. Items without a 1.7.10
 * counterpart are swapped: crying obsidian for glowstone dust, spectral arrows for arrows, blackstone for netherrack,
 * iron nuggets for the ore dictionary's {@code nuggetIron} (iron ingots when no mod adds one).
 */
public final class PiglinBarterLoot {
    private static final List<Entry> ENTRIES = new ArrayList<>();
    private static int totalWeight;

    static {
        add(5, r -> enchanted(new ItemStack(Items.book), r));
        add(8, r -> enchanted(new ItemStack(Items.iron_boots), r));
        add(8, r -> new ItemStack(Items.potionitem, 1, 8195));
        add(8, r -> new ItemStack(Items.potionitem, 1, 16387));
        add(10, r -> new ItemStack(Items.potionitem, 1, 0));
        add(10, PiglinBarterLoot::ironNuggets);
        add(10, r -> new ItemStack(Items.ender_pearl, 2 + r.nextInt(3)));
        add(20, r -> new ItemStack(Items.string, 3 + r.nextInt(7)));
        add(20, r -> new ItemStack(Items.quartz, 5 + r.nextInt(8)));
        add(40, r -> block(Blocks.obsidian, 1));
        add(40, r -> new ItemStack(Items.glowstone_dust, 1 + r.nextInt(3)));
        add(40, r -> new ItemStack(Items.fire_charge, 1));
        add(40, r -> new ItemStack(Items.leather, 2 + r.nextInt(3)));
        add(40, r -> block(Blocks.soul_sand, 2 + r.nextInt(7)));
        add(40, r -> new ItemStack(Items.netherbrick, 2 + r.nextInt(7)));
        add(40, r -> new ItemStack(Items.arrow, 6 + r.nextInt(7)));
        add(40, r -> block(Blocks.gravel, 8 + r.nextInt(9)));
        add(40, r -> block(Blocks.netherrack, 8 + r.nextInt(9)));
    }

    private PiglinBarterLoot() {
    }

    public static ItemStack roll(Random random) {
        var pick = random.nextInt(totalWeight);

        for (var entry : ENTRIES) {
            pick -= entry.weight;

            if (pick < 0)
                return entry.factory.apply(random);
        }

        return new ItemStack(Blocks.gravel);
    }

    private static void add(int weight, Function<Random, ItemStack> factory) {
        ENTRIES.add(new Entry(weight, factory));
        totalWeight += weight;
    }

    private static ItemStack block(Block block, int count) {
        return new ItemStack(Item.getItemFromBlock(block), count);
    }

    private static ItemStack enchanted(ItemStack stack, Random random) {
        return EnchantmentHelper.addRandomEnchantment(random, stack, 5 + random.nextInt(15));
    }

    private static ItemStack ironNuggets(Random random) {
        var nuggets = OreDictionary.getOres("nuggetIron");

        if (nuggets.isEmpty())
            return new ItemStack(Items.iron_ingot, 1 + random.nextInt(3));

        var stack = nuggets.get(0).copy();

        stack.stackSize = 10 + random.nextInt(27);

        if (stack.getItemDamage() == OreDictionary.WILDCARD_VALUE)
            stack.setItemDamage(0);

        return stack;
    }

    private static final class Entry {
        final int weight;
        final Function<Random, ItemStack> factory;

        Entry(int weight, Function<Random, ItemStack> factory) {
            this.weight = weight;
            this.factory = factory;
        }
    }
}
