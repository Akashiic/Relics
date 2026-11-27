package it.hurts.sskirillss.relics.effects;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;

/**
 * Server/common behaviour of the Relics effects (upstream keeps one handler per effect class).
 */
@EventBusSubscriber
public class EffectEvents {
    private static final String FLIGHT_TAG = "relics:flight_effect";

    @SubscribeEvent
    public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        var entity = event.entityLiving;

        // Bleeding
        if (!entity.worldObj.isRemote && entity.ticksExisted % 20 == 0 && Effects.has(entity, RelicsMobEffects.BLEEDING))
            entity.attackEntityFrom(DamageSource.magic, Math.min(10, entity.getHealth() * 0.05F));

        // Flight
        if (entity instanceof EntityPlayer player)
            tickFlight(player);
    }

    private static void tickFlight(EntityPlayer player) {
        var abilities = player.capabilities;
        var data = player.getEntityData();
        var hasEffect = Effects.has(player, RelicsMobEffects.FLIGHT);
        var hadEffect = data.getBoolean(FLIGHT_TAG);

        if (hasEffect) {
            data.setBoolean(FLIGHT_TAG, true);

            player.fallDistance = 0F;

            if (!abilities.allowFlying || !abilities.isFlying) {
                abilities.allowFlying = true;
                abilities.isFlying = true;

                if (player instanceof EntityPlayerMP)
                    player.sendPlayerAbilities();
            }

            return;
        }

        if (!hadEffect)
            return;

        data.removeTag(FLIGHT_TAG);

        if (abilities.isCreativeMode)
            return;

        abilities.allowFlying = false;
        abilities.isFlying = false;

        if (player instanceof EntityPlayerMP)
            player.sendPlayerAbilities();
    }

    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        // Immortality
        if (Effects.has(event.entityLiving, RelicsMobEffects.IMMORTALITY)) {
            event.setCanceled(true);

            return;
        }

        // Tremor: attacks made by a trembling entity do nothing
        if (event.source.getSourceOfDamage() instanceof EntityLivingBase attacker && Effects.has(attacker, RelicsMobEffects.TREMOR))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onLivingHeal(LivingHealEvent event) {
        if (Effects.has(event.entityLiving, RelicsMobEffects.ANTI_HEAL))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onItemUseStart(PlayerUseItemEvent.Start event) {
        if (Effects.has(event.entityPlayer, RelicsMobEffects.TREMOR))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBreakSpeed(PlayerEvent.BreakSpeed event) {
        if (Effects.has(event.entityPlayer, RelicsMobEffects.TREMOR))
            event.newSpeed = 0F;
    }

    @SubscribeEvent
    public static void onBlockBreak(BlockEvent.BreakEvent event) {
        if (Effects.has(event.getPlayer(), RelicsMobEffects.TREMOR))
            event.setCanceled(true);
    }
}
