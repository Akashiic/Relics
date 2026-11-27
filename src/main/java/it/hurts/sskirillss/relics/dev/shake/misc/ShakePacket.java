package it.hurts.sskirillss.relics.dev.shake.misc;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.dev.shake.Shake;
import it.hurts.sskirillss.relics.dev.shake.ShakeManager;
import lombok.AllArgsConstructor;
import lombok.Data;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class ShakePacket implements CustomPacketPayload {
    private Shake shake;

    public static final CustomPacketPayload.Type<ShakePacket> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "shake"));

    public static final StreamCodec<ByteBuf, ShakePacket> STREAM_CODEC = StreamCodec.composite(
            Shake.STREAM_CODEC, ShakePacket::getShake,
            ShakePacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> ShakeManager.add(ctx.player().worldObj, this.getShake()));
    }
}