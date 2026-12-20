package it.hurts.sskirillss.relics.items.relics.head;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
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
import it.hurts.sskirillss.relics.entities.GoldenToothEntity;
import it.hurts.sskirillss.relics.init.RelicsDataComponents;
import it.hurts.sskirillss.relics.init.RelicsEntities;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import it.hurts.sskirillss.relics.init.RelicsAttributes;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.mixin.common.PigZombieAccessor;
import it.hurts.sskirillss.relics.utils.WorldUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.entity.monster.EntityPigZombie;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.init.Items;
import net.minecraft.nbt.NBTTagCompound;
import net.minecraftforge.event.entity.living.LivingEvent;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import it.hurts.sskirillss.relics.utils.SlotContext;

public class PiglinMaskItem extends WearableRelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("neutrality")
                                .rankModifier(1, "legion")
                                .levelContribution(0)
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("target")
                                                .rankModifierVisibilityState("legion", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 6, 9).star(1, 16, 9).star(2, 11, 12).star(3, 3, 15).star(4, 19, 15).star(5, 11, 23)
                                        .link(2, 1).link(1, 4).link(4, 5).link(5, 3).link(3, 0).link(0, 2)
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("target")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .rankModifierVisibilityState("legion", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("barter")
                                .rankModifier(3, "pocket")
                                .stat(AbilityStatTemplate.builder("trades")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 11.75D)
                                        .rounding(Math::round)
                                        .build())
                                .stat(AbilityStatTemplate.builder("items_count")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.ADDITIVE)
                                                .condition(ability -> ability.getRankModifierData("pocket").isEnabled())
                                                .build())
                                        .initialValue(1D, 4D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 64.004D)
                                        .rounding(Math::round)
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("trade")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("pickup")
                                                .rankModifierVisibilityState("pocket", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 9, 7).star(1, 17, 13).star(2, 7, 20)
                                        .link(0, 1).link(1, 2)
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("currency")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("items")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("looting")
                                .requiredLevel(5)
                                .rankModifier(5, "frenzy")
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("chance")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.1D, 0.15D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.75008D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("health")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(10D, 7.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 2.5125D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("duration")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(5D, 10D)
                                        .targetValue(RelicsScalingModels.LOGARITHMIC.get(), 29.99998D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("attack_damage")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.ADDITIVE)
                                                .condition(ability -> ability.getRankModifierData("frenzy").isEnabled())
                                                .build())
                                        .initialValue(0.005D, 0.01D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.02999D)
                                        .formatValue(value -> MathUtils.round(value * 100, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("attack_speed")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.MULTIPLICATIVE)
                                                .condition(ability -> ability.getRankModifierData("frenzy").isEnabled())
                                                .build())
                                        .initialValue(0.005D, 0.01D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.06999D)
                                        .formatValue(value -> MathUtils.round(value * 100, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("drop")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("stack")
                                                .rankModifierVisibilityState("frenzy", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 12, 8).star(1, 4, 13).star(2, 13, 17).star(3, 18, 19).star(4, 14, 22)
                                        .link(2, 3).link(3, 0).link(0, 1).link(1, 4).link(4, 2)
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("teeth_dropped")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("teeth_picked_up")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("additional_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("frenzy", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("effect_duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .rankModifierVisibilityState("frenzy", VisibilityState.OBFUSCATED)
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("tripled_effect_duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .rankModifierVisibilityState("frenzy", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        // 1.7.10 has no bastions: the nether fortress's chests (nether_bridge) stand in for them.
                        .entry(LootEntries.BASTION, LootEntries.NETHER_LIKE)
                        .build())
                .build();
    }

    public int getStacks(ItemStack stack) {
        return RelicsDataComponents.PIGLIN_MASK_STACKS.getOrDefault(stack, 0);
    }

    public void setStacks(ItemStack stack, int stacks) {
        RelicsDataComponents.PIGLIN_MASK_STACKS.set(stack, Math.clamp(stacks, 0, PiglinMaskItem.getMaxStacks()));
    }

    public void addStacks(ItemStack stack, int stacks) {
        this.setStacks(stack, this.getStacks(stack) + stacks);
    }

    public static int getMaxStacks() {
        return 32;
    }

    private static double getFrenzyBonus(int stacks, double contribution) {
        return stacks * contribution * (stacks >= getMaxStacks() ? 3 : 1);
    }

    public int getDuration(ItemStack stack) {
        return RelicsDataComponents.PIGLIN_MASK_DURATION.getOrDefault(stack, 0);
    }

    public void setDuration(EntityLivingBase entity, ItemStack stack, int duration) {
        RelicsDataComponents.PIGLIN_MASK_DURATION.set(stack, Math.clamp(duration, 0, this.getMaxDuration(entity, stack)));
    }

    public void addDuration(EntityLivingBase entity, ItemStack stack, int duration) {
        this.setDuration(entity, stack, this.getDuration(stack) + duration);
    }

    public int getMaxDuration(EntityLivingBase entity, ItemStack stack) {
        return (int) this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("looting").getStatData("duration").getValue();
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);

        var entity = slotContext.entity();

        var duration = this.getDuration(stack);
        var stacks = this.getStacks(stack);

        if (entity.ticksExisted % 20 == 0) {
            if (duration > 0 || stacks > 0) {
                this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("looting").getStatisticData().getMetricData("effect_duration").addValue(1);

                if (stacks >= PiglinMaskItem.getMaxStacks())
                    this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("looting").getStatisticData().getMetricData("tripled_effect_duration").addValue(1);
            }

            if (duration > 0) {
                this.addDuration(entity, stack, -1);
            } else if (stacks > 0) {
                if (stacks >= PiglinMaskItem.getMaxStacks())
                    this.setStacks(stack, 0);
                else
                    this.addStacks(stack, -1);
            }

            // WIP(attack cooldown): the frenzy's attack speed bonus changes nothing on 1.7.10 (no attack cooldown);
            // its damage bonus works.
            EntityUtils.resetAttribute(slotContext, stack, RelicsAttributes.ATTACK_SPEED, (float) getFrenzyBonus(stacks, this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("looting").getStatData("attack_speed").getStackedValue()), RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
        }
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (ItemUtils.item(stack) == ItemUtils.item(newStack))
            return;

        EntityUtils.removeAttribute(slotContext, stack, RelicsAttributes.ATTACK_SPEED, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL);
    }

    /**
     * Upstream: the mask makes piglins neutral ({@code makesPiglinsNeutral}). Here: whether pigmen keep calm when this
     * entity provokes their pack ({@link it.hurts.sskirillss.relics.mixin.common.PigZombieNeutralityMixin}).
     */
    public static boolean isNeutralTo(Entity entity) {
        if (!(entity instanceof EntityLivingBase living))
            return false;

        for (var stack : EntityUtils.findEquippedCurios(living, RelicsItems.PIGLIN_MASK.get())) {
            var relic = (PiglinMaskItem) stack.getItem();

            if (relic.getRelicData(living, stack).getAbilitiesData().getAbilityData("neutrality").isAvailable())
                return true;
        }

        return false;
    }

    /**
     * Pigmen around {@code center} that may join the wearer's fight against {@code target} (upstream's piglins and
     * zombified piglins).
     */
    private static List<EntityPigZombie> legionAround(EntityLivingBase center, Entity target) {
        var result = new ArrayList<EntityPigZombie>();

        if (target == null || target instanceof EntityPigZombie || target == center)
            return result;

        for (var pigman : WorldUtils.getEntitiesOfClass(center.worldObj, EntityPigZombie.class, center.boundingBox.expand(32D, 32D, 32D))) {
            if (pigman.getEntityToAttack() != null || pigman.isChild() || !pigman.canEntityBeSeen(target))
                continue;

            result.add(pigman);
        }

        return result;
    }

    // Barter: 1.7.10 has no piglins, so pigmen near a wearer take gold ingots and golden teeth thrown to them and
    // throw back what piglins barter, in 1.7.10 items. The pending barter is kept in the pigman's entity data.

    private static final String BARTER_TAG = "relics:piglin_mask_barter";
    private static final int BARTER_TIME = 60;

    private static boolean isCurrency(ItemStack stack) {
        return stack != null && (stack.getItem() == Items.gold_ingot || stack.getItem() == RelicsItems.GOLDEN_TOOTH.get());
    }

    private static void tickBarter(EntityPigZombie pigman) {
        var level = pigman.worldObj;
        var data = EntityUtils.persistentData(pigman);

        if (data.hasKey(BARTER_TAG)) {
            var barter = data.getCompoundTag(BARTER_TAG);
            var time = barter.getInteger("time") - 1;

            if (time > 0) {
                barter.setInteger("time", time);

                if (time % 10 == 0)
                    pigman.playSound("mob.zombiepig.zpig", 0.6F, 1.4F + level.rand.nextFloat() * 0.3F);

                return;
            }

            data.removeTag(BARTER_TAG);

            var player = level.func_152378_a(new UUID(barter.getLong("playerMost"), barter.getLong("playerLeast")));

            if (player != null)
                finishBarter(pigman, player, barter.getInteger("count"));

            return;
        }

        if (pigman.ticksExisted % 10 != 0 || ((PigZombieAccessor) pigman).relics$getAngerLevel() > 0 || pigman.isChild())
            return;

        var player = level.getClosestPlayerToEntity(pigman, 16D);

        if (player == null)
            return;

        var eligible = new ArrayList<ItemStack>();
        var pocket = 0;

        for (var stack : EntityUtils.findEquippedCurios(player, RelicsItems.PIGLIN_MASK.get())) {
            var ability = ((PiglinMaskItem) stack.getItem()).getRelicData(player, stack).getAbilitiesData().getAbilityData("barter");

            if (!ability.canPlayerUse(player))
                continue;

            eligible.add(stack);

            if (ability.getRankModifierData("pocket").isEnabled())
                pocket += Math.max(0, (int) ability.getStatData("items_count").getValue());
        }

        if (eligible.isEmpty())
            return;

        for (var item : WorldUtils.getEntitiesOfClass(level, EntityItem.class, pigman.boundingBox.expand(1.5D, 1D, 1.5D))) {
            var stack = item.getEntityItem();

            if (item.isDead || item.delayBeforeCanPickup > 0 || !isCurrency(stack))
                continue;

            // Without "pocket" a pigman takes one piece, as a piglin does; with it, up to the masks' items count.
            var taken = Math.max(1, Math.min(stack.stackSize, pocket));

            stack.stackSize -= taken;

            if (stack.stackSize <= 0)
                item.setDead();
            else
                item.setEntityItemStack(stack);

            if (taken > 1) {
                var remaining = taken;

                for (var maskStack : eligible) {
                    var relic = (PiglinMaskItem) maskStack.getItem();
                    var ability = relic.getRelicData(player, maskStack).getAbilitiesData().getAbilityData("barter");

                    if (!ability.getRankModifierData("pocket").isEnabled())
                        continue;

                    var contribution = Math.min((int) ability.getStatData("items_count").getValue(), remaining);

                    if (contribution <= 0)
                        continue;

                    if (contribution > 1)
                        relic.getRelicData(player, maskStack).getLevelingData().addExperience("barter", "pickup", contribution - 1);

                    ability.getStatisticData().getMetricData("currency").addValue(contribution);
                    remaining -= contribution;

                    if (remaining <= 0)
                        break;
                }
            }

            var barter = new NBTTagCompound();

            barter.setInteger("time", BARTER_TIME);
            barter.setInteger("count", taken);
            barter.setLong("playerMost", player.getUniqueID().getMostSignificantBits());
            barter.setLong("playerLeast", player.getUniqueID().getLeastSignificantBits());

            data.setTag(BARTER_TAG, barter);

            pigman.getNavigator().clearPathEntity();
            pigman.playSound("random.pop", 0.4F, 0.8F);

            return;
        }
    }

    private static void finishBarter(EntityPigZombie pigman, EntityPlayer player, int count) {
        var random = pigman.getRNG();

        for (var stack : EntityUtils.findEquippedCurios(player, RelicsItems.PIGLIN_MASK.get())) {
            var relic = (PiglinMaskItem) stack.getItem();
            var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("barter");

            if (!ability.canPlayerUse(player))
                continue;

            var total = Math.max(1, random.nextInt(Math.max(1, (int) ability.getStatData("trades").getValue())) + 1) * count;

            for (int i = 0; i < total; i++) {
                var loot = PiglinBarterLoot.roll(random);

                pigman.entityDropItem(loot, 1F);

                relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("barter").getStatisticData().getMetricData("items").addValue(loot.stackSize);
                relic.getRelicData(player, stack).getLevelingData().addExperience("barter", "trade", 1);
            }
        }

        pigman.playSound("mob.zombiepig.zpig", 1F, 1.6F);
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
            if (event.entityLiving instanceof EntityPigZombie pigman && !pigman.worldObj.isRemote)
                tickBarter(pigman);
        }

        @SubscribeEvent
        public static void onLivingDamage1(LivingDamageEvent.Post event) {
            var target = event.getEntity();

            if (!(event.getSource().getEntity() instanceof EntityLivingBase source) || target instanceof EntityPigZombie || source.worldObj.isRemote)
                return;

            for (var entry : RelicStacks.of(source, RelicsItems.PIGLIN_MASK.get(), "neutrality").withRank("legion")) {
                for (var pigman : legionAround(source, target)) {
                    entry.addExperience("target", 1);
                    entry.addMetric("target", 1);

                    ((PigZombieAccessor) pigman).relics$becomeAngryAt(target);
                }
            }
        }

        @SubscribeEvent
        public static void onLivingDamage2(LivingDamageEvent.Post event) {
            var source = event.getSource().getEntity();
            var target = event.getEntity();

            if (source == null || target.worldObj.isRemote)
                return;

            for (var entry : RelicStacks.of(target, RelicsItems.PIGLIN_MASK.get(), "neutrality").withRank("legion")) {
                for (var pigman : legionAround(target, source)) {
                    entry.addExperience("target", 1);
                    entry.addMetric("target", 1);

                    ((PigZombieAccessor) pigman).relics$becomeAngryAt(source);
                }
            }
        }

        @SubscribeEvent
        public static void onLivingDamage3(LivingDamageEvent.Pre event) {
            if (!(event.getSource().getEntity() instanceof EntityLivingBase source))
                return;

            var originalDamage = event.getNewDamage();

            if (originalDamage <= 0F)
                return;

            var totalModifier = 0D;

            for (var entry : RelicStacks.of(source, RelicsItems.PIGLIN_MASK.get(), "looting").withRank("frenzy")) {
                var stack = entry.stack();
                var relic = (PiglinMaskItem) entry.relic();

                if (!TargetingUtils.canHarm(source, event.getEntity(), stack, "looting"))
                    continue;

                var stacks = relic.getStacks(stack);
                var modifier = originalDamage * getFrenzyBonus(stacks, entry.stackedStat("attack_damage"));

                entry.addMetric("additional_damage", modifier);

                totalModifier += modifier;
            }

            if (totalModifier > 0D)
                event.setNewDamage((float) (originalDamage + totalModifier));
        }

        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            if (!(event.source.getEntity() instanceof EntityLivingBase source))
                return;

            var entity = event.entityLiving;

            var level = source.worldObj;
            if (level.isRemote)
                return;

            var random = level.rand;
            var totalAmount = 0;

            for (var entry : RelicStacks.of(source, RelicsItems.PIGLIN_MASK.get(), "looting")) {
                var amount = MathUtils.multicast(random, entry.stat("chance"), (int) Math.ceil(entity.getMaxHealth() / entry.stat("health")));

                entry.addMetric("teeth_dropped", amount);
                entry.addExperience("drop", amount);
                totalAmount += amount;
            }

            for (int i = 0; i < totalAmount; i++) {
                var tooth = new GoldenToothEntity(RelicsEntities.GOLDEN_TOOTH.get(), level);

                tooth.setStacks(1);
                tooth.setPos(Vec3.eyePosition(entity));
                tooth.setDeltaMovement(MathUtils.randomFloat(random) * 0.35F, 0.25F + random.nextFloat() * 0.25F, MathUtils.randomFloat(random) * 0.35F);

                level.spawnEntityInWorld(tooth);
            }
        }
    }
}
