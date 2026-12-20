package it.hurts.sskirillss.relics.relic_containers;

import baubles.api.BaublesApi;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.api.relic_containers.RelicStackReference;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Upstream's {@code CuriosRelicStackReference}: a Baubles Expanded slot index.
 */
public record BaublesRelicStackReference(int slot) implements RelicStackReference {
    public static final StreamCodec<ByteBuf, BaublesRelicStackReference> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(BaublesRelicStackReference::new, BaublesRelicStackReference::slot);

    @Override
    public BaublesRelicContainer getContainer() {
        return RelicsRelicContainers.BAUBLES.get();
    }

    @Nullable
    @Override
    public ItemStack getStack(EntityPlayer player) {
        var baubles = BaublesApi.getBaubles(player);

        return baubles != null && this.slot >= 0 && this.slot < baubles.getSizeInventory() ? baubles.getStackInSlot(this.slot) : null;
    }
}
