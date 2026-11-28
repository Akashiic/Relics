package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.items.relics.head.PiglinMaskItem;
import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

/**
 * Piglin Mask neutrality: a wearer who hits a pigman angers that one only, not the pigmen around it. Upstream makes
 * piglins neutral; 1.7.10's pigmen already are, until their pack is provoked.
 */
@Mixin(EntityPigZombie.class)
public abstract class PigZombieNeutralityMixin {
    // ordinal 0 is the call on the pigmen around, ordinal 1 the one on itself. require = 0: Crucible patches this method.
    @Redirect(method = "attackEntityFrom", at = @At(value = "INVOKE", target = "Lnet/minecraft/entity/monster/EntityPigZombie;becomeAngryAt(Lnet/minecraft/entity/Entity;)V", ordinal = 0), require = 0)
    private void relics$keepPackCalm(EntityPigZombie other, Entity attacker) {
        if (PiglinMaskItem.isNeutralTo(attacker))
            return;

        ((PigZombieAccessor) other).relics$becomeAngryAt(attacker);
    }
}
