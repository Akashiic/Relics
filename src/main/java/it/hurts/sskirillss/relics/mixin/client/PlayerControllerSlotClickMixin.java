package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.api.events.utility.ContainerSlotClickEvent;
import net.minecraft.client.multiplayer.PlayerControllerMP;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fires {@link ContainerSlotClickEvent} on the client before a click is applied and sent (upstream's
 * {@code MultiPlayerGameModeMixin#handleInventoryMouseClick}): a cancelled click never reaches the server.
 */
@Mixin(PlayerControllerMP.class)
public abstract class PlayerControllerSlotClickMixin {
    @Inject(method = "windowClick", at = @At("HEAD"), cancellable = true)
    private void relics$fireSlotClick(int windowId, int index, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        var container = player.openContainer;

        if (container == null || container.windowId != windowId)
            return;

        if (ContainerSlotClickEvent.fire(container, index, button, mode, player, false))
            cir.setReturnValue(null);
    }
}
