package it.hurts.sskirillss.relics.api.events.living;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * Modern {@code LivingDamageEvent}: {@link Pre} when armor, effects and absorption have reduced the damage and it is
 * about to come off the health (the new damage can be changed), {@link Post} once it has. Fired by
 * {@code EntityLivingBaseDamageMixin} and {@code EntityPlayerDamageMixin}.
 */
public abstract class LivingDamageEvent extends LivingEvent {
    protected final DamageSource source;
    protected final float originalDamage;
    protected float newDamage;

    protected LivingDamageEvent(EntityLivingBase entity, DamageSource source, float originalDamage, float newDamage) {
        super(entity);

        this.source = source;
        this.originalDamage = originalDamage;
        this.newDamage = newDamage;
    }

    public EntityLivingBase getEntity() {
        return entityLiving;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getOriginalDamage() {
        return originalDamage;
    }

    public float getNewDamage() {
        return newDamage;
    }

    public static class Pre extends LivingDamageEvent {
        public Pre() {
            this(null, null, 0F, 0F);
        }

        public Pre(EntityLivingBase entity, DamageSource source, float originalDamage, float newDamage) {
            super(entity, source, originalDamage, newDamage);
        }

        public void setNewDamage(float newDamage) {
            this.newDamage = newDamage;
        }
    }

    public static class Post extends LivingDamageEvent {
        public Post() {
            this(null, null, 0F, 0F);
        }

        public Post(EntityLivingBase entity, DamageSource source, float originalDamage, float newDamage) {
            super(entity, source, originalDamage, newDamage);
        }
    }
}
