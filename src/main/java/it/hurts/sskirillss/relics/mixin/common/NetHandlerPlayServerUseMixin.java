package it.hurts.sskirillss.relics.mixin.common;

import io.github.tox1cozz.mixinextras.injector.ModifyExpressionValue;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.ItemStack;
import net.minecraft.network.NetHandlerPlayServer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;

/**
 * After a right click with an item that has no use duration, 1.7.10 puts a copy of the held stack in the hotbar slot.
 * Relics keep the stack they were used with (the Sphere's projectiles, scheduled tasks) and write their statistics and
 * experience to it later, as on 1.21.1 where the stack in the slot stays the same object; with the copy those writes
 * went to a stack no longer in the inventory. A relic stays in its slot as it is.
 */
@Mixin(NetHandlerPlayServer.class)
public abstract class NetHandlerPlayServerUseMixin {
    @Shadow
    public EntityPlayerMP playerEntity;

    @ModifyExpressionValue(method = "processPlayerBlockPlacement", at = @At(value = "INVOKE", target = "Lnet/minecraft/item/ItemStack;copyItemStack(Lnet/minecraft/item/ItemStack;)Lnet/minecraft/item/ItemStack;"))
    private ItemStack relics$keepUsedRelic(ItemStack copy) {
        var held = this.playerEntity.inventory.getCurrentItem();

        return held != null && held.getItem() instanceof IRelicItem ? held : copy;
    }
}
