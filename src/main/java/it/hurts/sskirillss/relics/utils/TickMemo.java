package it.hurts.sskirillss.relics.utils;

import net.minecraft.entity.Entity;

import java.lang.ref.WeakReference;
import java.util.function.Function;

/**
 * A value worked out at most once per entity and tick, for hooks that run every frame (or several times a tick) while
 * what they read only changes from tick to tick, such as which relic is worn. One thread only: keep one per caller.
 */
public final class TickMemo<E extends Entity, T> {
    private final Function<E, T> compute;
    private WeakReference<E> owner = new WeakReference<>(null);
    private long time = Long.MIN_VALUE;
    private T value;

    public TickMemo(Function<E, T> compute) {
        this.compute = compute;
    }

    public T get(E entity) {
        var now = entity.worldObj.getTotalWorldTime();

        if (now != time || owner.get() != entity) {
            value = compute.apply(entity);
            owner = new WeakReference<>(entity);
            time = now;
        }

        return value;
    }
}
