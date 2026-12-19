package it.hurts.sskirillss.relics.mixin.common;

import io.github.tox1cozz.mixinextras.injector.ModifyExpressionValue;
import it.hurts.sskirillss.relics.api.events.living.DamageEventHooks;
import it.hurts.sskirillss.relics.api.events.utility.LivingSlippingEvent;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.DamageSource;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Modern damage events around the health change, and the friction event for ground movement.
 */
@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseHooksMixin {
    // Forge (client, dev, plain Forge servers): the health change is in damageEntity.

    // Right after the absorption took its share, before the "anything left for the health?" check: NeoForge fires
    // LivingDamageEvent.Pre there too, so a hit the absorption swallows whole still fires it (Reflective Necklace).

    @ModifyVariable(method = "damageEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setAbsorptionAmount(F)V", ordinal = 0, shift = At.Shift.AFTER), argsOnly = true, require = 0)
    private float relics$damagePre(float damage, DamageSource source, float argument) {
        return DamageEventHooks.firePre((EntityLivingBase) (Object) this, source, damage);
    }

    @Inject(method = "damageEntity", at = @At("RETURN"), require = 0)
    private void relics$damagePost(DamageSource source, float damage, CallbackInfo ci) {
        DamageEventHooks.firePost((EntityLivingBase) (Object) this, source, damage);
    }

    // Crucible (Forge + Bukkit, TEOF's server): damageEntity only calls damageEntity_CB, which returns a boolean and holds
    // the health change. That method only exists there, so it is named as it is at runtime (SRG names, not remapped).

    @ModifyVariable(method = "damageEntity_CB(Lnet/minecraft/util/DamageSource;F)Z", remap = false,
            at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;func_110149_m(F)V", ordinal = 0, shift = At.Shift.AFTER, remap = false), argsOnly = true, require = 0)
    private float relics$damagePreCrucible(float damage, DamageSource source, float argument) {
        return DamageEventHooks.firePre((EntityLivingBase) (Object) this, source, damage);
    }

    @Inject(method = "damageEntity_CB(Lnet/minecraft/util/DamageSource;F)Z", remap = false,
            at = @At("RETURN"), require = 0)
    private void relics$damagePostCrucible(DamageSource source, float damage, CallbackInfoReturnable<Boolean> cir) {
        DamageEventHooks.firePost((EntityLivingBase) (Object) this, source, damage);
    }

    @ModifyExpressionValue(method = "moveEntityWithHeading", at = @At(value = "FIELD", target = "Lnet/minecraft/block/Block;slipperiness:F"))
    private float relics$friction(float slipperiness) {
        var self = (EntityLivingBase) (Object) this;
        var block = self.worldObj.getBlock(net.minecraft.util.MathHelper.floor_double(self.posX),
                net.minecraft.util.MathHelper.floor_double(self.boundingBox.minY) - 1, net.minecraft.util.MathHelper.floor_double(self.posZ));
        var event = new LivingSlippingEvent(self, block, slipperiness);

        MinecraftForge.EVENT_BUS.post(event);

        return event.getFriction();
    }
}
