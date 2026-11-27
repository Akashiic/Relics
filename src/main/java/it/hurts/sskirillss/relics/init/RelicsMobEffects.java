package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.effects.RelicsPotion;
import net.minecraft.potion.Potion;
import net.minecraftforge.common.config.Configuration;

import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Supplier;

/**
 * Relics effects. Ids must be stable across restarts (they are saved in entity NBT): they live in
 * {@code config/relics/potion_ids.cfg}. Vanilla 1.7.10 stores effect ids as signed bytes (max 127); when a mod
 * such as EndlessIDs has widened the potion array, Relics uses ids above the vanilla range. An id already taken
 * by another mod is moved to the next free one and the new value is written back, so it stays stable.
 */
public class RelicsMobEffects {
    private static final List<Pending> PENDING = new ArrayList<>();
    private static int nextDefaultIndex = 0;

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

        // Without an id extender, ids are bytes on disk and in packets: stay in 24..127.
        boolean extended = Potion.potionTypes.length > 256;
        int maxId = extended ? Math.min(Potion.potionTypes.length - 1, Short.MAX_VALUE) : 127;
        int defaultBase = extended ? 1100 : 100;

        var config = new Configuration(new File(configDir, Relics.MODID + "/potion_ids.cfg"));

        config.load();

        for (var pending : PENDING) {
            var property = config.get("potion_ids", pending.holder.name, defaultBase + pending.defaultIndex,
                    "Potion id of effect." + Relics.MODID + "." + pending.holder.name + " (24-" + maxId + ", must be unique)", 24, maxId);
            int id = property.getInt();

            if (id > maxId || Potion.potionTypes[id] != null) {
                int free = findFreeId(Math.min(id, maxId), maxId);

                Relics.LOGGER.warn("Potion id {} for {} is not available ({}), using {} and saving it to potion_ids.cfg",
                        id, pending.holder.name, id > maxId ? "out of range" : "taken by " + Potion.potionTypes[id].getName(), free);

                id = free;
                property.set(id);
            }

            pending.holder.potion = new RelicsPotion(id, pending.holder.name, pending.harmful, pending.color);
        }

        if (config.hasChanged())
            config.save();
    }

    private static int findFreeId(int from, int maxId) {
        for (int i = Math.max(24, from); i <= maxId; i++)
            if (Potion.potionTypes[i] == null)
                return i;

        for (int i = Math.min(from, maxId); i >= 24; i--)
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
}
