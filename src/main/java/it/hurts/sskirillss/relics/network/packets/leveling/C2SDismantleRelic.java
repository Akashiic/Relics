package it.hurts.sskirillss.relics.network.packets.leveling;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.handlers.RankHandler;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import it.hurts.sskirillss.relics.network.IPayloadContext;

public record C2SDismantleRelic(int container, int slot, Item item, int count, int rank, int requestId) implements CustomPacketPayload {
    public static final Type<C2SDismantleRelic> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "dismantle_relic"));
    public static final StreamCodec<ByteBuf, C2SDismantleRelic> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, C2SDismantleRelic::container,
            ByteBufCodecs.VAR_INT, C2SDismantleRelic::slot,
            ByteBufCodecs.ITEM, C2SDismantleRelic::item,
            ByteBufCodecs.VAR_INT, C2SDismantleRelic::count,
            ByteBufCodecs.VAR_INT, C2SDismantleRelic::rank,
            ByteBufCodecs.VAR_INT, C2SDismantleRelic::requestId,
            C2SDismantleRelic::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = (EntityPlayerMP) ctx.player();
            var dismantled = RankHandler.dismantleRelic(player, container, slot, item, count, rank);

            NetworkHandler.sendToClient(new S2CDismantleResult(requestId, dismantled), player);
        });
    }
}
