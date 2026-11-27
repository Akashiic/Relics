package it.hurts.sskirillss.relics.dev.anchor;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

@Data
@AllArgsConstructor
public class EntityAnchor extends Anchor {
    private int id;

    @Override
    public Vec3 getPosition(World level) {
        var entity = level.getEntityByID(this.getId());

        if (entity == null)
            return Vec3.ZERO;

        return Vec3.position(entity);
    }

    @Override
    public AnchorType getType() {
        return AnchorType.ENTITY;
    }
}