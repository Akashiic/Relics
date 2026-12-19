package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.post_effects.misc.EntityGlitchMask;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.client.renderer.entity.RendererLivingEntity;
import net.minecraft.entity.EntityLivingBase;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Upstream's {@code LivingEntityRendererMixin}: a mob with Tremor shakes (modern {@code isShaking}, the body turned
 * back and forth), and a mob with Glitch is drawn again into the glitch mask. Optional hooks: renderer mods that
 * replace these methods only lose the visuals.
 */
@Mixin(RendererLivingEntity.class)
public abstract class RendererLivingEntityMixin {
    @Inject(method = "rotateCorpse", at = @At("HEAD"), require = 0)
    private void relics$shakeWithTremor(EntityLivingBase entity, float ageInTicks, float bodyYaw, float partialTicks, CallbackInfo ci) {
        // rotateCorpse turns by 180 - bodyYaw: adding the shake to the body yaw is this extra turn.
        if (Effects.has(entity, RelicsMobEffects.TREMOR))
            org.lwjgl.opengl.GL11.glRotatef((float) -(Math.cos(entity.ticksExisted * 3.25D) * Math.PI * 0.4D), 0F, 1F, 0F);
    }

    @Inject(method = "doRender(Lnet/minecraft/entity/EntityLivingBase;DDDFF)V", at = @At("RETURN"), require = 0)
    private void relics$renderGlitchMask(EntityLivingBase entity, double x, double y, double z, float yaw, float partialTicks, CallbackInfo ci) {
        EntityGlitchMask.render((RendererLivingEntity) (Object) this, entity, x, y, z, yaw, partialTicks);
    }
}
