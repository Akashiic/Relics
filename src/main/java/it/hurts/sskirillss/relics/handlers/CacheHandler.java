package it.hurts.sskirillss.relics.handlers;

import com.google.common.collect.MapMaker;
import javax.annotation.Nullable;
import it.hurts.sskirillss.relics.api.relics.RelicComponent;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.RelicTemplate;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.network.FMLNetworkEvent;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.function.Function;

public class CacheHandler {
    private static final Map<TemplateCacheKey, RelicTemplate> TEMPLATE_CACHE = Collections.synchronizedMap(new LinkedHashMap<>(16, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<TemplateCacheKey, RelicTemplate> eldest) {
            return size() > 1024;
        }
    });

    public static RelicTemplate getOrCreateTemplate(TemplateCacheKey key, Function<TemplateCacheKey, RelicTemplate> factory) {
        synchronized (TEMPLATE_CACHE) {
            var template = TEMPLATE_CACHE.get(key);

            if (template != null)
                return template;
        }

        var template = factory.apply(key);

        synchronized (TEMPLATE_CACHE) {
            var cached = TEMPLATE_CACHE.get(key);

            if (cached != null)
                return cached;

            TEMPLATE_CACHE.put(key, template);

            return template;
        }
    }

    /**
     * The template last built for a relic's decoded data, by identity. Decoded data is cached per NBT tag and every write
     * installs a new tag, so while a stack's data is unchanged it is the same object, and its template is too: the
     * cache key comes from that data (the rank, see {@code RankHandler}). Templates are asked for many times a tick (every
     * stat and ability read), and this skips posting the cache key event for each of them. Weak keys: dropped with the
     * data.
     */
    private static final Map<RelicComponent, ComponentTemplate> COMPONENT_TEMPLATES = new MapMaker().weakKeys().concurrencyLevel(2).makeMap();

    @Nullable
    public static RelicTemplate getComponentTemplate(RelicComponent component, IRelicItem relic) {
        var memo = COMPONENT_TEMPLATES.get(component);

        return memo != null && memo.relic() == relic ? memo.template() : null;
    }

    public static void putComponentTemplate(RelicComponent component, IRelicItem relic, RelicTemplate template) {
        COMPONENT_TEMPLATES.put(component, new ComponentTemplate(relic, template));
    }

    private record ComponentTemplate(IRelicItem relic, RelicTemplate template) {
    }

    public static void clearTemplateCache() {
        TEMPLATE_CACHE.clear();
        COMPONENT_TEMPLATES.clear();
        it.hurts.sskirillss.relics.items.relics.base.RelicUpkeep.clear();
    }

    public record TemplateCacheKey(IRelicItem relic, Object state) {

    }

    /**
     * Cleared on server stop (see {@code Relics#serverStopped}) and on client disconnect.
     */
    public static class ClientEvents {
        @SubscribeEvent
        public void onClientDisconnect(FMLNetworkEvent.ClientDisconnectionFromServerEvent event) {
            CacheHandler.clearTemplateCache();
        }
    }
}
