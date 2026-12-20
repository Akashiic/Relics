package it.hurts.sskirillss.relics.network.packets.leveling;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

public record S2CSyncRankPoints(Map<ResourceLocation, Long> points) implements CustomPacketPayload {
    public static final Type<S2CSyncRankPoints> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "sync_rank_points"));
    public static final StreamCodec<ByteBuf, S2CSyncRankPoints> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8.map(ResourceLocation::new, ResourceLocation::toString), ByteBufCodecs.LONG), S2CSyncRankPoints::points,
            S2CSyncRankPoints::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> RelicsAttachments.PLAYER_RANK_POINTS.set(ctx.player(), points));
    }
}
