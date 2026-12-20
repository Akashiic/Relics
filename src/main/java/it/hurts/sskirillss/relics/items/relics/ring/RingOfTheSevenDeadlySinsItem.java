package it.hurts.sskirillss.relics.items.relics.ring;

import it.hurts.sskirillss.relics.utils.KnownMovement;
import it.hurts.sskirillss.relics.utils.ItemUtils;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import it.hurts.sskirillss.relics.misc.codec.Codec;
import it.hurts.sskirillss.relics.misc.codec.RecordCodecBuilder;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.utility.ContainerSlotClickEvent;
import it.hurts.sskirillss.relics.api.relics.*;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilitiesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourceTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.ExperienceSourcesTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.SelectorType;
import it.hurts.sskirillss.relics.init.*;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.utils.RelicStackingUtils;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.ServerScheduler;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.potion.PotionEffect;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicAttributeModifier;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import baubles.api.BaublesApi;
import it.hurts.sskirillss.relics.utils.mc.DamageSources;
import net.minecraft.block.Block;
import net.minecraft.entity.EntityAgeable;
import net.minecraft.entity.ai.attributes.IAttributeInstance;
import net.minecraft.entity.passive.EntityAnimal;
import net.minecraft.item.Item;
import net.minecraft.item.ItemFood;
import net.minecraft.util.DamageSource;
import net.minecraftforge.event.entity.living.LivingDropsEvent;
import net.minecraftforge.event.entity.EntityJoinWorldEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.player.PlayerUseItemEvent;
import net.minecraftforge.event.world.BlockEvent;
import net.minecraftforge.oredict.OreDictionary;
import net.minecraft.world.World;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import net.minecraftforge.event.entity.item.ItemTossEvent;
import it.hurts.sskirillss.relics.api.events.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.player.AttackEntityEvent;
import net.minecraftforge.event.entity.player.EntityItemPickupEvent;
import net.minecraftforge.event.entity.player.PlayerEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import it.hurts.sskirillss.relics.utils.curios.CuriosApi;
import it.hurts.sskirillss.relics.utils.SlotContext;

import java.util.ArrayList;

public class RingOfTheSevenDeadlySinsItem extends WearableRelicItem {
    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("pride")
                                .initialMaxLevel(10)
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("multiplier")
                                        .initialValue(0.025D, 0.05D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.1D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("height_advantage")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("additional_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_received")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 20, 4).star(1, 20, 18).star(2, 20, 28).star(3, 6, 25).star(4, 2, 14).star(5, 8, 10).star(6, 14, 3).star(7, 3, 4)
                                        .link(5, 4).link(4, 3).link(3, 2).link(3, 1).link(3, 0).link(3, 6).link(5, 7)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("envy")
                                .initialMaxLevel(10)
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("outgoing_damage_multiplier")
                                        .initialValue(0.005D, 0.015D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.025D)
                                        .formatValue(value -> MathUtils.round(value * 100, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("incoming_damage_multiplier")
                                        .initialValue(0.75D, 0.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.25D)
                                        .formatValue(value -> MathUtils.round(value * 100, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("health_gap")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("offensive_shift")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("defensive_shift")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 5, 21).star(1, 5, 14).star(2, 12, 7).star(3, 19, 12).star(4, 19, 20).star(5, 16, 28)
                                        .link(0, 1).link(1, 2).link(2, 3).link(3, 4).link(4, 5)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("wrath")
                                .initialMaxLevel(10)
                                .targeting(AbilityTargetingTemplate.builder()
                                        .selector(SelectorType.HARMFUL)
                                        .build())
                                .stat(AbilityStatTemplate.builder("window")
                                        .initialValue(1D, 2D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 5D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .stat(AbilityStatTemplate.builder("early_multiplier")
                                        .initialValue(0.1D, 0.25D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 1D)
                                        .formatValue(value -> MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("late_multiplier")
                                        .initialValue(1D, 0.75D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.25D)
                                        .formatValue(value -> MathUtils.round(value * 100, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("timing")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("windows")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("bonus_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("reduced_damage")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 11, 4).star(1, 19, 5).star(2, 18, 19).star(3, 11, 28).star(4, 10, 10)
                                        .link(3, 2).link(4, 2).link(4, 0).link(4, 1)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("sloth")
                                .initialMaxLevel(10)
                                .stat(AbilityStatTemplate.builder("time")
                                        .initialValue(10D, 7.5D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.9975D)
                                        .formatValue(value -> MathUtils.round(value, 2))
                                        .build())
                                .stat(AbilityStatTemplate.builder("speed")
                                        .initialValue(1D, 0.75D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.24975D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("immortality")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("immortality_duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("damage_from_moving")
                                                .formatValue((value) -> String.valueOf(MathUtils.round(value, 1)))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 13, 3).star(1, 5, 25).star(2, 11, 14).star(3, 3, 19).star(4, 13, 23).star(5, 7, 7).star(6, 18, 9)
                                        .link(0, 2).link(2, 1).link(2, 5).link(2, 3).link(2, 4).link(2, 6)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("greed")
                                .initialMaxLevel(10)
                                .stat(AbilityStatTemplate.builder("luck")
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 10D)
                                        .formatValue(value -> (int) MathUtils.round(value, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("looting")
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 10D)
                                        .formatValue(value -> (int) MathUtils.round(value, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("chance")
                                        .initialValue(0.1D, 0.075D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.00998D)
                                        .formatValue(value -> MathUtils.round(value * 100, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("ore")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("mob")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("nullification")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("nullified_tables")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 12, 4).star(1, 19, 10).star(2, 6, 16).star(3, 13, 22).star(4, 19, 17).star(5, 4, 7).star(6, 7, 10)
                                        .link(0, 1).link(1, 2).link(2, 3).link(3, 4).link(5, 0).link(5, 6)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("gluttony")
                                .initialMaxLevel(10)
                                .stat(AbilityStatTemplate.builder("early_multiplier")
                                        .initialValue(0.0025, 0.005D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.1D)
                                        .formatValue(value -> MathUtils.round(value * 100, 2))
                                        .build())
                                .stat(AbilityStatTemplate.builder("late_multiplier")
                                        .initialValue(0.1D, 0.05)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.01D)
                                        .formatValue(value -> MathUtils.round(value * 100, 2))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("food")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("positive_duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("negative_duration")
                                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 2, 14).star(1, 5, 22).star(2, 11, 21).star(3, 12, 14).star(4, 9, 12).star(5, 5, 12).star(6, 13, 8).star(7, 4, 8)
                                        .link(0, 1).link(2, 3).link(0, 5).link(3, 4).link(5, 7).link(4, 6)
                                        .build())
                                .build())
                        .ability(AbilityTemplate.builder("lust")
                                .initialMaxLevel(10)
                                .stat(AbilityStatTemplate.builder("amount")
                                        .initialValue(1D, 3D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 13D)
                                        .formatValue(value -> (int) MathUtils.round(value, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("time")
                                        .initialValue(360D, 420D)
                                        .targetValue(RelicsScalingModels.ADDITIVE.get(), 720D)
                                        .formatValue(value -> MathUtils.round(value, 0))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("offspring")
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("extra_offspring")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("breeding_attempts")
                                                .formatValue((value) -> String.valueOf(value.intValue()))
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 13, 7).star(1, 11, 12).star(2, 7, 7).star(3, 7, 14).star(4, 15, 12).star(5, 19, 7).star(6, 19, 13).star(7, 2, 16).star(8, 13, 23).star(9, 20, 17)
                                        .link(6, 5).link(5, 4).link(4, 0).link(0, 1).link(1, 2).link(2, 3).link(3, 7).link(7, 8).link(8, 9).link(9, 6)
                                        .build())
                                .build())
                        .build())
                .statistic(RelicStatisticTemplate.builder()
                        .metric(RelicMetricTemplate.builder("retention_time") // FIXME @RelicTemplate
                                .formatValue((value) -> MathUtils.formatTime(value.intValue()))
                                .component((entity, stack) -> Component.translatable("relics.description.statistic.relic.retention_time"))
                                .build())
                        .metric(RelicMetricTemplate.builder("unequip_attempts")
                                .formatValue((value) -> String.valueOf(value.intValue()))
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .maxRank(0)
                        .step(200)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.THE_NETHER, LootEntries.NETHER_LIKE)
                        .build())
                .build();
    }

    public int getHurtTimer(ItemStack stack) {
        return RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_HURT_TIMER.getOrDefault(stack, 0);
    }

    public void setHurtTimer(ItemStack stack, int value) {
        RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_HURT_TIMER.set(stack, Math.max(0, value));
    }

    public void addHurtTimer(ItemStack stack, int value) {
        this.setHurtTimer(stack, Math.max(this.getHurtTimer(stack), value));
    }

    public static int getHurtTimer(EntityPlayer player) {
        var max = 0;

        for (var stack : EntityUtils.findEquippedCurios(player, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get()))
            max = Math.max(max, RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_HURT_TIMER.getOrDefault(stack, 0));

        return max;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        var entity = slotContext.entity();

        // Upstream counts the timer down in inventoryTick, which Curios also calls for worn stacks; 1.7.10's onUpdate
        // only runs in the main inventory, so a worn ring kept it and never hurt (or turned the screen red) again.
        this.tickHurtTimer(stack);

        if (entity instanceof EntityPlayer player && !player.worldObj.isRemote) {
            if (this.getRelicData(player, stack).getAbilitiesData().getAbilityData("gluttony").canPlayerUse(player)) {
                var foodLevel = player.getFoodStats().getFoodLevel();
                var center = 10;

                var above = Math.max(0, foodLevel - center);
                var below = Math.max(0, center - foodLevel);

                var positive = above * this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gluttony").getStatData("early_multiplier").getValue();
                var negative = below * this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("gluttony").getStatData("late_multiplier").getValue();

                var modifier = Math.clamp(positive - negative, -0.9D, 1.0D);

                if (modifier > 0.0001D)
                    this.getRelicData(player, stack).getAbilitiesData().getAbilityData("gluttony").getStatisticData().getMetricData("positive_duration").addValue(1D / 20D);
                else if (modifier < -0.0001D)
                    this.getRelicData(player, stack).getAbilitiesData().getAbilityData("gluttony").getStatisticData().getMetricData("negative_duration").addValue(1D / 20D);

                var blacklist = RelicsConfigs.RELICS_CONFIG.getRingOfSDSGluttonyAttributesBlacklist();

                for (var instance : allAttributes(entity)) {
                    var attribute = instance.getAttribute();

                    var name = attribute.getAttributeUnlocalizedName();

                    // The config keeps upstream's modern ids; Relics' own gravity is named relics.gravity here.
                    if (blacklist.contains(name) || (attribute == RelicsAttributes.GRAVITY && blacklist.contains("minecraft:generic.gravity")))
                        continue;

                    EntityUtils.resetAttribute(entity, attribute, (float) modifier, RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, EntityUtils.getAttributeId(slotContext, stack, attribute, "gluttony"));
                }
            }
        }

        if (this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("sloth").canPlayerUse(entity)) {
            var slothData = RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_SLOTH.getOrDefault(stack, SlothData.create(Vec3.position(entity), entity.rotationYaw, entity.rotationPitch, 0));

            var positionDelta = Vec3.position(entity).distanceToSqr(new Vec3(slothData.x(), slothData.y(), slothData.z()));
            var rotationDelta = Math.abs(entity.rotationYaw - slothData.yaw()) + Math.abs(entity.rotationPitch - slothData.pitch());

            var stillTicks = slothData.stillTicks();
            var gainedImmortality = false;

            if (positionDelta > 0.0001D || rotationDelta > 0.001F) {
                stillTicks = 0;
            } else {
                stillTicks++;

                var requiredTicks = Math.max(1, (int) Math.round(this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("sloth").getStatData("time").getValue() * 20D));
                var hasImmortality = Effects.has(entity, RelicsMobEffects.IMMORTALITY);

                if (stillTicks >= requiredTicks && !entity.worldObj.isRemote) {
                    entity.addPotionEffect(Effects.instance(RelicsMobEffects.IMMORTALITY, 5, 0, false, false, true));

                    if (!hasImmortality)
                        gainedImmortality = true;
                }
            }

            RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_SLOTH.set(stack, slothData.with(Vec3.position(entity), entity.rotationYaw, entity.rotationPitch, stillTicks));

            if (gainedImmortality)
                this.getRelicData(entity, stack).getLevelingData().addExperience("sloth", "immortality", 1);

            if (Effects.has(entity, RelicsMobEffects.IMMORTALITY))
                this.getRelicData(entity, stack).getAbilitiesData().getAbilityData("sloth").getStatisticData().getMetricData("immortality_duration").addValue(1D / 20D);
        }
    }

    @Override
    public void onUpdate(ItemStack stack, World level, Entity entity, int slotId, boolean isSelected) {
        super.onUpdate(stack, level, entity, slotId, isSelected);

        this.tickHurtTimer(stack);
    }

    private void tickHurtTimer(ItemStack stack) {
        var timer = this.getHurtTimer(stack);

        if (timer > 0)
            this.setHurtTimer(stack, timer - 1);
    }

    /**
     * Greed's fortune and looting levels for an entity (upstream's getFortuneLevel/getLootingLevel curio hooks), added
     * to 1.7.10's EnchantmentHelper by {@code EnchantmentHelperGreedMixin}.
     */
    public static int greedLevel(EntityLivingBase entity, String stat) {
        if (entity == null)
            return 0;

        var total = 0;

        for (var stack : EntityUtils.findEquippedCurios(entity, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get())) {
            var relic = (RingOfTheSevenDeadlySinsItem) stack.getItem();
            var ability = relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData("greed");

            if (ability.canPlayerUse(entity))
                total += (int) Math.round(ability.getStatData(stat).getValue());
        }

        return total;
    }

    @SuppressWarnings("unchecked")
    private static java.util.Collection<IAttributeInstance> allAttributes(EntityLivingBase entity) {
        return new ArrayList<>((java.util.Collection<IAttributeInstance>) entity.getAttributeMap().getAllAttributes());
    }

    /**
     * Cursed: out of a Baubles slot only in creative. A try on the server hurts (upstream's slot click event and
     * C2SHurtPlayer); Baubles asks this on both sides when a slot is clicked.
     */
    @Override
    public boolean canUnequip(ItemStack stack, EntityLivingBase entity) {
        if (entity instanceof EntityPlayer player && player.capabilities.isCreativeMode)
            return true;

        if (entity instanceof EntityPlayer player && !player.worldObj.isRemote && this.getHurtTimer(stack) <= 0) {
            if (player.attackEntityFrom(DamageSources.magic(), 1F)) {
                this.addHurtTimer(stack, 40);

                this.getRelicData(player, stack).getStatisticData().getMetricData("unequip_attempts").addValue(1);
            }
        }

        return false;
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        super.onUnequip(slotContext, newStack, stack);

        if (ItemUtils.item(stack) == ItemUtils.item(newStack))
            return;

        var entity = slotContext.entity();

        for (var instance : allAttributes(entity))
            EntityUtils.removeAttribute(entity, instance.getAttribute(), RelicAttributeModifier.Operation.ADD_MULTIPLIED_TOTAL, EntityUtils.getAttributeId(slotContext, stack, instance.getAttribute(), "gluttony"));
    }

    /**
     * Put on from the hand only into a free slot: swapping would take a worn (cursed) ring off.
     */
    @Override
    public boolean canEquipFromUse(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof EntityPlayer player))
            return false;

        var baubles = BaublesApi.getBaubles(player);

        if (baubles == null)
            return false;

        for (var i = 0; i < baubles.getSizeInventory(); i++)
            if (baubles.getStackInSlot(i) == null && baubles.isItemValidForSlot(i, stack))
                return true;

        return false;
    }

    @EventBusSubscriber
    public static class CommonEvents {
        private static final String LUST_DEADLINE = Relics.MODID + "LustDeadline";

        @SubscribeEvent
        public static void onLivingHurt1(LivingDamageEvent.Pre event) {
            var target = event.getEntity();
            var sourceEntity = event.getSource().getEntity();

            if (!(sourceEntity instanceof EntityLivingBase attacker) || attacker == target)
                return;

            var original = event.getNewDamage();
            var targetEye = Vec3.eyePosition(target).y;
            var attackerEye = Vec3.eyePosition(attacker).y;
            var verticalDelta = attackerEye - targetEye;

            if (verticalDelta <= 0)
                return;

            var attackerRings = RelicStackingUtils.stacks(attacker, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "pride");

            if (!attackerRings.isEmpty()) {
                var totalBonus = 0D;
                var ringBonuses = new ArrayList<Double>(attackerRings.size());

                for (var entry : attackerRings) {
                    if (!TargetingUtils.canHarm(attacker, target, entry.stack(), "pride")) {
                        ringBonuses.add(0D);
                        continue;
                    }

                    var perBlock = entry.stat("multiplier");
                    var bonus = verticalDelta * perBlock;

                    ringBonuses.add(bonus);
                    totalBonus += bonus;
                }

                if (totalBonus > 0) {
                    event.setNewDamage((float) (original * (1 + totalBonus)));

                    for (var i = 0; i < attackerRings.size(); i++) {
                        var entry = attackerRings.getEntries().get(i);
                        var extraDamage = original * ringBonuses.get(i);

                        entry.addExperience("height_advantage", extraDamage);
                        entry.addMetric("additional_damage", extraDamage);
                    }

                    return;
                }
            }

            if (target instanceof EntityLivingBase victim) {
                var victimRings = RelicStackingUtils.stacks(victim, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "pride");

                if (victimRings.isEmpty())
                    return;

                var totalPenalty = 0D;
                var ringPenalties = new ArrayList<Double>(victimRings.size());

                for (var entry : victimRings) {
                    var perBlock = entry.stat("multiplier");
                    var penalty = verticalDelta * perBlock;

                    ringPenalties.add(penalty);
                    totalPenalty += penalty;
                }

                if (totalPenalty <= 0)
                    return;

                event.setNewDamage((float) (original * (1 + totalPenalty)));

                for (var i = 0; i < victimRings.size(); i++) {
                    var entry = victimRings.getEntries().get(i);
                    var extraDamage = original * ringPenalties.get(i);

                    entry.addExperience("height_advantage", Math.abs(extraDamage));
                    entry.addMetric("damage_received", extraDamage);
                }
            }
        }

        @SubscribeEvent
        public static void onLivingHurt2(LivingDamageEvent.Pre event) {
            var target = event.getEntity();
            var speed = KnownMovement.of(target).multiply(1, 0, 1).length();

            if (speed <= 0)
                return;

            var rings = RelicStackingUtils.stacks(target, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "sloth");

            if (rings.isEmpty())
                return;

            var baseDamage = event.getNewDamage();
            var totalPenalty = 0D;
            var ringPenalties = new ArrayList<Double>(rings.size());

            for (var entry : rings) {
                var speedMultiplier = entry.stat("speed");
                var penalty = speed * speedMultiplier;

                ringPenalties.add(penalty);
                totalPenalty += penalty;
            }

            if (totalPenalty <= 0)
                return;

            event.setNewDamage((float) (baseDamage * (1 + totalPenalty)));

            for (var i = 0; i < rings.size(); i++) {
                var extraDamage = baseDamage * ringPenalties.get(i);

                rings.getEntries().get(i).addMetric("damage_from_moving", extraDamage);
            }
        }

        @SubscribeEvent
        public static void onLivingHurt3(LivingDamageEvent.Pre event) {
            if (!(event.getSource().getEntity() instanceof EntityLivingBase attacker))
                return;

            var rings = RelicStackingUtils.stacks(attacker, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "wrath");

            if (rings.isEmpty())
                return;

            var now = attacker.worldObj.getTotalWorldTime();
            var baseDamage = event.getNewDamage();
            var totalModifier = 1D;
            var ringModifiers = new ArrayList<Double>(rings.size());

            for (var entry : rings) {
                var stack = entry.stack();

                if (!TargetingUtils.canHarm(attacker, event.getEntity(), stack, "wrath")) {
                    ringModifiers.add(1D);
                    continue;
                }

                var windowTicks = Math.max(1, (int) Math.round(entry.stat("window") * 20D));
                var state = RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_WRATH.getOrDefault(stack, WrathData.create(now));
                var delta = now - state.lastHitTick();

                double modifier = 1D;

                if (delta < windowTicks) {
                    var mid = windowTicks / 2D;
                    var earlyMultiplier = entry.stat("early_multiplier");
                    var lateMultiplier = entry.stat("late_multiplier");

                    if (delta <= mid) {
                        var t = delta / mid;
                        var start = 1D + earlyMultiplier;

                        modifier = start + (1D - start) * t;
                    } else {
                        var t = (delta - mid) / Math.max(1D, windowTicks - mid);
                        var end = 1D - lateMultiplier;

                        modifier = 1D + (end - 1D) * t;
                    }
                }

                ringModifiers.add(modifier);
                totalModifier *= modifier;
            }

            event.setNewDamage((float) (baseDamage * totalModifier));

            for (var i = 0; i < rings.size(); i++) {
                var entry = rings.getEntries().get(i);
                var stack = entry.stack();
                var modifier = ringModifiers.get(i);
                var extraDamage = baseDamage * (modifier - 1D);

                entry.addMetric("windows", 1);
                entry.addExperience("timing", Math.abs(extraDamage));

                if (extraDamage > 0)
                    entry.addMetric("bonus_damage", extraDamage);
                else if (extraDamage < 0)
                    entry.addMetric("reduced_damage", Math.abs(extraDamage));

                RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_WRATH.set(stack, new WrathData(now));
            }
        }

        @SubscribeEvent
        public static void onLivingHurt4(LivingDamageEvent.Pre event) {
            if (!(event.getSource().getEntity() instanceof EntityLivingBase attacker))
                return;

            var target = event.getEntity();

            if (CommonEvents.applyEnvy(event, attacker, target, true))
                return;

            CommonEvents.applyEnvy(event, target, attacker, false);
        }

        private static boolean applyEnvy(LivingDamageEvent.Pre event, EntityLivingBase wearer, EntityLivingBase other, boolean wearerIsAttacker) {
            var rings = RelicStackingUtils.stacks(wearer, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "envy");

            if (rings.isEmpty())
                return false;

            var wearerHp = wearer.getHealth();
            var otherHp = other.getHealth();
            var diff = (otherHp - wearerHp) / 5F;
            var stat = wearerIsAttacker ? "outgoing_damage_multiplier" : "incoming_damage_multiplier";
            var modifiers = new ArrayList<Double>(rings.size());
            var totalModifier = 0D;

            for (var entry : rings) {
                if (wearerIsAttacker && !TargetingUtils.canHarm(wearer, other, entry.stack(), "envy")) {
                    modifiers.add(0D);
                    continue;
                }

                var perPoint = Math.abs(entry.stat(stat));
                var modifier = (wearerIsAttacker ? diff : -diff) * perPoint;

                modifiers.add(modifier);

                if (modifier > 0)
                    totalModifier += modifier;
            }

            if (totalModifier <= 0)
                return false;

            var baseDamage = event.getNewDamage();

            event.setNewDamage((float) (baseDamage * (1 + totalModifier)));

            for (var i = 0; i < rings.size(); i++) {
                var modifier = modifiers.get(i);

                if (modifier <= 0)
                    continue;

                var entry = rings.getEntries().get(i);
                var extraDamage = baseDamage * modifier;

                entry.addExperience("health_gap", extraDamage);

                if (wearerIsAttacker)
                    entry.addMetric("offensive_shift", extraDamage);
                else
                    entry.addMetric("defensive_shift", extraDamage);
            }

            return true;
        }

        /**
         * The pair breeding right now, set by {@code EntityAIMateLustMixin} around EntityAIMate#spawnBaby.
         */
        public static final ThreadLocal<BabySpawn> BREEDING = new ThreadLocal<>();

        @SubscribeEvent
        public static void onEntityJoinWorld(EntityJoinWorldEvent event) {
            var breeding = BREEDING.get();

            if (breeding == null || event.world.isRemote || !(event.entity instanceof EntityAgeable child) || child.getGrowingAge() >= 0)
                return;

            // Only the bred baby: the ring's own extra offspring join the world inside this call.
            BREEDING.remove();

            onBabySpawn(new BabySpawn(breeding.parentA(), breeding.parentB(), child, breeding.causedByPlayer()));
        }

        /**
         * Upstream's BabyEntitySpawnEvent: 1.7.10 has none (see {@link #onEntityJoinWorld}).
         */
        public static void onBabySpawn(BabySpawn event) {
            var player = event.getCausedByPlayer();

            if (player == null)
                return;

            long totalDeadlineExtension = 0L;

            for (var stack : EntityUtils.findEquippedCurios(player, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get())) {
                var relic = (RingOfTheSevenDeadlySinsItem) stack.getItem();

                if (!relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("lust").canPlayerUse(player))
                    continue;

                var parentA = event.getParentA();
                var parentB = event.getParentB();
                var child = event.getChild();

                var level = player.worldObj;
                var random = level.rand;

                if (child != null) {
                    var maxOffspring = Math.max(1, (int) Math.round(relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("lust").getStatData("amount").getValue()));
                    var count = random.nextInt(maxOffspring + 1);

                    for (int i = 0; i < count; i++) {
                        var extra = child.createChild(parentA);

                        if (extra == null)
                            continue;

                        extra.setGrowingAge(-24000);
                        extra.setLocationAndAngles(parentA.posX, parentA.posY, parentA.posZ, random.nextFloat() * 360F, 0F);
                        level.spawnEntityInWorld(extra);
                    }

                    relic.getRelicData(player, stack).getLevelingData().addExperience("lust", "offspring", count);
                    relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("lust").getStatisticData().getMetricData("extra_offspring").addValue(count);
                }

                relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("lust").getStatisticData().getMetricData("breeding_attempts").addValue(1);

                totalDeadlineExtension += (long) (relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("lust").getStatData("time").getValue() * 20);
            }

            if (totalDeadlineExtension > 0L) {
                var deadline = player.worldObj.getTotalWorldTime() + totalDeadlineExtension;

                CommonEvents.applyLustDeadline(event.getParentA(), deadline);
                CommonEvents.applyLustDeadline(event.getParentB(), deadline);
            }
        }

        @SubscribeEvent
        public static void onEntityTick(LivingEvent.LivingUpdateEvent event) {
            if (!(event.entityLiving instanceof EntityAnimal animal) || animal.worldObj.isRemote)
                return;

            var data = EntityUtils.persistentData(animal);

            if (!data.hasKey(LUST_DEADLINE))
                return;

            var deadline = data.getLong(LUST_DEADLINE);

            if (animal.worldObj.getTotalWorldTime() > deadline && animal.isEntityAlive())
                animal.attackEntityFrom(DamageSource.outOfWorld, Float.MAX_VALUE);
        }

        @SubscribeEvent
        public static void onBlockBreak(BlockEvent.BreakEvent event) {
            var player = event.getPlayer();

            if (player == null || !isOre(event.block, event.blockMetadata))
                return;

            for (var entry : RelicStackingUtils.stacks(player, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "greed"))
                entry.addExperience("ore", 1);
        }

        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            if (!(event.source.getEntity() instanceof EntityPlayer player))
                return;

            for (var entry : RelicStackingUtils.stacks(player, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "greed"))
                entry.addExperience("mob", 1);
        }

        @SubscribeEvent
        public static void onFoodEaten(PlayerUseItemEvent.Finish event) {
            var player = event.entityPlayer;
            var consumed = event.item;

            if (consumed == null || !(consumed.getItem() instanceof ItemFood food))
                return;

            var nutrition = food.func_150905_g(consumed);

            if (nutrition <= 0)
                return;

            for (var entry : RelicStackingUtils.stacks(player, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "gluttony"))
                entry.addExperience("food", nutrition);
        }

        /**
         * Greed's nullification (upstream's GreedLootModifier): an ore broken or a mob killed by a wearer may drop
         * nothing.
         *
         * <p>WIP(loot tables): upstream also empties chest and fishing loot through its global loot modifier; 1.7.10
         * has no loot tables to hook, so only block and mob drops are nullified.
         */
        private static boolean nullifiesLoot(EntityPlayer player) {
            if (player == null || player.worldObj.isRemote)
                return false;

            for (var stack : EntityUtils.findEquippedCurios(player, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get())) {
                var relic = (RingOfTheSevenDeadlySinsItem) stack.getItem();
                var ability = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData("greed");

                if (!ability.canPlayerUse(player))
                    continue;

                if (player.getRNG().nextDouble() < ability.getStatData("chance").getValue()) {
                    relic.getRelicData(player, stack).getLevelingData().addExperience("greed", "nullification", 1);
                    ability.getStatisticData().getMetricData("nullified_tables").addValue(1);

                    return true;
                }
            }

            return false;
        }

        @SubscribeEvent
        public static void onHarvestDrops(BlockEvent.HarvestDropsEvent event) {
            if (event.harvester != null && isOre(event.block, event.blockMetadata) && nullifiesLoot(event.harvester))
                event.drops.clear();
        }

        @SubscribeEvent
        public static void onLivingDrops(LivingDropsEvent event) {
            // A player's drops are the inventory (PlayerDropsEvent is a LivingDropsEvent); upstream's loot modifier
            // only empties loot tables, and a player's is empty.
            if (event.entityLiving instanceof EntityPlayer)
                return;

            if (event.source.getEntity() instanceof EntityPlayer player && nullifiesLoot(player))
                event.setCanceled(true);
        }

        /**
         * Upstream's {@code Tags.Blocks.ORES}: a block whose ore dictionary names start with "ore".
         */
        private static boolean isOre(Block block, int meta) {
            var item = Item.getItemFromBlock(block);

            if (item == null)
                return false;

            for (var id : OreDictionary.getOreIDs(new ItemStack(item, 1, meta)))
                if (OreDictionary.getOreName(id).startsWith("ore"))
                    return true;

            return false;
        }

        @SubscribeEvent
        public static void onLivingHurt4(LivingDamageEvent.Post event) {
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

        private static void onInteract(EntityLivingBase entity) {
            if (entity.worldObj.isRemote)
                return;

            for (var entry : RelicStackingUtils.stacks(entity, RelicsItems.RING_OF_THE_SEVEN_DEADLY_SINS.get(), "sloth")) {
                var stack = entry.stack();

                ServerScheduler.schedule(1, () -> RelicsDataComponents.RING_OF_THE_SEVEN_DEADLY_SINS_SLOTH.set(stack, SlothData.create(Vec3.position(entity), entity.rotationYaw, entity.rotationPitch, 0)));
            }
        }

        private static void applyLustDeadline(EntityAgeable entity, long deadline) {
            if (!(entity instanceof EntityAnimal animal))
                return;

            EntityUtils.persistentData(animal).setLong(LUST_DEADLINE, deadline);
        }
    }

    public record SlothData(double x, double y, double z, float yaw, float pitch, int stillTicks) {
        public static final Codec<SlothData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.DOUBLE.fieldOf("x").forGetter(SlothData::x),
                Codec.DOUBLE.fieldOf("y").forGetter(SlothData::y),
                Codec.DOUBLE.fieldOf("z").forGetter(SlothData::z),
                Codec.FLOAT.fieldOf("yaw").forGetter(SlothData::yaw),
                Codec.FLOAT.fieldOf("pitch").forGetter(SlothData::pitch),
                Codec.INT.fieldOf("still_ticks").forGetter(SlothData::stillTicks)
        ).apply(instance, SlothData::new));

        public static SlothData create(Vec3 pos, float yaw, float pitch, int stillTicks) {
            return new SlothData(pos.x, pos.y, pos.z, yaw, pitch, stillTicks);
        }

        public SlothData with(Vec3 pos, float yaw, float pitch, int stillTicks) {
            return new SlothData(pos.x, pos.y, pos.z, yaw, pitch, stillTicks);
        }
    }

    public record WrathData(long lastHitTick) {
        public static final Codec<WrathData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.LONG.fieldOf("last_hit_tick").forGetter(WrathData::lastHitTick)
        ).apply(instance, WrathData::new));

        public static WrathData create(long tick) {
            return new WrathData(tick);
        }
    }

    /**
     * Upstream's BabyEntitySpawnEvent, made by {@code EntityAIMateLustMixin}.
     */
    public record BabySpawn(EntityAnimal parentA, EntityAnimal parentB, EntityAgeable child, EntityPlayer causedByPlayer) {
        public EntityAnimal getParentA() {
            return parentA;
        }

        public EntityAnimal getParentB() {
            return parentB;
        }

        public EntityAgeable getChild() {
            return child;
        }

        public EntityPlayer getCausedByPlayer() {
            return causedByPlayer;
        }
    }
}
