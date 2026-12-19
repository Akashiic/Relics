package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import net.minecraft.util.EntityDamageSourceIndirect;

/**
 * Modern {@code level.damageSources()} as 1.7.10 damage sources.
 */
public final class DamageSources {
    private DamageSources() {
    }

    public static DamageSource generic() {
        return DamageSource.generic;
    }

    public static DamageSource magic() {
        return DamageSource.magic;
    }

    public static DamageSource fall() {
        return DamageSource.fall;
    }

    public static DamageSource inFire() {
        return DamageSource.inFire;
    }

    public static DamageSource onFire() {
        return DamageSource.onFire;
    }

    public static DamageSource lava() {
        return DamageSource.lava;
    }

    public static DamageSource drown() {
        return DamageSource.drown;
    }

    public static DamageSource starve() {
        return DamageSource.starve;
    }

    public static DamageSource wither() {
        return DamageSource.wither;
    }

    public static DamageSource cactus() {
        return DamageSource.cactus;
    }

    public static DamageSource fellOutOfWorld() {
        return DamageSource.outOfWorld;
    }

    public static DamageSource inWall() {
        return DamageSource.inWall;
    }

    public static DamageSource freeze() {
        return new DamageSource("freeze").setDamageBypassesArmor();
    }

    public static DamageSource lightningBolt() {
        return new DamageSource("lightningBolt").setFireDamage();
    }

    public static DamageSource sonicBoom(Entity source) {
        return new EntityDamageSourceIndirect("sonic_boom", source, source).setDamageBypassesArmor().setMagicDamage();
    }

    public static DamageSource playerAttack(EntityPlayer player) {
        return DamageSource.causePlayerDamage(player);
    }

    public static DamageSource mobAttack(EntityLivingBase mob) {
        return DamageSource.causeMobDamage(mob);
    }

    /**
     * A melee hit from any living entity, as the right 1.7.10 source.
     */
    public static DamageSource attack(EntityLivingBase attacker) {
        return attacker instanceof EntityPlayer player ? playerAttack(player) : mobAttack(attacker);
    }

    public static DamageSource indirectMagic(Entity source, Entity causer) {
        return DamageSource.causeIndirectMagicDamage(source, causer);
    }

    /**
     * Upstream passes the projectile and its owner in either order; the living one is credited with the hit.
     */
    public static DamageSource thrown(Entity first, Entity second) {
        return DamageSource.causeThrownDamage(direct(first, second), causer(first, second));
    }

    public static DamageSource mobProjectile(Entity projectile, EntityLivingBase owner) {
        return DamageSource.causeThrownDamage(projectile, owner);
    }

    public static DamageSource explosion(Entity source, Entity causer) {
        return new EntityDamageSourceIndirect("explosion", source, causer).setExplosion();
    }

    private static Entity direct(Entity first, Entity second) {
        return first instanceof EntityLivingBase && second != null && !(second instanceof EntityLivingBase) ? second : first;
    }

    private static Entity causer(Entity first, Entity second) {
        return direct(first, second) == first ? second : first;
    }
}
