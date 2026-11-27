package it.hurts.sskirillss.relics.particles;

import it.hurts.sskirillss.relics.init.RelicsParticles;

/**
 * A vanilla particle identified by its 1.7.10 name ({@code "cloud"}, {@code "reddust"}, ...).
 */
public record VanillaParticleOptions(String name) implements ParticleOptions {
    public static final VanillaParticleOptions CLOUD = new VanillaParticleOptions("cloud");
    public static final VanillaParticleOptions SMOKE = new VanillaParticleOptions("smoke");
    public static final VanillaParticleOptions LARGE_SMOKE = new VanillaParticleOptions("largesmoke");
    public static final VanillaParticleOptions FLAME = new VanillaParticleOptions("flame");
    public static final VanillaParticleOptions PORTAL = new VanillaParticleOptions("portal");
    public static final VanillaParticleOptions CRIT = new VanillaParticleOptions("crit");
    public static final VanillaParticleOptions ENCHANTED_HIT = new VanillaParticleOptions("magicCrit");
    public static final VanillaParticleOptions HEART = new VanillaParticleOptions("heart");
    public static final VanillaParticleOptions EXPLOSION = new VanillaParticleOptions("largeexplode");
    public static final VanillaParticleOptions SPLASH = new VanillaParticleOptions("splash");
    public static final VanillaParticleOptions BUBBLE = new VanillaParticleOptions("bubble");

    @Override
    public ParticleType<?> getType() {
        return RelicsParticles.VANILLA;
    }
}
