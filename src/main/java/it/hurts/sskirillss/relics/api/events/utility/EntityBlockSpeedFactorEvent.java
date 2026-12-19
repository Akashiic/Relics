package it.hurts.sskirillss.relics.api.events.utility;

import lombok.Getter;
import lombok.Setter;
import net.minecraft.block.Block;
import net.minecraft.entity.Entity;
import net.minecraftforge.event.entity.EntityEvent;

/**
 * Speed factor of the block an entity stands in/on (e.g. soul sand slowdown).
 */
@Getter
public class EntityBlockSpeedFactorEvent extends EntityEvent {
    private final Block block;
    private final int meta;

    @Setter
    private float speedFactor;

    public EntityBlockSpeedFactorEvent() {
        this(null, null, 0, 1F);
    }

    public EntityBlockSpeedFactorEvent(Entity entity, Block block, int meta, float speedFactor) {
        super(entity);

        this.block = block;
        this.meta = meta;
        this.speedFactor = speedFactor;
    }

    public net.minecraft.entity.Entity getEntity() {
        return entity;
    }
}
