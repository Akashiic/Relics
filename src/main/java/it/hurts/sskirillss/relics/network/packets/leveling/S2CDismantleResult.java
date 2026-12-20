package it.hurts.sskirillss.relics.network.packets.leveling;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.screen.description.relic.RelicDescriptionScreen;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;

public record S2CDismantleResult(int requestId, boolean dismantled) implements CustomPacketPayload {
    public static final Type<S2CDismantleResult> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "dismantle_result"));
    public static final StreamCodec<ByteBuf, S2CDismantleResult> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, S2CDismantleResult::requestId,
            ByteBufCodecs.BOOL, S2CDismantleResult::dismantled,
            S2CDismantleResult::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (Minecraft.getMinecraft().currentScreen instanceof RelicDescriptionScreen screen)
                screen.getDismantleEffect().confirm(requestId, dismantled);
        });
    }
}
