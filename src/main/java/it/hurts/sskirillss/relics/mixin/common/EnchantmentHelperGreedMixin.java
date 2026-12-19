package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.items.relics.ring.RingOfTheSevenDeadlySinsItem;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ring of the Seven Deadly Sins' greed adds fortune and looting levels (upstream's curio getFortuneLevel and
 * getLootingLevel).
 */
@Mixin(EnchantmentHelper.class)
public abstract class EnchantmentHelperGreedMixin {
    @Inject(method = "getFortuneModifier", at = @At("RETURN"), cancellable = true)
    private static void relics$greedFortune(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        var bonus = RingOfTheSevenDeadlySinsItem.greedLevel(entity, "luck");

        if (bonus > 0)
            cir.setReturnValue(cir.getReturnValue() + bonus);
    }

    @Inject(method = "getLootingModifier", at = @At("RETURN"), cancellable = true)
    private static void relics$greedLooting(EntityLivingBase entity, CallbackInfoReturnable<Integer> cir) {
        var bonus = RingOfTheSevenDeadlySinsItem.greedLevel(entity, "looting");

        if (bonus > 0)
            cir.setReturnValue(cir.getReturnValue() + bonus);
    }
}
