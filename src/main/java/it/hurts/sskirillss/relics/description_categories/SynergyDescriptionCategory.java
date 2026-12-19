package it.hurts.sskirillss.relics.description_categories;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.description.DescriptionCategory;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.relic.RelicDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.synergy.SynergyDescriptionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class SynergyDescriptionCategory extends DescriptionCategory {
    public SynergyDescriptionCategory() {
        super("synergy");
    }

    @Override
    public int getOrder(EntityLivingBase entity, ItemStack stack) {
        return 3;
    }

    @Override
    public DescriptionScreen getScreen(DescriptionScreen source) {
        return new SynergyDescriptionScreen(Minecraft.getMinecraft().thePlayer, source.container, source.slot, source.screen);
    }

    @Override
    public boolean shouldAppear(EntityLivingBase entity, ItemStack stack) {
        var relic = (IRelicItem) stack.getItem();

        return !relic.getRelicData(entity, stack).getTemplate().getAbilities().getSynergies().isEmpty();
    }
}