package it.hurts.sskirillss.relics.api.relics.abilities.activation;

import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public record AbilityActivationContext(EntityPlayer player, ItemStack stack, AbilityData abilityData, AbilityActivationType type, AbilityActivationStage stage) {
}
