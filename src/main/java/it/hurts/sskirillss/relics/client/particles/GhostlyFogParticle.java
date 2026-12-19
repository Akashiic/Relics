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
import net.minecraft.util.ResourceLocation;
import net.minecraft.world.World;

/**
 * Slow, growing translucent fog puff of the Ghostly Mantle (upstream {@code relics:ghostly_fog}).
 */
@SideOnly(Side.CLIENT)
public class GhostlyFogParticle extends RelicsParticleFX {
    public static final int PARTICLE_MIN_LIFETIME = 55;
    public static final int PARTICLE_RANDOM_LIFETIME_BOUND = 35;

    private static final ResourceLocation[] TEXTURES = {
            new ResourceLocation(Relics.MODID, "textures/particle/fog_1.png"),
            new ResourceLocation(Relics.MODID, "textures/particle/fog_2.png"),
            new ResourceLocation(Relics.MODID, "textures/particle/fog_3.png"),
            new ResourceLocation(Relics.MODID, "textures/particle/fog_4.png")
    };

    private final ResourceLocation texture;
    private final float initialSize;
    private final float targetSize;
    private final float spin;

    public GhostlyFogParticle(World level, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, int lifetimeLimit) {
        super(level, x, y, z, xSpeed, ySpeed, zSpeed);

        this.texture = TEXTURES[this.rand.nextInt(TEXTURES.length)];
        this.particleMaxAge = Math.min(Math.max(1, lifetimeLimit), PARTICLE_MIN_LIFETIME + this.rand.nextInt(PARTICLE_RANDOM_LIFETIME_BOUND));
        this.initialSize = 0.55F + this.rand.nextFloat() * 0.35F;
        this.targetSize = this.initialSize * (1.8F + this.rand.nextFloat() * 0.8F);
        this.quadSize = this.initialSize;
        this.roll = this.rand.nextFloat() * Mth.TWO_PI;
        this.prevRoll = roll;
        this.spin = (this.rand.nextFloat() - 0.5F) * 0.012F;
        this.particleGravity = 0F;
        this.particleAlpha = 0F;
        this.additive = false;
        this.fullBright = false;
        this.noClip = false;
    }

    @Override
    protected ResourceLocation getTexture() {
        return texture;
    }

    @Override
    public void onUpdate() {
        this.prevPosX = posX;
        this.prevPosY = posY;
        this.prevPosZ = posZ;
        this.prevRoll = roll;
        this.roll += spin;

        if (this.particleAge++ >= this.particleMaxAge) {
            this.setDead();

            return;
        }

        // Modern particle physics: gravity -0.002 (slow rise), friction 0.93.
        this.motionY += 0.002D;
        this.moveEntity(motionX, motionY, motionZ);
        this.motionX *= 0.93D;
        this.motionY *= 0.93D;
        this.motionZ *= 0.93D;

        var progress = this.particleAge / (float) this.particleMaxAge;
        var fadeIn = Mth.clamp(progress / 0.18F, 0F, 1F);
        var fadeOut = Mth.clamp((1F - progress) / 0.18F, 0F, 1F);

        this.particleAlpha = 0.15F * fadeIn * fadeOut;
        this.quadSize = Mth.lerp(Mth.clamp(progress, 0F, 1F), this.initialSize, this.targetSize);
    }

    public record Options(int lifetimeLimit) implements ParticleOptions {
        public static final StreamCodec<ByteBuf, Options> STREAM_CODEC = ByteBufCodecs.VAR_INT.map(Options::new, Options::lifetimeLimit);

        @Override
        public ParticleType<Options> getType() {
            return RelicsParticles.GHOSTLY_FOG;
        }
    }
}
