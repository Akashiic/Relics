package it.hurts.sskirillss.relics.network.packets;

import it.hurts.sskirillss.relics.Relics;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.particles.ParticleOptions;
import it.hurts.sskirillss.relics.init.RelicsParticles;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import org.joml.Vector3f;

@Data
@AllArgsConstructor
public class S2CSpawnParticle implements CustomPacketPayload {
    private final ParticleOptions particle;
    private final Vector3f pos;
    private final Vector3f motion;

    public static final Type<S2CSpawnParticle> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "spawn_particle"));

    public static final StreamCodec<ByteBuf, S2CSpawnParticle> STREAM_CODEC = StreamCodec.composite(
            RelicsParticles.OPTIONS_CODEC, S2CSpawnParticle::getParticle,
            ByteBufCodecs.VECTOR3F, S2CSpawnParticle::getPos,
            ByteBufCodecs.VECTOR3F, S2CSpawnParticle::getMotion,
            S2CSpawnParticle::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> Particles.add(ctx.player().worldObj, this.getParticle(), this.getPos().x(), this.getPos().y(), this.getPos().z(), this.getMotion().x(), this.getMotion().y(), this.getMotion().z()));
    }
}