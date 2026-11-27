package it.hurts.sskirillss.relics.client.particles;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsParticles;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.particles.ParticleOptions;
import it.hurts.sskirillss.relics.particles.ParticleType;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import lombok.Builder;
import lombok.Data;
import lombok.Getter;
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

import java.awt.Color;

/**
 * Colored additive spark (upstream {@code relics:basic_colored}).
 */
@SideOnly(Side.CLIENT)
public class BasicColoredParticle extends RelicsParticleFX {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Relics.MODID, "textures/particle/spark.png");

    private final Constructor constructor;

    private float oldQuadSize;
    private float currentQuadSize;

    public BasicColoredParticle(World world, double x, double y, double z, double velocityX, double velocityY, double velocityZ, Constructor constructor) {
        super(world, x, y, z, velocityX, velocityY, velocityZ);

        var color = constructor.getColor();

        setRBGColorF(color.getRed() / 255F, color.getGreen() / 255F, color.getBlue() / 255F);
        setAlphaF(color.getAlpha() / 255F);
        setSize(constructor.getDiameter(), constructor.getDiameter());

        this.constructor = constructor;
        this.particleMaxAge = constructor.getLifetime();
        this.noClip = !constructor.isPhysical();
        this.throughWalls = constructor.isVisibleThroughWalls();
        this.quadSize = constructor.getDiameter();
        this.oldQuadSize = quadSize;
        this.currentQuadSize = quadSize;
        this.particleGravity = 0F;
    }

    @Override
    protected ResourceLocation getTexture() {
        return TEXTURE;
    }

    @Override
    protected float getQuadSize(float partialTicks) {
        return Mth.lerp(partialTicks, oldQuadSize, currentQuadSize);
    }

    @Override
    public void onUpdate() {
        this.oldQuadSize = currentQuadSize;
        this.currentQuadSize *= constructor.getScaleModifier();

        this.prevPosX = posX;
        this.prevPosY = posY;
        this.prevPosZ = posZ;

        this.prevRoll = roll;
        this.roll += constructor.getRoll();

        this.moveEntity(motionX, motionY, motionZ);

        if (this.particleAge++ >= this.particleMaxAge)
            this.setDead();
    }

    @Data
    @Builder
    public static class Constructor {
        private Color color;

        @Builder.Default
        private float diameter = 1F;

        @Builder.Default
        private float roll = 0F;

        @Builder.Default
        private boolean physical = true;

        @Builder.Default
        private boolean visibleThroughWalls = false;

        @Builder.Default
        private int lifetime = 20;

        @Builder.Default
        private float scaleModifier = 1F;

        public static class ConstructorBuilder {
            private Color color = new Color(0xFFFFFFFF, true);

            public ConstructorBuilder color(int color) {
                this.color = new Color(color, true);

                return this;
            }

            public ConstructorBuilder color(Color color) {
                return this.color(color.getRGB());
            }

            public ConstructorBuilder color(float r, float g, float b, float a) {
                return this.color(new Color(r, g, b, a).getRGB());
            }

            public ConstructorBuilder color(float r, float g, float b) {
                return this.color(r, g, b, 1F);
            }

            public ConstructorBuilder color(int r, int g, int b, int a) {
                return this.color(r / 255F, g / 255F, b / 255F, a / 255F);
            }

            public ConstructorBuilder color(int r, int g, int b) {
                return this.color(r, g, b, 0xFF);
            }
        }
    }

    /**
     * Common-side parameters (safe on dedicated servers: does not touch the client particle class).
     */
    public static class Options implements ParticleOptions {
        @Getter
        private final Constructor data;

        private Options(int color, float diameter, int lifetime, float roll, float scaleModifier, boolean visibleThroughWalls) {
            this.data = Constructor.builder()
                    .color(color)
                    .diameter(diameter)
                    .lifetime(lifetime)
                    .roll(roll)
                    .scaleModifier(scaleModifier)
                    .visibleThroughWalls(visibleThroughWalls)
                    .build();
        }

        public Options(Constructor data) {
            this.data = data;
        }

        @Override
        public ParticleType<Options> getType() {
            return RelicsParticles.BASIC_COLORED;
        }

        public static final StreamCodec<ByteBuf, Options> STREAM_CODEC = StreamCodec.composite(
                ByteBufCodecs.INT, options -> options.getData().getColor().getRGB(),
                ByteBufCodecs.FLOAT, options -> options.getData().getDiameter(),
                ByteBufCodecs.INT, options -> options.getData().getLifetime(),
                ByteBufCodecs.FLOAT, options -> options.getData().getRoll(),
                ByteBufCodecs.FLOAT, options -> options.getData().getScaleModifier(),
                ByteBufCodecs.BOOL, options -> options.getData().isVisibleThroughWalls(),
                Options::new
        );
    }
}
