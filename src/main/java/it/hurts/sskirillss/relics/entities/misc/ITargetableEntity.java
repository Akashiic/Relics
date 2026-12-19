package it.hurts.sskirillss.relics.entities.misc;

import net.minecraft.entity.EntityLivingBase;

import javax.annotation.Nullable;

public interface ITargetableEntity {
    @Nullable
    EntityLivingBase getTarget();

    void setTarget(EntityLivingBase target);
}
