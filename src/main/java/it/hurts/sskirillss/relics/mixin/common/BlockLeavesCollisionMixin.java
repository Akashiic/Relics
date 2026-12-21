package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Leafy Mantle (upstream's BlockStateMixin#getLeavesCollisionShape): its wearer passes through leaves, stands on them
 * from above, and sneaks to sink through.
 */
@Mixin(Block.class)
public abstract class BlockLeavesCollisionMixin {
    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void relics$leavesCollision(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity, CallbackInfo ci) {
        // Runs for every block any entity's move touches. Only players wear the mantle (Baubles), so mobs leave first.
        if (!(entity instanceof EntityPlayer living))
            return;

        var self = (Block) (Object) this;

        if (self.getMaterial() != Material.leaves && !self.isLeaves(world, x, y, z))
            return;

        if (!EntityUtils.hasEquippedCurio(living, RelicsItems.LEAFY_MANTLE.get()))
            return;

        ci.cancel();

        if (living.isSneaking() || living.boundingBox.minY < y + 1D - 1.0E-5D)
            return;

        var box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1D, y + 1D, z + 1D);

        if (mask.intersectsWith(box))
            list.add(box);
    }
}
