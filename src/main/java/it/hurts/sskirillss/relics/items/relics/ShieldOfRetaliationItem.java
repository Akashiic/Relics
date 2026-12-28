package it.hurts.sskirillss.relics.items.relics;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.Relics;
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
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberration;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberrationManager;
import it.hurts.sskirillss.relics.dev.shake.Shake;
import it.hurts.sskirillss.relics.dev.shake.ShakeManager;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.items.relics.base.RelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.S2CSetEntityMotion;
import it.hurts.sskirillss.relics.network.packets.item.shield_of_retaliation.C2SShieldOfRetaliationRelease;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.client.Minecraft;
import net.minecraft.world.WorldServer;
import net.minecraft.entity.player.EntityPlayerMP;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.items.compat.InteractionHand;
import it.hurts.sskirillss.relics.items.compat.InteractionResultHolder;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import it.hurts.sskirillss.relics.entities.compat.ModernProjectile;
import net.minecraft.item.ItemStack;
import net.minecraft.item.EnumAction;
import cpw.mods.fml.common.gameevent.TickEvent;
import net.minecraft.world.World;
import javax.annotation.Nullable;
import net.minecraft.util.AxisAlignedBB;
import it.hurts.sskirillss.relics.entities.compat.HitResult;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import it.hurts.sskirillss.relics.entities.compat.ProjectileCompat;
import net.minecraft.entity.Entity;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.hurts.sskirillss.relics.api.events.living.LivingIncomingDamageEvent;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class ShieldOfRetaliationItem extends RelicItem {
    private static final String REFLECTED_PROJECTILE_DAMAGE_TAG = "relics:shield_of_retaliation_projectile_damage";

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("retaliation")
                                .activeContainers(RelicsRelicContainers.HANDS.get())
                                .rankModifier(1, "projectile")
                                .rankModifier(3, "stun")
                                .rankModifier(5, "guard")
                                .levelContribution(10)
                                .stat(AbilityStatTemplate.builder("window")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 0.75D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1.5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("miss_damage")
                                        .activeContainers(RelicsRelicContainers.INVENTORY.get())
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 0.75D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.1D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100D, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("miss_duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(5D, 3.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("cooldown")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1.5D, 1D)
                                        .thresholdValue(0.05D, Double.MAX_VALUE)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.25D)
                                        .formatValue(value -> MathUtils.round(value, 2))
                                        .build())
                                .stat(AbilityStatTemplate.builder("projectile_damage")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.25D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.5D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100D, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("extension")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 0.75D)
                                        .thresholdValue(0.05D, Double.MAX_VALUE)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("stun_radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 2.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("stun")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source("block")
                                        .source(ExperienceSourceTemplate.builder("stun")
                                                .rankModifierVisibilityState("stun", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("blocks")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_blocked")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("projectiles_reflected")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .rankModifierVisibilityState("projectile", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("targets_stunned")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .rankModifierVisibilityState("stun", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 12, 4).star(1, 6, 9).star(2, 18, 9).star(3, 12, 15).star(4, 5, 22).star(5, 19, 22).star(6, 12, 28)
                                        .link(0, 1).link(0, 2).link(1, 3).link(2, 3).link(3, 4).link(3, 5).link(4, 6).link(5, 6)
                                        .build())
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(200)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.NETHER_LIKE, LootEntries.THE_NETHER)
                        .build())
                .build();
    }

    private int getParryTicks(EntityPlayer player, ItemStack stack) {
        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

        if (!ability.canPlayerUse(player))
            return 0;

        return Math.max(1, (int) Math.round(ability.getStatData("window").getValue() * 20D));
    }

    private void startCooldown(EntityPlayer player, ItemStack stack) {
        var ability = this.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

        if (!ability.canPlayerUse(player))
            return;

        var ticks = Math.max(1, (int) Math.round(ability.getStatData("cooldown").getValue() * 20D));

        setCooldown(player, stack, ticks);
        RelicsDataComponents.SHIELD_OF_RETALIATION_COOLDOWN_DURATION.set(stack, ticks);
    }

    /**
     * Ticks left of the cooldown. Upstream counts a component down every tick; here the end time is stored once, as a
     * stack changed every tick is resent to the client, which then replays the held item's equip animation.
     */
    private static int getCooldownTicks(@Nullable World level, ItemStack stack) {
        if (level == null)
            return 0;

        return (int) Math.max(0L, RelicsDataComponents.SHIELD_OF_RETALIATION_COOLDOWN_UNTIL.getOrDefault(stack, 0L) - level.getTotalWorldTime());
    }

    private static int getActiveTicks(ItemStack stack) {
        return Math.max(0, RelicsDataComponents.SHIELD_OF_RETALIATION_PARRY_TICKS.getOrDefault(stack, 0));
    }

    private static void setActiveTicks(ItemStack stack, int ticks) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_PARRY_TICKS.set(stack, Math.max(0, ticks));
    }

    private static int getActiveDuration(ItemStack stack) {
        return Math.max(0, RelicsDataComponents.SHIELD_OF_RETALIATION_PARRY_DURATION.getOrDefault(stack, 0));
    }

    private static void setActiveDuration(ItemStack stack, int ticks) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_PARRY_DURATION.set(stack, Math.max(0, ticks));
    }

    private static boolean hasSucceeded(ItemStack stack) {
        return RelicsDataComponents.SHIELD_OF_RETALIATION_PARRY_SUCCEEDED.getOrDefault(stack, false);
    }

    private static void setSucceeded(ItemStack stack, boolean state) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_PARRY_SUCCEEDED.set(stack, state);
    }

    private static boolean hasMissed(ItemStack stack) {
        return RelicsDataComponents.SHIELD_OF_RETALIATION_MISSED.getOrDefault(stack, false)
                && getMissedTicks(stack) > 0;
    }

    private static void setMissed(ItemStack stack, boolean state) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_MISSED.set(stack, state);

        if (!state)
            setMissedTicks(stack, 0);
    }

    private static int getMissedTicks(ItemStack stack) {
        return Math.max(0, RelicsDataComponents.SHIELD_OF_RETALIATION_MISSED_TICKS.getOrDefault(stack, 0));
    }

    private static void setMissedTicks(ItemStack stack, int ticks) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_MISSED_TICKS.set(stack, Math.max(0, ticks));
    }

    public static void setReleaseLocked(ItemStack stack, boolean state) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_RELEASE_LOCKED.set(stack, state);
    }

    private static boolean isReleaseLocked(ItemStack stack) {
        return RelicsDataComponents.SHIELD_OF_RETALIATION_RELEASE_LOCKED.getOrDefault(stack, false);
    }

    private static List<CapturedProjectileData> getCapturedProjectiles(ItemStack stack) {
        return new ArrayList<>(RelicsDataComponents.SHIELD_OF_RETALIATION_CAPTURED_PROJECTILES.getOrDefault(stack, List.of()));
    }

    private static void setCapturedProjectiles(ItemStack stack, List<CapturedProjectileData> projectiles) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_CAPTURED_PROJECTILES.set(stack, List.copyOf(projectiles));
    }

    private static boolean isParryStack(EntityPlayer player, ItemStack stack) {
        return player.isUsingItem() && player.itemInUse == stack;
    }

    private static void finishParry(EntityPlayer player, ItemStack stack, boolean evaluateMiss) {
        var wasActive = getActiveTicks(stack) > 0 || !getCapturedProjectiles(stack).isEmpty();

        releaseCapturedProjectiles(player, stack);

        if (evaluateMiss && !hasSucceeded(stack) && stack != null && stack.getItem() instanceof ShieldOfRetaliationItem relic
                && relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation").canPlayerUse(player)) {
            var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

            setMissed(stack, true);
            setMissedTicks(stack, Math.max(1, (int) Math.round(ability.getStatData("miss_duration").getValue() * 20D)));
        }

        if (wasActive && stack != null && stack.getItem() instanceof ShieldOfRetaliationItem relic)
            relic.startCooldown(player, stack);

        setActiveTicks(stack, 0);
        setActiveDuration(stack, 0);
        setSucceeded(stack, false);
        setReleaseLocked(stack, true);
    }

    private static boolean canBlockDamageFrom(EntityPlayer player, LivingIncomingDamageEvent event) {
        var sourcePosition = getDamageSourcePosition(event);

        if (sourcePosition == null)
            return true;

        var view = Vec3.viewVector(player);
        var direction = sourcePosition.vectorTo(Vec3.position(player)).normalize();
        direction = new Vec3(direction.x, 0D, direction.z);

        return direction.dot(view) < 0D;
    }

    private static Vec3 getDamageSourcePosition(LivingIncomingDamageEvent event) {
        Vec3 sourcePosition = null;

        if (event.getSource().getSourceOfDamage() != null)
            sourcePosition = Vec3.center(event.getSource().getSourceOfDamage().boundingBox);

        if (sourcePosition == null && event.getSource().getEntity() != null)
            sourcePosition = Vec3.center(event.getSource().getEntity().boundingBox);

        if (sourcePosition == null)
            sourcePosition = null;

        return sourcePosition;
    }

    private static Vec3 getViewRight(EntityPlayer player) {
        var yaw = Math.toRadians(player.rotationYaw);

        return new Vec3(-Math.cos(yaw), 0D, -Math.sin(yaw)).normalize();
    }

    private static void applyBlockRecoil(EntityPlayer player, Vec3 sourcePosition, Vec3 incomingMotion, double blockedDamage) {
        var recoilDirection = sourcePosition == null ? Vec3.ZERO : Vec3.center(player.boundingBox).subtract(sourcePosition);

        if (recoilDirection.lengthSqr() <= 0.0001D && incomingMotion != null)
            recoilDirection = incomingMotion;

        if (recoilDirection.lengthSqr() <= 0.0001D) {
            var look = Vec3.viewVector(player);

            recoilDirection = look.reverse();
        }

        var strength = 0.18D + Mth.clamp(Math.sqrt(Math.max(0D, blockedDamage)) * 0.13D, 0D, 1.65D);
        var recoil = recoilDirection.lengthSqr() <= 0.0001D ? Vec3.ZERO : recoilDirection.normalize().scale(strength);
        var motion = Vec3.deltaMovement(player).add(recoil);

        if (player instanceof EntityPlayerMP serverPlayer)
            NetworkHandler.sendToClient(new S2CSetEntityMotion(player.getEntityId(), motion.toVector3f()), serverPlayer);
    }

    private static boolean captureProjectile(EntityPlayer player, ItemStack stack, Entity projectile) {
        if (projectile.isDead)
            return false;

        var captured = getCapturedProjectiles(stack);
        var uuid = projectile.getUniqueID().toString();

        if (captured.stream().anyMatch(data -> data.uuid().equals(uuid)))
            return false;

        var look = Vec3.viewVector(player).normalize();
        var right = getViewRight(player);
        var up = right.cross(look).normalize();
        var delta = Vec3.position(projectile).subtract(Vec3.eyePosition(player));
        var forwardOffset = Mth.clamp(delta.dot(look), 0.75D, 2.25D);
        var rightOffset = Mth.clamp(delta.dot(right), -1.35D, 1.35D);
        var upOffset = Mth.clamp(delta.dot(up), -0.9D, 0.9D);

        captured.add(new CapturedProjectileData(uuid, forwardOffset, rightOffset, upOffset));
        setCapturedProjectiles(stack, captured);
        ProjectileCompat.setMotion(projectile, Vec3.ZERO);

        return true;
    }

    private static Entity findCapturedProjectile(EntityPlayer player, String uuid) {
        if (player.worldObj instanceof WorldServer serverLevel) {
            var entity = WorldUtils.getEntityByUUID(serverLevel, UUID.fromString(uuid));

            return entity instanceof Entity projectile && ProjectileCompat.isProjectile(projectile) ? projectile : null;
        }

        return WorldUtils.getEntitiesOfClass(player.worldObj, Entity.class, player.boundingBox.expand(8D, 8D, 8D),
                        projectile -> projectile.getUniqueID().toString().equals(uuid))
                .stream()
                .findFirst()
                .orElse(null);
    }

    private static boolean positionCapturedProjectiles(EntityPlayer player, ItemStack stack, boolean cleanupMissing, float partialTick) {
        var captured = getCapturedProjectiles(stack);
        var changed = false;
        var look = Vec3.viewVector(player).normalize();
        var horizontal = Math.sqrt(look.x * look.x + look.z * look.z);
        var yRot = (float) Math.toDegrees(Math.atan2(look.x, look.z));
        var xRot = (float) Math.toDegrees(Math.atan2(look.y, horizontal));
        var right = getViewRight(player);
        var up = right.cross(look).normalize();

        for (int i = captured.size() - 1; i >= 0; i--) {
            var data = captured.get(i);
            var projectile = findCapturedProjectile(player, data.uuid());

            if (projectile == null || projectile.isDead) {
                if (cleanupMissing) {
                    captured.remove(i);
                    changed = true;
                }

                continue;
            }

            var position = Vec3.eyePosition(player, partialTick)
                    .add(look.scale(data.forwardOffset()))
                    .add(right.scale(data.rightOffset()))
                    .add(up.scale(data.upOffset()));
            ProjectileCompat.setMotion(projectile, look.scale(0.05D));
            projectile.setPosition(position.x, position.y, position.z);
            projectile.prevPosX = position.x;
            projectile.prevPosY = position.y;
            projectile.prevPosZ = position.z;
            projectile.lastTickPosX = position.x;
            projectile.lastTickPosY = position.y;
            projectile.lastTickPosZ = position.z;
            projectile.rotationYaw = yRot;
            projectile.rotationPitch = xRot;
            projectile.prevRotationYaw = yRot;
            projectile.prevRotationPitch = xRot;
        }

        if (changed)
            setCapturedProjectiles(stack, captured);

        return changed;
    }

    private static void holdCapturedProjectiles(EntityPlayer player, ItemStack stack) {
        if (!(stack != null && stack.getItem() instanceof ShieldOfRetaliationItem relic))
            return;

        var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

        if (!ability.canPlayerUse(player) || !ability.getRankModifierData("projectile").isEnabled())
            return;

        var captured = getCapturedProjectiles(stack);
        var changed = positionCapturedProjectiles(player, stack, true, 1F);

        var eyePosition = Vec3.eyePosition(player);
        var shieldCenter = eyePosition.add(Vec3.viewVector(player).normalize().scale(1.4D));
        var shieldBox = AxisAlignedBB.getBoundingBox(Math.min(eyePosition.x, shieldCenter.x), Math.min(eyePosition.y, shieldCenter.y), Math.min(eyePosition.z, shieldCenter.z), Math.max(eyePosition.x, shieldCenter.x), Math.max(eyePosition.y, shieldCenter.y), Math.max(eyePosition.z, shieldCenter.z)).expand(1.25D, 1.0D, 1.25D);

        for (var projectile : WorldUtils.getEntitiesOfClass(player.worldObj, Entity.class, shieldBox.expand(12D, 12D, 12D), e -> e.isEntityAlive() && ProjectileCompat.isProjectile(e))) {
            var start = new Vec3(projectile.lastTickPosX, projectile.lastTickPosY, projectile.lastTickPosZ);
            var end = Vec3.position(projectile);
            var hit = shieldBox.calculateIntercept(start.toVanilla(), end.toVanilla());

            if (!shieldBox.intersectsWith(projectile.boundingBox) && hit == null)
                continue;

            var point = hit == null ? end : Vec3.of(hit.hitVec);
            var view = Vec3.viewVector(player);
            var flatView = new Vec3(view.x, 0D, view.z);
            var direction = point.subtract(Vec3.eyePosition(player));
            direction = new Vec3(direction.x, 0D, direction.z);

            if (flatView.lengthSqr() > 0.0001D && direction.lengthSqr() > 0.0001D && direction.normalize().dot(flatView.normalize()) <= 0D)
                continue;

            var motion = Vec3.deltaMovement(projectile);

            if (motion.lengthSqr() >= 0.0001D && motion.normalize().dot(Vec3.eyePosition(player).subtract(start).normalize()) <= 0D)
                continue;

            var uuid = projectile.getUniqueID().toString();

            if (captured.stream().anyMatch(data -> data.uuid().equals(uuid)))
                continue;

            var look = Vec3.viewVector(player).normalize();
            var right = getViewRight(player);
            var up = right.cross(look).normalize();
            var delta = Vec3.position(projectile).subtract(Vec3.eyePosition(player));
            var forwardOffset = Mth.clamp(delta.dot(look), 0.75D, 2.25D);
            var rightOffset = Mth.clamp(delta.dot(right), -1.35D, 1.35D);
            var upOffset = Mth.clamp(delta.dot(up), -0.9D, 0.9D);

            captured.add(new CapturedProjectileData(uuid, forwardOffset, rightOffset, upOffset));
            applyBlockRecoil(player, ProjectileCompat.getOwner(projectile) == null ? null : Vec3.position(ProjectileCompat.getOwner(projectile)), Vec3.deltaMovement(projectile), 0D);
            ProjectileCompat.setMotion(projectile, Vec3.ZERO);

            setSucceeded(stack, true);
            addBlockRewards(player, stack, 0D, 0);
            extendShieldWindow(stack, relic, player);
            WorldUtils.playSound(player.worldObj, BlockPos.of(projectile), RelicsSounds.SHIELD_OF_RETALIATION_PROJECTILE.get(), 0.8F, 0.9F + player.getRNG().nextFloat() * 0.2F);

            ShakeManager.addForPlayer(player, (ProjectileCompat.getOwner(projectile) != null ? Shake.builder(Vec3.position(ProjectileCompat.getOwner(projectile))) : Shake.builder(player))
                    .amplitude(0.15F)
                    .radius(Integer.MAX_VALUE)
                    .duration(5)
                    .speed(2.5F)
                    .build());

            changed = true;
        }

        if (changed)
            setCapturedProjectiles(stack, captured);
    }

    private static int stunNearbyTargets(EntityPlayer player, ItemStack stack) {
        if (!(stack != null && stack.getItem() instanceof ShieldOfRetaliationItem relic))
            return 0;

        var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

        if (!ability.getRankModifierData("stun").isEnabled())
            return 0;

        var stunned = 0;
        var radius = ability.getStatData("stun_radius").getValue();
        var stunTicks = (int) Math.round(ability.getStatData("stun").getValue() * 20D);
        var view = Vec3.viewVector(player);

        for (var target : WorldUtils.getEntitiesOfClass(player.worldObj, EntityLivingBase.class, player.boundingBox.expand(radius, radius, radius), target -> TargetingUtils.canHarm(player, target, stack, "retaliation"))) {
            var direction = Vec3.position(target).subtract(Vec3.position(player));
            direction = new Vec3(direction.x, 0D, direction.z);

            if (direction.lengthSqr() > 0.0001D && direction.normalize().dot(view) <= 0D)
                continue;

            if (TargetingUtils.addHarmfulEffect(target, Effects.instance(RelicsMobEffects.STUN, stunTicks, 0, false, false), player, stack, "retaliation"))
                stunned++;
        }

        return stunned;
    }

    private static void addBlockRewards(EntityPlayer player, ItemStack stack, double blockedDamage, int stunned) {
        if (!(stack != null && stack.getItem() instanceof ShieldOfRetaliationItem relic))
            return;

        var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

        if (blockedDamage > 0D)
            relic.getRelicData(player, stack).getLevelingData().addExperience("retaliation", "block", player.getRNG().nextDouble() * blockedDamage);

        if (stunned > 0) {
            relic.getRelicData(player, stack).getLevelingData().addExperience("retaliation", "stun", stunned);
            ability.getStatisticData().getMetricData("targets_stunned").addValue(stunned);
        }

        ability.getStatisticData().getMetricData("blocks").addValue(1D);
        ability.getStatisticData().getMetricData("damage_blocked").addValue(blockedDamage);
    }

    private static void extendShieldWindow(ItemStack stack, ShieldOfRetaliationItem relic, EntityPlayer player) {
        var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");

        if (!ability.getRankModifierData("projectile").isEnabled())
            return;

        var extension = Math.max(1, (int) Math.round(ability.getStatData("extension").getValue() * 20D));

        setActiveTicks(stack, getActiveTicks(stack) + extension);
        setActiveDuration(stack, getActiveDuration(stack) + extension);
    }

    private static void addShake(EntityPlayer player, float amplitude, int duration) {
        ShakeManager.addForPlayer(player, Shake.builder(player)
                .radius(Integer.MAX_VALUE)
                .amplitude(amplitude)
                .duration(duration)
                .build());
    }

    private static void releaseCapturedProjectiles(EntityPlayer player, ItemStack stack) {
        if (!(player.worldObj instanceof WorldServer serverLevel) || !(stack != null && stack.getItem() instanceof ShieldOfRetaliationItem relic))
            return;

        var captured = getCapturedProjectiles(stack);

        if (captured.isEmpty())
            return;

        var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("retaliation");
        var look = Vec3.viewVector(player).normalize();
        var right = getViewRight(player);
        var up = right.cross(look).normalize();
        var eyePosition = Vec3.eyePosition(player);
        var maxAimDistance = 64D;
        var aimEnd = eyePosition.add(look.scale(maxAimDistance));
        var blockHit = player.worldObj.func_147447_a(eyePosition.toVanilla(), aimEnd.toVanilla(), false, true, false);
        var entityHit = EntityUtils.rayTraceEntity(player, entity -> entity instanceof EntityLivingBase living && living.isEntityAlive() && !(living == player), maxAimDistance);
        var aimPoint = aimEnd;

        if (blockHit != null)
            aimPoint = Vec3.of(blockHit.hitVec);

        if (entityHit != null && eyePosition.distanceToSqr(Vec3.of(entityHit.hitVec)) < eyePosition.distanceToSqr(aimPoint))
            aimPoint = Vec3.of(entityHit.hitVec);

        var bonus = ability.getStatData("projectile_damage").getValue();
        var released = 0;

        for (var data : captured) {
            var entity = WorldUtils.getEntityByUUID(serverLevel, UUID.fromString(data.uuid()));

            if (!(entity instanceof Entity projectile && ProjectileCompat.isProjectile(projectile)) || projectile.isDead)
                continue;

            ProjectileCompat.setOwner(projectile, player);
            var position = Vec3.eyePosition(player)
                    .add(look.scale(data.forwardOffset()))
                    .add(right.scale(data.rightOffset()))
                    .add(up.scale(data.upOffset()));
            var direction = aimPoint.subtract(position);

            if (direction.lengthSqr() < 0.0001D)
                direction = look;
            else
                direction = direction.normalize();

            var horizontal = Math.sqrt(direction.x * direction.x + direction.z * direction.z);
            var yRot = (float) Math.toDegrees(Math.atan2(direction.x, direction.z));
            var xRot = (float) Math.toDegrees(Math.atan2(direction.y, horizontal));

            projectile.setPosition(position.x, position.y, position.z);
            ProjectileCompat.setMotion(projectile, direction.scale(3.5F));
            projectile.rotationYaw = yRot;
            projectile.rotationPitch = xRot;
            projectile.prevRotationYaw = yRot;
            projectile.prevRotationPitch = xRot;
            EntityUtils.persistentData(projectile).setDouble(REFLECTED_PROJECTILE_DAMAGE_TAG, bonus);

            released++;
        }

        if (released > 0)
            ability.getStatisticData().getMetricData("projectiles_reflected").addValue(released);

        if (released > 0) {
            WorldUtils.playSound(player.worldObj, BlockPos.of(player), RelicsSounds.SHIELD_OF_RETALIATION_RELEASE.get(), 1F, 0.95F + player.getRNG().nextFloat() * 0.1F);

            ShakeManager.addForPlayer(player, Shake.builder(player)
                    .amplitude(0.15F + Math.min(released * 0.05F, 0.25F))
                    .radius(Integer.MAX_VALUE)
                    .duration(10)
                    .speed(2.5F)
                    .build());

            ChromaticAberrationManager.addForPlayer(player, ChromaticAberration.builder(player)
                    .strength(0.025F + Math.min(released * 0.025F, 0.1F))
                    .radius(Integer.MAX_VALUE)
                    .fadeOutTime(2)
                    .fadeInTime(2)
                    .duration(10)
                    .build());
        }

        setCapturedProjectiles(stack, List.of());
    }

    public record CapturedProjectileData(String uuid, double forwardOffset, double rightOffset, double upOffset) {
        public static final Codec<CapturedProjectileData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("uuid").forGetter(CapturedProjectileData::uuid),
                Codec.DOUBLE.fieldOf("forward_offset").forGetter(CapturedProjectileData::forwardOffset),
                Codec.DOUBLE.fieldOf("right_offset").forGetter(CapturedProjectileData::rightOffset),
                Codec.DOUBLE.fieldOf("up_offset").forGetter(CapturedProjectileData::upOffset)
        ).apply(instance, CapturedProjectileData::new));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(World level, EntityPlayer player, InteractionHand hand) {
        var stack = player.getHeldItem();
        var ticks = this.getParryTicks(player, stack);

        if (ticks <= 0 || getCooldownTicks(player.worldObj, stack) > 0 || isReleaseLocked(stack) || player.isUsingItem())
            return InteractionResultHolder.pass(stack);

        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));

        if (!level.isRemote && isParryStack(player, stack)) {
            setActiveTicks(stack, ticks);
            setActiveDuration(stack, ticks);
            setSucceeded(stack, false);
            setMissed(stack, false);
            setReleaseLocked(stack, false);
            setCapturedProjectiles(stack, List.of());
        }

        player.setItemInUse(stack, this.getMaxItemUseDuration(stack));

        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUpdate(ItemStack stack, World level, Entity entity, int slotId, boolean isSelected) {
        super.onUpdate(stack, level, entity, slotId, isSelected);

        if (level.isRemote || !(entity instanceof EntityPlayer player))
            return;

        var ticks = getActiveTicks(stack);
        var missedTicks = getMissedTicks(stack);

        if (RelicsDataComponents.SHIELD_OF_RETALIATION_MISSED.getOrDefault(stack, false) && missedTicks > 0) {
            if (missedTicks <= 1)
                setMissed(stack, false);
            else
                setMissedTicks(stack, missedTicks - 1);
        } else if (RelicsDataComponents.SHIELD_OF_RETALIATION_MISSED.getOrDefault(stack, false) || missedTicks > 0) {
            setMissed(stack, false);
        }

        if (ticks <= 0)
            return;

        if (!isParryStack(player, stack)) {
            finishParry(player, stack, true);

            return;
        }

        holdCapturedProjectiles(player, stack);
        ticks = getActiveTicks(stack);

        if (ticks == 1) {
            finishParry(player, stack, true);
            player.stopUsingItem();

            return;
        }

        setActiveTicks(stack, ticks - 1);
    }

    @Override
    public void onPlayerStoppedUsing(ItemStack stack, World level, EntityPlayer livingEntity, int timeCharged) {
        super.onPlayerStoppedUsing(stack, level, livingEntity, timeCharged);

        if (!level.isRemote && livingEntity instanceof EntityPlayer player)
            finishParry(player, stack, getActiveTicks(stack) > 0);
    }

    @Override
    public EnumAction getItemUseAction(ItemStack stack) {
        return EnumAction.block;
    }

    @Override
    public int getMaxItemUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public int getBarColor(ItemStack stack) {
        if (getActiveTicks(stack) <= 0)
            return 0x55AAFF;

        var max = Math.max(1, getActiveDuration(stack));

        return Mth.hsvToRgb(Math.max(0F, (float) getActiveTicks(stack) / max) / 3F, 1F, 1F);
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        var ticks = getActiveTicks(stack);

        if (ticks > 0)
            return (int) Math.ceil(13F * ticks / Math.max(1, getActiveDuration(stack)));

        return (int) Math.ceil(13F * getCooldownTicks(Relics.proxy.getClientWorld(), stack) / RelicsDataComponents.SHIELD_OF_RETALIATION_COOLDOWN_DURATION.getOrDefault(stack, 1));
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return getActiveTicks(stack) > 0 || getCooldownTicks(Relics.proxy.getClientWorld(), stack) > 0;
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
            if (event.getEntity().worldObj.isRemote)
                return;

            if (event.getSource().getSourceOfDamage() instanceof Entity projectile && ProjectileCompat.isProjectile(projectile)) {
                var bonus = EntityUtils.persistentData(projectile).getDouble(REFLECTED_PROJECTILE_DAMAGE_TAG);

                if (bonus > 0D) {
                    event.setAmount((float) (event.getAmount() * (1D + bonus)));
                    EntityUtils.persistentData(projectile).removeTag(REFLECTED_PROJECTILE_DAMAGE_TAG);
                }
            }

            if (!(event.getEntity() instanceof EntityPlayer player))
                return;

            var shields = RelicStacks.lookup(player, stack -> stack != null && stack.getItem() instanceof ShieldOfRetaliationItem, "retaliation");

            for (var entry : shields.active(ability -> true)) {
                var stack = entry.stack();
                var ability = entry.ability();
                var relic = (ShieldOfRetaliationItem) entry.relic();

                if (getActiveTicks(stack) <= 0)
                    continue;

                if (!isParryStack(player, stack))
                    continue;

                if (!canBlockDamageFrom(player, event))
                    continue;

                var incomingProjectile = event.getSource().getSourceOfDamage() instanceof Entity projectile && ProjectileCompat.isProjectile(projectile) ? projectile : null;
                var sourcePosition = getDamageSourcePosition(event);

                var blockedDamage = event.getAmount();
                applyBlockRecoil(player, sourcePosition, incomingProjectile == null ? null : Vec3.deltaMovement(incomingProjectile), blockedDamage);

                if (incomingProjectile != null && ability.getRankModifierData("projectile").isEnabled()) {
                    event.setCanceled(true);
                    setSucceeded(stack, true);

                    if (captureProjectile(player, stack, incomingProjectile))
                        WorldUtils.playSound(player.worldObj, BlockPos.of(incomingProjectile), RelicsSounds.SHIELD_OF_RETALIATION_PROJECTILE.get(), 0.8F, 0.9F + player.getRNG().nextFloat() * 0.2F);

                    extendShieldWindow(stack, relic, player);

                    addBlockRewards(player, stack, blockedDamage, 0);

                    return;
                }

                event.setCanceled(true);

                setSucceeded(stack, true);
                WorldUtils.playSound(player.worldObj, BlockPos.of(player), RelicsSounds.SHIELD_OF_RETALIATION_DEFLECT.get(), 0.9F, 0.9F + player.getRNG().nextFloat() * 0.2F);

                if (incomingProjectile != null)
                    ProjectileCompat.reverse(incomingProjectile, player);

                ShakeManager.addForPlayer(player, (sourcePosition != null ? Shake.builder(sourcePosition) : Shake.builder(player))
                        .radius(Integer.MAX_VALUE)
                        .amplitude(0.15F)
                        .duration(10)
                        .speed(2.5F)
                        .build());

                if (!ability.getRankModifierData("guard").isEnabled()) {
                    relic.startCooldown(player, stack);

                    setActiveTicks(stack, 0);
                    setActiveDuration(stack, 0);
                    setReleaseLocked(stack, true);
                    player.stopUsingItem();
                }

                addBlockRewards(player, stack, blockedDamage, stunNearbyTargets(player, stack));

                return;
            }

            for (var entry : shields.forStat("miss_damage")) {
                var stack = entry.stack();

                if (!hasMissed(stack))
                    continue;

                setMissed(stack, false);

                var amount = event.getAmount();
                var multiplier = 1D + entry.stat("miss_damage");
                var modified = amount * multiplier;

                if (Float.isFinite(amount) && Double.isFinite(modified) && modified <= Float.MAX_VALUE)
                    event.setAmount((float) modified);

                return;
            }
        }
    }

    @EventBusSubscriber(side = Side.CLIENT)
    public static class ClientEvents {
        private static boolean wasUseDown = false;
        private static boolean parrying = false;
        private static int releaseSyncTicks = 0;

        /**
         * The server writes the parry into the stack each tick, which 1.7.10's client takes for another item and stops
         * using: the use is put back while the key is held, and the release is sent when it is let go. In the off hand
         * Et Futurum does that itself.
         */
        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.END)
                return;

            var minecraft = Minecraft.getMinecraft();
            var player = minecraft.thePlayer;

            if (player == null || minecraft.playerController == null)
                return;

            var useDown = minecraft.gameSettings.keyBindUseItem.getIsKeyPressed() && minecraft.currentScreen == null;
            var held = player.getHeldItem();
            var holdsShield = !OffHand.isUsing(player) && held != null && held.getItem() instanceof ShieldOfRetaliationItem;

            if (holdsShield && player.isUsingItem()) {
                parrying = true;
            } else if (holdsShield && parrying && useDown) {
                player.setItemInUse(held, held.getMaxItemUseDuration());
            } else if (parrying) {
                parrying = false;

                minecraft.playerController.onStoppedUsingItem(player);
            }

            if (useDown)
                releaseSyncTicks = 0;
            else if (wasUseDown)
                releaseSyncTicks = 5;

            if (releaseSyncTicks > 0) {
                releaseSyncTicks--;

                NetworkHandler.sendToServer(new C2SShieldOfRetaliationRelease(true));
            }

            wasUseDown = useDown;
        }

        @SubscribeEvent
        public static void onRenderFrame(TickEvent.RenderTickEvent event) {
            if (event.phase != TickEvent.Phase.START)
                return;

            var minecraft = Minecraft.getMinecraft();
            var player = minecraft.thePlayer;

            if (player == null || minecraft.isGamePaused())
                return;

            for (var stack : player.inventory.mainInventory)
                renderCapturedProjectiles(player, stack, event.renderTickTime);

            renderCapturedProjectiles(player, OffHand.getStack(player), event.renderTickTime);
        }

        private static void renderCapturedProjectiles(EntityPlayer player, ItemStack stack, float partialTick) {
            if (stack != null && stack.getItem() instanceof ShieldOfRetaliationItem && !getCapturedProjectiles(stack).isEmpty())
                positionCapturedProjectiles(player, stack, false, Mth.clamp(partialTick, 0F, 1F));
        }
    }

    // 1.7.10 has no item cooldowns: kept on the stack as the world time it ends.

    private static void setCooldown(EntityPlayer player, ItemStack stack, int ticks) {
        RelicsDataComponents.SHIELD_OF_RETALIATION_COOLDOWN_UNTIL.set(stack, player.worldObj.getTotalWorldTime() + ticks);
    }

}
