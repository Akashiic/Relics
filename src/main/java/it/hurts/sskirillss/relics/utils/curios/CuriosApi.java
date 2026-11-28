package it.hurts.sskirillss.relics.utils.curios;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import it.hurts.sskirillss.relics.utils.SlotContext;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.inventory.IInventory;
import net.minecraft.item.ItemStack;

import java.util.Optional;

/**
 * The parts of Curios' API that upstream relic code calls, over the Baubles inventory: slots are found by index (the
 * Baubles slot), the identifier is the slot's Baubles type.
 */
public final class CuriosApi {
    private CuriosApi() {
    }

    public static Optional<CuriosItemHandler> getCuriosInventory(EntityLivingBase entity) {
        if (!(entity instanceof EntityPlayer player))
            return Optional.empty();

        var baubles = BaublesApi.getBaubles(player);

        return baubles == null ? Optional.empty() : Optional.of(new CuriosItemHandler(player, baubles));
    }

    public static final class CuriosItemHandler {
        private final EntityPlayer player;
        private final IInventory baubles;

        private CuriosItemHandler(EntityPlayer player, IInventory baubles) {
            this.player = player;
            this.baubles = baubles;
        }

        /**
         * The worn relic at a Baubles slot. Upstream passes a Curios identifier too; Baubles slots are unique by index.
         */
        public Optional<SlotResult> findCurio(String identifier, int index) {
            if (index < 0 || index >= baubles.getSizeInventory())
                return Optional.empty();

            var stack = baubles.getStackInSlot(index);

            return stack == null ? Optional.empty()
                    : Optional.of(new SlotResult(new SlotContext(BaubleExpandedSlots.getSlotType(index), player, index), stack));
        }

        public EquippedCurios getEquippedCurios() {
            return new EquippedCurios(baubles);
        }
    }

    public static final class EquippedCurios {
        private final IInventory baubles;

        private EquippedCurios(IInventory baubles) {
            this.baubles = baubles;
        }

        public int getSlots() {
            return baubles.getSizeInventory();
        }

        public ItemStack getStackInSlot(int slot) {
            return baubles.getStackInSlot(slot);
        }
    }

    public record SlotResult(SlotContext slotContext, ItemStack stack) {
    }
}
