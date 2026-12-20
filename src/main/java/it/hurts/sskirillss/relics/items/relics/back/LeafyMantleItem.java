package it.hurts.sskirillss.relics.items.relics.back;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.utils.mc.BlockState;
import it.hurts.sskirillss.relics.Relics;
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
import it.hurts.sskirillss.relics.entities.LeavesBlockEntity;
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
import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import net.minecraft.util.ResourceLocation;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import net.minecraft.item.ItemStack;
import net.minecraft.block.Block;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.util.DamageSource;
import net.minecraft.util.MathHelper;
import net.minecraft.world.World;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;
import it.hurts.sskirillss.relics.api.events.living.LivingIncomingDamageEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import it.hurts.sskirillss.relics.utils.SlotContext;

import java.util.Comparator;
import java.util.stream.IntStream;

public class LeafyMantleItem extends WearableRelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("camouflage")
                                .rankModifier(3, "absorption")
                                .rankModifier(5, "disappearance")
                                .stat(AbilityStatTemplate.builder("heal")
                                        .stacking(StatStackingType.ADDITIVE)
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 2.50009D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("absorption")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.ADDITIVE)
                                                .condition(ability -> ability.getRankModifierData("absorption").isEnabled())
                                                .build())
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 19.9995D)
                                        .formatValue(value -> (int) MathUtils.round(value, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("cooldown")
                                        .stacking(StatStackingType.PARALLEL)
                                        .thresholdValue(0D, Double.MAX_VALUE)
                                        .initialValue(15D, 10D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 4.9985D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("hide_duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("heal_amount")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("hiding")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("healing")
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 8, 15).star(1, 14, 15).star(2, 2, 17).star(3, 20, 17).star(4, 2, 22).star(5, 11, 22).star(6, 20, 22).star(7, 2, 27).star(8, 20, 27)
                                        .link(5, 2).link(5, 3).link(5, 4).link(5, 6).link(5, 7).link(5, 8).link(0, 1)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("revival")
                                .requiredLevel(5)
                                .rankModifier(1, "piercing")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("radius")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(5D, 10D)
                                        .targetValue(RelicsScalingModels.EXPONENTIAL.get(), 24.97833D)
                                        .rounding(Math::round)
                                        .build())
                                .stat(AbilityStatTemplate.builder("heal")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 1D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 4.99992D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("damage")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 1D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 4.99992D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("paralysis")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.5D, 1D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 4.99992D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("leaves_consumed")
                                                .formatValue((value) -> String.valueOf((int) MathUtils.round(value, 0)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_negated")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_dealt")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("piercing", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("paralysis_duration")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("piercing", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("consuming_leaves")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("leaves_impact")
                                                .rankModifierVisibilityState("piercing", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 13, 5).star(1, 2, 14).star(2, 11, 17).star(3, 20, 19).star(4, 8, 28)
                                        .link(2, 0).link(2, 4).link(2, 1).link(2, 3)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(200)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.FOREST)
                        .entry(LootEntries.TROPIC)
                        .build())
                .build();
    }

    public boolean isHiding(ItemStack stack) {
        return RelicsDataComponents.LEAFY_MANTLE_HIDING.getOrDefault(stack, false);
    }

    public void setHiding(ItemStack stack, boolean hiding) {
        RelicsDataComponents.LEAFY_MANTLE_HIDING.set(stack, hiding);
    }

    public int getCurrentProgress(ItemStack stack) {
        return RelicsDataComponents.LEAFY_MANTLE_PROGRESS.getOrDefault(stack, 0);
    }

    public void setCurrentProgress(ItemStack stack, int progress) {
        RelicsDataComponents.LEAFY_MANTLE_PROGRESS.set(stack, Math.clamp(progress, 0, this.getMaxProgress()));
    }

    public void addCurrentProgress(ItemStack stack, int progress) {
        this.setCurrentProgress(stack, this.getCurrentProgress(stack) + progress);
    }

    public int getMaxProgress() {
        return 10;
    }

    public int getInvisibilityCooldown(ItemStack stack) {
        return RelicsDataComponents.LEAFY_MANTLE_INVISIBILITY_COOLDOWN.getOrDefault(stack, 0);
    }

    public void setInvisibilityCooldown(ItemStack stack, int cooldown) {
        RelicsDataComponents.LEAFY_MANTLE_INVISIBILITY_COOLDOWN.set(stack, cooldown);
    }

    public void addInvisibilityCooldown(ItemStack stack, int cooldown) {
        this.setInvisibilityCooldown(stack, this.getInvisibilityCooldown(stack) + cooldown);
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof EntityLivingBase entity))
            return;

        var level = entity.worldObj;

        var progress = this.getCurrentProgress(stack);
        var hiding = this.isHiding(stack);

        boolean inLeaves = isInLeaves(level, entity);

        var cooldown = this.getInvisibilityCooldown(stack);

        if (cooldown > 0)
            this.addInvisibilityCooldown(stack, -1);

        if (level.isRemote && inLeaves)
            ClientSide.climb(entity);

        if (inLeaves && cooldown <= 0) {
            if (!hiding)
                this.setHiding(stack, true);
            if (progress < this.getMaxProgress())
                this.addCurrentProgress(stack, 1);

            if (!level.isRemote && this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("camouflage").getRankModifierData("disappearance").isEnabled())
                entity.addPotionEffect(Effects.instance(RelicsMobEffects.VANISHING, 5, 0, false, false));

            if (entity.ticksExisted % 20 == 0) {
                if (entity.getHealth() < entity.getMaxHealth()) {
                    var heal = (float) Math.min(this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("camouflage").getStatData("heal").getStackedValue(), entity.getMaxHealth() - entity.getHealth());

                    entity.heal(heal);

                    if (!level.isRemote) {
                        this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("camouflage").getStatisticData().getMetricData("heal_amount").addValue(heal);

                        this.getRelicData(entity, stack).getLevelingData().addExperience("camouflage", "healing", heal);
                    }
                }

                if (!level.isRemote) {
                    this.getRelicData(entity, stack).getLevelingData().addExperience("camouflage", "hiding", 1);

                    this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("camouflage").getStatisticData().getMetricData("hide_duration").addValue(1);
                }
            }
        } else {
            if (hiding)
                this.setHiding(stack, false);

            if (progress > 0)
                this.addCurrentProgress(stack, -1);
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        super.onUnequip(slotContext, newStack, stack);

        if (ItemUtils.item(stack) == ItemUtils.item(newStack))
            return;

        var entity = slotContext.entity();

        EntityUtils.removeAttribute(entity, RelicsAttributes.MAX_ABSORPTION, RelicAttributeModifier.Operation.ADD_VALUE, CommonEvents.ATTRIBUTE);
    }

    @EventBusSubscriber
    public static class CommonEvents {
        public static final ResourceLocation ATTRIBUTE = new ResourceLocation(Relics.MODID, "leafy_mantle/absorption");

        @SubscribeEvent
        public static void onLivingTick(LivingEvent.LivingUpdateEvent event) {
            if (!(event.entityLiving instanceof EntityLivingBase entity) || entity.worldObj.isRemote)
                return;

            var total = 0F;

            for (var entry : RelicStacks.of(entity, RelicsItems.LEAFY_MANTLE.get(), "camouflage").withRank("absorption")) {
                var stack = entry.stack();
                var relic = (LeafyMantleItem) entry.relic();

                if (!relic.isHiding(stack) || relic.getCurrentProgress(stack) < relic.getMaxProgress())
                    continue;

                total += (float) entry.stackedStat("absorption");
            }

            var current = entity.getAbsorptionAmount();
            var cap = Math.max(current, total);

            if (cap > 0F) {
                EntityUtils.resetAttribute(entity, RelicsAttributes.MAX_ABSORPTION, cap, RelicAttributeModifier.Operation.ADD_VALUE, ATTRIBUTE);

                if (current < total)
                    entity.setAbsorptionAmount(total);
            }
        }

        @SubscribeEvent
        public static void onLivingIncomingDamage(LivingIncomingDamageEvent event) {
            if (event.getSource() != DamageSource.fall)
                return;

            var entity = event.getEntity();
            var level = entity.worldObj;

            if (!isLeaves(level, MathHelper.floor_double(entity.posX), MathHelper.floor_double(entity.boundingBox.minY - 0.5D), MathHelper.floor_double(entity.posZ)))
                return;

            if (!RelicStacks.of(entity, RelicsItems.LEAFY_MANTLE.get(), "camouflage").isEmpty())
                event.setCanceled(true);
        }

        @SubscribeEvent
        public static void onLivingDamage(LivingDamageEvent.Pre event) {
            var entity = event.getEntity();
            var level = entity.worldObj;
            var random = level.rand;

            var damage = event.getNewDamage();
            var health = entity.getHealth();
            var absorption = entity.getAbsorptionAmount();

            if (damage < health)
                return;

            var damageToThreshold = health - 0.1F;
            var damageToNegate = damage - damageToThreshold - absorption;

            if (damageToNegate <= 0)
                return;

            for (var entry : RelicStacks.of(entity, RelicsItems.LEAFY_MANTLE.get(), "revival")) {
                var stack = entry.stack();
                var relic = (LeafyMantleItem) entry.relic();

                var radius = (int) relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("revival").getStatData("radius").getValue();
                var heal = (float) relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("revival").getStatData("heal").getValue();

                var center = BlockPos.of(entity);

                var positions = IntStream.rangeClosed(-radius, radius).boxed()
                        .flatMap(dx -> IntStream.rangeClosed(-radius, radius)
                                .boxed()
                                .flatMap(dy -> IntStream.rangeClosed(-radius, radius)
                                        .mapToObj(dz -> new BlockPos(center.getX() + dx, center.getY() + dy, center.getZ() + dz))))
                        .filter(pos -> isLeaves(level, pos.getX(), pos.getY(), pos.getZ()))
                        .sorted(Comparator.comparingDouble(pos -> distSqr(pos, center)))
                        .toList();

                if (positions.size() * heal < damageToNegate)
                    continue;

                var blocks = 0;
                var diff = -damageToNegate;

                for (var pos : positions) {
                    ServerScheduler.schedule(blocks + random.nextInt(10), () -> {
                        var block = level.getBlock(pos.getX(), pos.getY(), pos.getZ());
                        var meta = level.getBlockMetadata(pos.getX(), pos.getY(), pos.getZ());

                        if (!isLeaves(level, pos.getX(), pos.getY(), pos.getZ()))
                            return;

                        // Modern destroyBlock(pos, false): the break particles and sound, no drops.
                        level.playAuxSFX(2001, pos.getX(), pos.getY(), pos.getZ(), Block.getIdFromBlock(block) + (meta << 12));
                        level.setBlockToAir(pos.getX(), pos.getY(), pos.getZ());

                        var state = BlockState.of(block, meta);

                        var leaves = new LeavesBlockEntity(RelicsEntities.LEAVES_BLOCK.get(), level);

                        var posVec = new Vec3(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D);

                        var toPlayer = Vec3.position(entity).subtract(posVec).normalize();
                        var randomVec = new Vec3(MathUtils.randomFloat(random), MathUtils.randomFloat(random), MathUtils.randomFloat(random));
                        var perpendicular = randomVec.subtract(toPlayer.scale(randomVec.dot(toPlayer))).normalize().scale(0.5D + random.nextDouble() * 0.5D);

                        leaves.setParalysis((float) relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("revival").getStatData("paralysis").getValue());
                        leaves.setDeltaMovement(perpendicular.scale(0.5F + random.nextFloat()));
                        leaves.setFlawless(relic.getRelicData(entity, stack).isVisuallyFlawless());
                        leaves.setPos(posVec.x(), posVec.y(), posVec.z());
                        leaves.setBlockState(state);
                        leaves.setTarget(entity);
                        leaves.setOwner(entity);
                        leaves.setDamage(heal);
                        leaves.setStack(stack);

                        level.spawnEntityInWorld(leaves);

                        if (!level.isRemote) {
                            relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("revival").getStatisticData().getMetricData("leaves_consumed").addValue(1);

                            relic.getRelicData(entity, stack).getLevelingData().addExperience("revival", "consuming_leaves", 1);
                        }
                    });

                    blocks++;

                    diff += heal;

                    if (diff >= 0)
                        break;
                }

                event.setNewDamage(damageToThreshold);

                if (!level.isRemote)
                    entry.addMetric("damage_negated", damageToNegate);

                if (diff > 0) {
                    var healAmount = diff;

                    ServerScheduler.schedule(1, () -> entity.heal(healAmount));
                }

                break;
            }
        }

        private static void onInteract(EntityLivingBase entity) {
            if (entity.worldObj.isRemote)
                return;

            for (var entry : RelicStacks.of(entity, RelicsItems.LEAFY_MANTLE.get(), "camouflage").withRank("disappearance")) {
                var stack = entry.stack();
                var relic = (LeafyMantleItem) entry.relic();

                ServerScheduler.schedule(1, () -> relic.setInvisibilityCooldown(stack, (int) (relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("camouflage").getStatData("cooldown").getValue() * 20)));
            }
        }

        @SubscribeEvent
        public static void onLivingHurt(LivingIncomingDamageEvent event) {
            if (event.getAmount() > 0) {
                var entity = event.getEntity();

                for (var stack : RelicStacks.lookup(entity, RelicsItems.LEAFY_MANTLE.get(), "camouflage").located().getStacks()) {
                    var relic = (LeafyMantleItem) stack.getItem();

                    relic.setHiding(stack, false);
                    relic.setCurrentProgress(stack, 0);
                }
            }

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
    }

    /**
     * Upstream's {@code BlockTags.LEAVES}: vanilla and modded leaves (Forge's isLeaves, or the leaves material).
     */
    public static boolean isLeaves(World level, int x, int y, int z) {
        var block = level.getBlock(x, y, z);

        return block.getMaterial() == Material.leaves || block.isLeaves(level, x, y, z);
    }

    public static boolean isInLeaves(World level, EntityLivingBase entity) {
        var box = entity.boundingBox;

        for (int x = MathHelper.floor_double(box.minX); x <= MathHelper.floor_double(box.maxX); x++)
            for (int y = MathHelper.floor_double(box.minY); y <= MathHelper.floor_double(box.maxY); y++)
                for (int z = MathHelper.floor_double(box.minZ); z <= MathHelper.floor_double(box.maxZ); z++)
                    if (isLeaves(level, x, y, z))
                        return true;

        return false;
    }

    private static double distSqr(BlockPos a, BlockPos b) {
        double dx = a.getX() - b.getX(), dy = a.getY() - b.getY(), dz = a.getZ() - b.getZ();

        return dx * dx + dy * dy + dz * dz;
    }

    @SideOnly(Side.CLIENT)
    private static final class ClientSide {
        /**
         * Holding jump inside leaves climbs them. The jump key is read at its binding (other mods replace
         * {@code movementInput}).
         */
        static void climb(EntityLivingBase entity) {
            var mc = Minecraft.getMinecraft();

            if (entity == mc.thePlayer && mc.currentScreen == null && mc.gameSettings.keyBindJump.getIsKeyPressed())
                entity.motionY = 0.25D;
        }
    }
}
