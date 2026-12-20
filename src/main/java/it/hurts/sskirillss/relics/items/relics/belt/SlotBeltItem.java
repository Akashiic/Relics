package it.hurts.sskirillss.relics.items.relics.belt;

import it.hurts.sskirillss.relics.api.relics.data.AbilityStatData;
import it.hurts.sskirillss.relics.items.relics.base.WearableRelicItem;
import it.hurts.sskirillss.relics.items.relics.base.data.RelicSlotModifier;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

/**
 * Belts whose "slots" ability adds charm slots.
 * <p>
 * WIP(dynamic bauble slots): upstream applies {@link #getSlotModifiers} as a Curios slot modifier and keeps one shared
 * stacking modifier up to date on CurioChangeEvent and PlayerResearchChangedEvent. Baubles Expanded fixes its slots at
 * startup and cannot add slots to one player at run time, so nothing reads these modifiers yet (see WipFeatures).
 * {@link #getStackedSlotAmount} already gives the amount upstream would apply, stacking of several belts included.
 */
public abstract class SlotBeltItem extends WearableRelicItem {
    protected AbilityStatData getSlotAmount(EntityLivingBase entity, ItemStack stack) {
        return getRelicData(entity, stack).getAbilitiesData().getAbilityData("slots").getStatData("amount");
    }

    /** The extra charm slots this belt would give, after stat stacking with the other equipped belts. */
    public int getStackedSlotAmount(EntityLivingBase entity, ItemStack stack) {
        var stat = getSlotAmount(entity, stack);

        if (!stat.isAvailable())
            return 0;

        var total = stat.getStacking().total();

        return (int) (total.isPresent() ? total.getAsDouble() : stat.getStackedValue());
    }

    @Override
    public RelicSlotModifier getSlotModifiers(EntityLivingBase entity, ItemStack stack) {
        return RelicSlotModifier.builder()
                .modifier("charm", (int) getSlotAmount(entity, stack).getValue())
                .build();
    }
}
