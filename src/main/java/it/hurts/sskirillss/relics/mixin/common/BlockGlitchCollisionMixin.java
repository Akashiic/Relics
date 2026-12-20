package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.items.relics.back.GlitchyMantleItem;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.AxisAlignedBB;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Glitchy Mantle (upstream's BlockStateMixin air and solid shapes): air holds its wearer up from above, and with
 * "phase" solid blocks (not unbreakable ones) do too while letting it walk through them; sneaking sinks. The wearer's
 * state is looked up once per tick, as this runs for every block an entity's movement touches.
 */
@Mixin(Block.class)
public abstract class BlockGlitchCollisionMixin {
    @Unique
    // Collisions run on the client and the integrated server's threads at once in singleplayer.
    private static final Map<Entity, long[]> relics$glitchCache = Collections.synchronizedMap(new WeakHashMap<>());

    /**
     * Bit 1: walks on air, bit 2: phases, as of the cached tick.
     */
    @Unique
    private static int relics$glitchState(EntityLivingBase living) {
        var time = living.worldObj.getTotalWorldTime();
        var cached = relics$glitchCache.get(living);

        if (cached != null && cached[0] == time)
            return (int) cached[1];

        var state = (GlitchyMantleItem.canWalkOnAir(living) ? 1 : 0) | (GlitchyMantleItem.canPhase(living) ? 2 : 0);

        relics$glitchCache.put(living, new long[]{time, state});

        return state;
    }

    @Inject(method = "addCollisionBoxesToList", at = @At("HEAD"), cancellable = true)
    @SuppressWarnings({"rawtypes", "unchecked"})
    private void relics$glitchCollision(World world, int x, int y, int z, AxisAlignedBB mask, List list, Entity entity, CallbackInfo ci) {
        if (!(entity instanceof EntityLivingBase living))
            return;

        var self = (Block) (Object) this;
        var material = self.getMaterial();

        if (material.isLiquid())
            return;

        var air = material == Material.air;

        if (!air && self.getBlockHardness(world, x, y, z) < 0F)
            return;

        var state = relics$glitchState(living);

        if (air ? (state & 1) == 0 : (state & 2) == 0)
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
