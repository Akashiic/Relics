package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SQuickStoreAstralSatchelDrop;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.MovingObjectPosition;

/**
 * Right click with the satchel (upstream: {@code AstralSatchelItem.ClientEvents#onRightClickItem}): with the
 * "quick storage" rank an aimed item on the ground is stored, otherwise the player enters the satchel.
 */
public final class AstralSatchelClient {
    private AstralSatchelClient() {
    }

    public static void onUse(EntityPlayer player, ItemStack stack) {
        if (player != Minecraft.getMinecraft().thePlayer || !AstralSatchelItem.canUse(player, stack) || AstralSpace.isEngaged())
            return;

        if (AstralSatchelItem.canQuickStore(player, stack)) {
            var drop = findDrop(player);

            if (drop != null) {
                NetworkHandler.sendToServer(new C2SQuickStoreAstralSatchelDrop(drop.getEntityId()));

                player.swingItem();

                return;
            }
        }

        AstralSpace.enter(AstralSatchelItem.getSelectedSlot(player));
    }

    @SuppressWarnings("unchecked")
    private static EntityItem findDrop(EntityPlayer player) {
        var reach = AstralSatchelItem.INTERACTION_RANGE;
        var start = net.minecraft.util.Vec3.createVectorHelper(player.posX, player.posY, player.posZ);
        var look = player.getLook(1F);
        var end = start.addVector(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach);
        var block = player.worldObj.func_147447_a(start, end, false, true, false);
        var limit = block == null || block.typeOfHit == MovingObjectPosition.MovingObjectType.MISS ? reach * reach : block.hitVec.squareDistanceTo(start);

        EntityItem result = null;

        var nearest = limit;
        var area = player.boundingBox.addCoord(look.xCoord * reach, look.yCoord * reach, look.zCoord * reach).expand(1D, 1D, 1D);

        for (var drop : (java.util.List<EntityItem>) player.worldObj.getEntitiesWithinAABB(EntityItem.class, area)) {
            var hit = drop.boundingBox.expand(AstralSatchelItem.DROP_PICK_RADIUS, AstralSatchelItem.DROP_PICK_RADIUS, AstralSatchelItem.DROP_PICK_RADIUS).calculateIntercept(start, end);

            if (hit == null)
                continue;

            var distance = hit.hitVec.squareDistanceTo(start);

            if (distance > nearest || !player.canEntityBeSeen(drop))
                continue;

            nearest = distance;
            result = drop;
        }

        return result;
    }
}
