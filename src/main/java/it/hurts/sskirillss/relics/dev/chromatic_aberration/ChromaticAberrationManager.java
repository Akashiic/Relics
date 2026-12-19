package it.hurts.sskirillss.relics.dev.chromatic_aberration;

import it.hurts.sskirillss.relics.dev.chromatic_aberration.misc.ChromaticAberrationPacket;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.player.EntityPlayer;

import net.minecraft.world.World;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ChromaticAberrationManager {
    public static final Map<UUID, ChromaticAberration> CHROMATIC_ABERRATIONS = new HashMap<>();

    public static void add(World level, ChromaticAberration chromaticAberration) {
        if (level.isRemote) {
            CHROMATIC_ABERRATIONS.put(chromaticAberration.getUuid(), chromaticAberration);

            return;
        }

        var vec = chromaticAberration.getAnchor().getPosition(level);

        // Everyone who can see the spot (vanilla sends to the players tracking its chunk).
        NetworkHandler.sendToAllAround(new ChromaticAberrationPacket(chromaticAberration), level.provider.dimensionId, vec.x(), vec.y(), vec.z(), 160D);
    }

    public static void addForPlayer(EntityPlayer player, ChromaticAberration chromaticAberration) {
        if (player.worldObj.isRemote) {
            CHROMATIC_ABERRATIONS.put(chromaticAberration.getUuid(), chromaticAberration);

            return;
        }

        NetworkHandler.sendToClient(new ChromaticAberrationPacket(chromaticAberration), (EntityPlayerMP) player);
    }
}