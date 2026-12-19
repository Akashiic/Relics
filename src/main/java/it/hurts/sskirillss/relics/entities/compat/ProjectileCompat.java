package it.hurts.sskirillss.relics.entities.compat;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.IProjectile;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.projectile.EntityArrow;
import net.minecraft.entity.projectile.EntityFireball;
import net.minecraft.entity.projectile.EntityThrowable;

/**
 * Modern {@code Projectile} over 1.7.10's projectile kinds, which share no class: arrows, throwables, fireballs, and
 * mods' {@link IProjectile}s. Fireballs fly on their acceleration, so it is turned with their motion.
 */
public final class ProjectileCompat {
    private ProjectileCompat() {
    }

    public static boolean isProjectile(Entity entity) {
        return entity instanceof EntityArrow || entity instanceof EntityThrowable || entity instanceof EntityFireball
                || entity instanceof IProjectile || entity instanceof ModernThrowableProjectile;
    }

    public static Entity getOwner(Entity projectile) {
        if (projectile instanceof ModernThrowableProjectile modern)
            return modern.getOwner();

        if (projectile instanceof EntityArrow arrow)
            return arrow.shootingEntity;

        if (projectile instanceof EntityThrowable throwable)
            return throwable.getThrower();

        if (projectile instanceof EntityFireball fireball)
            return fireball.shootingEntity;

        return null;
    }

    public static void setOwner(Entity projectile, EntityLivingBase owner) {
        if (projectile instanceof ModernThrowableProjectile modern) {
            modern.setOwner(owner);
        } else if (projectile instanceof EntityArrow arrow) {
            arrow.shootingEntity = owner;

            if (owner instanceof EntityPlayer)
                arrow.canBePickedUp = 1;
        } else if (projectile instanceof EntityThrowable throwable) {
            throwable.thrower = owner;
            throwable.throwerName = owner instanceof EntityPlayer player ? player.getCommandSenderName() : null;
        } else if (projectile instanceof EntityFireball fireball) {
            fireball.shootingEntity = owner;
        }
    }

    /**
     * Sets the flight: motion, and for fireballs the acceleration that drives them (a tenth of the speed, as a
     * ghast's).
     */
    public static void setMotion(Entity projectile, double x, double y, double z) {
        projectile.motionX = x;
        projectile.motionY = y;
        projectile.motionZ = z;

        if (projectile instanceof EntityFireball fireball) {
            fireball.accelerationX = x * 0.1D;
            fireball.accelerationY = y * 0.1D;
            fireball.accelerationZ = z * 0.1D;
        }

        projectile.velocityChanged = true;
    }

    public static void setMotion(Entity projectile, it.hurts.sskirillss.relics.utils.mc.Vec3 motion) {
        setMotion(projectile, motion.x, motion.y, motion.z);
    }

    /**
     * Modern {@code deflect(ProjectileDeflection.REVERSE, ...)}: sends it back the way it came.
     */
    public static void reverse(Entity projectile, EntityLivingBase newOwner) {
        setMotion(projectile, -projectile.motionX, -projectile.motionY, -projectile.motionZ);

        projectile.rotationYaw += 180F;
        projectile.prevRotationYaw += 180F;

        if (newOwner != null)
            setOwner(projectile, newOwner);
    }
}
