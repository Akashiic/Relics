package it.hurts.sskirillss.relics.network.packets;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import org.joml.Vector3f;

@Data
@AllArgsConstructor
public class S2CSetEntityMotion implements CustomPacketPayload {
    private final int id;
    private final Vector3f motion;

    public static final CustomPacketPayload.Type<S2CSetEntityMotion> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "entity_motion"));

    public static final StreamCodec<ByteBuf, S2CSetEntityMotion> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CSetEntityMotion::getId,
            ByteBufCodecs.VECTOR3F, S2CSetEntityMotion::getMotion,
            S2CSetEntityMotion::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var entity = ctx.player().worldObj.getEntityByID(this.getId());

            if (entity != null)
                Vec3.setDeltaMovement(entity, new Vec3(this.getMotion()));
        });
    }
}