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

/**
 * Modern damage events around the health change, and the friction event for ground movement.
 */
@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseHooksMixin {
    @ModifyVariable(method = "damageEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;getHealth()F", ordinal = 0), argsOnly = true)
    private float relics$damagePre(float damage, DamageSource source, float argument) {
        return DamageEventHooks.firePre((EntityLivingBase) (Object) this, source, damage);
    }

    @Inject(method = "damageEntity", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/EntityLivingBase;setHealth(F)V", shift = At.Shift.AFTER))
    private void relics$damagePost(DamageSource source, float damage, CallbackInfo ci) {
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
