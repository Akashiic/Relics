package it.hurts.sskirillss.relics.description_subcategories;

import it.hurts.sskirillss.relics.api.relics.description.DescriptionSubcategory;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.relic.RelicDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.relic.widgets.DescriptionContainerWidget;
import it.hurts.sskirillss.relics.client.screen.description.relic.widgets.RelicOptionsContainerWidget;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class RelicOptionsSubcategory extends DescriptionSubcategory {
    public RelicOptionsSubcategory() {
        super("relic_options");
    }

    @Override
    public int getOrder(EntityLivingBase entity, ItemStack stack) {
        return 3;
    }

    @Override
    public DescriptionContainerWidget getContainerWidget(DescriptionScreen source) {
        return new RelicOptionsContainerWidget(source);
    }

    @Override
    public boolean shouldAppear(DescriptionScreen source, EntityLivingBase entity, ItemStack stack) {
        return source instanceof RelicDescriptionScreen;
    }
}
