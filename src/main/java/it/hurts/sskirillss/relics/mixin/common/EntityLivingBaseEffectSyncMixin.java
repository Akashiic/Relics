package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.network.play.server.S1EPacketRemoveEntityEffect;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.world.WorldServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * What upstream's {@code LivingEntityMixin} does for Relics' effects, which 1.7.10 does not:
 * <ul>
 * <li>an effect added, changed or ended is sent to every client tracking the entity, not only to the player who has
 * it (a vanished player, a stunned or glitched mob, as others see them);</li>
 * <li>stun and paralysis hold the entity still on the server: no movement, no jump, no AI
 * ({@code isImmobile}).</li>
 * </ul>
 */
@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseEffectSyncMixin {
    @Inject(method = "onNewPotionEffect", at = @At("TAIL"))
    private void relics$syncNewEffect(PotionEffect effect, CallbackInfo ci) {
        relics$sendToTrackers(effect, false);
    }

    @Inject(method = "onChangedPotionEffect", at = @At("TAIL"))
    private void relics$syncChangedEffect(PotionEffect effect, boolean reapply, CallbackInfo ci) {
        relics$sendToTrackers(effect, false);
    }

    @Inject(method = "onFinishedPotionEffect", at = @At("TAIL"))
    private void relics$syncFinishedEffect(PotionEffect effect, CallbackInfo ci) {
        relics$sendToTrackers(effect, true);
    }

    @Inject(method = "isMovementBlocked", at = @At("HEAD"), cancellable = true)
    private void relics$immobile(CallbackInfoReturnable<Boolean> cir) {
        var entity = (EntityLivingBase) (Object) this;

        if (Effects.has(entity, RelicsMobEffects.STUN) || Effects.has(entity, RelicsMobEffects.PARALYSIS))
            cir.setReturnValue(true);
    }

    private void relics$sendToTrackers(PotionEffect effect, boolean finished) {
        var entity = (EntityLivingBase) (Object) this;

        if (!(entity.worldObj instanceof WorldServer world) || !RelicsMobEffects.isRelicsEffect(effect.getPotionID()))
            return;

        // The player's own client already gets these from vanilla (EntityPlayerMP); the trackers do not.
        world.getEntityTracker().func_151247_a(entity, finished
                ? new S1EPacketRemoveEntityEffect(entity.getEntityId(), effect)
                : new S1DPacketEntityEffect(entity.getEntityId(), effect));
    }
}
