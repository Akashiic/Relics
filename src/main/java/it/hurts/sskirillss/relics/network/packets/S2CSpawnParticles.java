package it.hurts.sskirillss.relics.network.packets;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsParticles;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import it.hurts.sskirillss.relics.particles.ParticleOptions;
import it.hurts.sskirillss.relics.utils.mc.Particles;
import net.minecraft.util.ResourceLocation;

import java.util.Random;

/**
 * Server request to spawn {@code count} particles around a point (modern {@code ServerLevel#sendParticles}).
 * With {@code count == 0} a single particle is spawned using the offsets as velocity, like vanilla.
 */
public record S2CSpawnParticles(ParticleOptions options, double x, double y, double z, int count,
                                double offsetX, double offsetY, double offsetZ, double speed) implements CustomPacketPayload {
    public static final Type<S2CSpawnParticles> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "spawn_particles"));

    public static final StreamCodec<ByteBuf, S2CSpawnParticles> STREAM_CODEC = StreamCodec.composite(
            RelicsParticles.OPTIONS_CODEC, S2CSpawnParticles::options,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::x,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::y,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::z,
            ByteBufCodecs.VAR_INT, S2CSpawnParticles::count,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::offsetX,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::offsetY,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::offsetZ,
            ByteBufCodecs.DOUBLE, S2CSpawnParticles::speed,
            S2CSpawnParticles::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();

            if (player == null)
                return;

            var world = player.worldObj;

            if (count == 0) {
                Particles.add(world, options, x, y, z, offsetX * speed, offsetY * speed, offsetZ * speed);

                return;
            }

            Random random = world.rand;

            for (int i = 0; i < count; i++) {
                Particles.add(world, options,
                        x + random.nextGaussian() * offsetX, y + random.nextGaussian() * offsetY, z + random.nextGaussian() * offsetZ,
                        random.nextGaussian() * speed, random.nextGaussian() * speed, random.nextGaussian() * speed);
            }
        });
    }
}
