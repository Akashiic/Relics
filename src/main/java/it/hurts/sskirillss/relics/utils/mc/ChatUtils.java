package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.entity.player.EntityPlayer;

/**
 * Modern {@code player.displayClientMessage(component, actionBar)}. 1.7.10 has no action bar packet, so action
 * bar messages go to chat as well.
 */
public final class ChatUtils {
    private ChatUtils() {
    }

    public static void send(EntityPlayer player, Component message, boolean actionBar) {
        player.addChatComponentMessage(message.toChatComponent());
    }

    public static void send(EntityPlayer player, Component message) {
        send(player, message, false);
    }
}
