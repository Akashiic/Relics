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
        @SubscribeEvent
        public static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
            if (event.player instanceof EntityPlayerMP player)
                NetworkHandler.sendToClient(new S2CSyncPotionIds(RelicsMobEffects.getIds()), player);
        }
    }
}
