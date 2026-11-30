package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import net.minecraft.client.entity.EntityClientPlayerMP;
import net.minecraft.entity.item.EntityItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * The satchel the player is inside cannot be dropped (upstream's {@code LocalPlayerMixin#drop}); other stacks
 * dropped meanwhile go into it.
 */
@Mixin(EntityClientPlayerMP.class)
public abstract class EntityClientPlayerMPDropMixin {
    @Inject(method = "dropOneItem", at = @At("HEAD"), cancellable = true)
    private void relics$keepLockedSatchel(boolean fullStack, CallbackInfoReturnable<EntityItem> cir) {
        var player = (EntityClientPlayerMP) (Object) this;

        if (AstralSatchelItem.isLocked(player, player.inventory.currentItem))
            cir.setReturnValue(null);
    }
}
