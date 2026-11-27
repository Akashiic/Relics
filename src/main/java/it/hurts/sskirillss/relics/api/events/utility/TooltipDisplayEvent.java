package it.hurts.sskirillss.relics.api.events.utility;

import cpw.mods.fml.common.eventhandler.Event;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import net.minecraft.item.ItemStack;

/**
 * Fired on the client after an item tooltip background is drawn, with the tooltip bounds.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor(force = true)
public class TooltipDisplayEvent extends Event {
    private final ItemStack stack;

    private final int width;
    private final int height;

    private final int x;
    private final int y;

    private final int borderStart;
    private final int borderEnd;
}
