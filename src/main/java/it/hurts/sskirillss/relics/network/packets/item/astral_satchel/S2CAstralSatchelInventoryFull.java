package it.hurts.sskirillss.relics.network.packets.item.astral_satchel;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.util.ResourceLocation;

import java.util.UUID;

@Data
@AllArgsConstructor
public class S2CAstralSatchelInventoryFull implements CustomPacketPayload {
    private final UUID id;

    public static final Type<S2CAstralSatchelInventoryFull> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/inventory_full"));
    public static final StreamCodec<ByteBuf, S2CAstralSatchelInventoryFull> STREAM_CODEC = ByteBufCodecs.UUID.map(S2CAstralSatchelInventoryFull::new, S2CAstralSatchelInventoryFull::getId);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> it.hurts.sskirillss.relics.client.astral.AstralTooltip.inventoryFull(id));
    }
}
