package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;

/**
 * Right click with the satchel (upstream: {@code AstralSatchelItem.ClientEvents#onRightClickItem}): the player
 * enters the satchel.
 */
public final class AstralSatchelClient {
    private AstralSatchelClient() {
    }

    public static void onUse(EntityPlayer player, ItemStack stack) {
        if (player != Minecraft.getMinecraft().thePlayer || AstralSpace.isEngaged() || !AstralSatchelItem.canUse(player, stack))
            return;

        AstralSpace.enter(AstralSatchelItem.getSelectedSlot(player));

        OffHand.markActed(player);
    }
}
