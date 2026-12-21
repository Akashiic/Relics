package it.hurts.sskirillss.relics.relic_containers;

import baubles.api.BaublesApi;
import it.hurts.sskirillss.relics.api.relic_containers.SlottedRelicContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Relics worn in Baubles Expanded slots (replaces the upstream Curios container). Players only.
 */
public class BaublesRelicContainer extends SlottedRelicContainer<BaublesRelicStackReference> {
    public BaublesRelicContainer() {
        super(BaublesRelicStackReference.STREAM_CODEC);
    }

    @Override
    protected void visitSlots(EntityLivingBase entity, BiConsumer<BaublesRelicStackReference, ItemStack> consumer) {
        if (!(entity instanceof EntityPlayer player))
            return;

        var baubles = BaublesApi.getBaubles(player);

        if (baubles == null)
            return;

        for (var slot = 0; slot < baubles.getSizeInventory(); slot++)
            consumer.accept(new BaublesRelicStackReference(slot), baubles.getStackInSlot(slot));
    }

    @Override
    protected void visitStacks(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        if (!(entity instanceof EntityPlayer player))
            return;

        var baubles = BaublesApi.getBaubles(player);

        if (baubles == null)
            return;

        for (var slot = 0; slot < baubles.getSizeInventory(); slot++)
            consumer.accept(baubles.getStackInSlot(slot));
    }
}
