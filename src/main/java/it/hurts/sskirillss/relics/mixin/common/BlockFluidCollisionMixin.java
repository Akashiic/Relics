package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.api.events.utility.FluidCollisionEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockLiquid;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.fluids.IFluidBlock;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Lets relics make fluids walkable (modern fluid collision, {@link FluidCollisionEvent}): a fluid block gets a solid top
 * for a living entity standing over it, when a listener cancels the event.
 */
@Mixin(Block.class)
public abstract class BlockFluidCollisionMixin {
    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"))
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void relics$walkOnFluid(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity, CallbackInfo ci) {
        var self = (Block) (Object) this;

        if (!(entity instanceof EntityLivingBase living) || !(self instanceof BlockLiquid || self instanceof IFluidBlock))
            return;

        // Only from above: an entity already in the fluid keeps swimming.
        double top = y + relics$surfaceHeight(world, x, y, z, self);

        if (living.boundingBox.minY < top - 0.25D || living.isInWater() || living.handleLavaMovement())
            return;

        // Only the surface block (no fluid above it).
        var above = world.getBlock(x, y + 1, z);

        if (above.getMaterial() == self.getMaterial())
            return;

        if (!MinecraftForge.EVENT_BUS.post(new FluidCollisionEvent(living, self)))
            return;

        var box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1, top, z + 1);

        if (mask.intersectsWith(box))
            list.add(box);
    }

    private static double relics$surfaceHeight(World world, int x, int y, int z, Block block) {
        if (block instanceof BlockLiquid)
            return 1D - BlockLiquid.getLiquidHeightPercent(world.getBlockMetadata(x, y, z));

        if (block instanceof IFluidBlock fluidBlock)
            return Math.max(0.1D, Math.min(1D, Math.abs(fluidBlock.getFilledPercentage(world, x, y, z))));

        return 1D;
    }
}
