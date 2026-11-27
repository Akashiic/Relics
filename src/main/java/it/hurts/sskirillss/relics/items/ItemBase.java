package it.hurts.sskirillss.relics.items;

import it.hurts.sskirillss.relics.init.RelicsCreativeTabs;
import net.minecraft.item.Item;

/**
 * Base item placed in the Relics creative tab. Registry name, translation key ({@code item.relics.<name>})
 * and texture ({@code relics:<name>}) are assigned by {@code RelicsItems}.
 */
public class ItemBase extends Item {
    public ItemBase() {
        this.setCreativeTab(RelicsCreativeTabs.RELICS_TAB);
    }
}
