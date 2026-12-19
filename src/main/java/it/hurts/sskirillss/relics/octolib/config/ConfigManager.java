package it.hurts.sskirillss.relics.octolib.config;

import com.google.gson.ExclusionStrategy;
import com.google.gson.FieldAttributes;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.octolib.config.annotation.IgnoreProp;
import it.hurts.sskirillss.relics.octolib.config.annotation.Prop;
import it.hurts.sskirillss.relics.octolib.config.impl.OctoConfig;

import java.io.File;
import java.io.IOException;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.lang.reflect.ParameterizedType;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * JSON replacement for OctoLib's YAML config manager.
 * <p>
 * Each registered object is stored at {@code config/<path>.json}. {@link Prop} comments are written as
 * {@code "//field": "comment"} entries (ignored when reading). On load, values from the file are copied
 * into the registered instance, {@link OctoConfig#onLoadObject} is invoked, and the file is rewritten so
 * new options and comments appear automatically.
 */
public final class ConfigManager {
    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .disableHtmlEscaping()
            .serializeSpecialFloatingPointValues()
            .setExclusionStrategies(new ExclusionStrategy() {
                @Override
                public boolean shouldSkipField(FieldAttributes field) {
                    return field.getAnnotation(IgnoreProp.class) != null;
                }

                @Override
                public boolean shouldSkipClass(Class<?> clazz) {
                    return false;
                }
            })
            .create();

    private static final Map<String, OctoConfig> CONFIGS = new LinkedHashMap<>();
    private static File configDir = new File("config");

    private ConfigManager() {
    }

    /**
     * Sets the root config directory (called from pre-init with the suggested Forge config dir).
     */
    public static void setConfigDirectory(File dir) {
        configDir = dir;
    }

    public static void registerConfig(String path, OctoConfig config) {
        CONFIGS.put(path, config);

        load(path, config);
    }

    public static void reloadAll() {
        CONFIGS.forEach(ConfigManager::load);
    }

    private static void load(String path, OctoConfig config) {
        var file = new File(configDir, path + ".json");

        try {
            if (file.isFile()) {
                var json = new JsonParser().parse(new String(Files.readAllBytes(file.toPath()), StandardCharsets.UTF_8));
                var loaded = GSON.fromJson(stripComments(json), config.getClass());

                if (loaded != null) {
                    copyFields(loaded, config);
                    config.onLoadObject(loaded);
                }
            }

            save(file, config);
        } catch (Exception e) {
            Relics.LOGGER.error("Failed to load config {}, keeping defaults", file, e);
        }
    }

    private static void save(File file, Object config) throws IOException {
        var parent = file.getParentFile();

        if (parent != null && !parent.isDirectory() && !parent.mkdirs())
            throw new IOException("Could not create " + parent);

        var json = withComments(GSON.toJsonTree(config), config.getClass());

        Files.write(file.toPath(), GSON.toJson(json).getBytes(StandardCharsets.UTF_8));
    }

    private static void copyFields(Object from, Object to) throws IllegalAccessException {
        for (var field : fields(from.getClass())) {
            if (field.getAnnotation(IgnoreProp.class) != null)
                continue;

            var value = field.get(from);

            if (value != null)
                field.set(to, value);
        }
    }

    private static List<Field> fields(Class<?> type) {
        var result = new ArrayList<Field>();

        for (var c = type; c != null && c != Object.class; c = c.getSuperclass()) {
            for (var field : c.getDeclaredFields()) {
                if (Modifier.isStatic(field.getModifiers()) || Modifier.isTransient(field.getModifiers()) || Modifier.isFinal(field.getModifiers()))
                    continue;

                field.setAccessible(true);
                result.add(field);
            }
        }

        return result;
    }

    private static JsonElement stripComments(JsonElement element) {
        if (element.isJsonObject()) {
            var result = new JsonObject();

            for (var entry : element.getAsJsonObject().entrySet())
                if (!entry.getKey().startsWith("//"))
                    result.add(entry.getKey(), stripComments(entry.getValue()));

            return result;
        }

        if (element.isJsonArray()) {
            var array = new com.google.gson.JsonArray();

            for (var entry : element.getAsJsonArray())
                array.add(stripComments(entry));

            return array;
        }

        return element;
    }

    private static JsonElement withComments(JsonElement element, Type type) {
        var raw = rawType(type);

        if (element.isJsonArray() && type instanceof ParameterizedType parameterized && Collection.class.isAssignableFrom(raw)) {
            var array = new com.google.gson.JsonArray();
            var elementType = parameterized.getActualTypeArguments()[0];

            for (var entry : element.getAsJsonArray())
                array.add(withComments(entry, elementType));

            return array;
        }

        if (!element.isJsonObject() || raw == null || Map.class.isAssignableFrom(raw) || raw.getName().startsWith("java."))
            return element;

        var source = element.getAsJsonObject();
        var result = new JsonObject();
        var byName = new LinkedHashMap<String, Field>();

        for (var field : fields(raw))
            byName.put(field.getName(), field);

        for (var entry : source.entrySet()) {
            var field = byName.get(entry.getKey());

            if (field != null) {
                var prop = field.getAnnotation(Prop.class);

                if (prop != null && !prop.comment().isEmpty())
                    result.add("//" + entry.getKey(), new JsonPrimitive(prop.comment().trim().replaceAll("\\s*\\n\\s*", " ")));

                result.add(entry.getKey(), withComments(entry.getValue(), field.getGenericType()));
            } else {
                result.add(entry.getKey(), entry.getValue());
            }
        }

        return result;
    }

    private static Class<?> rawType(Type type) {
        if (type instanceof Class<?> c)
            return c;

        if (type instanceof ParameterizedType p && p.getRawType() instanceof Class<?> c)
            return c;

        return null;
    }
}
