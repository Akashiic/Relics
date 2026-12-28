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

public record InventoryRelicStackReference(int slot) implements RelicStackReference {
    public static final StreamCodec<ByteBuf, InventoryRelicStackReference> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(InventoryRelicStackReference::new, InventoryRelicStackReference::slot);

    @Override
    public InventoryRelicContainer getContainer() {
        return RelicsRelicContainers.INVENTORY.get();
    }

    @Nullable
    @Override
    public ItemStack getStack(EntityPlayer player) {
        if (this.slot == OffHand.SLOT)
            return OffHand.getStack(player);

        return this.slot >= 0 && this.slot < player.inventory.getSizeInventory() ? player.inventory.getStackInSlot(this.slot) : null;
    }
}
