package it.hurts.sskirillss.relics.relic_containers;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.api.relic_containers.SlottedRelicContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

public class InventoryRelicContainer extends SlottedRelicContainer<InventoryRelicStackReference> {
    public InventoryRelicContainer() {
        super(InventoryRelicStackReference.STREAM_CODEC);
    }

    @Override
    protected void visitSlots(EntityLivingBase entity, BiConsumer<InventoryRelicStackReference, ItemStack> consumer) {
        if (!(entity instanceof EntityPlayer player))
            return;

        var inventory = player.inventory;

        for (var slot = 0; slot < inventory.getSizeInventory(); slot++)
            consumer.accept(new InventoryRelicStackReference(slot), inventory.getStackInSlot(slot));

        var offHand = OffHand.getIdleStack(player);

        if (offHand != null)
            consumer.accept(new InventoryRelicStackReference(OffHand.SLOT), offHand);
    }

    @Override
    protected void visitStacks(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        if (!(entity instanceof EntityPlayer player))
            return;

        var inventory = player.inventory;

        for (var slot = 0; slot < inventory.getSizeInventory(); slot++)
            consumer.accept(inventory.getStackInSlot(slot));

        consumer.accept(OffHand.getIdleStack(player));
    }
}
