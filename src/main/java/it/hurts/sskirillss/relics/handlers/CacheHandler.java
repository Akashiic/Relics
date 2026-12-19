package it.hurts.sskirillss.relics.handlers;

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

    public static void clearTemplateCache() {
        TEMPLATE_CACHE.clear();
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
