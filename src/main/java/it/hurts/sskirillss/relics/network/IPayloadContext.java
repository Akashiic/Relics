package it.hurts.sskirillss.relics.network;

import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.player.EntityPlayer;

/**
 * Context handed to packet handlers. {@link #player()} is the sender on the server and the local
 * player on the client.
 */
public interface IPayloadContext {
    EntityPlayer player();

    /**
     * The side receiving the packet.
     */
    Side side();

    /**
     * Runs the task on the main game thread of the receiving side.
     */
    void enqueueWork(Runnable task);
}
