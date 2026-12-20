package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.effects.RelicsPotion;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.common.config.Configuration;
import net.minecraftforge.common.config.Property;

import java.io.File;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.List;
import java.util.function.Supplier;

/**
 * Relics effects. Ids must be stable across restarts (they are saved in entity NBT): they live in
 * {@code config/relics/potion_ids.cfg}.
 * <p>
 * The usable id range is measured, not assumed: an id is only used if {@code new PotionEffect(id, ..)} keeps it.
 * Vanilla 1.7.10 stores effect ids as signed bytes (24..127); EndlessIDs widens the potion array, but some packs
 * still mask effect ids to an unsigned byte (TEOF does: {@code new PotionEffect(1104, ..)} becomes effect 80,
 * a Witchery potion), so there only 24..255 work.
 * <p>
 * An id already taken when Relics registers is moved to a free one and written back. Mods that register later and
 * overwrite a slot without checking (Witchery, Ars Magica 2) are caught when loading completes: the Relics effect
 * moves to an id free at that point, which stays free on the next start.
 */
public class RelicsMobEffects {
    private static final List<Pending> PENDING = new ArrayList<>();
    private static int nextDefaultIndex = 0;

    private static Configuration config;
    private static int maxId = 127;
    private static int defaultBase = 100;

    public static final EffectHolder IMMORTALITY = register("immortality", false, 0X6836AA);
    public static final EffectHolder CONFUSION = register("confusion", true, 0X6836AA);
    public static final EffectHolder PARALYSIS = register("paralysis", true, 0X6836AA);
    public static final EffectHolder VANISHING = register("vanishing", false, 0X6836AA);
    public static final EffectHolder ANTI_HEAL = register("anti_heal", true, 0X6836AA);
    public static final EffectHolder BLEEDING = register("bleeding", true, 0X6836AA);
    public static final EffectHolder GLITCH = register("glitch", true, 0X6836AA);
    public static final EffectHolder FLIGHT = register("flight", false, 0X9ADDE7);
    public static final EffectHolder TREMOR = register("tremor", true, 0X6836AA);
    public static final EffectHolder STUN = register("stun", true, 0xdab826);

    private static EffectHolder register(String name, boolean harmful, int color) {
        var holder = new EffectHolder(name);

        PENDING.add(new Pending(holder, harmful, color, nextDefaultIndex++));

        return holder;
    }

    /**
     * Allocates ids and creates the potions. Must run during pre-init.
     */
    public static void register(File configDir) {
        if (Potion.potionTypes.length < 128) {
            var expanded = new Potion[128];

            System.arraycopy(Potion.potionTypes, 0, expanded, 0, Potion.potionTypes.length);

            Potion.potionTypes = expanded;
        }

        maxId = measureMaxId();
        defaultBase = maxId <= 127 ? 100 : maxId <= 255 ? 225 : 1100;

        config = new Configuration(new File(configDir, Relics.MODID + "/potion_ids.cfg"));

        config.load();

        for (var pending : PENDING) {
            var property = property(pending);
            int id = property.getInt();

            if (!isFree(id)) {
                int free = findFreeId(id >= 24 && id <= maxId ? id : defaultBase + pending.defaultIndex);

                Relics.LOGGER.warn("Potion id {} for {} is not available ({}), using {} and saving it to potion_ids.cfg",
                        id, pending.holder.name, describe(id), free);

                id = free;
                property.set(id);
            }

            pending.holder.potion = new RelicsPotion(id, pending.holder.name, pending.harmful, pending.color);
        }

        if (config.hasChanged())
            config.save();
    }

    /**
     * Once every mod has registered: moves any Relics effect whose slot a later mod overwrote.
     */
    public static void verifyAfterLoad() {
        for (var pending : PENDING) {
            var potion = pending.holder.get();

            if (Potion.potionTypes[potion.id] == potion)
                continue;

            int free = findFreeId(defaultBase + pending.defaultIndex);

            Relics.LOGGER.warn("Potion id {} of {} was overwritten by {}; moving it to {} and saving it to potion_ids.cfg",
                    potion.id, pending.holder.name, describe(potion.id), free);

            potion.id = free;
            Potion.potionTypes[free] = potion;
            property(pending).set(free);
        }

        if (config != null && config.hasChanged())
            config.save();
    }

    private static Property property(Pending pending) {
        return config.get("potion_ids", pending.holder.name, defaultBase + pending.defaultIndex,
                "Potion id of effect." + Relics.MODID + "." + pending.holder.name + " (24-" + maxId + ", must be unique)", 24, maxId);
    }

    /**
     * Highest id this game can really use: the potion array must hold it and {@link PotionEffect} must keep it.
     */
    private static int measureMaxId() {
        int length = Potion.potionTypes.length;

        // Without an id extender, ids are signed bytes on disk and in packets.
        if (length <= 256)
            return 127;

        int top = Math.min(length - 1, Short.MAX_VALUE);

        if (keepsId(256) && keepsId(top))
            return top;

        return keepsId(255) ? 255 : 127;
    }

    private static boolean keepsId(int id) {
        try {
            return new PotionEffect(id, 0).getPotionID() == id;
        } catch (RuntimeException e) {
            return false;
        }
    }

    private static boolean isFree(int id) {
        return id >= 24 && id <= maxId && Potion.potionTypes[id] == null;
    }

    private static String describe(int id) {
        if (id < 24 || id > maxId)
            return "outside 24-" + maxId;

        var occupant = Potion.potionTypes[id];

        return occupant == null ? "free" : "taken by " + occupant.getName();
    }

    /**
     * Current effect ids by name, as sent to joining clients.
     */
    public static Map<String, Integer> getIds() {
        var ids = new LinkedHashMap<String, Integer>();

        for (var pending : PENDING)
            ids.put(pending.holder.name, pending.holder.get().id);

        return ids;
    }

    /**
     * Client: moves Relics potions to the ids the server uses (each side reads its own potion_ids.cfg, so they can
     * differ). Without this, effects would be shown as, or applied to, the wrong potion.
     */
    public static void applyServerIds(Map<String, Integer> ids) {
        var moving = new ArrayList<Pending>();

        for (var pending : PENDING) {
            var target = ids.get(pending.holder.name);

            if (target == null || target == pending.holder.get().id)
                continue;

            if (target < 0 || target >= Potion.potionTypes.length) {
                Relics.LOGGER.error("Server potion id {} for {} does not fit this client's potion array", target, pending.holder.name);

                continue;
            }

            moving.add(pending);
        }

        // Clear every old slot first, so two Relics effects can swap ids.
        for (var pending : moving)
            if (Potion.potionTypes[pending.holder.get().id] == pending.holder.get())
                Potion.potionTypes[pending.holder.get().id] = null;

        for (var pending : moving) {
            int target = ids.get(pending.holder.name);
            var occupant = Potion.potionTypes[target];

            if (target > maxId)
                Relics.LOGGER.warn("Server potion id {} for {} is above what this client keeps ({}); the effect may show as another one", target, pending.holder.name, maxId);

            if (occupant != null && !(occupant instanceof RelicsPotion))
                Relics.LOGGER.warn("Server potion id {} for {} is {} on this client; using the server's id anyway", target, pending.holder.name, occupant.getName());

            var potion = pending.holder.get();

            potion.id = target;
            Potion.potionTypes[target] = potion;
        }

        if (!moving.isEmpty())
            Relics.LOGGER.info("Synced {} Relics potion id(s) with the server", moving.size());
    }

    private static int findFreeId(int from) {
        from = Math.max(24, Math.min(from, maxId));

        for (int i = from; i <= maxId; i++)
            if (Potion.potionTypes[i] == null)
                return i;

        for (int i = from - 1; i >= 24; i--)
            if (Potion.potionTypes[i] == null)
                return i;

        throw new IllegalStateException("No free potion ids left (24-" + maxId + ")");
    }

    private record Pending(EffectHolder holder, boolean harmful, int color, int defaultIndex) {
    }

    /**
     * Upstream-shaped holder: {@code RelicsMobEffects.STUN.get()}.
     */
    public static final class EffectHolder implements Supplier<Potion> {
        private final String name;
        private RelicsPotion potion;

        private EffectHolder(String name) {
            this.name = name;
        }

        public String getName() {
            return name;
        }

        @Override
        public RelicsPotion get() {
            if (potion == null)
                throw new IllegalStateException("Effect " + name + " used before registration");

            return potion;
        }

        public int id() {
            return get().id;
        }
    }

    public static boolean isRelicsEffect(int id) {
        return id >= 0 && id < Potion.potionTypes.length && Potion.potionTypes[id] instanceof it.hurts.sskirillss.relics.effects.RelicsPotion;
    }
}
