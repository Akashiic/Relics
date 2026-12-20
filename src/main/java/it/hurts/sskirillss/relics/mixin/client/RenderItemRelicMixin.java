package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.tooltip.RelicSlotDecorations;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Relic slot decorations: beams behind a flawless relic, upgrade and research icons over it (see
 * {@link RelicSlotDecorations}). Optional hooks.
 */
@Mixin(RenderItem.class)
public abstract class RenderItemRelicMixin {
    @Inject(method = "renderItemAndEffectIntoGUI", at = @At("HEAD"), require = 0)
    private void relics$renderFlawlessBeams(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y, CallbackInfo ci) {
        RelicSlotDecorations.renderFlawlessBeams(stack, x, y, ((RenderItem) (Object) this).zLevel);
    }

    @Inject(method = "renderItemOverlayIntoGUI(Lnet/minecraft/client/gui/FontRenderer;Lnet/minecraft/client/renderer/texture/TextureManager;Lnet/minecraft/item/ItemStack;IILjava/lang/String;)V", at = @At("RETURN"), require = 0)
    private void relics$renderIcons(FontRenderer font, TextureManager textures, ItemStack stack, int x, int y, String text, CallbackInfo ci) {
        RelicSlotDecorations.renderIcons(stack, x, y);
    }
}
