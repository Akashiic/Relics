package it.hurts.sskirillss.relics.dev.shake;

import it.hurts.sskirillss.relics.dev.shake.misc.ShakePacket;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;

import net.minecraft.world.World;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ShakeManager {
    public static final Map<UUID, Shake> SHAKES = new HashMap<>();

    public static void add(World level, Shake shake) {
        if (level.isRemote) {
            SHAKES.put(shake.getUuid(), shake);

            return;
        }

        var vec = shake.getAnchor().getPosition(level);

        // Everyone who can see the spot (vanilla sends to the players tracking its chunk).
        NetworkHandler.sendToAllAround(new ShakePacket(shake), level.provider.dimensionId, vec.x(), vec.y(), vec.z(), 160D);
    }

    public static void addForPlayer(EntityPlayer player, Shake shake) {
        if (player.worldObj.isRemote) {
            SHAKES.put(shake.getUuid(), shake);

            return;
        }

        NetworkHandler.sendToClient(new ShakePacket(shake), (EntityPlayerMP) player);
    }
}