package it.hurts.sskirillss.relics.api.events.living;

import cpw.mods.fml.common.eventhandler.Cancelable;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingEvent;

/**
 * Modern {@code LivingIncomingDamageEvent}: damage about to be taken, before armor and effects. Fired from Forge's
 * {@code LivingHurtEvent}; the amount and the cancellation go back to it.
 */
@Cancelable
public class LivingIncomingDamageEvent extends LivingEvent {
    private final DamageSource source;
    private final float originalAmount;
    private float amount;

    public LivingIncomingDamageEvent() {
        this(null, null, 0F);
    }

    public LivingIncomingDamageEvent(EntityLivingBase entity, DamageSource source, float amount) {
        super(entity);

        this.source = source;
        this.originalAmount = amount;
        this.amount = amount;
    }

    public EntityLivingBase getEntity() {
        return entityLiving;
    }

    public DamageSource getSource() {
        return source;
    }

    public float getOriginalAmount() {
        return originalAmount;
    }

    public float getAmount() {
        return amount;
    }

    public void setAmount(float amount) {
        this.amount = amount;
    }
}
