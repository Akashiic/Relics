package it.hurts.sskirillss.relics.api.events.utility;

import cpw.mods.fml.common.eventhandler.Cancelable;
import lombok.Getter;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.PlayerEvent;

/**
 * Fired (both sides) before a container slot click is processed. Cancel to swallow the click.
 */
@Cancelable
@Getter
public class ContainerSlotClickEvent extends PlayerEvent {
    private final Container container;
    private final Slot slot;
    private final ItemStack heldStack;
    private final ItemStack slotStack;
    private final ClickType type;
    private final ClickAction action;
    private final int button;

    public ContainerSlotClickEvent() {
        this(null, null, null, ClickType.PICKUP, ClickAction.PRIMARY, 0, null, null);
    }

    public ContainerSlotClickEvent(EntityPlayer player, Container container, Slot slot, ClickType type, ClickAction action, int button, ItemStack heldStack, ItemStack slotStack) {
        super(player);

        this.container = container;
        this.slot = slot;
        this.type = type;
        this.action = action;
        this.button = button;
        this.heldStack = heldStack;
        this.slotStack = slotStack;
    }
}
