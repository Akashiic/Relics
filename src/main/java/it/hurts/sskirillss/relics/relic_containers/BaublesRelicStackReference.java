package it.hurts.sskirillss.relics.relic_containers;

import baubles.api.BaublesApi;
import it.hurts.sskirillss.relics.api.relic_containers.RelicStackReference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public record BaublesRelicStackReference(int slot) implements RelicStackReference {
    @Nullable
    @Override
    public ItemStack getStack(EntityPlayer player) {
        var baubles = BaublesApi.getBaubles(player);

        return baubles != null && this.slot >= 0 && this.slot < baubles.getSizeInventory() ? baubles.getStackInSlot(this.slot) : null;
    }
}
