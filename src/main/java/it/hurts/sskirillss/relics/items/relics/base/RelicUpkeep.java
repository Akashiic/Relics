package it.hurts.sskirillss.relics.items.relics.base;

import com.google.common.collect.MapMaker;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;
import net.minecraft.nbt.NBTTagCompound;

import java.util.Map;

/**
 * The per-tick bookkeeping of a carried or worn relic ({@link LegacyRelicDataMigration} and {@link RelicInitializer}),
 * skipped while the stack's data is already up to date. Relic data is written as a new tag each time, so a tag found
 * up to date stays so: it is remembered, by identity, and the next ticks only compare it. Weak keys: dropped with the
 * data. Server side, every tick, for every relic of every player.
 */
public final class RelicUpkeep {
    private static final Map<NBTTagCompound, IRelicItem> UP_TO_DATE = new MapMaker().weakKeys().concurrencyLevel(1).makeMap();

    private RelicUpkeep() {
    }

    public static void tick(IRelicItem relic, ItemStack stack, EntityLivingBase holder) {
        var tag = LegacyRelicDataMigration.getRelicTag(stack);

        if (tag != null && UP_TO_DATE.get(tag) == relic)
            return;

        LegacyRelicDataMigration.migrate(relic, stack, holder);
        RelicInitializer.verify(relic, stack);

        // Up to date when neither step had anything to do: same tag, and no legacy keys left (only a player migrates).
        if (tag != null && LegacyRelicDataMigration.getRelicTag(stack) == tag && !LegacyRelicDataMigration.isLegacy(tag))
            UP_TO_DATE.put(tag, relic);
    }

    /**
     * Forgets every stack checked, so a changed template (another config) is verified again.
     */
    public static void clear() {
        UP_TO_DATE.clear();
    }
}
