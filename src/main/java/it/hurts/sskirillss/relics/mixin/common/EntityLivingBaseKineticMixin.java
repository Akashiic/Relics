package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.items.relics.belt.KineticBeltItem;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyConstant;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Kinetic Belt gliding (upstream's LivingEntityMixin): a jump while gliding carries the horizontal speed on, and the
 * air drag is lowered.
 */
@Mixin(EntityLivingBase.class)
public abstract class EntityLivingBaseKineticMixin {
    @Inject(method = "jump", at = @At("HEAD"))
    private void relics$kineticJump(CallbackInfo ci) {
        var entity = (EntityLivingBase) (Object) this;

        for (var stack : EntityUtils.findEquippedCurios(entity, RelicsItems.KINETIC_BELT.get())) {
            var relic = (KineticBeltItem) stack.getItem();
            var ability = relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding");

            if (!ability.canPlayerUse(entity) || ability.getMode().equals("disabled") || !relic.isActive(stack))
                continue;

            var scale = ability.getStatData("efficiency").getValue();

            entity.motionX += entity.motionX * scale;
            entity.motionZ += entity.motionZ * scale;
        }
    }

    /**
     * The air drag: the third 0.91F of moveEntityWithHeading (after moveFlying; the first two pick the move speed).
     * Upstream's "travel" ordinal 1. require = 0: not seen in game yet, and a server fork may move it.
     */
    @ModifyConstant(method = "moveEntityWithHeading", constant = @Constant(floatValue = 0.91F, ordinal = 2), require = 0)
    private float relics$kineticAirDrag(float original) {
        var entity = (EntityLivingBase) (Object) this;

        if (entity instanceof EntityPlayer player && player.capabilities.isFlying)
            return original;

        var scale = 0D;

        for (var stack : EntityUtils.findEquippedCurios(entity, RelicsItems.KINETIC_BELT.get())) {
            var relic = (KineticBeltItem) stack.getItem();
            var ability = relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding");

            if (!ability.canPlayerUse(entity) || ability.getMode().equals("disabled") || (relic.isLanded(stack) && !relic.isActive(stack)))
                continue;

            scale = Math.max(scale, ability.getStatData("efficiency").getValue());
        }

        return original + (float) ((0.985F - original) * scale);
    }
}
