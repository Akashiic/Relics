package it.hurts.sskirillss.relics.items;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsCreativeTabs;
import net.minecraft.client.renderer.texture.IIconRegister;
import net.minecraft.item.Item;

/**
 * Base item: registry name, {@code item.relics.<name>} translation key, {@code relics:<name>} texture
 * and the Relics creative tab.
 */
public class ItemBase extends Item {
    private String registryName;

    public ItemBase() {
        this.setCreativeTab(RelicsCreativeTabs.RELICS_TAB);
    }

    /**
     * Called by {@code RelicsItems} before registration.
     */
    public ItemBase setRegistryName(String name) {
        this.registryName = name;
        this.setUnlocalizedName(Relics.MODID + "." + name);
        this.setTextureName(Relics.MODID + ":" + name);

        return this;
    }

    public String getRegistryName() {
        return registryName;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        this.itemIcon = register.registerIcon(this.getIconString());
    }
}
