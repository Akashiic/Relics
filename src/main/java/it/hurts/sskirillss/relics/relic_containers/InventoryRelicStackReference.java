package it.hurts.sskirillss.relics.relic_containers;

import it.hurts.sskirillss.relics.api.relic_containers.RelicStackReference;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public record InventoryRelicStackReference(int slot) implements RelicStackReference {
    @Nullable
    @Override
    public ItemStack getStack(EntityPlayer player) {
        return this.slot >= 0 && this.slot < player.inventory.getSizeInventory() ? player.inventory.getStackInSlot(this.slot) : null;
    }
}
