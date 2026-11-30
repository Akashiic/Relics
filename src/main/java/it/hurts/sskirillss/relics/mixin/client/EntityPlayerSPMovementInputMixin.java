package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.api.events.client.MovementInputUpdateEvent;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@link MovementInputUpdateEvent} right after the player's movement input is read, whatever object holds it:
 * in TEOF the Aether replaces {@code movementInput} with its own class every tick, so a hook on
 * {@code MovementInputFromOptions} never ran there.
 */
@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMovementInputMixin {
    @Inject(method = "onLivingUpdate", at = @At(value = "INVOKE", target = "Lnet/minecraft/util/MovementInput;updatePlayerMoveState()V", shift = At.Shift.AFTER))
    private void relics$fireMovementInputUpdate(CallbackInfo ci) {
        var player = (EntityPlayerSP) (Object) this;

        MinecraftForge.EVENT_BUS.post(new MovementInputUpdateEvent(player, player.movementInput));
    }
}
