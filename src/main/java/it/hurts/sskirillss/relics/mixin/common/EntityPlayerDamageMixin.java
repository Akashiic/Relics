package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.api.events.living.DamageEventHooks;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.DamageSource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Players override {@code damageEntity} on Forge; same hooks as {@link EntityLivingBaseHooksMixin}. On Crucible the
 * player's damageEntity_CB defers to the living one, which that mixin hooks, so these find nothing there (optional).
 */
@Mixin(EntityPlayer.class)
public abstract class EntityPlayerDamageMixin {
    @ModifyVariable(method = "damageEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;getHealth()F", ordinal = 0), argsOnly = true, require = 0)
    private float relics$damagePre(float damage, DamageSource source, float argument) {
        return DamageEventHooks.firePre((EntityPlayer) (Object) this, source, damage);
    }

    @Inject(method = "damageEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/player/EntityPlayer;setHealth(F)V", shift = At.Shift.AFTER), require = 0)
    private void relics$damagePost(DamageSource source, float damage, CallbackInfo ci) {
        DamageEventHooks.firePost((EntityPlayer) (Object) this, source, damage);
    }
}
