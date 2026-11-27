package it.hurts.sskirillss.relics.utils.registry;

import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

/**
 * Upstream-shaped helper over {@link SimpleRegistry}. Entries are created lazily on first access
 * and all of them are realised when {@link #register()} runs (during mod pre-init).
 */
public final class DeferredRegister<T> {
    private final SimpleRegistry<T> registry;
    private final String namespace;
    private final List<DeferredHolder<T, ?>> entries = new ArrayList<>();

    private DeferredRegister(SimpleRegistry<T> registry, String namespace) {
        this.registry = registry;
        this.namespace = namespace;
    }

    public static <T> DeferredRegister<T> create(SimpleRegistry<T> registry, String namespace) {
        return new DeferredRegister<>(registry, namespace);
    }

    public <I extends T> DeferredHolder<T, I> register(String name, Supplier<? extends I> factory) {
        var holder = new DeferredHolder<T, I>(registry, new ResourceLocation(namespace, name), factory);

        entries.add(holder);

        return holder;
    }

    /**
     * Realises every entry. Safe to call multiple times.
     */
    public void register() {
        for (var entry : entries)
            entry.get();
    }

    public List<DeferredHolder<T, ?>> getEntries() {
        return Collections.unmodifiableList(entries);
    }

    public static final class DeferredHolder<T, I extends T> implements Supplier<I> {
        private final SimpleRegistry<T> registry;
        private final ResourceLocation id;
        private Supplier<? extends I> factory;
        private I value;

        private DeferredHolder(SimpleRegistry<T> registry, ResourceLocation id, Supplier<? extends I> factory) {
            this.registry = registry;
            this.id = id;
            this.factory = factory;
        }

        public ResourceLocation getId() {
            return id;
        }

        @Override
        public synchronized I get() {
            if (value == null) {
                value = registry.register(id, factory.get());
                factory = null;
            }

            return value;
        }
    }
}
