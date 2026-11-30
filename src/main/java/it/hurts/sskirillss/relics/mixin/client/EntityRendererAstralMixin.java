package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.astral.AstralSpace;
import it.hurts.sskirillss.relics.client.astral.AstralSpaceRenderer;
import it.hurts.sskirillss.relics.client.astral.AstralVoidOverlay;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Inside the Astral Satchel the world is not drawn: the astral space is (upstream's {@code LevelRendererMixin}).
 * While entering or leaving, the space is drawn into a buffer first and swept over the world afterwards; without
 * framebuffers or shaders it cuts in at half the transition.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererAstralMixin {
    @Inject(method = "renderWorld", at = @At("HEAD"), cancellable = true)
    private void relics$renderAstralSpace(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (AstralSpace.isTransitioning()) {
            if (AstralVoidOverlay.isSupported()) {
                AstralSpaceRenderer.render(partialTicks, true);

                return;
            }

            if (AstralSpace.getCoverage() < 0.5F)
                return;
        } else if (!AstralSpace.isRendering()) {
            return;
        }

        AstralSpaceRenderer.render(partialTicks, false);

        ci.cancel();
    }

    @Inject(method = "renderWorld", at = @At("RETURN"))
    private void relics$renderAstralOverlay(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        if (AstralSpace.isTransitioning() && AstralVoidOverlay.isSupported())
            AstralVoidOverlay.render();
    }
}
