package it.hurts.sskirillss.relics.api.relics.wip;

import it.hurts.sskirillss.relics.utils.ItemUtils;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import javax.annotation.Nullable;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Features of the 1.7.10 port that exist (they show in the description screens and can be leveled) but do nothing yet,
 * because a system they need is missing on 1.7.10 or in the modpack. The description screens show them with a "WIP"
 * mark and the reason, so a player does not spend points on them believing they work.
 *
 * <p>Add an entry with {@link #register(String, String, String)}: the relic's registry path ({@code kinetic_belt}),
 * the ability id ({@code slots}), or {@code null} for the whole relic, and the lang key of the reason (see
 * {@code relics.wip.reason.*} in the lang files). Remove the entry once the system exists.
 */
public final class WipFeatures {
    /** Wildcard ability: the whole relic is a work in progress. */
    public static final String WHOLE_RELIC = "*";

    private static final Map<String, Map<String, String>> ENTRIES = new HashMap<>();

    static {
        // Baubles Expanded's slots are fixed at startup, so getSlotModifiers (extra charm slots) is never applied.
        register("kinetic_belt", "slots", "relics.wip.reason.dynamic_slots");
        register("hunting_belt", "slots", "relics.wip.reason.dynamic_slots");
    }

    private WipFeatures() {
    }

    public static void register(String relic, @Nullable String ability, String reasonKey) {
        ENTRIES.computeIfAbsent(relic, key -> new HashMap<>()).put(ability == null ? WHOLE_RELIC : ability, reasonKey);
    }

    public static void unregister(String relic, @Nullable String ability) {
        var abilities = ENTRIES.get(relic);

        if (abilities != null)
            abilities.remove(ability == null ? WHOLE_RELIC : ability);
    }

    /**
     * The lang key of the reason the ability (or, failing that, the whole relic) is a work in progress, or
     * {@code null} when it works.
     */
    @Nullable
    public static String getReason(@Nullable Item item, @Nullable String ability) {
        if (item == null)
            return null;

        var id = ItemUtils.getId(item);

        if (id == null)
            return null;

        var abilities = ENTRIES.get(id.getResourcePath());

        if (abilities == null)
            return null;

        var reason = ability == null ? null : abilities.get(ability);

        return reason != null ? reason : abilities.get(WHOLE_RELIC);
    }

    @Nullable
    public static String getReason(@Nullable ItemStack stack, @Nullable String ability) {
        return stack == null ? null : getReason(stack.getItem(), ability);
    }

    public static boolean isWip(@Nullable ItemStack stack, @Nullable String ability) {
        return getReason(stack, ability) != null;
    }

    public static Map<String, Map<String, String>> getEntries() {
        return Collections.unmodifiableMap(ENTRIES);
    }
}
