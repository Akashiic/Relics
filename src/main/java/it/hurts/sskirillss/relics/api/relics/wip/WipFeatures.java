package it.hurts.sskirillss.relics.api.relics.wip;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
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
 * {@code relics.wip.reason.*} in the lang files); {@link #registerPartial} when the feature works and only a part of
 * it does nothing. Remove the entry once the system exists.
 */
public final class WipFeatures {
    /** Wildcard ability: the whole relic is a work in progress. */
    public static final String WHOLE_RELIC = "*";

    /**
     * @param reasonKey lang key of what is missing
     * @param partial   the feature works, only a part of it does nothing yet
     */
    public record Entry(String reasonKey, boolean partial) {
    }

    private static final Map<String, Map<String, Entry>> ENTRIES = new HashMap<>();

    static {
        // Baubles Expanded's slots are fixed at startup, so getSlotModifiers (extra charm slots) is never applied.
        register("kinetic_belt", "slots", "relics.wip.reason.dynamic_slots");
        register("hunting_belt", "slots", "relics.wip.reason.dynamic_slots");

        // 1.7.10 has no attack cooldown: an attack speed bonus changes nothing.
        registerPartial("midnight_mantle", "phase", "relics.wip.reason.attack_cooldown");
        registerPartial("piglin_mask", "looting", "relics.wip.reason.attack_cooldown");
        // 1.7.10 has no loot tables: chest and fishing loot is not emptied, as upstream's loot modifier does.
        registerPartial("ring_of_the_seven_deadly_sins", "greed", "relics.wip.reason.loot_tables");
        // The off hand is Et Futurum Chrono's: without it the satchel is only used and filled from the main hand.
        if (!OffHand.isInstalled())
            registerPartial("astral_satchel", "subspace", "relics.wip.reason.off_hand");
    }

    private WipFeatures() {
    }

    /** The feature does nothing until the system exists. */
    public static void register(String relic, @Nullable String ability, String reasonKey) {
        register(relic, ability, new Entry(reasonKey, false));
    }

    /** The feature works, but a part of it does nothing until the system exists. */
    public static void registerPartial(String relic, @Nullable String ability, String reasonKey) {
        register(relic, ability, new Entry(reasonKey, true));
    }

    public static void register(String relic, @Nullable String ability, Entry entry) {
        ENTRIES.computeIfAbsent(relic, key -> new HashMap<>()).put(ability == null ? WHOLE_RELIC : ability, entry);
    }

    public static void unregister(String relic, @Nullable String ability) {
        var abilities = ENTRIES.get(relic);

        if (abilities != null)
            abilities.remove(ability == null ? WHOLE_RELIC : ability);
    }

    /**
     * The entry of the ability (or, failing that, of the whole relic), or {@code null} when it works.
     */
    @Nullable
    public static Entry get(@Nullable Item item, @Nullable String ability) {
        if (item == null)
            return null;

        var id = ItemUtils.getId(item);

        if (id == null)
            return null;

        var abilities = ENTRIES.get(id.getResourcePath());

        if (abilities == null)
            return null;

        var entry = ability == null ? null : abilities.get(ability);

        return entry != null ? entry : abilities.get(WHOLE_RELIC);
    }

    @Nullable
    public static Entry get(@Nullable ItemStack stack, @Nullable String ability) {
        return stack == null ? null : get(stack.getItem(), ability);
    }

    public static boolean isWip(@Nullable ItemStack stack, @Nullable String ability) {
        return get(stack, ability) != null;
    }

    /** The lang key of the line shown with the reason. */
    public static String getTooltipKey(Entry entry) {
        return entry.partial() ? "relics.wip.tooltip.partial" : "relics.wip.tooltip";
    }

    public static Map<String, Map<String, Entry>> getEntries() {
        return Collections.unmodifiableMap(ENTRIES);
    }
}
