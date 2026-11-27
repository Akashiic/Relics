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
 * Relics effects. 1.7.10 stores effect ids as signed bytes, so ids must stay below 128 and must be
 * stable across restarts: they are read from {@code config/relics/potion_ids.cfg} (defaults 100+).
 */
public class RelicsMobEffects {
    private static final List<Pending> PENDING = new ArrayList<>();
    private static int nextDefaultId = 100;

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

        PENDING.add(new Pending(holder, harmful, color, nextDefaultId++));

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

        var config = new Configuration(new File(configDir, Relics.MODID + "/potion_ids.cfg"));

        config.load();

        for (var pending : PENDING) {
            int id = config.get("potion_ids", pending.holder.name, pending.defaultId,
                    "Potion id of effect." + Relics.MODID + "." + pending.holder.name + " (24-127, must be unique)", 24, 127).getInt();

            if (Potion.potionTypes[id] != null) {
                int free = findFreeId();

                Relics.LOGGER.warn("Potion id {} for {} is taken by {}, using {} instead (update potion_ids.cfg)",
                        id, pending.holder.name, Potion.potionTypes[id].getName(), free);

                id = free;
            }

            pending.holder.potion = new RelicsPotion(id, pending.holder.name, pending.harmful, pending.color);
        }

        if (config.hasChanged())
            config.save();
    }

    private static int findFreeId() {
        for (int i = 127; i >= 24; i--)
            if (Potion.potionTypes[i] == null)
                return i;

        throw new IllegalStateException("No free potion ids left (24-127)");
    }

    private record Pending(EffectHolder holder, boolean harmful, int color, int defaultId) {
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
