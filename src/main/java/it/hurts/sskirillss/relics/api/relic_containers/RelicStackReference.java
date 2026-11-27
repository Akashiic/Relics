package it.hurts.sskirillss.relics.api.relic_containers;

import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

public interface RelicStackReference {
    @javax.annotation.Nullable
    ItemStack getStack(EntityPlayer player);
}
