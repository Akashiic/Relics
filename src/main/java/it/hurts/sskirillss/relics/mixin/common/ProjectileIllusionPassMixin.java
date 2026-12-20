package it.hurts.sskirillss.relics.mixin.common;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import it.hurts.sskirillss.relics.entities.GlitchyIllusionEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Upstream's illusion answers {@code canBeHitByProjectile} with false: arrows, throwables and fireballs fly through it.
 * 1.7.10 has no such hook, and the illusion must stay collidable to be hit in melee, so the vanilla projectiles skip it
 * where they look for an entity to hit.
 */
@Mixin({EntityArrow.class, EntityThrowable.class, EntityFireball.class})
public abstract class ProjectileIllusionPassMixin {
    @WrapOperation(method = "onUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/Entity;canBeCollidedWith()Z"), require = 0)
    private boolean relics$passThroughIllusions(Entity entity, Operation<Boolean> original) {
        return !(entity instanceof GlitchyIllusionEntity) && original.call(entity);
    }
}
