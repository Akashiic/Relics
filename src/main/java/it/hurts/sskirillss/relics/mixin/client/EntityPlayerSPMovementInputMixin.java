package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.api.events.client.MovementInputUpdateEvent;
import net.minecraft.client.entity.EntityPlayerSP;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Fires {@link MovementInputUpdateEvent} just before the player copies its movement input into its motion
 * ({@code updateEntityActionState}), whatever object holds the input: in TEOF the Aether replaces
 * {@code movementInput} with its own class every tick, so a hook on {@code MovementInputFromOptions} never ran there,
 * and the input-read call in {@code onLivingUpdate} is rewritten by another mod of the pack.
 */
@Mixin(EntityPlayerSP.class)
public abstract class EntityPlayerSPMovementInputMixin {
    @Inject(method = "updateEntityActionState", at = @At("HEAD"))
    private void relics$fireMovementInputUpdate(CallbackInfo ci) {
        var player = (EntityPlayerSP) (Object) this;

        MinecraftForge.EVENT_BUS.post(new MovementInputUpdateEvent(player, player.movementInput));
    }
}
