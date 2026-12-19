package it.hurts.sskirillss.relics.scaling_models;

import it.hurts.sskirillss.relics.api.scaling_models.ScalingModel;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class ExponentialSaturationScalingModel extends ScalingModel {
    @Override
    public double evaluate(EntityLivingBase entity, ItemStack stack, double baseValue, double modifier, int iterations) {
        return baseValue + modifier * (1 - Math.exp(-iterations * modifier));
    }
}