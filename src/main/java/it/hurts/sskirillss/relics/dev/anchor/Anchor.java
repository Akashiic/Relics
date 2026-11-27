package it.hurts.sskirillss.relics.dev.anchor;

import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;

public abstract class Anchor {
    public abstract AnchorType getType();

    public abstract Vec3 getPosition(World level);

    public enum AnchorType {
        ENTITY,
        POSITION
    }
}