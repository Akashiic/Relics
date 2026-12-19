package it.hurts.sskirillss.relics.description_categories;

import it.hurts.sskirillss.relics.api.relics.description.DescriptionCategory;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.relic.RelicDescriptionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class RelicDescriptionCategory extends DescriptionCategory {
    public RelicDescriptionCategory() {
        super("relic");
    }

    @Override
    public DescriptionScreen getScreen(DescriptionScreen source) {
        return new RelicDescriptionScreen(Minecraft.getMinecraft().thePlayer, source.container, source.slot, source.screen);
    }

    @Override
    public int getOrder(EntityLivingBase entity, ItemStack stack) {
        return 1;
    }
}