package it.hurts.sskirillss.relics.relic_containers;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import baubles.api.BaublesApi;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;

/**
 * Resolves a relic stack sent by a client as {@code (source, slot)}. Sources: {@code inventory} and
 * {@code baubles} ({@code curios} is accepted as an alias of upstream payloads).
 */
public final class RelicStackResolver {
    public static final String INVENTORY = "inventory";
    public static final String BAUBLES = "baubles";

    private RelicStackResolver() {
    }

    @Nullable
    public static ItemStack resolve(EntityPlayer player, String source, int slot) {
        return switch (source) {
            case INVENTORY -> slot == OffHand.SLOT ? OffHand.getStack(player) : slot >= 0 && slot < player.inventory.getSizeInventory() ? player.inventory.getStackInSlot(slot) : null;
            case BAUBLES, "curios" -> {
                var baubles = BaublesApi.getBaubles(player);

                yield baubles != null && slot >= 0 && slot < baubles.getSizeInventory() ? baubles.getStackInSlot(slot) : null;
            }
            default -> null;
        };
    }
}
