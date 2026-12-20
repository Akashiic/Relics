package it.hurts.sskirillss.relics.scaling_models;

import it.hurts.sskirillss.relics.api.scaling_models.ScalingModel;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

public class LogarithmicScalingModel extends ScalingModel {
    @Override
    public double evaluate(EntityLivingBase entity, ItemStack stack, double baseValue, double modifier, double iterations) {
        return baseValue + Math.log(iterations + 1) * modifier;
    }

    @Override
    public double calculateModifier(EntityLivingBase entity, ItemStack stack, double baseValue, double targetValue, int iterations) {
        return iterations <= 0 ? 0D : (targetValue - baseValue) / Math.log(iterations + 1);
    }
}
