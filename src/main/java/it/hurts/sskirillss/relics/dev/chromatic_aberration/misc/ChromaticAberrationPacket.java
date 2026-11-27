package it.hurts.sskirillss.relics.dev.chromatic_aberration.misc;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberration;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberrationManager;
import lombok.AllArgsConstructor;
import lombok.Data;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class ChromaticAberrationPacket implements CustomPacketPayload {
    private ChromaticAberration chromaticAberration;

    public static final CustomPacketPayload.Type<ChromaticAberrationPacket> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "chromatic_aberration"));

    public static final StreamCodec<ByteBuf, ChromaticAberrationPacket> STREAM_CODEC = StreamCodec.composite(
            ChromaticAberration.STREAM_CODEC, ChromaticAberrationPacket::getChromaticAberration,
            ChromaticAberrationPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> ChromaticAberrationManager.add(ctx.player().worldObj, this.getChromaticAberration()));
    }
}
