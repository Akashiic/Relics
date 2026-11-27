package it.hurts.sskirillss.relics.utils.registry;

import net.minecraft.util.ResourceLocation;

import javax.annotation.Nullable;
import java.util.Collection;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Set;

/**
 * Minimal id &lt;-&gt; value registry for Relics' own registries (scaling models, relic containers, styles...).
 * Replaces NeoForge custom registries; insertion order is preserved.
 */
public final class SimpleRegistry<T> implements Iterable<T> {
    private final ResourceLocation id;
    private final Map<ResourceLocation, T> byId = new LinkedHashMap<>();
    private final Map<T, ResourceLocation> byValue = new IdentityHashMap<>();

    public SimpleRegistry(ResourceLocation id) {
        this.id = id;
    }

    public ResourceLocation getRegistryId() {
        return id;
    }

    public synchronized <V extends T> V register(ResourceLocation key, V value) {
        if (byId.containsKey(key))
            throw new IllegalStateException("Duplicate registration of " + key + " in " + id);

        byId.put(key, value);
        byValue.put(value, key);

        return value;
    }

    @Nullable
    public T get(ResourceLocation key) {
        return byId.get(key);
    }

    @Nullable
    public T getValue(ResourceLocation key) {
        return get(key);
    }

    @Nullable
    public ResourceLocation getKey(T value) {
        return byValue.get(value);
    }

    public boolean containsKey(ResourceLocation key) {
        return byId.containsKey(key);
    }

    public Set<ResourceLocation> keySet() {
        return Collections.unmodifiableSet(byId.keySet());
    }

    @Override
    public java.util.Iterator<T> iterator() {
        return values().iterator();
    }

    public Collection<T> values() {
        return Collections.unmodifiableCollection(byId.values());
    }

    public Set<Map.Entry<ResourceLocation, T>> entrySet() {
        return Collections.unmodifiableMap(byId).entrySet();
    }
}
