package it.hurts.sskirillss.relics.octolib.client.particle;

/**
 * OctoLib {@code ExtendedUIParticle}: the UI particle with color gradients, roll and gravity (all of which the
 * base {@link UIParticle} already supports here).
 */
public class ExtendedUIParticle extends UIParticle {
    public ExtendedUIParticle(Texture2D texture, float maxSpeed, int maxLifetime, float x, float y, Layer layer, float zOffset) {
        super(texture, maxSpeed, maxLifetime, x, y, layer, zOffset);
    }
}
