package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.level.RelicChestLoot;
import net.minecraft.util.WeightedRandomChestContent;
import net.minecraftforge.common.ChestGenHooks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Random;

/**
 * Remembers which kind of chest is being filled: structures ask ChestGenHooks for its items right before filling it
 * ({@link RelicChestLoot}).
 */
@Mixin(value = ChestGenHooks.class, remap = false)
public abstract class ChestGenHooksCategoryMixin {
    @Inject(method = "getItems(Ljava/lang/String;Ljava/util/Random;)[Lnet/minecraft/util/WeightedRandomChestContent;", at = @At("HEAD"))
    private static void relics$rememberCategory(String category, Random random, CallbackInfoReturnable<WeightedRandomChestContent[]> cir) {
        RelicChestLoot.CATEGORY.set(category);
    }
}
