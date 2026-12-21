package it.hurts.sskirillss.relics.items.relics.back;

import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.api.relics.AbilityMetricTemplate;
import it.hurts.sskirillss.relics.api.relics.AbilityStatisticTemplate;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import it.hurts.sskirillss.relics.api.relics.VisibilityState;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourceTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStackingType;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.SelectorType;
import it.hurts.sskirillss.relics.api.relics.synergies.SynergyTemplate;
import it.hurts.sskirillss.relics.api.relics.synergies.conditions.AbilityConditionTemplate;
import it.hurts.sskirillss.relics.api.relics.synergies.conditions.RelicConditionTemplate;
import it.hurts.sskirillss.relics.api.relics.synergies.stats.SynergyStatTemplate;
import it.hurts.sskirillss.relics.entities.GlitchyIllusionEntity;
import it.hurts.sskirillss.relics.init.*;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.entity.player.EntityPlayerMP;
import it.hurts.sskirillss.relics.client.compat.SoundEvents;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import net.minecraft.entity.player.EntityPlayer;
import it.hurts.sskirillss.relics.entities.compat.ModernProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.entity.Entity;
import it.hurts.sskirillss.relics.entities.compat.ProjectileCompat;
import net.minecraft.entity.EntityLiving;
import net.minecraft.util.DamageSource;
import net.minecraftforge.client.event.RenderBlockOverlayEvent;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import it.hurts.sskirillss.relics.api.events.living.LivingIncomingDamageEvent;
import it.hurts.sskirillss.relics.utils.SlotContext;

public class GlitchyMantleItem extends WearableRelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("distortion")
                                .rankModifier(1, "disorientation")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("miss_chance")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.5D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100D, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("miss")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("misses")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 13, 25).star(1, 8, 25).star(2, 8, 18).star(3, 15, 19).star(4, 10, 10)
                                        .link(1, 2).link(2, 4).link(4, 3).link(3, 0)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("illusion")
                                .rankModifier(3, "echo")
                                .modes("enabled", "disabled")
                                .requiredLevel(5)
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("interval")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(15D, 10D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(2.5D, 5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 10D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("stun")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("stun_radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("echo_radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.5D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100D, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("creation")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("detonation")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("echo_attack")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .rankModifierVisibilityState("echo", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("illusions")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("target_detonations")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("owner_detonations")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_dealt")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .rankModifierVisibilityState("echo", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("stun_duration")
                                                .formatValue(value -> MathUtils.formatTime(value.intValue()))
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("echo_attacks")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .rankModifierVisibilityState("echo", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 7, 28).star(1, 3, 24).star(2, 7, 19).star(3, 14, 25).star(4, 2, 17).star(5, 4, 9).star(6, 10, 11).star(7, 11, 15).star(8, 13, 5).star(9, 17, 8).star(10, 17, 12).star(11, 6, 13)
                                        .link(0, 1).link(1, 2).link(2, 3).link(2, 11).link(11, 4).link(11, 6).link(6, 7).link(11, 5).link(5, 8).link(6, 9).link(7, 10)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("glitch")
                                .rankModifier(5, "phase")
                                .modes("enabled", "disabled")
                                .requiredLevel(10)
                                .stat(AbilityStatTemplate.builder("stability_time")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 10D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("fall_damage")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(2.5D, 2D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.25D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100D, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("phase_time")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(2.5D, 5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 10D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("air_walking")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("phasing")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .rankModifierVisibilityState("phase", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("forced_falls")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("solid_air_duration")
                                                .formatValue(value -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("phase_rollbacks")
                                                .formatValue(value -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .rankModifierVisibilityState("phase", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("phase_duration")
                                                .formatValue(value -> MathUtils.formatTime(value.intValue()))
                                                .rankModifierVisibilityState("phase", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 10, 28).star(1, 1, 18).star(2, 20, 19).star(3, 20, 13).star(4, 17, 10).star(5, 10, 16).star(6, 5, 13).star(7, 17, 6).star(8, 14, 2).star(9, 7, 4).star(10, 10, 8)
                                        .link(1, 0).link(0, 2).link(2, 3).link(3, 4).link(4, 5).link(5, 6).link(7, 4).link(7, 8).link(8, 9).link(6, 10).link(10, 9).link(1, 6)
                                        .build())
                                .build())
                        .synergy(SynergyTemplate.builder("electricity")
                                .modes("enabled", "disabled")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(SynergyStatTemplate.builder("damage")
                                        .stacking(StatStackingType.ADDITIVE)
                                        .thresholdValue(2.5D, 10D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .condition(RelicConditionTemplate.builder(RelicsItems.GLITCHY_MANTLE::get)
                                        .container(RelicsRelicContainers.BAUBLES.get())
                                        .condition(AbilityConditionTemplate.builder("illusion")
                                                .build())
                                        .build())
                                .condition(RelicConditionTemplate.builder(RelicsItems.JELLYFISH_NECKLACE::get)
                                        .container(RelicsRelicContainers.BAUBLES.get())
                                        .condition(AbilityConditionTemplate.builder("shock")
                                                .build())
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.END_LIKE)
                        .entry(LootEntries.THE_END)
                        .build())
                .build();
    }

    public int getStandTicks(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_STAND_TICKS.getOrDefault(stack, 0);
    }

    public void setStandTicks(ItemStack stack, int ticks) {
        RelicsDataComponents.GLITCHY_MANTLE_STAND_TICKS.set(stack, Math.max(0, ticks));
    }

    public void addStandTicks(ItemStack stack, int ticks) {
        this.setStandTicks(stack, this.getStandTicks(stack) + ticks);
    }

    public boolean isForcedFall(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL.getOrDefault(stack, false);
    }

    public void setForcedFall(ItemStack stack, boolean state) {
        RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL.set(stack, state);

        if (!state)
            RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_PENDING.remove(stack);
    }

    public double getForcedFallStartY(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_START_Y.getOrDefault(stack, 0D);
    }

    public void setForcedFallStartY(ItemStack stack, double y) {
        RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_START_Y.set(stack, y);
    }

    public int getPhaseTicks(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_PHASE_TICKS.getOrDefault(stack, 0);
    }

    public void setPhaseTicks(ItemStack stack, int ticks) {
        RelicsDataComponents.GLITCHY_MANTLE_PHASE_TICKS.set(stack, Math.max(0, ticks));
    }

    public void addPhaseTicks(ItemStack stack, int ticks) {
        this.setPhaseTicks(stack, this.getPhaseTicks(stack) + ticks);
    }

    public long getLastAirTick(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_LAST_AIR_TICK.getOrDefault(stack, Long.MIN_VALUE);
    }

    public void setLastAirTick(ItemStack stack, long tick) {
        RelicsDataComponents.GLITCHY_MANTLE_LAST_AIR_TICK.set(stack, tick);
    }

    public long getLastPhaseTick(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_LAST_PHASE_TICK.getOrDefault(stack, Long.MIN_VALUE);
    }

    public void setLastPhaseTick(ItemStack stack, long tick) {
        RelicsDataComponents.GLITCHY_MANTLE_LAST_PHASE_TICK.set(stack, tick);
    }

    public Vec3 getLastSafePosition(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_LAST_SAFE_POS.getOrDefault(stack, Vec3.ZERO);
    }

    public void setLastSafePosition(ItemStack stack, Vec3 pos) {
        RelicsDataComponents.GLITCHY_MANTLE_LAST_SAFE_POS.set(stack, pos);
    }

    public int getIllusionCooldown(ItemStack stack) {
        return RelicsDataComponents.GLITCHY_MANTLE_ILLUSION_COOLDOWN.getOrDefault(stack, 0);
    }

    public void setIllusionCooldown(ItemStack stack, int cooldown) {
        RelicsDataComponents.GLITCHY_MANTLE_ILLUSION_COOLDOWN.set(stack, Math.max(0, cooldown));
    }

    public void addIllusionCooldown(ItemStack stack, int cooldown) {
        this.setIllusionCooldown(stack, this.getIllusionCooldown(stack) + cooldown);
    }

    private static boolean areEyesInsideCollidingBlock(EntityLivingBase entity) {
        var level = entity.worldObj;
        var pos = BlockPos.containing(Vec3.eyePosition(entity));

        return level.getBlock(pos.getX(), pos.getY(), pos.getZ()).getCollisionBoundingBoxFromPool(level, pos.getX(), pos.getY(), pos.getZ()) != null;
    }

    private static boolean isMovingHorizontally(EntityLivingBase entity) {
        var knownMovement = KnownMovement.of(entity).multiply(1D, 0D, 1D).lengthSqr();

        return knownMovement > 1.0E-4D;
    }

    /**
     * The last entity asked on this thread, the tick it was asked at and its collision state. Block collisions run on
     * the client and the integrated server's threads at once in singleplayer, and every block one entity's move touches
     * comes in a row: a memo per thread answers those without a lock or a map lookup.
     */
    private static final ThreadLocal<CollisionMemo> COLLISION_MEMO = ThreadLocal.withInitial(CollisionMemo::new);

    /**
     * For block collisions: bit 1 walks on air, bit 2 phases through solid blocks, looked up once per entity and tick.
     */
    public static int collisionState(EntityLivingBase entity) {
        var time = entity.worldObj.getTotalWorldTime();
        var memo = COLLISION_MEMO.get();

        if (memo.time == time && memo.entity.get() == entity)
            return memo.state;

        var state = (canWalkOnAir(entity) ? 1 : 0) | (canPhase(entity) ? 2 : 0);

        memo.entity = new java.lang.ref.WeakReference<>(entity);
        memo.time = time;
        memo.state = state;

        return state;
    }

    private static final class CollisionMemo {
        java.lang.ref.WeakReference<EntityLivingBase> entity = new java.lang.ref.WeakReference<>(null);
        long time = Long.MIN_VALUE;
        int state;
    }

    public static boolean canWalkOnAir(EntityLivingBase entity) {
        return RelicStacks.lookup(entity, RelicsItems.GLITCHY_MANTLE.get(), "glitch").located().getEntries().stream()
                .anyMatch(entry -> ((GlitchyMantleItem) entry.relic()).canCollideWithAirLike(entity, entry.stack()));
    }

    public static boolean canPhase(EntityLivingBase entity) {
        return RelicStacks.lookup(entity, RelicsItems.GLITCHY_MANTLE.get(), "glitch").located().getEntries().stream()
                .anyMatch(entry -> ((GlitchyMantleItem) entry.relic()).canPhaseThroughBlocks(entity, entry.stack()));
    }

    private static RelicStacks activeGlitchMantles(EntityLivingBase entity) {
        return RelicStacks.of(entity, RelicsItems.GLITCHY_MANTLE.get(), "glitch", ability -> ability.getMode().equals("enabled"));
    }

    public boolean canCollideWithAirLike(EntityLivingBase entity, ItemStack stack) {
        return this.isGlitchEnabled(entity, stack) && !entity.isSneaking() && !this.isForcedFall(stack);
    }

    public boolean canPhaseThroughBlocks(EntityLivingBase entity, ItemStack stack) {
        return this.isGlitchEnabled(entity, stack)
                && !this.isForcedFall(stack)
                && this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("glitch").getRankModifierData("phase").isEnabled();
    }

    public boolean isGlitchEnabled(EntityLivingBase entity, ItemStack stack) {
        var ability = this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("glitch");

        return ability.isAvailable() && ability.getMode().equals("enabled");
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);

        if (!(slotContext.entity() instanceof EntityLivingBase entity))
            return;

        var level = entity.worldObj;
        var belowState = BlockState.of(level, BlockPos.containing(entity.posX, entity.boundingBox.minY - 0.5D, entity.posZ));

        var ability = this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("glitch");
        var forcedFall = this.isForcedFall(stack);
        var onGround = entity.onGround;
        var glitchEnabled = this.isGlitchEnabled(entity, stack);

        if (!glitchEnabled) {
            this.setStandTicks(stack, 0);
            this.setForcedFall(stack, false);
            this.setPhaseTicks(stack, 0);
        } else {
            var stable = onGround && belowState.isAir() && !isMovingHorizontally(entity) && !entity.isSneaking();

            if (!forcedFall) {
                if (stable) {
                    this.addStandTicks(stack, 1);

                    if (this.getStandTicks(stack) >= (int) Math.max(1D, ability.getStatData("stability_time").getValue() * 20D)) {
                        this.setForcedFall(stack, true);
                        this.setForcedFallStartY(stack, entity.boundingBox.minY);
                        this.setStandTicks(stack, 0);

                        if (!level.isRemote && !canWalkOnAir(entity))
                            RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_PENDING.set(stack, true);
                    }
                } else {
                    this.setStandTicks(stack, 0);
                }
            } else if (!level.isRemote && RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_PENDING.getOrDefault(stack, false)) {
                if (entity.isSneaking() || canWalkOnAir(entity))
                    RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_PENDING.remove(stack);
                else if (!onGround && entity.boundingBox.minY < this.getForcedFallStartY(stack)) {
                    RelicsDataComponents.GLITCHY_MANTLE_FORCED_FALL_PENDING.remove(stack);

                    ability.getStatisticData().getMetricData("forced_falls").addValue(1);
                }
            }

            if (this.isForcedFall(stack) && onGround && !belowState.isAir() && entity.fallDistance <= 0F)
                this.setForcedFall(stack, false);
        }

        if (level.isRemote)
            return;

        // Air that holds a player up is still air to the server's own fly check (World#checkBlockCollision looks at
        // materials), which kicks after 80 ticks of floating: tell it the player is standing.
        if (entity instanceof EntityPlayerMP player && player.playerNetServerHandler != null && this.canCollideWithAirLike(entity, stack))
            player.playerNetServerHandler.floatingTickCount = 0;

        var gameTime = level.getTotalWorldTime();

        if (glitchEnabled && belowState.isAir() && this.canCollideWithAirLike(entity, stack) && this.getLastAirTick(stack) != gameTime) {
            this.setLastAirTick(stack, gameTime);

            ability.getStatisticData().getMetricData("solid_air_duration").addValue(1D / 20D);

            if (isMovingHorizontally(entity))
                this.getRelicData(entity, stack).getLevelingData().addExperience("glitch", "air_walking", 1D / 20D);
        }

        var illusion = this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("illusion");

        if (illusion.isAvailable() && illusion.getMode().equals("enabled")) {
            if (this.getIllusionCooldown(stack) > 0) {
                this.addIllusionCooldown(stack, -1);
            } else {
                var look = Vec3.viewVector(entity).multiply(1D, 0D, 1D);
                var backward = look.lengthSqr() > 1.0E-6D ? look.normalize().scale(-0.95D) : Vec3.ZERO;
                var spawnPos = Vec3.position(entity).add(backward);
                var copy = new GlitchyIllusionEntity(RelicsEntities.GLITCHY_ILLUSION.get(), level);

                copy.setOwner(entity);
                copy.setLifetime((int) Math.max(1D, illusion.getStatData("duration").getValue() * 20D));
                copy.setStunDuration((int) Math.max(1D, illusion.getStatData("stun").getValue() * 20D));
                copy.setStunRadius((float) Math.max(0D, illusion.getStatData("stun_radius").getValue()));
                copy.setFlawless(this.getRelicData(entity, stack).isVisuallyFlawless());
                copy.setStack(stack);
                copy.setLocationAndAngles(spawnPos.x(), spawnPos.y(), spawnPos.z(), entity.rotationYaw, entity.rotationPitch);
                copy.setSnapshotXRot(entity.rotationPitch);

                if (WorldUtils.getEntitiesOfClass(level, GlitchyIllusionEntity.class, copy.boundingBox.expand(0.05D, 0.05D, 0.05D)).isEmpty()) {
                    level.spawnEntityInWorld(copy);

                    this.setIllusionCooldown(stack, (int) Math.max(1D, illusion.getStatData("interval").getValue() * 20D));
                    illusion.getStatisticData().getMetricData("illusions").addValue(1);
                    this.getRelicData(entity, stack).getLevelingData().addExperience("illusion", "creation", 1);
                }
            }
        } else {
            this.setIllusionCooldown(stack, 0);
        }

        if (glitchEnabled && ability.getRankModifierData("phase").isEnabled()) {
            var eyesInsideBlock = areEyesInsideCollidingBlock(entity);

            if (!eyesInsideBlock) {
                this.setLastSafePosition(stack, Vec3.position(entity));
                this.setPhaseTicks(stack, 0);
            } else {
                if (this.getLastPhaseTick(stack) != gameTime) {
                    this.setLastPhaseTick(stack, gameTime);

                    ability.getStatisticData().getMetricData("phase_duration").addValue(1D / 20D);
                    this.getRelicData(entity, stack).getLevelingData().addExperience("glitch", "phasing", 1D / 20D);
                }

                if (!level.isRemote)
                    entity.addPotionEffect(Effects.instance(RelicsMobEffects.GLITCH, 5, 0, false, false));

                this.addPhaseTicks(stack, 1);

                var limit = Math.max(1, (int) Math.round(ability.getStatData("phase_time").getValue() * 20D));

                if (this.getPhaseTicks(stack) > limit) {
                    var pos = this.getLastSafePosition(stack);

                    if (entity instanceof EntityPlayerMP serverPlayer)
                        serverPlayer.playerNetServerHandler.setPlayerLocation(pos.x(), pos.y(), pos.z(), entity.rotationYaw, entity.rotationPitch);
                    else
                        entity.setPositionAndUpdate(pos.x(), pos.y(), pos.z());

                    Vec3.setDeltaMovement(entity, Vec3.ZERO);

                    level.playSoundEffect(pos.x(), pos.y(), pos.z(), "mob.endermen.portal", 1F, 1F);

                    this.setPhaseTicks(stack, 0);
                    ability.getStatisticData().getMetricData("phase_rollbacks").addValue(1);
                }
            }
        }
    }

    @EventBusSubscriber
    public static class CommonEvents {
        private static final ThreadLocal<Boolean> ECHOING_ATTACK = ThreadLocal.withInitial(() -> false);

        @SubscribeEvent
        public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
            if (event.getEntity() instanceof EntityPlayer player && !player.worldObj.isRemote) {
                var attacker = event.getSource().getEntity() instanceof EntityLivingBase livingAttacker ? livingAttacker : null;

                if (attacker == null && event.getSource().getSourceOfDamage() instanceof Entity projectile && ProjectileCompat.isProjectile(projectile)
                        && ProjectileCompat.getOwner(projectile) instanceof EntityLivingBase projectileOwner) {
                    attacker = projectileOwner;
                }

                if (attacker != null && attacker != player) {
                    for (var entry : RelicStacks.forStat(player, RelicsItems.GLITCHY_MANTLE.get(), "distortion", "miss_chance")) {
                        if (player.getRNG().nextDouble() >= entry.stat("miss_chance"))
                            continue;

                        event.setCanceled(true);

                        player.addPotionEffect(Effects.instance(RelicsMobEffects.GLITCH, 10, 0, false, false));

                        entry.addMetric("misses", 1);
                        entry.addExperience("miss", 1);

                        if (entry.rank("disorientation") && TargetingUtils.canHarm(player, attacker, entry.stack(), "distortion")) {
                            var rotation = attacker.getRNG().nextFloat() * 360F;

                            if (attacker instanceof EntityPlayerMP serverAttacker)
                                serverAttacker.playerNetServerHandler.setPlayerLocation(serverAttacker.posX, serverAttacker.posY, serverAttacker.posZ, rotation, serverAttacker.rotationPitch);

                            attacker.rotationYaw = rotation;
                            attacker.rotationYawHead = rotation;
                            attacker.renderYawOffset = rotation;
                            attacker.prevRotationYaw = rotation;
                            attacker.prevRotationYawHead = rotation;
                            attacker.prevRenderYawOffset = rotation;

                            if (attacker instanceof EntityLiving mob) {
                                EntityUtils.forgetTarget(mob, player);

                                var radians = Math.toRadians(rotation);
                                var direction = new Vec3(-Math.sin(radians), 0D, Math.cos(radians));
                                var destination = Vec3.position(mob).add(direction.scale(3D));

                                mob.getNavigator().clearPathEntity();
                                mob.getNavigator().tryMoveToXYZ(destination.x(), destination.y(), destination.z(), 1D);
                            }
                        }

                        return;
                    }
                }
            }

            if (event.getSource() != DamageSource.inWall)
                return;

            var entity = event.getEntity();

            if (activeGlitchMantles(entity).any("phase"))
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onLivingFall(LivingFallEvent event) {
            var entity = event.entityLiving;

            var hasSafeFallMantle = false;

            for (var entry : activeGlitchMantles(entity)) {
                var stack = entry.stack();
                var relic = (GlitchyMantleItem) entry.relic();

                if (!relic.isForcedFall(stack)) {
                    hasSafeFallMantle = true;

                    continue;
                }

                var extraMultiplier = 1D + entry.stat("fall_damage");

                // Upstream multiplies the damage. 1.7.10 deals ceil(distance - 3), so the part past the 3 safe blocks
                // is scaled: a short drop stays harmless, as upstream.
                if (event.distance > 3F)
                    event.distance = (float) (3D + (event.distance - 3D) * extraMultiplier);

                relic.setForcedFall(stack, false);

                return;
            }

            if (hasSafeFallMantle)
                event.distance = 0F;
        }

        @SubscribeEvent
        public static void onLivingDamage(LivingDamageEvent.Pre event) {
            if (ECHOING_ATTACK.get() || !(event.getSource().getEntity() instanceof EntityPlayer source)) {
                return;
            }

            if (!"player".equals(event.getSource().getDamageType()) || event.getSource().getSourceOfDamage() != source)
                return;

            var target = event.getEntity();

            for (var entry : RelicStacks.of(source, RelicsItems.GLITCHY_MANTLE.get(), "illusion", data -> data.getMode().equals("enabled")).withRank("echo")) {
                var stack = entry.stack();
                var relic = (GlitchyMantleItem) entry.relic();
                var ability = entry.ability();

                var radius = RelicsAttributes.instance(source, RelicsAttributes.ENTITY_INTERACTION_RANGE).getAttributeValue() * ability.getStatData("echo_radius").getValue();
                var illusions = WorldUtils.getEntitiesOfClass(source.worldObj, GlitchyIllusionEntity.class, target.boundingBox.expand(radius, radius, radius), illusion -> illusion.getOwner() == source)
                        .stream()
                        .sorted(java.util.Comparator.comparingDouble(illusion -> illusion.getDistanceSqToEntity(target)))
                        .toList();

                if (illusions.isEmpty())
                    return;

                ECHOING_ATTACK.set(true);

                var damageDealt = 0D;

                try {
                    for (var illusion : illusions) {
                        illusion.startEchoAttack(target, source.getHeldItem());
                        target.hurtResistantTime = 0;

                        if (TargetingUtils.hurtEnemy(target, event.getSource(), event.getNewDamage(), stack, "illusion"))
                            damageDealt += event.getNewDamage();
                    }
                } finally {
                    ECHOING_ATTACK.set(false);
                }

                ability.getStatisticData().getMetricData("echo_attacks").addValue(illusions.size());
                ability.getStatisticData().getMetricData("damage_dealt").addValue(damageDealt);
                relic.getRelicData(source, stack).getLevelingData().addExperience("illusion", "echo_attack", illusions.size());

                return;
            }
        }
    }

    @EventBusSubscriber(side = Side.CLIENT)
    public static class ClientEvents {
        /**
         * Phasing hides the inside-a-block overlay (upstream's RenderBlockScreenEffectEvent).
         */
        @SubscribeEvent
        public static void onBlockOverlay(RenderBlockOverlayEvent event) {
            if (event.overlayType != RenderBlockOverlayEvent.OverlayType.BLOCK)
                return;

            if (canPhase(event.player))
                event.setCanceled(true);
        }
    }
}
