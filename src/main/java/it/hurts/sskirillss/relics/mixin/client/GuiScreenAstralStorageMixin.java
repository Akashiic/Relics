package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.astral.AstralStorageOverlay;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.item.ItemStack;
import org.lwjgl.input.Keyboard;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The Astral Satchel storage window over container screens (upstream's {@code ScreenEvent} hooks): it takes the mouse
 * and keyboard events it uses before the screen, and hides the tooltips it covers. Runs before the relic tooltip hook.
 */
@Mixin(value = GuiScreen.class, priority = 900)
public abstract class GuiScreenAstralStorageMixin {
    @Inject(method = "handleMouseInput", at = @At("HEAD"), cancellable = true)
    private void relics$astralStorageMouse(CallbackInfo ci) {
        if ((Object) this instanceof GuiContainer screen && AstralStorageOverlay.onMouseInput(screen))
            ci.cancel();
    }

    @Inject(method = "handleKeyboardInput", at = @At("HEAD"), cancellable = true)
    private void relics$astralStorageKey(CallbackInfo ci) {
        if ((Object) this instanceof GuiContainer screen && Keyboard.getEventKeyState()
                && AstralStorageOverlay.onKey(screen, Keyboard.getEventKey() == 0 ? Keyboard.getEventCharacter() + 256 : Keyboard.getEventKey()))
            ci.cancel();
    }

    @Inject(method = "renderToolTip", at = @At("HEAD"), cancellable = true)
    private void relics$astralStorageTooltip(ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        if (AstralStorageOverlay.hidesTooltip(stack))
            ci.cancel();
    }
}
