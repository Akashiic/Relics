package it.hurts.sskirillss.relics.network.packets.sync;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.util.ResourceLocation;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Tells a joining client the server's Relics potion ids.
 */
public record S2CSyncPotionIds(Map<String, Integer> ids) implements CustomPacketPayload {
    public static final Type<S2CSyncPotionIds> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "sync_potion_ids"));

    public static final StreamCodec<ByteBuf, S2CSyncPotionIds> STREAM_CODEC = ByteBufCodecs
            .map(LinkedHashMap<String, Integer>::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.VAR_INT)
            .map(S2CSyncPotionIds::new, packet -> new LinkedHashMap<>(packet.ids()));

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> RelicsMobEffects.applyServerIds(ids));
    }

    @EventBusSubscriber
    public static class Events {
        /** Ticks to wait after the ids are sent before the Relics effects are sent again. */
        private static final int RESEND_DELAY = 10;

        private static final java.util.Map<EntityPlayerMP, Integer> PENDING = new java.util.WeakHashMap<>();

        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (!(event.player instanceof EntityPlayerMP player))
                return;

            NetworkHandler.sendToClient(new S2CSyncPotionIds(RelicsMobEffects.getIds()), player);

            PENDING.put(player, RESEND_DELAY);
        }

        /**
         * Vanilla sends the active effects while the player joins, before the ids above reach the client: a Relics
         * effect then arrived under an id the client did not know (DragonAPI crashed on it in TEOF; the client now
         * drops such packets, see {@code NetHandlerPlayClientEffectMixin}). Once the client has the ids, the Relics
         * effects are sent again.
         */
        @SubscribeEvent
        public static void onPlayerTick(cpw.mods.fml.common.gameevent.TickEvent.PlayerTickEvent event) {
            if (event.phase != cpw.mods.fml.common.gameevent.TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player))
                return;

            var remaining = PENDING.get(player);

            if (remaining == null)
                return;

            if (remaining > 0) {
                PENDING.put(player, remaining - 1);

                return;
            }

            PENDING.remove(player);

            var relicsIds = new java.util.HashSet<>(RelicsMobEffects.getIds().values());

            for (var object : player.getActivePotionEffects()) {
                var effect = (net.minecraft.potion.PotionEffect) object;

                if (relicsIds.contains(effect.getPotionID()))
                    player.playerNetServerHandler.sendPacket(new net.minecraft.network.play.server.S1DPacketEntityEffect(player.getEntityId(), effect));
            }
        }
    }
}
