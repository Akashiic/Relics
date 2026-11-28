package it.hurts.sskirillss.relics.mixin.common;

import it.hurts.sskirillss.relics.items.relics.ring.RingOfTheSevenDeadlySinsItem;
import net.minecraft.entity.ai.EntityAIMate;
import net.minecraft.entity.passive.EntityAnimal;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Ring of the Seven Deadly Sins' lust needs to see a baby being bred (upstream's BabyEntitySpawnEvent; 1.7.10 has
 * none). While spawnBaby runs, the parents are kept so the baby's EntityJoinWorldEvent can be told apart; Crucible
 * spawns it through a Bukkit method, which still fires the Forge event.
 */
@Mixin(EntityAIMate.class)
public abstract class EntityAIMateLustMixin {
    @Shadow
    private EntityAnimal theAnimal;

    @Shadow
    private EntityAnimal targetMate;

    @Inject(method = "spawnBaby", at = @At("HEAD"))
    private void relics$breedingStarts(CallbackInfo ci) {
        if (this.theAnimal.worldObj.isRemote)
            return;

        var player = this.theAnimal.func_146083_cb();

        if (player == null)
            player = this.targetMate.func_146083_cb();

        RingOfTheSevenDeadlySinsItem.CommonEvents.BREEDING.set(new RingOfTheSevenDeadlySinsItem.BabySpawn(this.theAnimal, this.targetMate, null, player));
    }

    @Inject(method = "spawnBaby", at = @At("RETURN"))
    private void relics$breedingEnds(CallbackInfo ci) {
        RingOfTheSevenDeadlySinsItem.CommonEvents.BREEDING.remove();
    }
}
