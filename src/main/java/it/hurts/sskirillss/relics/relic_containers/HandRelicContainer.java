package it.hurts.sskirillss.relics.relic_containers;

import it.hurts.sskirillss.relics.api.relic_containers.SlottedRelicContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Relics held in hand. 1.7.10 has no off hand: only the main hand is visited (upstream also visits the off hand).
 */
public class HandRelicContainer extends SlottedRelicContainer<HandRelicStackReference> {
    public HandRelicContainer() {
        super(HandRelicStackReference.STREAM_CODEC);
    }

    @Override
    protected void visitSlots(EntityLivingBase entity, BiConsumer<HandRelicStackReference, ItemStack> consumer) {
        consumer.accept(new HandRelicStackReference(entity instanceof EntityPlayer player ? player.inventory.currentItem : 0), entity.getHeldItem());
    }

    @Override
    protected void visitStacks(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        consumer.accept(entity.getHeldItem());
    }
}
