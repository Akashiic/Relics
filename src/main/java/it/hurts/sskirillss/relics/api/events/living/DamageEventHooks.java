package it.hurts.sskirillss.relics.api.events.living;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.entity.living.LivingHurtEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Fires the modern damage events: {@link LivingIncomingDamageEvent} from Forge's {@code LivingHurtEvent}, and
 * {@link LivingDamageEvent} from the damage mixins (which remember the amount the damage started from).
 */
public final class DamageEventHooks {
    private static final Map<EntityLivingBase, Float> ORIGINAL = new WeakHashMap<>();
    /**
     * Entities whose {@code Pre} fired and whose {@code Post} is due: the post hook runs at every return of the
     * damage method, including the early ones (invulnerable, cancelled) where no {@code Pre} came first.
     */
    private static final Map<EntityLivingBase, Boolean> PENDING = new WeakHashMap<>();

    private DamageEventHooks() {
    }

    /**
     * Called with the damage left for the health once the absorption took its share (possibly 0); returns it as the {@code Pre} listeners changed it.
     */
    public static float firePre(EntityLivingBase entity, DamageSource source, float damage) {
        var original = ORIGINAL.getOrDefault(entity, damage);
        var event = new LivingDamageEvent.Pre(entity, source, original, damage);

        MinecraftForge.EVENT_BUS.post(event);
        PENDING.put(entity, Boolean.TRUE);

        return Math.max(0F, event.getNewDamage());
    }

    public static void firePost(EntityLivingBase entity, DamageSource source, float damage) {
        if (PENDING.remove(entity) == null)
            return;

        var original = ORIGINAL.remove(entity);

        MinecraftForge.EVENT_BUS.post(new LivingDamageEvent.Post(entity, source, original == null ? damage : original, damage));
    }

    public static class Events {
        @SubscribeEvent(priority = EventPriority.HIGH)
        public void onHurt(LivingHurtEvent event) {
            var incoming = new LivingIncomingDamageEvent(event.entityLiving, event.source, event.ammount);

            if (MinecraftForge.EVENT_BUS.post(incoming)) {
                event.setCanceled(true);

                return;
            }

            event.ammount = incoming.getAmount();
        }

        @SubscribeEvent(priority = EventPriority.LOWEST, receiveCanceled = false)
        public void rememberOriginal(LivingHurtEvent event) {
            ORIGINAL.put(event.entityLiving, event.ammount);
        }
    }
}
