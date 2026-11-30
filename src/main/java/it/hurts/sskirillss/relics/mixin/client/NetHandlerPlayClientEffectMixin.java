package it.hurts.sskirillss.relics.mixin.client;

import net.minecraft.client.network.NetHandlerPlayClient;
import net.minecraft.network.play.server.S1DPacketEntityEffect;
import net.minecraft.potion.Potion;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Drops an effect whose id has no potion on this client. While a player joins, the server sends its active effects
 * before the Relics ids are synced (each side picks its ids from the free range), so a Relics effect can arrive under
 * an id the client has not registered; DragonAPI crashed on it in TEOF. The server sends Relics effects again once
 * the ids are synced ({@code S2CSyncPotionIds}).
 */
@Mixin(NetHandlerPlayClient.class)
public abstract class NetHandlerPlayClientEffectMixin {
    @Inject(method = "handleEntityEffect", at = @At("HEAD"), cancellable = true)
    private void relics$dropUnknownEffect(S1DPacketEntityEffect packet, CallbackInfo ci) {
        var id = packet.func_149427_e() & 255;

        if (id >= Potion.potionTypes.length || Potion.potionTypes[id] == null)
            ci.cancel();
    }
}
