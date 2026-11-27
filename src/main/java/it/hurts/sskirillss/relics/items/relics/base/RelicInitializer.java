package it.hurts.sskirillss.relics.items.relics.base;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.AbilityStatTemplate;
import net.minecraft.item.ItemStack;

/**
 * Port of upstream {@code ItemMixin#onVerifyComponentsAfterLoad}: makes sure every ability of a relic
 * stack has rolled stats, rolling a whole ability in one go (quality-balanced) when it is missing.
 */
public final class RelicInitializer {
    private RelicInitializer() {
    }

    public static void verify(IRelicItem relic, ItemStack stack) {
        var relicData = relic.getRelicData(null, stack);
        var abilitiesData = relicData.getAbilitiesData();
        var existing = relicData.getComponent().getAbilities().getAbilities();

        for (AbilityTemplate abilityTemplate : relic.getDefaultAbilitiesTemplate().getAbilities().values()) {
            String abilityId = abilityTemplate.getId();
            var ability = abilitiesData.getAbilityData(abilityId);

            if (ability == null)
                continue;

            if (!existing.containsKey(abilityId)) {
                ability.randomizeStats();

                continue;
            }

            var stats = existing.get(abilityId).getStats();

            for (AbilityStatTemplate statTemplate : abilityTemplate.getStats().values())
                if (!stats.containsKey(statTemplate.getId()))
                    ability.randomizeStat(statTemplate.getId());
        }
    }
}
