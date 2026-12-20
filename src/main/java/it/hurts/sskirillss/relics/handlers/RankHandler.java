package it.hurts.sskirillss.relics.handlers;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.PlayerEvent;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.relic.GatherRelicTemplateCacheKeyEvent;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.leveling.S2CSyncRankPoints;
import it.hurts.sskirillss.relics.utils.ItemUtils;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;

import java.util.HashMap;

@EventBusSubscriber
public class RankHandler {
    public static long getRankPoints(EntityPlayer player, Item item) {
        return RelicsAttachments.PLAYER_RANK_POINTS.get(player).getOrDefault(ItemUtils.getId(item), 0L);
    }

    public static void addRankPoints(EntityPlayerMP player, Item item, long amount) {
        var points = getRankPoints(player, item);

        setRankPoints(player, item, points + Math.min(amount, Long.MAX_VALUE - points));
    }

    public static void setRankPoints(EntityPlayerMP player, Item item, long amount) {
        var balances = new HashMap<>(RelicsAttachments.PLAYER_RANK_POINTS.get(player));
        var key = ItemUtils.getId(item);

        if (amount > 0)
            balances.put(key, amount);
        else
            balances.remove(key);

        RelicsAttachments.PLAYER_RANK_POINTS.set(player, balances);
        syncRankPoints(player);
    }

    public static boolean dismantleRelic(EntityPlayerMP player, int container, int index, Item item, int count, int rank) {
        var slot = DescriptionUtils.getRemovableRelicSlot(player, container, index);

        if (slot == null)
            return false;

        var stack = slot.getStack();

        if (stack == null || stack.getItem() != item || stack.stackSize != count || !(item instanceof IRelicItem relic) || relic.getRelicData(player, stack).getLevelingData().getRank() != rank)
            return false;

        var removed = slot.decrStackSize(1);

        if (removed == null || removed.stackSize <= 0)
            return false;

        if (slot.getStack() != null && slot.getStack().stackSize <= 0)
            slot.putStack(null);

        slot.onPickupFromSlot(player, removed);
        player.openContainer.detectAndSendChanges();

        addRankPoints(player, removed.getItem(), relic.getRelicData(player, removed).getLevelingData().getDismantleRankPointReward());

        return true;
    }

    private static void syncRankPoints(EntityPlayerMP player) {
        NetworkHandler.sendToClient(new S2CSyncRankPoints(new HashMap<>(RelicsAttachments.PLAYER_RANK_POINTS.get(player))), player);
    }

    @SubscribeEvent
    public static void onPlayerLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            syncRankPoints(player);
    }

    @SubscribeEvent
    public static void onPlayerRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            syncRankPoints(player);
    }

    @SubscribeEvent
    public static void onPlayerChangedDimension(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.player instanceof EntityPlayerMP player)
            syncRankPoints(player);
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onGatherRelicTemplateCacheKey(GatherRelicTemplateCacheKeyEvent event) {
        var entity = event.getBearer();
        var stack = event.getStack();

        if (stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return;

        event.add(Relics.MODID + ":rank", relic.getRelicData(entity, stack).getLevelingData().getRank());
    }
}
