package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.items.relics.back.GlitchyMantleItem;
import net.minecraft.client.entity.EntityPlayerSP;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Glitchy Mantle's phase: the local player is not pushed out of the blocks it walks through (1.7.10's client pushes
 * a player out of solid blocks every tick).
 */
@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPPhaseMixin {
    @Inject(method = "func_145771_j", at = @At("HEAD"), cancellable = true, remap = false)
    private void relics$stayInBlocks(double x, double y, double z, CallbackInfoReturnable<Boolean> cir) {
        // Asked for the four corners of the player every tick: the state is looked up once per tick.
        if ((GlitchyMantleItem.collisionState((EntityPlayerSP) (Object) this) & 2) != 0)
            cir.setReturnValue(false);
    }
}
