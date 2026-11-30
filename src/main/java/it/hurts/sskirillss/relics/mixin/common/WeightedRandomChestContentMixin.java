package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.level.RelicChestLoot;
import net.minecraft.inventory.IInventory;
import net.minecraft.util.WeightedRandomChestContent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Random;

/**
 * Relics in generated chests ({@link RelicChestLoot}).
 */
@Mixin(WeightedRandomChestContent.class)
public abstract class WeightedRandomChestContentMixin {
    @Inject(method = "generateChestContents", at = @At("RETURN"))
    private static void relics$addRelic(Random random, WeightedRandomChestContent[] contents, IInventory inventory, int count, CallbackInfo ci) {
        RelicChestLoot.onChestFilled(random, inventory);
    }
}
