package it.hurts.sskirillss.relics.entities.compat;

import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.util.MovingObjectPosition;

/**
 * Modern {@code HitResult} built from a 1.7.10 {@link MovingObjectPosition}.
 */
public abstract class HitResult {
    protected final Vec3 location;

    protected HitResult(Vec3 location) {
        this.location = location;
    }

    public Vec3 getLocation() {
        return location;
    }

    public abstract Type getType();

    public static HitResult of(MovingObjectPosition hit) {
        if (hit == null)
            return new BlockHitResult(Vec3.ZERO, null, 0, 0, 0, true);

        var location = hit.hitVec != null ? Vec3.of(hit.hitVec) : Vec3.ZERO;

        if (hit.typeOfHit == MovingObjectPosition.MovingObjectType.ENTITY && hit.entityHit != null)
            return new EntityHitResult(hit.entityHit, location);

        return new BlockHitResult(location, it.hurts.sskirillss.relics.utils.mc.Direction.fromSide(hit.sideHit), hit.blockX, hit.blockY, hit.blockZ,
                hit.typeOfHit != MovingObjectPosition.MovingObjectType.BLOCK);
    }

    public enum Type {
        MISS,
        BLOCK,
        ENTITY
    }
}
