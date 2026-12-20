package it.hurts.sskirillss.relics.items.relics.base;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IDocsEntry;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.items.ItemBase;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.EnumRarity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.world.World;

public abstract class RelicItem extends ItemBase implements IRelicItem, IDocsEntry {
    @SideOnly(Side.CLIENT)
    protected IIcon flawlessIcon;

    public RelicItem() {
        this.setMaxStackSize(1);
    }

    @Override
    public EnumRarity getRarity(ItemStack stack) {
        return EnumRarity.epic;
    }

    @Override
    public String getConfigRoute() {
        return Relics.MODID;
    }

    /**
     * Server-side relic bookkeeping while the relic sits in an inventory (upstream {@code ItemMixin#inventoryTick}).
     */
    @Override
    public void onUpdate(ItemStack stack, World world, Entity entity, int slot, boolean selected) {
        super.onUpdate(stack, world, entity, slot, selected);

        if (world.isRemote || !(entity instanceof EntityLivingBase living))
            return;

        LegacyRelicDataMigration.migrate(this, stack, living);
        RelicInitializer.verify(this, stack);

        if (living.ticksExisted % 20 == 0)
            this.getRelicData(living, stack).getStatisticData().getMetricData("retention_time").addValue(1);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        super.registerIcons(register);

        this.flawlessIcon = register.registerIcon(this.getIconString() + "_flawless");
    }

    /**
     * Flawless relics (and the "visually flawless" option) use the {@code _flawless} texture, like the
     * upstream {@code relics:flawless} item model predicate.
     */
    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        return isRenderedFlawless(stack) && flawlessIcon != null ? flawlessIcon : super.getIconIndex(stack);
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIcon(ItemStack stack, int pass) {
        return getIconIndex(stack);
    }

    @SideOnly(Side.CLIENT)
    protected boolean isRenderedFlawless(ItemStack stack) {
        try {
            return this.getRelicData(null, stack).isVisuallyFlawless();
        } catch (RuntimeException e) {
            return false;
        }
    }
}
