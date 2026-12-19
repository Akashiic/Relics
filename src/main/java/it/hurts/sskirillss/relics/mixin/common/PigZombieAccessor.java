package it.hurts.sskirillss.relics.mixin.common;

import net.minecraft.entity.Entity;
import net.minecraft.entity.monster.EntityPigZombie;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * The Piglin Mask's pigmen (1.7.10 has no piglins): their anger, read and set.
 */
@Mixin(EntityPigZombie.class)
public interface PigZombieAccessor {
    @Accessor("angerLevel")
    int relics$getAngerLevel();

    @Invoker("becomeAngryAt")
    void relics$becomeAngryAt(Entity target);
}
