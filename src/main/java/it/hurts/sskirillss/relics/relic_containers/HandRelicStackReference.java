package it.hurts.sskirillss.relics.relic_containers;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.api.relic_containers.RelicStackReference;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

public record HandRelicStackReference(int slot) implements RelicStackReference {
    public static final StreamCodec<ByteBuf, HandRelicStackReference> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(HandRelicStackReference::new, HandRelicStackReference::slot);

    @Override
    public HandRelicContainer getContainer() {
        return RelicsRelicContainers.HANDS.get();
    }

    @Nullable
    @Override
    public ItemStack getStack(EntityPlayer player) {
        if (slot == OffHand.SLOT)
            return OffHand.getStack(player);

        return slot == player.inventory.currentItem ? player.getHeldItem() : null;
    }
}
