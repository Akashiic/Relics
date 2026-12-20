package it.hurts.sskirillss.relics.items.relics.back;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.api.events.relic.abilities.ability.AbilityModeSwitchEvent;
import it.hurts.sskirillss.relics.api.relics.AbilityMetricTemplate;
import it.hurts.sskirillss.relics.api.relics.AbilityStatisticTemplate;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.VisibilityState;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourceTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatStackingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.SelectorType;
import it.hurts.sskirillss.relics.entities.relic.midnight_mantle.ConstellationStarEntity;
import it.hurts.sskirillss.relics.entities.relic.midnight_mantle.FallingStarEntity;
import it.hurts.sskirillss.relics.init.*;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.ServerScheduler;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.util.IIcon;
import net.minecraft.client.renderer.texture.IIconRegister;
import cpw.mods.fml.relauncher.SideOnly;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityCreature;
import net.minecraft.world.EnumSkyBlock;
import it.hurts.sskirillss.relics.entities.compat.HitResult;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHealEvent;
import it.hurts.sskirillss.relics.api.events.living.LivingIncomingDamageEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import it.hurts.sskirillss.relics.utils.SlotContext;

public class MidnightMantleItem extends WearableRelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        var fullMoonStacking = AbilityStatStackingTemplate.builder(StatStackingType.MULTIPLICATIVE)
                .condition(ability -> ability.getMode().equals("full_moon"))
                .build();
        var newMoonStacking = AbilityStatStackingTemplate.builder(StatStackingType.MULTIPLICATIVE)
                .condition(ability -> ability.getMode().equals("new_moon"))
                .build();

        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("phase")
                                .modes("full_moon", "new_moon")
                                .rankModifier(1, "switch")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("attack_damage")
                                        .stacking(fullMoonStacking)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.50008D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("attack_speed")
                                        .stacking(fullMoonStacking)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.50008D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("max_health")
                                        .stacking(newMoonStacking)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1.4999D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("health_regeneration")
                                        .stacking(newMoonStacking)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1.4999D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(5D, 10D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 120D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("modifier")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1.50001D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("health_regeneration")
                                                .modeVisibilityState("full_moon", VisibilityState.HIDDEN)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("damage_dealing")
                                                .modeVisibilityState("new_moon", VisibilityState.HIDDEN)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("duration_new_moon")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .modeVisibilityState("full_moon", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("duration_full_moon")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .modeVisibilityState("new_moon", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("additional_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .modeVisibilityState("new_moon", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("health_regeneration")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .modeVisibilityState("full_moon", VisibilityState.HIDDEN)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 6, 10).star(1, 16, 10).star(2, 6, 21).star(3, 16, 21)
                                        .link(0, 1).link(1, 3).link(3, 2).link(2, 0)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("invisibility")
                                .requiredLevel(5)
                                .rankModifier(3, "strike")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("brightness")
                                        .stacking(StatStackingType.PARALLEL)
                                        .thresholdValue(0D, 1D)
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.74995D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("cooldown")
                                        .stacking(StatStackingType.PARALLEL)
                                        .thresholdValue(0D, Double.MAX_VALUE)
                                        .initialValue(15D, 10D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1.002D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("damage")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.MULTIPLICATIVE)
                                                .condition(ability -> ability.getRankModifierData("strike").isEnabled())
                                                .build())
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.50008D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("being_invisible")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("damage_dealing")
                                                .rankModifierVisibilityState("strike", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("additional_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("strike", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 11, 6).star(1, 11, 10).star(2, 3, 16).star(3, 11, 16).star(4, 19, 16).star(5, 11, 21).star(6, 11, 25)
                                        .link(3, 1).link(3, 2).link(3, 4).link(3, 5).link(1, 4).link(4, 5).link(5, 2).link(2, 1).link(1, 0).link(5, 6).build())
                                .build())
                        .ability(AbilityTemplate.builder("constellation")
                                .requiredLevel(10)
                                .rankModifier(5, "stun")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("star_chance")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.1D, 0.2D)
                                        .thresholdValue(0D, 1D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 0.90001D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("constellation_radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .thresholdValue(0D, Double.MAX_VALUE)
                                        .initialValue(5D, 7D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 25.018D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("tremor_duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.25D, 1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 9.998D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("explosion_radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 7.501D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("explosion_damage")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 49.99D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("star_lifetime")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(10D, 15D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 120.0225D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("stun_duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 2.5D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 10.00004D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 17, 4).star(1, 5, 9).star(2, 20, 15).star(3, 6, 20)
                                        .link(0, 1).link(1, 2).link(2, 3)
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("star_creation")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("star_tremor")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("star_damage")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("total_stars")
                                                .formatValue((value) -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("star_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("star_stun")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("stun", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("starfall")
                                .requiredLevel(15)
                                .rankModifier(7, "bounce")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("chance")
                                        .stacking(StatStackingType.PARALLEL)
                                        .thresholdValue(0D, 1D)
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.7505D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 2D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 9.997D)
                                        .rounding(Math::round)
                                        .build())
                                .stat(AbilityStatTemplate.builder("damage")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 4.999D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("stun")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 10.00125D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("bounce_chance")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.05D, 0.15D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.4998D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 11, 4).star(1, 3, 11).star(2, 11, 11).star(3, 19, 11).star(4, 11, 18).star(5, 17, 21).star(6, 12, 23).star(7, 8, 26)
                                        .link(2, 0).link(2, 1).link(2, 3).link(2, 4).link(0, 3).link(3, 4).link(4, 1).link(1, 0).link(4, 6).link(6, 5).link(6, 7)
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("star_creation")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("shockwave_hit")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("star_bounce")
                                                .rankModifierVisibilityState("bounce", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("total_stars")
                                                .formatValue((value) -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("shockwave_targets")
                                                .formatValue((value) -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("shockwave_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("shockwave_stun")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("star_bounces")
                                                .formatValue((value) -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .rankModifierVisibilityState("bounce", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(1000)
                        .maxRank(7)
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.THE_END, LootEntries.END_LIKE)
                        .build())
                .build();
    }


    public int getInvisibilityCooldown(ItemStack stack) {
        return RelicsDataComponents.MIDNIGHT_MANTLE_INVISIBILITY_COOLDOWN.getOrDefault(stack, 0);
    }

    public void setInvisibilityCooldown(ItemStack stack, int cooldown) {
        RelicsDataComponents.MIDNIGHT_MANTLE_INVISIBILITY_COOLDOWN.set(stack, cooldown);
    }

    public void addInvisibilityCooldown(ItemStack stack, int cooldown) {
        this.setInvisibilityCooldown(stack, this.getInvisibilityCooldown(stack) + cooldown);
    }

    public int getStarfallCooldown(ItemStack stack) {
        return RelicsDataComponents.MIDNIGHT_MANTLE_STARFALL_COOLDOWN.getOrDefault(stack, 0);
    }

    public void setStarfallCooldown(ItemStack stack, int cooldown) {
        RelicsDataComponents.MIDNIGHT_MANTLE_STARFALL_COOLDOWN.set(stack, Math.max(cooldown, 0));
    }

    public void addStarfallCooldown(ItemStack stack, int cooldown) {
        this.setStarfallCooldown(stack, this.getStarfallCooldown(stack) + cooldown);
    }

    public int getPhaseDuration(ItemStack stack) {
        return RelicsDataComponents.MIDNIGHT_MANTLE_PHASE_DURATION.getOrDefault(stack, 0);
    }

    public void setPhaseDuration(ItemStack stack, int duration) {
        RelicsDataComponents.MIDNIGHT_MANTLE_PHASE_DURATION.set(stack, Math.max(duration, 0));
    }

    public void addPhaseDuration(ItemStack stack, int duration) {
        this.setPhaseDuration(stack, this.getPhaseDuration(stack) + duration);
    }

    public double getModeEffectiveness(EntityLivingBase entity, ItemStack stack) {
        var phase = this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("phase");

        if (!phase.isAvailable())
            return 0D;

        var mode = phase.getMode();
        var level = entity.worldObj;

        if (mode.isEmpty() || level.isDaytime())
            return 0;

        var newMoonPhase = 4;
        var selectedPhase = mode.equals("new_moon") ? newMoonPhase : 0;
        var currentPhase = level.provider.getMoonPhase(level.getWorldInfo().getWorldTime());

        var directDistance = Math.abs(currentPhase - selectedPhase);
        var wrappedDistance = 8 - directDistance;
        var minDistance = Math.min(directDistance, wrappedDistance);

        var effectiveness = 1 - (minDistance / 4D);

        if (phase.getRankModifierData("switch").isEnabled() && this.getPhaseDuration(stack) > 0)
            effectiveness *= 1F + phase.getStatData("modifier").getValue();

        return effectiveness;
    }

    private double getPhaseBonus(EntityLivingBase entity, ItemStack stack, double contribution) {
        return contribution * getModeEffectiveness(entity, stack);
    }

    public boolean canHideInTheDarkness(EntityLivingBase entity, ItemStack stack) {
        var level = entity.worldObj;
        var pos = BlockPos.of(entity);

        var blockBrightness = level.getSavedLightValue(EnumSkyBlock.Block, pos.getX(), pos.getY(), pos.getZ());
        var skyBrightness = level.getSavedLightValue(EnumSkyBlock.Sky, pos.getX(), pos.getY(), pos.getZ());
        var maxBrightness = 15D;
        var skyDarken = level.skylightSubtracted;
        var maxSkyDarken = 11D;

        var brightness = ((1D - (skyDarken / maxSkyDarken)) * skyBrightness + blockBrightness) / maxBrightness;

        return brightness <= this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("invisibility").getStatData("brightness").getValue();
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        var entity = slotContext.entity();
        var level = entity.worldObj;

        if (level.isRemote)
            return;

        if (this.getStarfallCooldown(stack) > 0)
            this.addStarfallCooldown(stack, -1);

        var phase = this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("phase");

        if (phase.isAvailable()) {
            var mode = phase.getMode();

            if (!mode.isEmpty()) {
                if (entity.ticksExisted % 20 == 0)
                    phase.getStatisticData().getMetricData("duration_" + mode).addValue(1);

                var attackSpeed = mode.equals("full_moon") ? getPhaseBonus(entity, stack, phase.getStatData("attack_speed").getStackedValue()) : 0D;
                var maxHealth = mode.equals("new_moon") ? getPhaseBonus(entity, stack, phase.getStatData("max_health").getStackedValue()) : 0D;

                // WIP(attack cooldown): 1.7.10 has no attack cooldown, so the Full Moon attack speed bonus is kept on
                // the attribute but changes nothing; the damage bonus works.
                EntityUtils.resetAttribute(entity, RelicsAttributes.ATTACK_SPEED,
                        (float) attackSpeed,
                        RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                        EntityUtils.getAttributeId(slotContext, stack, RelicsAttributes.ATTACK_SPEED, "phase"));
                EntityUtils.resetAttribute(entity, RelicsAttributes.MAX_HEALTH,
                        (float) maxHealth,
                        RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                        EntityUtils.getAttributeId(slotContext, stack, RelicsAttributes.MAX_HEALTH, "phase"));
            }

            if (phase.getRankModifierData("switch").isEnabled() && this.getPhaseDuration(stack) > 0)
                this.addPhaseDuration(stack, -1);
        }

        if (this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("invisibility").isAvailable()) {
            var cooldown = this.getInvisibilityCooldown(stack);

            if (cooldown > 0) {
                if (WorldUtils.getEntitiesOfClass(level, EntityLiving.class, entity.boundingBox.expand(16, 16, 16)).stream().noneMatch(mob -> isTargetedBy(mob, entity) && mob.canEntityBeSeen(entity)))
                    this.addInvisibilityCooldown(stack, -1);
            } else if (this.canHideInTheDarkness(entity, stack)) {
                entity.addPotionEffect(Effects.instance(RelicsMobEffects.VANISHING, 5, 0, false, false));

                if (entity.ticksExisted % 20 == 0) {
                    this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("invisibility").getStatisticData().getMetricData("duration").addValue(1);

                    this.getRelicData(entity, stack).getLevelingData().addExperience("invisibility", "being_invisible", 1);
                }
            }
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        super.onUnequip(slotContext, newStack, stack);

        if (ItemUtils.item(stack) == ItemUtils.item(newStack))
            return;

        var entity = slotContext.entity();

        EntityUtils.removeAttribute(entity, RelicsAttributes.ATTACK_SPEED, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                EntityUtils.getAttributeId(slotContext, stack, RelicsAttributes.ATTACK_SPEED, "phase"));
        EntityUtils.removeAttribute(entity, RelicsAttributes.MAX_HEALTH, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL,
                EntityUtils.getAttributeId(slotContext, stack, RelicsAttributes.MAX_HEALTH, "phase"));
    }

    @EventBusSubscriber
    public static class CommonEvents {
        private static void onInteract(EntityLivingBase entity) {
            if (entity.worldObj.isRemote)
                return;

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "invisibility")) {
                var stack = entry.stack();
                var relic = (MidnightMantleItem) entry.relic();

                ServerScheduler.schedule(1, () -> relic.setInvisibilityCooldown(stack, (int) (relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("invisibility").getStatData("cooldown").getValue() * 20)));
            }
        }

        @SubscribeEvent
        public static void onLivingHeal(LivingHealEvent event) {
            var entity = event.entityLiving;
            var level = entity.worldObj;

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "phase", data -> data.getMode().equals("new_moon"))) {
                var relic = (MidnightMantleItem) entry.relic();

                var heal = event.amount * relic.getPhaseBonus(entity, entry.stack(), entry.stackedStat("health_regeneration"));

                event.amount = (float) (event.amount + heal);

                if (!entity.worldObj.isRemote) {
                    entry.addMetric("health_regeneration", heal);
                    entry.addExperience("health_regeneration", heal);
                }
            }
        }

        @SubscribeEvent
        public static void onLivingHurt1(LivingIncomingDamageEvent event) {
            if (!(event.getSource().getEntity() instanceof EntityLivingBase entity))
                return;

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "phase", data -> data.getMode().equals("full_moon"))) {
                var relic = (MidnightMantleItem) entry.relic();

                if (!TargetingUtils.canHarm(entity, event.getEntity(), entry.stack(), "phase"))
                    continue;

                var damage = event.getAmount() * relic.getPhaseBonus(entity, entry.stack(), entry.stackedStat("attack_damage"));

                event.setAmount((float) (event.getAmount() + damage));

                if (!entity.worldObj.isRemote) {
                    entry.addMetric("additional_damage", damage);

                    if (damage > 0) {
                        var experience = entity.getRNG().nextInt((int) (damage + 1));

                        if (experience > 0)
                            entry.addExperience("damage_dealing", experience);
                    }
                }
            }
        }

        @SubscribeEvent
        public static void onLivingHurt2(LivingIncomingDamageEvent event) {
            if (!(event.getSource().getEntity() instanceof EntityLivingBase entity))
                return;

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "invisibility").withRank("strike")) {
                var stack = entry.stack();
                var relic = (MidnightMantleItem) entry.relic();

                if (relic.getInvisibilityCooldown(stack) > 0 || !relic.canHideInTheDarkness(entity, stack))
                    continue;

                if (!TargetingUtils.canHarm(entity, event.getEntity(), stack, "invisibility"))
                    continue;

                var damage = event.getAmount() * entry.stackedStat("damage");

                event.setAmount((float) (event.getAmount() + damage));

                if (!entity.worldObj.isRemote) {
                    entry.addMetric("additional_damage", damage);
                    entry.addExperience("damage_dealing", 1);
                }

                relic.setInvisibilityCooldown(stack, (int) entry.stat("cooldown"));
            }
        }

        @SubscribeEvent
        public static void onLivingHurt3(LivingIncomingDamageEvent event) {
            CommonEvents.onInteract(event.getEntity());
        }

        @SubscribeEvent
        public static void onRightClick(PlayerInteractEvent event) {
            // Upstream's RightClickBlock and RightClickItem.
            if (event.action != PlayerInteractEvent.Action.LEFT_CLICK_BLOCK)
                CommonEvents.onInteract(event.entityPlayer);
        }

        @SubscribeEvent
        public static void onBlockBreakAttempt(PlayerEvent.BreakSpeed event) {
            CommonEvents.onInteract(event.entityPlayer);
        }

        @SubscribeEvent
        public static void onAttackEntity(AttackEntityEvent event) {
            CommonEvents.onInteract(event.entityPlayer);
        }

        @SubscribeEvent
        public static void onItemToss(ItemTossEvent event) {
            CommonEvents.onInteract(event.player);
        }

        @SubscribeEvent
        public static void onItemPickup(EntityItemPickupEvent event) {
            CommonEvents.onInteract(event.entityPlayer);
        }

        @SubscribeEvent
        public static void onAbilityModeSwitch(AbilityModeSwitchEvent event) {
            var entity = event.getBearer();

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "phase").withRank("switch"))
                ((MidnightMantleItem) entry.relic()).setPhaseDuration(entry.stack(), (int) entry.stat("duration") * 20);
        }

        @SubscribeEvent
        public static void onLivingHurt4(LivingDamageEvent.Post event) {
            if (event.getOriginalDamage() < 1D || !(event.getSource().getEntity() instanceof EntityLivingBase source))
                return;

            var entity = event.getEntity();

            if (source.getUniqueID().toString().equals(entity.getUniqueID().toString()))
                return;

            var level = entity.worldObj;
            var random = level.rand;

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "constellation")) {
                var stack = entry.stack();
                var relic = (MidnightMantleItem) entry.relic();

                if (random.nextDouble() > entry.stat("star_chance"))
                    continue;

                var star = new ConstellationStarEntity(RelicsEntities.CONSTELLATION_STAR.get(), level);

                star.setDeltaMovement(MathUtils.randomFloat(random) * 0.5F, 0.1F + random.nextFloat() * 0.1F, MathUtils.randomFloat(random) * 0.5F);
                star.setConstellationRadius((float) entry.stat("constellation_radius"));
                star.setExplosionRadius((float) entry.stat("explosion_radius"));
                star.setDamage((float) entry.stat("explosion_damage"));
                star.setTremor((float) entry.stat("tremor_duration"));
                star.setLifetime((int) entry.stat("star_lifetime"));
                star.setFlawless(relic.getRelicData(entity, stack).isVisuallyFlawless());
                star.setPos(Vec3.eyePosition(entity));
                star.setOwner(entity);
                star.setStack(stack);

                if (entry.rank("stun"))
                    star.setStun((float) entry.stat("stun_duration"));

                level.spawnEntityInWorld(star);

                if (!level.isRemote) {
                    entry.addMetric("total_stars", 1);
                    entry.addExperience("star_creation", 1);
                }
            }
        }

        @SubscribeEvent
        public static void onLivingHurt5(LivingIncomingDamageEvent event) {
            if (event.getAmount() < 1D || !(event.getSource().getEntity() instanceof EntityLivingBase entity))
                return;

            var target = event.getEntity();

            if (target.getUniqueID().toString().equals(entity.getUniqueID().toString()))
                return;

            var level = entity.worldObj;
            var random = level.rand;

            for (var entry : RelicStacks.of(entity, RelicsItems.MIDNIGHT_MANTLE.get(), "starfall")) {
                var stack = entry.stack();
                var relic = (MidnightMantleItem) entry.relic();

                if (relic.getStarfallCooldown(stack) > 0 || random.nextFloat() > entry.stat("chance"))
                    continue;

                var pos = new Vec3(target.posX + MathUtils.randomFloat(random) * 10, target.boundingBox.minY + 25 + random.nextInt(25), target.posZ + MathUtils.randomFloat(random) * 10);

                if (level.func_147447_a(pos.toVanilla(), Vec3.position(target).toVanilla(), false, true, false) != null)
                    continue;

                var motion = Vec3.position(target).subtract(pos).normalize().scale(2F);

                var star = new FallingStarEntity(RelicsEntities.FALLING_STAR.get(), level);

                star.setDamage((float) (event.getAmount() * entry.stat("damage")));
                star.setRadius((int) entry.stat("radius"));
                star.setStun((int) (entry.stat("stun") * 20));
                star.setFlawless(relic.getRelicData(entity, stack).isVisuallyFlawless());
                star.setDeltaMovement(motion);
                star.setOwner(entity);
                star.setStack(stack);
                star.setPos(pos);

                if (entry.rank("bounce"))
                    star.setBounceChance((float) entry.stat("bounce_chance"));

                level.spawnEntityInWorld(star);
                relic.setStarfallCooldown(stack, 20);

                if (!level.isRemote) {
                    entry.addMetric("total_stars", 1);
                    entry.addExperience("star_creation", 1);
                }
            }
        }
    }

    private static boolean isTargetedBy(EntityLiving mob, EntityLivingBase entity) {
        return mob.getAttackTarget() == entity || mob instanceof EntityCreature creature && creature.getEntityToAttack() == entity;
    }

    @SideOnly(Side.CLIENT)
    private IIcon[] phaseIcons;

    /**
     * New moon and full moon textures (upstream's {@code relics:phase} item property).
     */
    @Override
    @SideOnly(Side.CLIENT)
    public void registerIcons(IIconRegister register) {
        var base = this.getIconString();

        this.phaseIcons = new IIcon[]{
                register.registerIcon(base + "_new_moon"), register.registerIcon(base + "_full_moon"),
                register.registerIcon(base + "_new_moon_flawless"), register.registerIcon(base + "_full_moon_flawless")};

        this.itemIcon = this.phaseIcons[0];
    }

    @Override
    @SideOnly(Side.CLIENT)
    public IIcon getIconIndex(ItemStack stack) {
        if (this.phaseIcons == null)
            return super.getIconIndex(stack);

        var fullMoon = this.getRelicData(null, stack).getAbilitiesData().getAbilityData("phase").getMode().equals("full_moon");

        return this.phaseIcons[(fullMoon ? 1 : 0) + (this.isRenderedFlawless(stack) ? 2 : 0)];
    }
}
