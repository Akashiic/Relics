package it.hurts.sskirillss.relics.network.packets.item.springy_boot;

import it.hurts.sskirillss.relics.utils.mc.Particles;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.utils.MathUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.particles.VanillaParticleOptions;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import org.joml.Vector3f;

@Data
@AllArgsConstructor
public class S2CBounceFromSurface implements CustomPacketPayload {
    private final int id;
    private final Vector3f motion;

    public static final Type<S2CBounceFromSurface> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "springy_boot/bounce_from_surface"));

    public static final StreamCodec<ByteBuf, S2CBounceFromSurface> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CBounceFromSurface::getId,
            ByteBufCodecs.VECTOR3F, S2CBounceFromSurface::getMotion,
            S2CBounceFromSurface::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var level = player.worldObj;
            var random = level.rand;
            var entity = level.getEntityByID(this.getId());

            if (entity == null)
                return;

            var motion = new Vec3(this.getMotion());
            var speed = Math.abs(motion.y());

            Vec3.setDeltaMovement(entity, motion);

            for (float i = 0; i < speed * 5F; i += 0.1F) {
                var angle = random.nextFloat() * Math.PI * 2;
                var radius = Math.sqrt(random.nextFloat()) * speed * 0.15F;

                var dx = Math.cos(angle) * radius;
                var dz = Math.sin(angle) * radius;

                Particles.add(level, VanillaParticleOptions.CLOUD, entity.posX, entity.boundingBox.minY, entity.posZ, dx, random.nextFloat() * 0.15F, dz);
            }

            for (int i = 0; i < 50 * speed; i += 1) {
                var particleMotion = motion.normalize().scale(random.nextFloat());

                Particles.add(level, VanillaParticleOptions.CLOUD, entity.posX + MathUtils.randomFloat(random) * 0.5F, entity.boundingBox.minY, entity.posZ + MathUtils.randomFloat(random) * 0.5F, particleMotion.x(), particleMotion.y(), particleMotion.z());
            }
        });
    }
}