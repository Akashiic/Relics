package it.hurts.sskirillss.relics.handlers;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import it.hurts.sskirillss.relics.api.relics.PlayerAbilityTargetingComponent;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.targeting.S2CSyncPlayerAbilityTargeting;
import net.minecraft.entity.player.EntityPlayerMP;

@EventBusSubscriber
public class PlayerAbilityTargetingHandler {
    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            PlayerAbilityTargetingHandler.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            PlayerAbilityTargetingHandler.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            PlayerAbilityTargetingHandler.sync(player);
    }

    @SubscribeEvent
    public static void onPlayerStartedTracking(net.minecraftforge.event.entity.player.PlayerEvent.StartTracking event) {
        if (event.target instanceof EntityPlayerMP tracked && event.entityPlayer instanceof EntityPlayerMP tracker)
            PlayerAbilityTargetingHandler.syncTo(tracked, tracker);
    }

    public static void sync(EntityPlayerMP player) {
        var component = RelicsAttachments.PLAYER_ABILITY_TARGETING.get(player);
        var packet = new S2CSyncPlayerAbilityTargeting(player.getEntityId(), component.getAbilities());

        NetworkHandler.sendToClient(packet, player);
        NetworkHandler.sendToClientsTrackingEntity(packet, player);
    }

    public static void syncTo(EntityPlayerMP player, EntityPlayerMP target) {
        var component = RelicsAttachments.PLAYER_ABILITY_TARGETING.get(player);

        NetworkHandler.sendToClient(new S2CSyncPlayerAbilityTargeting(player.getEntityId(), component.getAbilities()), target);
    }

    public static void set(EntityPlayerMP player, PlayerAbilityTargetingComponent component) {
        RelicsAttachments.PLAYER_ABILITY_TARGETING.set(player, component);

        PlayerAbilityTargetingHandler.sync(player);
    }
}
