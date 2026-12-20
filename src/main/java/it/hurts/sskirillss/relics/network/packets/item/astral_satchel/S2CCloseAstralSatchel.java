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

/**
 * The server closed the satchel: an emergency exit plays the exit animation, a refused entry just resets.
 */
@Data
@AllArgsConstructor
public class S2CCloseAstralSatchel implements CustomPacketPayload {
    private final boolean emergency;

    public static final Type<S2CCloseAstralSatchel> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/close"));
    public static final StreamCodec<ByteBuf, S2CCloseAstralSatchel> STREAM_CODEC = ByteBufCodecs.BOOL.map(S2CCloseAstralSatchel::new, S2CCloseAstralSatchel::isEmergency);

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(emergency ? it.hurts.sskirillss.relics.client.astral.AstralSpace::beginExit : it.hurts.sskirillss.relics.client.astral.AstralSpace::reset);
    }
}
