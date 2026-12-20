package it.hurts.sskirillss.relics.api.relic_containers;

import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import it.hurts.sskirillss.relics.init.RelicsRegistries;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;

public interface RelicStackReference {
    StreamCodec<ByteBuf, RelicStackReference> STREAM_CODEC = ByteBufCodecs.STRING_UTF8.map(ResourceLocation::new, ResourceLocation::toString).dispatch(
            reference -> RelicsRegistries.RELIC_CONTAINER_REGISTRY.getKey(reference.getContainer()),
            id -> {
                if (RelicsRegistries.RELIC_CONTAINER_REGISTRY.get(id) instanceof SlottedRelicContainer<?> container)
                    return container.referenceCodec;

                throw new DecoderException("Unknown slotted relic container: " + id);
            }
    );

    @Nullable
    ItemStack getStack(EntityPlayer player);

    @Nullable
    default SlottedRelicContainer<?> getContainer() {
        return null;
    }
}
