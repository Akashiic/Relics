package it.hurts.sskirillss.relics.network.packets.sync;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.entities.misc.ITargetableEntity;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class S2CSyncEntityTargetPacket implements CustomPacketPayload {
    private final int sourceId;
    private final int targetId;

    public static final CustomPacketPayload.Type<S2CSyncEntityTargetPacket> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "entity_target"));

    public static final StreamCodec<ByteBuf, S2CSyncEntityTargetPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CSyncEntityTargetPacket::getSourceId,
            ByteBufCodecs.INT, S2CSyncEntityTargetPacket::getTargetId,
            S2CSyncEntityTargetPacket::new
    );

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var level = ctx.player().worldObj;

            if (level.getEntityByID(this.sourceId) instanceof ITargetableEntity source && level.getEntityByID(this.targetId) instanceof EntityLivingBase target)
                source.setTarget(target);
        });
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}