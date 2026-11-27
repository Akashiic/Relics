package it.hurts.sskirillss.relics.utils.mc;

import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;

import javax.annotation.Nullable;
import java.util.function.Supplier;

/**
 * Modern {@code hasEffect/getEffect/addEffect} helpers over 1.7.10 potions.
 */
public final class Effects {
    private Effects() {
    }

    public static boolean has(@Nullable EntityLivingBase entity, Supplier<? extends Potion> effect) {
        return entity != null && entity.isPotionActive(effect.get());
    }

    public static boolean has(@Nullable EntityLivingBase entity, Potion effect) {
        return entity != null && entity.isPotionActive(effect);
    }

    @Nullable
    public static PotionEffect get(EntityLivingBase entity, Supplier<? extends Potion> effect) {
        return entity.getActivePotionEffect(effect.get());
    }

    public static PotionEffect instance(Supplier<? extends Potion> effect, int duration, int amplifier) {
        return new PotionEffect(effect.get().id, duration, amplifier);
    }

    public static PotionEffect instance(Potion effect, int duration, int amplifier) {
        return new PotionEffect(effect.id, duration, amplifier);
    }

    public static PotionEffect instance(Potion effect, int duration, int amplifier, boolean ambient) {
        return new PotionEffect(effect.id, duration, amplifier, ambient);
    }

    public static void add(EntityLivingBase entity, PotionEffect effect) {
        entity.addPotionEffect(effect);
    }

    public static void remove(EntityLivingBase entity, Supplier<? extends Potion> effect) {
        entity.removePotionEffect(effect.get().id);
    }
}
