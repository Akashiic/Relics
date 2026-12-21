package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.items.relics.back.GlitchyMantleItem;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

/**
 * Glitchy Mantle (upstream's BlockStateMixin air and solid shapes): air holds its wearer up from above, and with
 * "phase" solid blocks (not unbreakable ones) do too while letting it walk through them; sneaking sinks. The wearer's
 * state is looked up once per tick ({@link GlitchyMantleItem#collisionState}), as this runs for every block an entity's
 * movement touches.
 */
@Mixin(Block.class)
public abstract class BlockGlitchCollisionMixin {
    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void relics$glitchCollision(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity, CallbackInfo ci) {
        // Runs for every block (air too) that any entity's move touches: mobs without the mantle leave first.
        if (!(entity instanceof EntityLivingBase living) || !RelicStacks.mayCarry(living, RelicsItems.GLITCHY_MANTLE.get()))
            return;

        var self = (Block) (Object) this;
        var material = self.getMaterial();

        if (material.isLiquid())
            return;

        var air = material == Material.air;
        var state = GlitchyMantleItem.collisionState(living);

        if (air ? (state & 1) == 0 : (state & 2) == 0)
            return;

        // Unbreakable blocks stay solid; asked only now, as some mods' hardness reads the tile entity.
        if (!air && self.getBlockHardness(world, x, y, z) < 0F)
            return;

        ci.cancel();

        // Air is never stood on while sneaking (canCollideWithAirLike); phasing sinks with sneak too.
        if (living.isSneaking() || living.boundingBox.minY < y + 1D - 1.0E-5D)
            return;

        var box = AxisAlignedBB.getBoundingBox(x, y, z, x + 1D, y + 1D, z + 1D);

        if (mask.intersectsWith(box))
            list.add(box);
    }
}
