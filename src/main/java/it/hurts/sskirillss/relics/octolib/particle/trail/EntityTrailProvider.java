package it.hurts.sskirillss.relics.octolib.particle.trail;

import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;

/**
 * Describes the trail an entity leaves behind (OctoLib's call shape): where its head is, how often a point is
 * recorded, how long it gets, and its colors (ARGB, from the head to the tail) and width.
 */
public abstract class EntityTrailProvider<T extends Entity> {
    protected final T entity;

    protected EntityTrailProvider(T entity) {
        this.entity = entity;
    }

    public T getEntity() {
        return entity;
    }

    /**
     * World position of the trail's head at this frame.
     */
    public abstract Vec3 getTrailPosition(float partialTicks);

    /**
     * Ticks between two recorded points.
     */
    public abstract int getTrailUpdateFrequency();

    /**
     * While false, the trail stops following the entity and shrinks away.
     */
    public abstract boolean isTrailAlive();

    /**
     * While false, no new point is recorded (the trail keeps its shape).
     */
    public abstract boolean isTrailGrowing();

    public abstract int getTrailMaxLength();

    public abstract int getTrailFadeInColor();

    public abstract int getTrailFadeOutColor();

    /**
     * Half width of the trail at its head, in blocks.
     */
    public abstract double getTrailScale();
}
