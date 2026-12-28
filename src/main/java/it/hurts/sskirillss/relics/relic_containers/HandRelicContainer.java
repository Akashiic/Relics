package it.hurts.sskirillss.relics.relic_containers;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.api.relic_containers.SlottedRelicContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import java.util.function.BiConsumer;
import java.util.function.Consumer;

/**
 * Relics held in either hand. The off hand is Et Futurum Chrono's, see {@link OffHand}.
 */
public class HandRelicContainer extends SlottedRelicContainer<HandRelicStackReference> {
    public HandRelicContainer() {
        super(HandRelicStackReference.STREAM_CODEC);
    }

    @Override
    protected void visitSlots(EntityLivingBase entity, BiConsumer<HandRelicStackReference, ItemStack> consumer) {
        if (!(entity instanceof EntityPlayer player)) {
            consumer.accept(new HandRelicStackReference(0), entity.getHeldItem());

            return;
        }

        consumer.accept(new HandRelicStackReference(OffHand.getActingSlot(player)), player.getHeldItem());

        var other = OffHand.getIdleStack(player);

        if (other != null)
            consumer.accept(new HandRelicStackReference(OffHand.SLOT), other);
    }

    @Override
    protected void visitStacks(EntityLivingBase entity, Consumer<ItemStack> consumer) {
        consumer.accept(entity.getHeldItem());

        if (entity instanceof EntityPlayer player)
            consumer.accept(OffHand.getIdleStack(player));
    }
}
