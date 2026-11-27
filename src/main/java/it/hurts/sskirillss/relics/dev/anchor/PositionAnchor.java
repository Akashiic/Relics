package it.hurts.sskirillss.relics.dev.anchor;

import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

@Data
@AllArgsConstructor
public class PositionAnchor extends Anchor {
    private Vec3 position;

    @Override
    public AnchorType getType() {
        return AnchorType.POSITION;
    }

    @Override
    public Vec3 getPosition(World level) {
        return this.getPosition();
    }
}
