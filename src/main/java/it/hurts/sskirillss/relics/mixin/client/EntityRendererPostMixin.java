package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.post_effects.PostEffect;
import it.hurts.sskirillss.relics.client.post_effects.PostEffects;
import net.minecraft.client.renderer.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Runs the post effects (upstream's {@code GameRendererMixin}): the level ones right after the world is drawn, the
 * screen ones at the end of the frame. The level hook is optional: if another mod moves the world call, those
 * effects are skipped rather than the game failing to start.
 */
@Mixin(EntityRenderer.class)
public abstract class EntityRendererPostMixin {
    @Inject(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/EntityRenderer;renderWorld(FJ)V", shift = At.Shift.AFTER), require = 0)
    private void relics$renderLevelPostEffects(float partialTicks, CallbackInfo ci) {
        PostEffects.render(PostEffect.Stage.LEVEL, partialTicks);
    }

    /**
     * DragonAPI (ChromatiCraft's library, in TEOF) turns the world call above into a static call to its own hook, so
     * the injection above finds nothing there; this one follows the call where DragonAPI moved it. Only one of the two
     * can match.
     */
    @Inject(method = "updateCameraAndRender", at = @At(value = "INVOKE", target = "LReika/DragonAPI/ASM/ASMCallsClient;onRenderWorld(Lnet/minecraft/client/renderer/EntityRenderer;FJ)V", shift = At.Shift.AFTER, remap = false), require = 0)
    private void relics$renderLevelPostEffectsDragonApi(float partialTicks, CallbackInfo ci) {
        PostEffects.render(PostEffect.Stage.LEVEL, partialTicks);
    }

    @Inject(method = "renderWorld", at = @At("HEAD"))
    private void relics$beginGlitchMask(float partialTicks, long finishTimeNano, CallbackInfo ci) {
        it.hurts.sskirillss.relics.client.post_effects.misc.EntityGlitchMask.beginFrame();
    }

    @Inject(method = "updateCameraAndRender", at = @At("TAIL"))
    private void relics$renderScreenPostEffects(float partialTicks, CallbackInfo ci) {
        PostEffects.render(PostEffect.Stage.SCREEN, partialTicks);
    }
}
