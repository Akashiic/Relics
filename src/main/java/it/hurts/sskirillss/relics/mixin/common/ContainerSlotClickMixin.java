package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.api.events.utility.ContainerSlotClickEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Fires {@link ContainerSlotClickEvent} on the server before a click is applied (upstream's
 * {@code AbstractContainerMenuMixin#doClick}); the client fires it in {@code PlayerControllerSlotClickMixin}, before
 * the click is sent.
 */
@Mixin(Container.class)
public abstract class ContainerSlotClickMixin {
    @Inject(method = "slotClick", at = @At("HEAD"), cancellable = true)
    private void relics$fireSlotClick(int index, int button, int mode, EntityPlayer player, CallbackInfoReturnable<ItemStack> cir) {
        if (player == null || player.worldObj.isRemote)
            return;

        if (ContainerSlotClickEvent.fire((Container) (Object) this, index, button, mode, player, true))
            cir.setReturnValue(null);
    }
}
