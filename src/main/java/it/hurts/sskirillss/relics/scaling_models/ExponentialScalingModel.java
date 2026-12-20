package it.hurts.sskirillss.relics.scaling_models;

import it.hurts.sskirillss.relics.api.scaling_models.ScalingModel;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class ExponentialScalingModel extends ScalingModel {
    @Override
    public double evaluate(EntityLivingBase entity, ItemStack stack, double baseValue, double modifier, double iterations) {
        return baseValue * Math.pow(1 + modifier, iterations);
    }

    @Override
    public double calculateModifier(EntityLivingBase entity, ItemStack stack, double baseValue, double targetValue, int iterations) {
        return iterations <= 0 || baseValue == 0D || targetValue / baseValue < 0D ? 0D : Math.pow(targetValue / baseValue, 1D / iterations) - 1D;
    }
}
