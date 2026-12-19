package it.hurts.sskirillss.relics.api.events.client;

import lombok.Getter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.MovementInput;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Fired on the client after the local player's movement input was read from the keyboard
 * (1.7.10 counterpart of the NeoForge event). Mutate {@link #getInput()} to alter movement.
 */
@Getter
public class MovementInputUpdateEvent extends PlayerEvent {
    private final MovementInput input;

    public MovementInputUpdateEvent() {
        this(null, null);
    }

    public MovementInputUpdateEvent(EntityPlayer player, MovementInput input) {
        super(player);

        this.input = input;
    }
}
