package it.hurts.sskirillss.relics.entities.compat;

import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;

public class EntityHitResult extends HitResult {
    private final Entity entity;

    public EntityHitResult(Entity entity, Vec3 location) {
        super(location);

        this.entity = entity;
    }

    public EntityHitResult(Entity entity) {
        this(entity, Vec3.position(entity));
    }

    public Entity getEntity() {
        return entity;
    }

    @Override
    public Type getType() {
        return Type.ENTITY;
    }
}
