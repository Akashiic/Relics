package it.hurts.sskirillss.relics.init;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.client.particles.BasicColoredParticle;
import it.hurts.sskirillss.relics.client.particles.GhostlyFogParticle;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.particles.ParticleOptions;
import it.hurts.sskirillss.relics.particles.ParticleType;
import it.hurts.sskirillss.relics.particles.VanillaParticleOptions;

import java.util.ArrayList;
import java.util.List;

public class RelicsParticles {
    private static final List<ParticleType<?>> TYPES = new ArrayList<>();

    public static final ParticleType<VanillaParticleOptions> VANILLA = register("minecraft", ByteBufCodecs.STRING_UTF8.map(VanillaParticleOptions::new, VanillaParticleOptions::name));
    public static final ParticleType<BasicColoredParticle.Options> BASIC_COLORED = register("basic_colored", BasicColoredParticle.Options.STREAM_CODEC);
    public static final ParticleType<GhostlyFogParticle.Options> GHOSTLY_FOG = register("ghostly_fog", GhostlyFogParticle.Options.STREAM_CODEC);

    private static <T extends ParticleOptions> ParticleType<T> register(String id, StreamCodec<ByteBuf, T> codec) {
        var type = new ParticleType<>(id, codec);

        TYPES.add(type);

        return type;
    }

    /**
     * Network codec for any registered particle options: {@code [varint type][payload]}.
     */
    @SuppressWarnings({"unchecked", "rawtypes"})
    public static final StreamCodec<ByteBuf, ParticleOptions> OPTIONS_CODEC = StreamCodec.of(
            (buf, options) -> {
                ParticleType type = options.getType();

                ByteBufCodecs.VAR_INT.encode(buf, TYPES.indexOf(type));
                type.codec().encode(buf, options);
            },
            buf -> TYPES.get(ByteBufCodecs.VAR_INT.decode(buf)).codec().decode(buf));

    public static void register() {
        // Class initialisation registers the types above.
    }
}
