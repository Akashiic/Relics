package it.hurts.sskirillss.relics.handlers;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.entity.player.EntityPlayerMP;

import java.util.Map;
import java.util.WeakHashMap;

/**
 * Sends the research and targeting data again a little after login, respawn and dimension change. In 1.7.10 Relics'
 * packets are run at the start of the client tick, ahead of the vanilla packets of the same tick: the first sync can
 * reach a client with no world yet, or the old player entity that the respawn then replaces.
 */
@EventBusSubscriber
public class DelayedPlayerSyncHandler {
    private static final int DELAY = 10;

    private static final Map<EntityPlayerMP, Integer> PENDING = new WeakHashMap<>();

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        schedule(event.player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        schedule(event.player);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        schedule(event.player);
    }

    @SubscribeEvent
    public static void onPlayerLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        PENDING.remove(event.player);
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof EntityPlayerMP player))
            return;

        var ticks = PENDING.get(player);

        if (ticks == null)
            return;

        if (ticks > 0) {
            PENDING.put(player, ticks - 1);

            return;
        }

        PENDING.remove(player);

        PlayerResearchHandler.sync(player);
        PlayerAbilityTargetingHandler.sync(player);
    }

    private static void schedule(Object player) {
        if (player instanceof EntityPlayerMP serverPlayer)
            PENDING.put(serverPlayer, DELAY);
    }
}
