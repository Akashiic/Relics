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

    /**
     * Posts the event for a 1.7.10 {@code Container#slotClick}, with upstream's filters: pickups, shift-clicks and
     * hotbar swaps (and, on the server, throws) on a real, modifiable slot.
     *
     * @return whether a handler cancelled the click
     */
    public static boolean fire(Container container, int index, int button, int mode, EntityPlayer player, boolean server) {
        if (index < 0 || index >= container.inventorySlots.size())
            return false;

        var type = ClickType.byMode(mode);

        if (type != ClickType.PICKUP && type != ClickType.QUICK_MOVE && type != ClickType.SWAP && !(server && type == ClickType.THROW))
            return false;

        var slot = (Slot) container.inventorySlots.get(index);
        var carried = player.inventory.getItemStack();

        if (slot instanceof net.minecraft.inventory.SlotCrafting || !slot.func_111238_b())
            return false;

        if (type == ClickType.THROW ? !slot.canTakeStack(player) : !container.func_94530_a(carried, slot))
            return false;

        var event = new ContainerSlotClickEvent(player, container, slot, type, ClickAction.byButton(button), button, carried, slot.getStack());

        return net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(event);
    }
}
