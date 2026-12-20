package it.hurts.sskirillss.relics.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import it.hurts.sskirillss.relics.api.events.relic.PlayerResearchChangedEvent;
import it.hurts.sskirillss.relics.utils.mc.EventUtils;
import it.hurts.sskirillss.relics.api.relics.PlayerResearchComponent;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.research.S2CSyncPlayerResearch;
import net.minecraft.entity.player.EntityPlayerMP;

@EventBusSubscriber
public class PlayerResearchHandler {
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            PlayerResearchHandler.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            PlayerResearchHandler.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            PlayerResearchHandler.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerStartedTracking(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityPlayerMP tracked && event.entityPlayer instanceof EntityPlayerMP tracker)
            PlayerResearchHandler.syncTo(tracked, tracker);
    }

    public static void sync(EntityPlayerMP player) {
        var component = RelicsAttachments.PLAYER_RESEARCH.get(player);
        var packet = new S2CSyncPlayerResearch(player.getEntityId(), component.getResearch());

        NetworkHandler.sendToClient(packet, player);
        NetworkHandler.sendToClientsTrackingEntity(packet, player);
    }

    public static void syncTo(EntityPlayerMP player, EntityPlayerMP target) {
        var component = RelicsAttachments.PLAYER_RESEARCH.get(player);

        NetworkHandler.sendToClient(new S2CSyncPlayerResearch(player.getEntityId(), component.getResearch()), target);
    }

    public static void set(EntityPlayerMP player, PlayerResearchComponent component) {
        RelicsAttachments.PLAYER_RESEARCH.set(player, component);
        EventUtils.post(new PlayerResearchChangedEvent(player));

        PlayerResearchHandler.sync(player);
    }
}
