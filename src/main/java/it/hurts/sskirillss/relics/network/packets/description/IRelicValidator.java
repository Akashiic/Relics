package it.hurts.sskirillss.relics.network.packets.description;

import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.entity.player.EntityPlayer;

public interface IRelicValidator {
    default void causeError(EntityPlayer player) {
        ChatUtils.send(player, Component.translatable("info.relics.researching.wrong_container").withStyle(EnumChatFormatting.RED), false);

        player.closeScreen();
    }
}