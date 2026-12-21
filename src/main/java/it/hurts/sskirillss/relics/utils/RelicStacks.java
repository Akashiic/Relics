package it.hurts.sskirillss.relics.utils;

import it.hurts.sskirillss.relics.api.relic_containers.RelicContainer;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.abilities.stats.StatStacking;
import it.hurts.sskirillss.relics.api.relics.data.AbilityData;
import it.hurts.sskirillss.relics.api.relics.data.RelicData;
import it.hurts.sskirillss.relics.init.RelicsRegistries;
import it.hurts.sskirillss.relics.relic_containers.BaublesRelicContainer;
import it.hurts.sskirillss.relics.relic_containers.HandRelicContainer;
import it.hurts.sskirillss.relics.relic_containers.InventoryRelicContainer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.ToDoubleFunction;

public final class RelicStacks implements Iterable<RelicStacks.Entry> {
    private final EntityLivingBase entity;
    private final List<Entry> entries;

    private RelicStacks(EntityLivingBase entity, List<Entry> entries) {
        this.entity = entity;
        this.entries = entries;
    }

    public static RelicStacks of(EntityLivingBase entity, Item item, String ability) {
        return of(entity, item, ability, data -> true);
    }

    public static RelicStacks of(EntityLivingBase entity, Item item, String ability, Predicate<AbilityData> predicate) {
        return lookup(entity, item, ability).active(predicate);
    }

    public static RelicStacks forStat(EntityLivingBase entity, Item item, String ability, String stat) {
        return lookup(entity, item, ability).forStat(stat);
    }

    public static Lookup lookup(EntityLivingBase entity, Item item, String ability) {
        // Most lookups are for mobs, which carry nothing: skip visiting the containers for them.
        if (!mayCarry(entity, item))
            return new Lookup(entity, List.of());

        return lookup(entity, stack -> stack != null && stack.getItem() == item, ability);
    }

    /**
     * Whether the entity can carry the item in any relic container. Players carry relics in Baubles, the inventory and
     * the hand; other entities only in the hand (the Baubles and inventory containers visit players only). False means
     * a lookup of the item would find nothing, so per-tick and per-block hooks can return early for mobs. True when
     * another mod registered a container of its own, as its rules are not known here.
     */
    public static boolean mayCarry(EntityLivingBase entity, Item item) {
        if (entity == null)
            return false;

        if (entity instanceof EntityPlayer || !knownContainersOnly())
            return true;

        var held = entity.getHeldItem();

        return held != null && held.getItem() == item;
    }

    private static volatile Boolean knownContainersOnly;

    private static boolean knownContainersOnly() {
        var known = knownContainersOnly;

        if (known == null) {
            var all = true;

            for (var container : RelicsRegistries.RELIC_CONTAINER_REGISTRY)
                all &= container instanceof BaublesRelicContainer || container instanceof InventoryRelicContainer || container instanceof HandRelicContainer;

            // The registry is filled at init; asked earlier, answer without remembering.
            if (!RelicsRegistries.RELIC_CONTAINER_REGISTRY.iterator().hasNext())
                return false;

            knownContainersOnly = known = all;
        }

        return known;
    }

    public static Lookup lookup(EntityLivingBase entity, Predicate<ItemStack> filter, String ability) {
        var sources = new ArrayList<Source>();

        for (var located : RelicContainer.locate(entity, RelicsRegistries.RELIC_CONTAINER_REGISTRY, filter)) {
            if (!(located.stack().getItem() instanceof IRelicItem relic))
                continue;

            var data = relic.getRelicData(entity, located.stack()).getAbilitiesData().getAbilityData(ability);

            if (data != null)
                sources.add(new Source(new Entry(entity, located.stack(), relic, data), located.containers()));
        }
        return new Lookup(entity, sources);
    }

    private record Source(Entry entry, List<RelicContainer> containers) {
        boolean isInAbilityContainer() {
            return !Collections.disjoint(containers, entry.ability().getActiveContainers());
        }
    }

    public static final class Lookup {
        private final EntityLivingBase entity;
        private final List<Source> sources;

        private Lookup(EntityLivingBase entity, List<Source> sources) {
            this.entity = entity;
            this.sources = sources;
        }

        public RelicStacks located() {
            return select(Source::isInAbilityContainer);
        }

        public RelicStacks located(String stat) {
            return forStat(stat, false);
        }

        public RelicStacks active(Predicate<AbilityData> predicate) {
            return select(source -> {
                var ability = source.entry().ability();

                return source.isInAbilityContainer() && ability.canPlayerUse(entity) && predicate.test(ability);
            });
        }

        public RelicStacks forStat(String id) {
            return forStat(id, true);
        }

        private RelicStacks forStat(String id, boolean requireAvailable) {
            return select(source -> {
                var ability = source.entry().ability();
                var stat = ability.getStatData(id);
                var template = stat.getTemplate();

                return template != null && !Collections.disjoint(source.containers(), stat.getActiveContainers())
                        && (!requireAvailable || template.getStacking().isAvailable(ability));
            });
        }

        private RelicStacks select(Predicate<Source> predicate) {
            return new RelicStacks(entity, sources.stream().filter(predicate).map(Source::entry).toList());
        }

        public StatStacking<Entry> stacking(String stat) {
            return StatStacking.fromParticipants(forStat(stat), stat);
        }
    }

    public static Predicate<AbilityData> modeIsNot(String mode) {
        return data -> !data.getMode().equals(mode);
    }

    public EntityLivingBase getEntity() {
        return entity;
    }

    public List<Entry> getEntries() {
        return entries;
    }

    public List<ItemStack> getStacks() {
        return entries.stream().map(Entry::stack).toList();
    }

    public boolean isEmpty() {
        return entries.isEmpty();
    }

    public int size() {
        return entries.size();
    }

    public Entry getController() {
        return entries.isEmpty() ? null : entries.getFirst();
    }

    public ItemStack getControllerStack() {
        return entries.isEmpty() ? null : entries.getFirst().stack();
    }

    public boolean isController(ItemStack stack) {
        return !entries.isEmpty() && entries.getFirst().stack() == stack;
    }

    public boolean contains(ItemStack stack) {
        return entries.stream().anyMatch(entry -> entry.stack() == stack);
    }

    public RelicStacks filter(Predicate<Entry> predicate) {
        return new RelicStacks(entity, entries.stream().filter(predicate).toList());
    }

    public RelicStacks withRank(String rankModifier) {
        return filter(entry -> entry.rank(rankModifier));
    }

    public boolean any(String rankModifier) {
        return entries.stream().anyMatch(entry -> entry.rank(rankModifier));
    }

    public int count(String rankModifier) {
        return (int) entries.stream().filter(entry -> entry.rank(rankModifier)).count();
    }

    public double sum(String stat) {
        return sum(entry -> entry.stat(stat));
    }

    public double sum(ToDoubleFunction<Entry> mapper) {
        return entries.stream().mapToDouble(mapper).sum();
    }

    public double max(String stat) {
        return max(entry -> entry.stat(stat));
    }

    public double max(ToDoubleFunction<Entry> mapper) {
        return entries.stream().mapToDouble(mapper).max().orElse(0D);
    }

    public double min(String stat) {
        return min(entry -> entry.stat(stat));
    }

    public double min(ToDoubleFunction<Entry> mapper) {
        return entries.stream().mapToDouble(mapper).min().orElse(0D);
    }

    public Best best(ToDoubleFunction<Entry> mapper) {
        Best best = null;

        for (var entry : entries) {
            var value = mapper.applyAsDouble(entry);

            if (value > 0D && (best == null || value > best.value()))
                best = new Best(entry, value);
        }

        return best;
    }

    @Override
    public Iterator<Entry> iterator() {
        return entries.iterator();
    }

    public record Best(Entry entry, double value) {
    }

    public record Entry(EntityLivingBase entity, ItemStack stack, IRelicItem relic, AbilityData ability, String statId) {
        public Entry(EntityLivingBase entity, ItemStack stack, IRelicItem relic, AbilityData ability) {
            this(entity, stack, relic, ability, null);
        }

        public RelicData relicData() {
            return ability.getAbilitiesData().getRelicData();
        }

        public double stat(String stat) {
            return ability.getStatData(stat).getValue();
        }

        public double stackedStat(String stat) {
            return ability.getStatData(stat).getStackedValue();
        }

        public boolean rank(String rankModifier) {
            return ability.getRankModifierData(rankModifier).isEnabled();
        }

        public String mode() {
            return ability.getMode();
        }

        public void addExperience(String source, double amount) {
            relicData().getLevelingData().addExperience(ability.getId(), source, amount);
        }

        public void addMetric(String metric, double value) {
            ability.getStatisticData().getMetricData(metric).addValue(value);
        }
    }
}
