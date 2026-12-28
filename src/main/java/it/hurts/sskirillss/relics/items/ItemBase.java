package it.hurts.sskirillss.relics.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.init.RelicsCreativeTabs;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import it.hurts.sskirillss.relics.items.compat.Rarity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;

/**
 * Base item placed in the Relics creative tab. Registry name, translation key ({@code item.relics.<name>})
 * and texture ({@code relics:<name>}) are assigned by {@code RelicsItems}.
 * <p>
 * Also carries the modern item hooks upstream items override, bridged to 1.7.10: {@link #use} (right click),
 * {@link #isBarVisible}/{@link #getBarWidth} (the durability bar), {@link #isFoil} (the glint), and
 * {@link Properties} (stack size, rarity).
 */
public class ItemBase extends Item {
    private Rarity rarity;

    public ItemBase() {
        this.setCreativeTab(RelicsCreativeTabs.RELICS_TAB);
    }

    public ItemBase(Properties properties) {
        this();

        this.setMaxStackSize(properties.stackSize);

        if (properties.durability > 0)
            this.setMaxDamage(properties.durability);

        this.rarity = properties.rarity;
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return rarity != null ? rarity.legacy() : super.getRarity(stack);
    }

    // ------------------------------------------------------------------------------------------------ right click

    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        return InteractionResultHolder.pass(player.getHeldItem());
    }

    @Override
    public ItemStack onItemRightClick(ItemStack stack, World world, EntityPlayer player) {
        var result = use(world, player, OffHand.isActing(player) ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND);

        if (result.getResult().consumesAction())
            OffHand.markActed(player);

        return result.getObject();
    }

    // -------------------------------------------------------------------------------------------- durability bar

    public boolean isBarVisible(ItemStack stack) {
        return false;
    }

    /**
     * Filled width of the bar, 0..13 like modern items.
     */
    public int getBarWidth(ItemStack stack) {
        return 13;
    }

    public int getBarColor(ItemStack stack) {
        return 0x00FF00;
    }

    @Override
    public boolean showDurabilityBar(ItemStack stack) {
        return isBarVisible(stack) || super.showDurabilityBar(stack);
    }

    @Override
    public double getDurabilityForDisplay(ItemStack stack) {
        return isBarVisible(stack) ? 1D - getBarWidth(stack) / 13D : super.getDurabilityForDisplay(stack);
    }

    // ------------------------------------------------------------------------------------------------------ glint

    public boolean isFoil(ItemStack stack) {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public boolean hasEffect(ItemStack stack, int pass) {
        return isFoil(stack) || super.hasEffect(stack, pass);
    }

    /**
     * Modern {@code Item.Properties}.
     */
    public static class Properties {
        private int stackSize = 64;
        private int durability;
        private Rarity rarity;

        public Properties stacksTo(int stackSize) {
            this.stackSize = stackSize;

            return this;
        }

        public Properties durability(int durability) {
            this.durability = durability;
            this.stackSize = 1;

            return this;
        }

        public Properties rarity(Rarity rarity) {
            this.rarity = rarity;

            return this;
        }

        public Properties fireResistant() {
            return this;
        }
    }
}
