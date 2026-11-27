package it.hurts.sskirillss.relics.init;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.init.Items;
import net.minecraft.item.Item;

public class RelicsCreativeTabs {
    public static final CreativeTabs RELICS_TAB = new CreativeTabs("relics") {
        @Override
        @SideOnly(Side.CLIENT)
        public Item getTabIconItem() {
            var icon = RelicsItems.get("midnight_mantle");

            return icon != null ? icon : Items.nether_star;
        }
    };
}
