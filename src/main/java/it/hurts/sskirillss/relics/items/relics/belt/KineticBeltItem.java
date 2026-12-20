package it.hurts.sskirillss.relics.items.relics.belt;

import it.hurts.sskirillss.relics.utils.mc.Particles;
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
import it.hurts.sskirillss.relics.api.relics.synergies.SynergyTemplate;
import it.hurts.sskirillss.relics.api.relics.synergies.conditions.AbilityConditionTemplate;
import it.hurts.sskirillss.relics.api.relics.synergies.conditions.RelicConditionTemplate;
import it.hurts.sskirillss.relics.api.relics.synergies.stats.SynergyStatTemplate;
import it.hurts.sskirillss.relics.entities.ChainedElectricityEntity;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsRelicContainers;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.kinetic_belt.C2SSetActive;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ParticleUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import it.hurts.sskirillss.relics.entities.compat.ModernProjectile;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.SideOnly;
import cpw.mods.fml.relauncher.Side;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import it.hurts.sskirillss.relics.utils.SlotContext;

import java.awt.*;

public class KineticBeltItem extends SlotBeltItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("slots")
                                .levelWeight(2)
                                .levelContribution(5)
                                .levelContributionRankModifier(0.1)
                                .stat(AbilityStatTemplate.builder("amount")
                                        .stacking(StatStackingType.ADDITIVE)
                                        .initialValue(1D, 2D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 12D)
                                        .rounding(Math::round)
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 11, 2).star(1, 5, 6).star(2, 17, 6).star(3, 2, 10).star(4, 20, 10).star(5, 11, 11).star(6, 2, 17).star(7, 7, 17).star(8, 15, 17).star(9, 20, 17).star(10, 2, 24).star(11, 20, 24).star(12, 11, 25)
                                        .link(0, 1).link(0, 2).link(2, 5).link(1, 5).link(5, 7).link(5, 8).link(7, 12).link(8, 12).link(7, 3).link(7, 6).link(7, 10).link(8, 4).link(8, 9).link(8, 11)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("gliding")
                                .rankModifier(1, "momentum")
                                .rankModifier(3, "strike")
                                .rankModifier(5, "resistance")
                                .modes("enabled", "disabled")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("efficiency")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.MIXED)
                                                .condition(ability -> !ability.getMode().equals("disabled"))
                                                .build())
                                        .initialValue(0.25D, 0.35D)
                                        .thresholdValue(0D, 1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1.00048D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("damage")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.ADDITIVE)
                                                .condition(ability -> ability.getRankModifierData("strike").isEnabled() && !ability.getMode().equals("disabled"))
                                                .build())
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.49963D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("resistance")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.ADDITIVE)
                                                .condition(ability -> ability.getRankModifierData("resistance").isEnabled() && !ability.getMode().equals("disabled"))
                                                .build())
                                        .initialValue(0.05D, 0.15D)
                                        .thresholdValue(0D, 0.75D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.75008D)
                                        .formatValue(value -> MathUtils.round(value * 100, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("gliding")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("strike")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .rankModifierVisibilityState("strike", VisibilityState.OBFUSCATED)
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("resistance")
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .rankModifierVisibilityState("resistance", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("strike", VisibilityState.OBFUSCATED)
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("resistance")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("resistance", VisibilityState.OBFUSCATED)
                                                .modeVisibilityState("disabled", VisibilityState.HIDDEN)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 2, 9).star(1, 20, 9).star(2, 5, 13).star(3, 17, 13).star(4, 11, 14).star(5, 2, 18).star(6, 20, 18).star(7, 5, 19).star(8, 11, 19).star(9, 17, 19).star(10, 7, 26).star(11, 15, 26)
                                        .link(8, 4).link(8, 2).link(8, 3).link(8, 10).link(8, 11).link(2, 7).link(2, 0).link(0, 5).link(3, 9).link(3, 1).link(1, 6)
                                        .build())
                                .build())
                        .synergy(SynergyTemplate.builder("electricity")
                                .modes("enabled", "disabled")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(SynergyStatTemplate.builder("damage")
                                        .stacking(StatStackingType.ADDITIVE)
                                        .thresholdValue(1, 5)
                                        .formatValue(Double::floatValue)
                                        .build())
                                .stat(SynergyStatTemplate.builder("lifetime")
                                        .stacking(StatStackingType.BEST)
                                        .thresholdValue(2, 10)
                                        .rounding(Math::floor)
                                        .build())
                                .condition(RelicConditionTemplate.builder(RelicsItems.KINETIC_BELT::get)
                                        .container(RelicsRelicContainers.BAUBLES.get())
                                        .condition(AbilityConditionTemplate.builder("gliding")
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
                        .entry(LootEntries.THE_END)
                        .entry(LootEntries.END_LIKE)
                        .build())
                .build();
    }

    public void setActive(ItemStack stack, boolean active) {
        RelicsDataComponents.KINETIC_BELT_ACTIVE.set(stack, active);
    }

    public boolean isActive(ItemStack stack) {
        return RelicsDataComponents.KINETIC_BELT_ACTIVE.getOrDefault(stack, false);
    }

    public void setLanded(ItemStack stack, boolean landed) {
        RelicsDataComponents.KINETIC_BELT_LANDED.set(stack, landed);
    }

    public boolean isLanded(ItemStack stack) {
        return RelicsDataComponents.KINETIC_BELT_LANDED.getOrDefault(stack, false);
    }

    private void spawnElectricity(EntityPlayerMP player, ItemStack stack, Vec3 position) {
        var relic = this.getRelicData(player, stack);
        var synergy = relic.getAbilitiesData().getSynergyData("electricity");

        if (synergy == null)
            return;

        var pairing = synergy.getPairing(this::isActive);

        if (pairing.kits().isEmpty() || pairing.kits().getFirst().stack() != stack)
            return;

        var level = player.worldObj;
        var tick = level.getTotalWorldTime();
        var previousId = RelicsDataComponents.KINETIC_BELT_LAST_ELECTRICITY_ID.getOrDefault(stack, -1);
        var previous = level.getEntityByID(previousId) instanceof ChainedElectricityEntity segment && segment.isAlive()
                && segment.getOwner() == player && segment.getStack() == stack && segment.getLastTrailTick() >= tick - 1 ? segment : null;
        var distance = previous == null ? Double.MAX_VALUE : previous.distanceToSqr(position);

        if (previous != null && (previous.getLastTrailTick() == tick || distance < 1D)) {
            previous.setLastTrailTick(tick);
            return;
        }

        var kit = pairing.kits().getFirst();
        var damage = synergy.getStatData("damage");
        var lifetime = synergy.getStatData("lifetime");
        var electricity = new ChainedElectricityEntity(RelicsEntities.KINETIC_ELECTRICITY.get(), level);

        electricity.setLifetime(Math.max(1, (int) lifetime.getStacking(pairing).total().orElseGet(() -> lifetime.getValue(kit))));
        electricity.setDamage(Math.max(0F, (float) damage.getStacking(pairing).total().orElseGet(() -> damage.getValue(kit))));
        electricity.setFlawless(relic.isVisuallyFlawless());
        electricity.setPos(position);
        electricity.setOwner(player);
        electricity.setStack(stack);
        electricity.setLastTrailTick(tick);

        if (previous != null && distance <= 100D)
            electricity.setPreviousEntity(previous);

        if (level.spawnEntityInWorld(electricity))
            RelicsDataComponents.KINETIC_BELT_LAST_ELECTRICITY_ID.set(stack, electricity.getId());
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);

        var entity = slotContext.entity();
        var level = entity.worldObj;
        var gravityAttributeId = EntityUtils.getAttributeId(slotContext, stack, RelicsAttributes.GRAVITY, "gliding");

        if (!this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding").isAvailable() || this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding").getMode().equals("disabled")) {
            EntityUtils.removeAttribute(entity, RelicsAttributes.GRAVITY, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, gravityAttributeId);

            return;
        }
        var random = level.rand;
        var isActive = this.isActive(stack);
        var isLanded = this.isLanded(stack);

        var onGround = entity.onGround;

        var hasAttribute = EntityUtils.hasAttribute(entity, RelicsAttributes.GRAVITY, gravityAttributeId);

        if (level.isRemote)
            ClientSide.sendJumpState(entity, slotContext, isActive);

        if (isLanded) {
            if (this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding").getRankModifierData("momentum").isEnabled() && !onGround && isActive)
                this.setLanded(stack, false);
        } else {
            if (onGround && !isActive)
                this.setLanded(stack, true);
        }

        var motion = Vec3.deltaMovement(entity);
        var verticalMotion = (float) -motion.y;

        var minVy = 0.25F;
        var maxVy = 7.5F;
        var baseSlowFactor = Math.clamp((maxVy - verticalMotion) / (maxVy - minVy), 0F, 1F);

        var slowFactor = (float) Math.sqrt(baseSlowFactor);

        var maxReductionPerTick = 1F;

        var reduction = maxReductionPerTick * slowFactor;

        entity.fallDistance = Math.max(entity.fallDistance - reduction, 0.1F);

        if (isActive) {
            if (entity.ticksExisted % 20 == 0) {
                this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding").getStatisticData().getMetricData("duration").addValue(1);

                this.getRelicData(entity, stack).getLevelingData().addExperience("gliding", "gliding", 1);
            }

            EntityUtils.resetAttribute(entity, RelicsAttributes.GRAVITY, (float) -Math.min(this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gliding").getStatData("efficiency").getStackedValue(), 0.9F), RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, gravityAttributeId);

            // Last tick's feet: 1.7.10 client players keep posY at the eyes, so the same offset is taken off.
            var prevPosition = new Vec3(entity.lastTickPosX, entity.lastTickPosY - (entity.posY - entity.boundingBox.minY), entity.lastTickPosZ);
            var position = Vec3.position(entity);
            var movementDelta = position.subtract(prevPosition);
            var horizontalDelta = new Vec3(movementDelta.x, 0, movementDelta.z);
            var horizontalDistance = horizontalDelta.length();
            var trailLagFactor = Math.clamp(0.3D + horizontalDistance * 0.18D, 0.3D, 0.85D);
            var laggedMovementDelta = movementDelta.scale(1D - trailLagFactor);
            var distance = laggedMovementDelta.length();
            var spawnStep = 0.075D;
            int spawnCount = (int) (distance / spawnStep) + 1;

            var yawRadians = Math.toRadians(entity.renderYawOffset);
            var facingForward = new Vec3(-Math.sin(yawRadians), 0, Math.cos(yawRadians)).normalize();
            var forward = horizontalDelta.lengthSqr() > 1.0E-6D ? horizontalDelta.normalize() : facingForward;
            var right = forward.cross(new Vec3(0, 1, 0)).normalize();
            var left = right.scale(-1);
            var sideOffset = 0.4D;
            var backOffset = 0.2D;
            var speedBackOffset = backOffset + Math.min(horizontalDistance * 0.5D, 1.4D);
            var electricitySpawnPosition = prevPosition.add(laggedMovementDelta).subtract(forward.scale(speedBackOffset));

            if (entity instanceof EntityPlayerMP player)
                this.spawnElectricity(player, stack, electricitySpawnPosition.add(0D, entity.height / 2F - 0.15F, 0D));

            for (var i = 0; i <= spawnCount; i++) {
                var t = spawnCount == 0 ? 0 : (double) i / spawnCount;
                var basePosition = prevPosition.add(laggedMovementDelta.scale(t)).subtract(forward.scale(speedBackOffset));
                var centerX = basePosition.x;
                var centerY = basePosition.y + entity.height / 2F - 0.15F;
                var centerZ = basePosition.z;

                for (var side : new Vec3[]{right, left}) {
                    var x = centerX + side.x * sideOffset + (random.nextDouble() * 2 - 1) * 0.02;
                    var y = centerY + (random.nextDouble() * 2 - 1) * 0.02;
                    var z = centerZ + side.z * sideOffset + (random.nextDouble() * 2 - 1) * 0.02;

                    var vx = (random.nextFloat() * 2 - 1) * 0.01F;
                    var vy = (random.nextFloat() * 2 - 1) * 0.01F;
                    var vz = (random.nextFloat() * 2 - 1) * 0.01F;

                    Particles.add(level, ParticleUtils.constructSimpleSpark(this.getRelicData(entity, stack).isVisuallyFlawless() ? new Color(200 + random.nextInt(50), 150 + random.nextInt(50), 0) : new Color(random.nextInt(50), 75 + random.nextInt(100), 255), 0.1F + random.nextFloat() * 0.15F, 100 + random.nextInt(20), 0.995F), x, y, z, vx, vy, vz);
                }
            }
        } else if (hasAttribute)
            EntityUtils.removeAttribute(entity, RelicsAttributes.GRAVITY, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, gravityAttributeId);
    }

    @EventBusSubscriber
    public static class CommonEvents {
        private static RelicStacks getGlidingStacks(EntityLivingBase entity) {
            return RelicStacks.of(entity, RelicsItems.KINETIC_BELT.get(), "gliding", RelicStacks.modeIsNot("disabled"));
        }

        @SubscribeEvent
        public static void onLivingFall(LivingFallEvent event) {
            var entity = event.entityLiving;

            if (getGlidingStacks(entity).withRank("momentum").filter(entry -> ((KineticBeltItem) entry.relic()).isActive(entry.stack())).isEmpty())
                return;

            event.distance = 0F;
        }

        @SubscribeEvent
        public static void onLivingDamage(LivingDamageEvent.Pre event) {
            var entity = event.getEntity();

            var original = event.getNewDamage();

            // A projectile's damage source carries its shooter as the entity (1.7.10 has no Projectile type).
            if (event.getSource().isProjectile() && event.getSource().getSourceOfDamage() != event.getSource().getEntity() && event.getSource().getEntity() instanceof EntityLivingBase source) {
                double strikeTotal = 0D;

                for (var entry : getGlidingStacks(source).withRank("strike")) {
                    if (!((KineticBeltItem) entry.relic()).isActive(entry.stack()))
                        continue;

                    if (!TargetingUtils.canHarm(source, event.getEntity(), entry.stack(), "gliding"))
                        continue;

                    var additional = original * entry.stackedStat("damage");

                    entry.addExperience("strike", additional);
                    entry.addMetric("damage", additional);

                    strikeTotal += additional;
                }

                event.setNewDamage((float) (event.getNewDamage() + strikeTotal));
            }

            double resistanceTotal = 0D;

            for (var entry : getGlidingStacks(entity).withRank("resistance")) {
                if (!((KineticBeltItem) entry.relic()).isActive(entry.stack()))
                    continue;

                var additional = original * entry.stackedStat("resistance");

                entry.addExperience("resistance", additional);
                entry.addMetric("resistance", additional);

                resistanceTotal += additional;
            }

            event.setNewDamage((float) Math.max(0D, event.getNewDamage() - resistanceTotal));
        }
    }

    @SideOnly(Side.CLIENT)
    private static final class ClientSide {
        /**
         * Gliding while the local player holds jump. The jump key is read at its binding: other mods replace
         * {@code movementInput} (the Aether does, every tick). Sent only when the state changes (upstream every tick).
         */
        static void sendJumpState(EntityLivingBase entity, SlotContext slotContext, boolean isActive) {
            var mc = Minecraft.getMinecraft();

            if (entity != mc.thePlayer)
                return;

            var player = mc.thePlayer;
            var jumping = mc.currentScreen == null && mc.gameSettings.keyBindJump.getIsKeyPressed()
                    && !player.capabilities.isFlying && !player.isInWater() && !player.handleLavaMovement();

            if (jumping != isActive)
                NetworkHandler.sendToServer(new C2SSetActive(slotContext.identifier(), slotContext.index(), jumping));
        }
    }
}
