package it.hurts.sskirillss.relics.utils;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.living.LivingEvent;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Modern {@code Entity#getKnownMovement}: how far a living entity really moved during its last tick. On a 1.7.10
 * server a player's motion fields stay near zero (the client moves the player), so the position change is used.
 */
public final class KnownMovement {
    private static final Map<Entity, Vec3> MOVEMENT = new WeakHashMap<>();
    private static final Map<Entity, Vec3> LAST_POSITION = new WeakHashMap<>();

    private KnownMovement() {
    }

    public static Vec3 of(Entity entity) {
        if (!(entity instanceof EntityPlayerMP))
            return Vec3.deltaMovement(entity);

        var movement = MOVEMENT.get(entity);

        return movement == null ? Vec3.ZERO : movement;
    }

    public static class Events {
        @SubscribeEvent(priority = EventPriority.HIGHEST)
        public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
            EntityLivingBase entity = event.entityLiving;

            if (!(entity instanceof EntityPlayerMP))
                return;

            var position = Vec3.position(entity);
            var last = LAST_POSITION.put(entity, position);

            MOVEMENT.put(entity, last == null ? Vec3.ZERO : position.subtract(last));
        }
    }
}
