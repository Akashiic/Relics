package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.renderer.sky.MidnightMantleSkyRenderer;
import net.minecraft.client.renderer.RenderGlobal;
import org.lwjgl.opengl.GL11;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Midnight Mantle's sky (upstream: {@code RenderLevelStageEvent.AFTER_SKY} and {@code LevelRendererMixin}'s star
 * skip): drawn after the vanilla sky, whose stars (its second display list) are hidden while the mantle is worn.
 * Both hooks are optional: a mod that replaces the vanilla sky only loses the effect.
 */
@Mixin(RenderGlobal.class)
public abstract class RenderGlobalSkyMixin {
    @Inject(method = "renderSky", at = @At("RETURN"), require = 0)
    private void relics$renderMidnightSky(float partialTicks, CallbackInfo ci) {
        MidnightMantleSkyRenderer.renderAfterSky(partialTicks);
    }

    @Redirect(method = "renderSky", at = @At(value = "INVOKE", target = "Lorg/lwjgl/opengl/GL11;glCallList(I)V", ordinal = 1, remap = false), require = 0)
    private void relics$skipVanillaStars(int list) {
        if (!MidnightMantleSkyRenderer.shouldSuppressVanillaStars())
            GL11.glCallList(list);
    }
}
