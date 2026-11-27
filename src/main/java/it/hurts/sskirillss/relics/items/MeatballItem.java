package it.hurts.sskirillss.relics.items;

import it.hurts.sskirillss.relics.init.RelicsCreativeTabs;
import it.hurts.sskirillss.relics.items.relics.head.ChefHatItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemFood;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Shared behaviour of raw/cooked meatballs: the Chef Hat's "quick meal" shortens the eating time
 * and eating feeds the hat's experience/healing.
 */
public abstract class MeatballItem extends ItemFood {
    private final boolean cooked;

    protected MeatballItem(int nutrition, float saturation, boolean cooked) {
        super(nutrition, saturation, true);

        this.cooked = cooked;
        this.setCreativeTab(RelicsCreativeTabs.RELICS_TAB);
    }

    /**
     * 1.7.10 has no entity-aware use duration, so the shortened duration is applied when eating starts.
     */
    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        if (player.canEat(false)) {
            var duration = this.getMaxItemUseDuration(stack);
            var multiplier = ChefHatItem.getMeatballConsumptionSpeedMultiplier(player);

            if (multiplier > 1D)
                duration = Math.max(1, (int) Math.ceil(duration / multiplier));

            player.setItemInUse(stack, duration);
        }

        return stack;
    }

    @Override
    public ItemStack onEaten(ItemStack stack, World world, EntityPlayer player) {
        var result = super.onEaten(stack, world, player);

        if (!world.isRemote)
            ChefHatItem.onMeatballConsumed(player, cooked);

        return result;
    }
}
