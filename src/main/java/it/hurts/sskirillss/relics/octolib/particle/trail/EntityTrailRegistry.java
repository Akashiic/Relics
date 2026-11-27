package it.hurts.sskirillss.relics.octolib.particle.trail;

import net.minecraft.entity.Entity;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

/**
 * Which entities leave a trail, by class (OctoLib registers them by entity type).
 */
public final class EntityTrailRegistry {
    private static final Map<Class<? extends Entity>, Function<Entity, EntityTrailProvider<?>>> PROVIDERS = new LinkedHashMap<>();

    private EntityTrailRegistry() {
    }

    @SuppressWarnings("unchecked")
    public static <T extends Entity> void registerProvider(Class<T> entityClass, Function<T, ? extends EntityTrailProvider<T>> factory) {
        PROVIDERS.put(entityClass, entity -> factory.apply((T) entity));
    }

    public static <T extends Entity> void registerProvider(it.hurts.sskirillss.relics.entities.compat.EntityType<T> type, Function<T, ? extends EntityTrailProvider<T>> factory) {
        registerProvider(type.getEntityClass(), factory);
    }

    static EntityTrailProvider<?> create(Entity entity) {
        var factory = PROVIDERS.get(entity.getClass());

        return factory == null ? null : factory.apply(entity);
    }

    static boolean isEmpty() {
        return PROVIDERS.isEmpty();
    }
}
