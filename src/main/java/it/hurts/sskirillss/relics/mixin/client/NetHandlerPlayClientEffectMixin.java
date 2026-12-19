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
    /** The packet's effect id getter; EndlessIDs (in TEOF) changes its return type, so it is called by name. */
    @org.spongepowered.asm.mixin.Unique
    private static java.lang.reflect.Method relics$effectId;

    @Inject(method = "handleEntityEffect", at = @At("HEAD"), cancellable = true)
    private void relics$dropUnknownEffect(S1DPacketEntityEffect packet, CallbackInfo ci) {
        int id;

        try {
            if (relics$effectId == null) {
                for (var method : S1DPacketEntityEffect.class.getDeclaredMethods())
                    if (method.getName().equals("func_149427_e") && method.getParameterCount() == 0)
                        relics$effectId = method;

                relics$effectId.setAccessible(true);
            }

            id = ((Number) relics$effectId.invoke(packet)).intValue();
        } catch (Exception e) {
            return;
        }

        // A plain PotionEffect keeps the low byte of its id (see RelicsMobEffects).
        id &= 255;

        if (id < 0 || id >= Potion.potionTypes.length || Potion.potionTypes[id] == null)
            ci.cancel();
    }
}
