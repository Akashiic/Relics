package it.hurts.sskirillss.relics.description_categories;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.description.DescriptionCategory;
import it.hurts.sskirillss.relics.client.screen.description.ability.AbilityDescriptionScreen;
import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class AbilityDescriptionCategory extends DescriptionCategory {
    public AbilityDescriptionCategory() {
        super("ability");
    }

    @Override
    public int getOrder(EntityLivingBase entity, ItemStack stack) {
        return 2;
    }

    @Override
    public DescriptionScreen getScreen(DescriptionScreen source) {
        return new AbilityDescriptionScreen(Minecraft.getMinecraft().thePlayer, source.container, source.slot, source.screen);
    }

    @Override
    public boolean shouldAppear(EntityLivingBase entity, ItemStack stack) {
        var relic = (IRelicItem) stack.getItem();

        return !relic.getRelicData(entity, stack).getTemplate().getAbilities().getAbilities().isEmpty();
    }
}