package it.hurts.sskirillss.relics.api.relics.description;

import it.hurts.sskirillss.relics.client.screen.description.base.DescriptionScreen;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Data
@AllArgsConstructor
public abstract class DescriptionCategory {
    private final String id;

    public abstract int getOrder(EntityLivingBase entity, ItemStack stack);

    public abstract DescriptionScreen getScreen(DescriptionScreen source);

    public boolean shouldAppear(EntityLivingBase entity, ItemStack stack) {
        return true;
    }
}