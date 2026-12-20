package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingApi;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingOption;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.SelectorType;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.SynergyData;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.EnumCreatureType;
import net.minecraft.entity.IEntityOwnable;
import net.minecraft.entity.INpc;
import net.minecraft.entity.monster.EntityEnderman;
import net.minecraft.entity.monster.EntityGolem;
import net.minecraft.entity.monster.EntityIronGolem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.monster.IMob;
import net.minecraft.entity.passive.EntityTameable;
import net.minecraft.entity.passive.EntityWolf;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.DamageSource;

import javax.annotation.Nullable;
import java.util.Optional;
import java.util.UUID;

public class TargetingUtils {
    public static boolean canHarm(@Nullable Entity source, EntityLivingBase target, AbilityData abilityData) {
        return canAffect(source, target, abilityData, SelectorType.HARMFUL);
    }

    public static boolean canBenefit(@Nullable Entity source, EntityLivingBase target, AbilityData abilityData) {
        return canAffect(source, target, abilityData, SelectorType.BENEFICIAL);
    }

    public static boolean canHarm(@Nullable Entity source, EntityLivingBase target, SynergyData synergyData) {
        return canAffect(source, target, synergyData, SelectorType.HARMFUL);
    }

    public static boolean canBenefit(@Nullable Entity source, EntityLivingBase target, SynergyData synergyData) {
        return canAffect(source, target, synergyData, SelectorType.BENEFICIAL);
    }

    public static boolean canHarm(@Nullable Entity source, EntityLivingBase target, ItemStack stack, String ability) {
        return canAffect(source, target, stack, ability, SelectorType.HARMFUL);
    }

    public static boolean canBenefit(@Nullable Entity source, EntityLivingBase target, ItemStack stack, String ability) {
        return canAffect(source, target, stack, ability, SelectorType.BENEFICIAL);
    }

    public static boolean canHarmSynergy(@Nullable Entity source, EntityLivingBase target, ItemStack stack, String synergy) {
        return canAffectSynergy(source, target, stack, synergy, SelectorType.HARMFUL);
    }

    public static boolean canBenefitSynergy(@Nullable Entity source, EntityLivingBase target, ItemStack stack, String synergy) {
        return canAffectSynergy(source, target, stack, synergy, SelectorType.BENEFICIAL);
    }

    public static boolean canAffect(@Nullable Entity source, EntityLivingBase target, ItemStack stack, String ability, SelectorType selectorType) {
        if (stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return true;

        var abilityData = relic.getRelicData(source instanceof EntityLivingBase living ? living : target, stack).getAbilitiesData().getAbilityData(ability);

        return abilityData != null && canAffect(source, target, abilityData, selectorType);
    }

    public static boolean canAffectSynergy(@Nullable Entity source, EntityLivingBase target, ItemStack stack, String synergy, SelectorType selectorType) {
        if (stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return true;

        var synergyData = relic.getRelicData(source instanceof EntityLivingBase living ? living : target, stack).getAbilitiesData().getSynergyData(synergy);

        return synergyData != null && canAffect(source, target, synergyData, selectorType);
    }

    public static boolean canAffect(@Nullable Entity source, EntityLivingBase target, AbilityData abilityData, SelectorType selectorType) {
        var template = abilityData.getTemplate();
        var targeting = template == null ? null : template.getTargeting();

        if (targeting == null || !targeting.isActive() || !targeting.supportsSelector(selectorType))
            return true;

        if (selectorType == SelectorType.HARMFUL && isSelfTarget(source, target))
            return false;

        if (selectorType == SelectorType.HARMFUL && !canHarmVanillaPlayer(source, target))
            return false;

        return abilityData.getTargetingData().getOption(resolveOption(source, target, selectorType), selectorType);
    }

    public static boolean canAffect(@Nullable Entity source, EntityLivingBase target, SynergyData synergyData, SelectorType selectorType) {
        var template = synergyData.getTemplate();
        var targeting = template == null ? null : template.getTargeting();

        if (targeting == null || !targeting.isActive() || !targeting.supportsSelector(selectorType))
            return true;

        if (selectorType == SelectorType.HARMFUL && isSelfTarget(source, target))
            return false;

        if (selectorType == SelectorType.HARMFUL && !canHarmVanillaPlayer(source, target))
            return false;

        return synergyData.getTargetingData().getOption(resolveOption(source, target, selectorType), selectorType);
    }

    public static boolean hurtEnemy(EntityLivingBase target, DamageSource source, float amount, ItemStack stack, String ability) {
        if (!canHarm(source.getEntity(), target, stack, ability))
            return false;

        return target.attackEntityFrom(source, amount);
    }

    public static boolean addHarmfulEffect(EntityLivingBase target, PotionEffect effect, @Nullable Entity source, ItemStack stack, String ability) {
        if (!canHarm(source, target, stack, ability))
            return false;

        target.addPotionEffect(effect);

        return true;
    }

    public static boolean addBeneficialEffect(EntityLivingBase target, PotionEffect effect, @Nullable Entity source, ItemStack stack, String ability) {
        if (!canBenefit(source, target, stack, ability))
            return false;

        target.addPotionEffect(effect);

        return true;
    }

    public static boolean hurtEnemyBySynergy(EntityLivingBase target, DamageSource source, float amount, ItemStack stack, String synergy) {
        if (!canHarmSynergy(source.getEntity(), target, stack, synergy))
            return false;

        return target.attackEntityFrom(source, amount);
    }

    public static boolean addHarmfulEffectBySynergy(EntityLivingBase target, PotionEffect effect, @Nullable Entity source, ItemStack stack, String synergy) {
        if (!canHarmSynergy(source, target, stack, synergy))
            return false;

        target.addPotionEffect(effect);

        return true;
    }

    public static boolean addBeneficialEffectBySynergy(EntityLivingBase target, PotionEffect effect, @Nullable Entity source, ItemStack stack, String synergy) {
        if (!canBenefitSynergy(source, target, stack, synergy))
            return false;

        target.addPotionEffect(effect);

        return true;
    }

    public static boolean areAllied(@Nullable Entity source, @Nullable Entity target) {
        if (source == null || target == null)
            return false;

        if (source.getUniqueID().equals(target.getUniqueID()))
            return true;

        var sourceOwner = getOwningPlayerId(source);
        var targetOwner = getOwningPlayerId(target);

        if (sourceOwner.isPresent() && target.getUniqueID().equals(sourceOwner.get()))
            return true;

        if (targetOwner.isPresent() && source.getUniqueID().equals(targetOwner.get()))
            return true;

        if (sourceOwner.isPresent() && targetOwner.isPresent() && sourceOwner.get().equals(targetOwner.get()))
            return true;

        return AbilityTargetingApi.areAllied(source, target);
    }

    private static AbilityTargetingOption resolveOption(@Nullable Entity source, EntityLivingBase target, SelectorType selectorType) {
        if (source != null && source.getUniqueID().equals(target.getUniqueID()))
            return AbilityTargetingOption.SELF;

        if (target instanceof EntityPlayer)
            return resolvePlayerOption(source, target);

        if (isTamed(target))
            return resolveTamedOption(source, target, selectorType);

        if (target instanceof IMob)
            return AbilityTargetingOption.HOSTILE_MOBS;

        if (isNeutral(target))
            return AbilityTargetingOption.NEUTRAL_MOBS;

        if (target.isCreatureType(EnumCreatureType.monster, false))
            return AbilityTargetingOption.HOSTILE_MOBS;

        if (target instanceof INpc || target instanceof EntityGolem || target.isCreatureType(EnumCreatureType.creature, false)
                || target.isCreatureType(EnumCreatureType.ambient, false) || target.isCreatureType(EnumCreatureType.waterCreature, false))
            return AbilityTargetingOption.PEACEFUL_MOBS;

        return selectorType == SelectorType.BENEFICIAL ? AbilityTargetingOption.PEACEFUL_MOBS : AbilityTargetingOption.HOSTILE_MOBS;
    }

    /**
     * 1.7.10 has no NeutralMob interface: these vanilla mobs only attack when provoked.
     */
    private static boolean isNeutral(EntityLivingBase target) {
        return target instanceof EntityPigZombie || target instanceof EntityEnderman || target instanceof EntityWolf || target instanceof EntityIronGolem;
    }

    private static boolean canHarmVanillaPlayer(@Nullable Entity source, EntityLivingBase target) {
        if (!(target instanceof EntityPlayer targetPlayer))
            return true;

        var sourcePlayer = getPlayerOrOwner(source);

        return sourcePlayer.isEmpty() || sourcePlayer.get().canAttackPlayer(targetPlayer);
    }

    private static boolean isSelfTarget(@Nullable Entity source, EntityLivingBase target) {
        if (source == null)
            return false;

        if (source.getUniqueID().equals(target.getUniqueID()))
            return true;

        var sourceOwner = getOwningPlayerId(source);

        return sourceOwner.isPresent() && sourceOwner.get().equals(target.getUniqueID());
    }

    private static AbilityTargetingOption resolvePlayerOption(@Nullable Entity source, EntityLivingBase target) {
        if (source == null)
            return AbilityTargetingOption.OTHER_TEAM_PLAYERS;

        if (areAllied(source, target))
            return AbilityTargetingOption.TEAM_PLAYERS;

        return AbilityTargetingOption.OTHER_TEAM_PLAYERS;
    }

    private static AbilityTargetingOption resolveTamedOption(@Nullable Entity source, EntityLivingBase target, SelectorType selectorType) {
        if (selectorType == SelectorType.HARMFUL)
            return AbilityTargetingOption.TAMED_CREATURES;

        var sourcePlayer = source == null ? Optional.<UUID>empty() : getPlayerOrOwnerId(source);
        var targetOwner = getOwningPlayerId(target);

        if (sourcePlayer.isPresent() && targetOwner.isPresent()) {
            if (sourcePlayer.get().equals(targetOwner.get()))
                return AbilityTargetingOption.OWN_TAMED_CREATURES;

            if (AbilityTargetingApi.areAllied(source, target))
                return AbilityTargetingOption.ALLIED_TAMED_CREATURES;
        }

        return AbilityTargetingOption.PEACEFUL_MOBS;
    }

    private static boolean isTamed(Entity entity) {
        return entity instanceof EntityTameable tamable && tamable.isTamed() || getOwningPlayerId(entity).isPresent();
    }

    private static Optional<UUID> getPlayerOrOwnerId(Entity entity) {
        var player = getPlayerId(entity);

        return player.isPresent() ? player : getOwningPlayerId(entity);
    }

    private static Optional<EntityPlayer> getPlayerOrOwner(@Nullable Entity entity) {
        if (entity instanceof EntityPlayer player)
            return Optional.of(player);

        if (entity instanceof IEntityOwnable ownable && ownable.getOwner() instanceof EntityPlayer owner)
            return Optional.of(owner);

        return Optional.empty();
    }

    private static Optional<UUID> getPlayerId(Entity entity) {
        return entity instanceof EntityPlayer ? Optional.of(entity.getUniqueID()) : Optional.empty();
    }

    public static Optional<UUID> getOwningPlayerId(Entity entity) {
        if (!(entity instanceof IEntityOwnable ownable))
            return Optional.empty();

        var owner = ownable.func_152113_b();

        if (owner == null || owner.isEmpty())
            return Optional.empty();

        try {
            return Optional.of(UUID.fromString(owner));
        } catch (IllegalArgumentException e) {
            return Optional.empty();
        }
    }
}
