package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.api.events.utility.EntityBlockSpeedFactorEvent;
import net.minecraft.block.Block;
import net.minecraft.block.BlockSoulSand;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Soul sand's slowdown as a speed factor relics can change (modern {@code getBlockSpeedFactor}).
 */
@Mixin(BlockSoulSand.class)
public abstract class BlockSoulSandMixin {
    @Inject(method = "onEntityCollidedWithBlock", at = @At("HEAD"), cancellable = true)
    private void relics$speedFactor(World world, int x, int y, int z, Entity entity, CallbackInfo ci) {
        var event = new EntityBlockSpeedFactorEvent(entity, (Block) (Object) this, world.getBlockMetadata(x, y, z), 0.4F);

        MinecraftForge.EVENT_BUS.post(event);

        if (event.getSpeedFactor() != 0.4F) {
            entity.motionX *= event.getSpeedFactor();
            entity.motionZ *= event.getSpeedFactor();

            ci.cancel();
        }
    }
}
