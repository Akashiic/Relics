package it.hurts.sskirillss.relics.init;

import cpw.mods.fml.common.registry.GameRegistry;
import net.minecraft.init.Items;
import net.minecraft.item.ItemStack;

/**
 * Upstream's data/relics/recipe: the meatball cooked (smelting; 1.7.10 has no smoker or campfire) and the golden
 * tooth turned back into gold.
 */
public final class RelicsRecipes {
    private RelicsRecipes() {
    }

    public static void register() {
        GameRegistry.addSmelting(RelicsItems.RAW_MEATBALL.get(), new ItemStack(RelicsItems.COOKED_MEATBALL.get()), 0.35F);

        var tooth = RelicsItems.GOLDEN_TOOTH.get();

        GameRegistry.addShapelessRecipe(new ItemStack(Items.gold_ingot), tooth, tooth, tooth);
        GameRegistry.addShapelessRecipe(new ItemStack(Items.gold_nugget, 3), tooth);
    }
}
