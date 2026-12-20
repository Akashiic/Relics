package it.hurts.sskirillss.relics.items.relics.head;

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
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.init.RelicsScalingModels;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.leveling.LevelingTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.LootTemplate;
import it.hurts.sskirillss.relics.items.relics.base.data.loot.misc.LootEntries;
import it.hurts.sskirillss.relics.items.relics.base.data.research.ResearchTemplate;
import it.hurts.sskirillss.relics.utils.MathUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraft.enchantment.EnchantmentHelper;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;

public class ChefHatItem extends WearableRelicItem {
    @Override
    public String getCurioSlot() {
        return "head";
    }

    @Override
    public RelicTemplate constructDefaultRelicTemplate() {
        return RelicTemplate.builder()
                .abilities(AbilitiesTemplate.builder()
                        .ability(AbilityTemplate.builder("satiety")
                                .levelContribution(10)
                                .rankModifier(1, "quick_meal")
                                .rankModifier(3, "meatball_healing")
                                .rankModifier(5, "cooked_meatball")
                                .stat(AbilityStatTemplate.builder("chance")
                                        .stacking(StatStackingType.PARALLEL)
                                        .initialValue(0.1D, 0.15D)
                                        .thresholdValue(0D, 1D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 0.75008D)
                                        .formatValue(value -> (int) MathUtils.round(value * 100, 0))
                                        .build())
                                .stat(AbilityStatTemplate.builder("healing")
                                        .stacking(AbilityStatStackingTemplate.builder(StatStackingType.BEST)
                                                .condition(ability -> ability.getRankModifierData("meatball_healing").isEnabled())
                                                .build())
                                        .initialValue(1D, 2D)
                                        .targetValue(RelicsScalingModels.MULTIPLICATIVE_BASE.get(), 10.001D)
                                        .formatValue(value -> MathUtils.round(value, 1))
                                        .build())
                                .experienceSources(ExperienceSourcesTemplate.builder()
                                        .source(ExperienceSourceTemplate.builder("drop")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("consume")
                                                .build())
                                        .source(ExperienceSourceTemplate.builder("healing")
                                                .rankModifierVisibilityState("meatball_healing", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .statistic(AbilityStatisticTemplate.builder()
                                        .metric(AbilityMetricTemplate.builder("meatballs_dropped")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("raw_meatballs_eaten")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("cooked_meatballs_eaten")
                                                .formatValue(value -> String.valueOf(value.intValue()))
                                                .build())
                                        .metric(AbilityMetricTemplate.builder("health_restored")
                                                .formatValue(value -> String.valueOf(MathUtils.round(value, 1)))
                                                .rankModifierVisibilityState("meatball_healing", VisibilityState.OBFUSCATED)
                                                .build())
                                        .build())
                                .research(ResearchTemplate.builder()
                                        .star(0, 3, 12).star(1, 11, 14).star(2, 18, 9).star(3, 17, 13).star(4, 4, 17).star(5, 12, 7)
                                        .link(2, 3).link(3, 1).link(0, 4).link(4, 1).link(5, 0).link(5, 2)
                                        .build())
                                .build())
                        .build())
                .leveling(LevelingTemplate.builder()
                        .initialCost(100)
                        .step(100)
                        .build())
                .loot(LootTemplate.builder()
                        .entry(LootEntries.VILLAGE)
                        .build())
                .build();
    }

    public static double getMeatballConsumptionSpeedMultiplier(EntityLivingBase entity) {
        if (entity == null)
            return 1D;

        var count = RelicStacks.of(entity, RelicsItems.CHEF_HAT.get(), "satiety").count("quick_meal");

        return count <= 0 ? 1D : 3D * count;
    }

    public static void onMeatballConsumed(EntityLivingBase entity, boolean cooked) {
        if (entity == null)
            return;

        var hats = RelicStacks.lookup(entity, RelicsItems.CHEF_HAT.get(), "satiety");
        var consumedMetric = cooked ? "cooked_meatballs_eaten" : "raw_meatballs_eaten";

        for (var entry : hats.active(ability -> true)) {
            entry.addExperience("consume", 1);
            entry.addMetric(consumedMetric, 1);
        }

        var healing = hats.stacking("healing");
        var maxHealing = healing.total().orElse(0D) * (cooked ? 2D : 1D);

        if (maxHealing <= 0D)
            return;

        var before = entity.getHealth();

        entity.heal((float) maxHealing);

        var restored = Math.max(0F, entity.getHealth() - before);

        if (restored <= 0F)
            return;

        var healingEntry = healing.entries().getFirst().source();

        healingEntry.addExperience("healing", restored);
        healingEntry.addMetric("health_restored", restored);
    }

    @EventBusSubscriber
    public static class CommonEvents {
        @SubscribeEvent
        public static void onLivingDeath(LivingDeathEvent event) {
            var target = event.entityLiving;

            var source = event.source.getEntity() instanceof EntityPlayer player ? player : null;

            if (source == null && target.func_94060_bK() instanceof EntityPlayer player)
                source = player;

            if (source == null || source.worldObj.isRemote)
                return;

            var random = source.getRNG();
            var cookedByFireAspect = "player".equals(event.source.getDamageType())
                    && EnchantmentHelper.getFireAspectModifier(source) > 0;
            var cookedByFire = target.isBurning()
                    || event.source.isFireDamage()
                    || cookedByFireAspect;

            for (var entry : RelicStacks.forStat(source, RelicsItems.CHEF_HAT.get(), "satiety", "chance")) {
                var chance = entry.stat("chance");

                if (chance <= 0D)
                    continue;

                if (random.nextDouble() > chance)
                    continue;

                var cookedDrop = entry.rank("cooked_meatball") || cookedByFire;
                var item = cookedDrop
                        ? RelicsItems.COOKED_MEATBALL.get()
                        : RelicsItems.RAW_MEATBALL.get();

                target.entityDropItem(new ItemStack(item, 1), 0F);

                entry.addExperience("drop", 1);
                entry.addMetric("meatballs_dropped", 1);
            }
        }
    }
}
