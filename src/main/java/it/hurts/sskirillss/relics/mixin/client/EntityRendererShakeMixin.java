package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.handlers.CameraEffectsHandler;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Camera shakes: applied in view space before the camera's own transform (upstream mixes them into the Camera).
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererShakeMixin {
    @Inject(method = "orientCamera", at = @At("HEAD"))
    private void relics$applyShakes(float partialTicks, CallbackInfo ci) {
        CameraEffectsHandler.applyShakes(partialTicks);
    }
}
