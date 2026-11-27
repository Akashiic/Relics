package it.hurts.sskirillss.relics.particles;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import net.minecraft.world.World;

import javax.annotation.Nullable;

/**
 * Particle type with a network codec and a client factory (installed by the client proxy).
 */
public final class ParticleType<T extends ParticleOptions> {
    private final String id;
    private final StreamCodec<ByteBuf, T> codec;
    @Nullable
    private Factory<T> factory;

    public ParticleType(String id, StreamCodec<ByteBuf, T> codec) {
        this.id = id;
        this.codec = codec;
    }

    public String getId() {
        return id;
    }

    public StreamCodec<ByteBuf, T> codec() {
        return codec;
    }

    public void setFactory(Factory<T> factory) {
        this.factory = factory;
    }

    @Nullable
    public Factory<T> getFactory() {
        return factory;
    }

    /**
     * Client-side particle creation. Implementations return an {@code EntityFX} (typed as Object so this
     * class stays loadable on dedicated servers).
     */
    @FunctionalInterface
    public interface Factory<T extends ParticleOptions> {
        @Nullable
        Object create(T options, World world, double x, double y, double z, double vx, double vy, double vz);
    }
}
