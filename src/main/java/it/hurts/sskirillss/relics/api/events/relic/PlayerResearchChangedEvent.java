package it.hurts.sskirillss.relics.api.events.relic;

import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraftforge.event.entity.player.PlayerEvent;

public class PlayerResearchChangedEvent extends PlayerEvent {
    public PlayerResearchChangedEvent(EntityPlayerMP player) {
        super(player);
    }
}
