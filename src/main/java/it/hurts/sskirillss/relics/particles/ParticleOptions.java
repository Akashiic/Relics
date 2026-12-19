package it.hurts.sskirillss.relics.particles;

/**
 * Particle parameters (modern {@code ParticleOptions}). Safe to create on either side; only the client
 * turns them into actual particles.
 */
public interface ParticleOptions {
    ParticleType<?> getType();
}
