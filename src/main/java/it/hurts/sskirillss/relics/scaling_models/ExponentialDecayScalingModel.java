package it.hurts.sskirillss.relics.scaling_models;

import it.hurts.sskirillss.relics.api.scaling_models.ScalingModel;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class ExponentialDecayScalingModel extends ScalingModel {
    @Override
    public double evaluate(EntityLivingBase entity, ItemStack stack, double baseValue, double modifier, double iterations) {
        return baseValue + (1 - Math.exp(-iterations)) * modifier;
    }

    @Override
    public double calculateModifier(EntityLivingBase entity, ItemStack stack, double baseValue, double targetValue, int iterations) {
        return iterations <= 0 ? 0D : (targetValue - baseValue) / (1D - Math.exp(-iterations));
    }
}
