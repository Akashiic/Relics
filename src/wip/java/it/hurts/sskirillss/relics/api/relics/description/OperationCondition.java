package it.hurts.sskirillss.relics.api.relics.description;

import it.hurts.sskirillss.relics.Relics;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Data
@AllArgsConstructor
public abstract class OperationCondition {
    private final String id;

    private final OperationType type;

    public abstract boolean isMet(EntityLivingBase entity, ItemStack stack);

    public Component getTitle(EntityLivingBase entity, ItemStack stack) {
        return Component.translatable(Relics.MODID + ".operation_condition." + this.getType().getCategory().getId() + "." + this.getType().getId() + "." + this.getId());
    }
}