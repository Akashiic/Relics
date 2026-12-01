package it.hurts.sskirillss.relics.client.model;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import it.hurts.sskirillss.relics.Relics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * A Blockbench/vanilla JSON item model (cuboid elements with per-face UVs, element rotations and per-perspective
 * display transforms), loaded from {@code assets/<domain>/models/item/<name>.json} and drawn with the Tessellator.
 * Parents are followed: a child replaces textures and inherits the parent's elements and display.
 *
 * <p>Texture references {@code domain:item/x} are read as 1.7.10's {@code textures/items/x.png}.
 */
public final class JsonItemModel {
    private static final Map<ResourceLocation, JsonItemModel> CACHE = new HashMap<>();

    private final List<Element> elements;
    private final Map<String, ResourceLocation> textures;
    private final Map<String, Transform> display;

    private JsonItemModel(List<Element> elements, Map<String, ResourceLocation> textures, Map<String, Transform> display) {
        this.elements = elements;
        this.textures = textures;
        this.display = display;
    }

    public static JsonItemModel get(ResourceLocation location) {
        return CACHE.computeIfAbsent(location, JsonItemModel::load);
    }

    public static void clearCache() {
        CACHE.clear();
    }

    public Transform getDisplay(String perspective) {
        return display.get(perspective);
    }

    private static JsonObject read(ResourceLocation location) throws Exception {
        var path = new ResourceLocation(location.getResourceDomain(), "models/" + location.getResourcePath() + ".json");

        try (var reader = new InputStreamReader(Minecraft.getMinecraft().getResourceManager().getResource(path).getInputStream(), StandardCharsets.UTF_8)) {
            return new JsonParser().parse(reader).getAsJsonObject();
        }
    }

    private static JsonItemModel load(ResourceLocation location) {
        var elements = new ArrayList<Element>();
        var textures = new HashMap<String, ResourceLocation>();
        var display = new HashMap<String, Transform>();

        try {
            var chain = new ArrayList<JsonObject>();
            var current = location;

            for (var depth = 0; current != null && depth < 8; depth++) {
                var json = read(current);

                chain.add(json);

                current = json.has("parent") ? new ResourceLocation(json.get("parent").getAsString()) : null;
            }

            // From the root parent to the model: later ones override.
            for (var i = chain.size() - 1; i >= 0; i--) {
                var json = chain.get(i);

                if (json.has("textures"))
                    for (var entry : json.getAsJsonObject("textures").entrySet())
                        textures.put(entry.getKey(), texture(entry.getValue().getAsString()));

                if (json.has("elements")) {
                    elements.clear();

                    for (var element : json.getAsJsonArray("elements"))
                        elements.add(Element.parse(element.getAsJsonObject()));
                }

                if (json.has("display"))
                    for (var entry : json.getAsJsonObject("display").entrySet())
                        display.put(entry.getKey(), Transform.parse(entry.getValue().getAsJsonObject()));
            }
        } catch (Exception e) {
            Relics.LOGGER.error("Could not load item model {}", location, e);
        }

        return new JsonItemModel(elements, textures, display);
    }

    /** {@code relics:item/model/x} is 1.7.10's {@code relics:textures/items/model/x.png}. */
    private static ResourceLocation texture(String reference) {
        var location = new ResourceLocation(reference);
        var path = location.getResourcePath();

        if (path.startsWith("item/"))
            path = "items/" + path.substring("item/".length());
        else if (path.startsWith("block/"))
            path = "blocks/" + path.substring("block/".length());

        return new ResourceLocation(location.getResourceDomain(), "textures/" + path + ".png");
    }

    private ResourceLocation resolve(String reference) {
        return textures.get(reference.startsWith("#") ? reference.substring(1) : reference);
    }

    /**
     * Draws the elements in model space (0 to 16 per axis, scaled to 0..1), grouped by texture.
     */
    public void render() {
        var byTexture = new HashMap<ResourceLocation, List<Face>>();

        for (var element : elements)
            for (var face : element.faces) {
                var texture = resolve(face.texture);

                if (texture != null)
                    byTexture.computeIfAbsent(texture, key -> new ArrayList<>()).add(face);
            }

        var tessellator = Tessellator.instance;

        for (var entry : byTexture.entrySet()) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(entry.getKey());

            for (var face : entry.getValue()) {
                GL11.glPushMatrix();

                face.element.applyRotation();

                tessellator.startDrawingQuads();
                tessellator.setNormal(face.normal[0], face.normal[1], face.normal[2]);

                for (var vertex : face.vertices)
                    tessellator.addVertexWithUV(vertex[0] / 16D, vertex[1] / 16D, vertex[2] / 16D, vertex[3], vertex[4]);

                tessellator.draw();

                GL11.glPopMatrix();
            }
        }
    }

    /** A modern {@code ItemTransform}: translation in 1/16 blocks, rotation in degrees (X, Y, Z), scale. */
    public record Transform(float[] translation, float[] rotation, float[] scale) {
        static Transform parse(JsonObject json) {
            return new Transform(vector(json, "translation", 0F), vector(json, "rotation", 0F), vector(json, "scale", 1F));
        }

        private static float[] vector(JsonObject json, String key, float fallback) {
            if (!json.has(key))
                return new float[]{fallback, fallback, fallback};

            var array = json.getAsJsonArray(key);

            return new float[]{array.get(0).getAsFloat(), array.get(1).getAsFloat(), array.get(2).getAsFloat()};
        }

        /** As modern {@code ItemTransform#apply}: translate, rotate X then Y then Z, scale. */
        public void apply() {
            GL11.glTranslatef(translation[0] / 16F, translation[1] / 16F, translation[2] / 16F);
            GL11.glRotatef(rotation[0], 1F, 0F, 0F);
            GL11.glRotatef(rotation[1], 0F, 1F, 0F);
            GL11.glRotatef(rotation[2], 0F, 0F, 1F);
            GL11.glScalef(scale[0], scale[1], scale[2]);
        }

        /** The inverse of {@link #apply}. */
        public void applyInverse() {
            GL11.glScalef(1F / scale[0], 1F / scale[1], 1F / scale[2]);
            GL11.glRotatef(-rotation[2], 0F, 0F, 1F);
            GL11.glRotatef(-rotation[1], 0F, 1F, 0F);
            GL11.glRotatef(-rotation[0], 1F, 0F, 0F);
            GL11.glTranslatef(-translation[0] / 16F, -translation[1] / 16F, -translation[2] / 16F);
        }
    }

    private static final class Element {
        private final List<Face> faces = new ArrayList<>();
        private float angle;
        private String axis;
        private float[] origin;

        static Element parse(JsonObject json) {
            var element = new Element();
            var from = floats(json.getAsJsonArray("from"));
            var to = floats(json.getAsJsonArray("to"));

            if (json.has("rotation")) {
                var rotation = json.getAsJsonObject("rotation");

                element.angle = rotation.has("angle") ? rotation.get("angle").getAsFloat() : 0F;
                element.axis = rotation.has("axis") ? rotation.get("axis").getAsString() : "y";
                element.origin = rotation.has("origin") ? floats(rotation.getAsJsonArray("origin")) : new float[]{8F, 8F, 8F};
            }

            if (json.has("faces"))
                for (var entry : json.getAsJsonObject("faces").entrySet())
                    element.faces.add(Face.parse(element, entry.getKey(), entry.getValue().getAsJsonObject(), from, to));

            return element;
        }

        void applyRotation() {
            if (angle == 0F || origin == null)
                return;

            GL11.glTranslatef(origin[0] / 16F, origin[1] / 16F, origin[2] / 16F);

            switch (axis) {
                case "x" -> GL11.glRotatef(angle, 1F, 0F, 0F);
                case "z" -> GL11.glRotatef(angle, 0F, 0F, 1F);
                default -> GL11.glRotatef(angle, 0F, 1F, 0F);
            }

            GL11.glTranslatef(-origin[0] / 16F, -origin[1] / 16F, -origin[2] / 16F);
        }
    }

    private static final class Face {
        private Element element;
        private String texture;
        private float[] normal;
        /** Four vertices: x, y, z (0..16), u, v (0..1). */
        private final float[][] vertices = new float[4][];

        static Face parse(Element element, String side, JsonObject json, float[] from, float[] to) {
            var face = new Face();

            face.element = element;
            face.texture = json.has("texture") ? json.get("texture").getAsString() : "#0";

            float x0 = from[0], y0 = from[1], z0 = from[2], x1 = to[0], y1 = to[1], z1 = to[2];
            float[][] corners;

            // Top-left, top-right, bottom-right, bottom-left as seen from outside the face (vanilla FaceBakery).
            switch (side) {
                case "north" -> {
                    corners = new float[][]{{x1, y1, z0}, {x0, y1, z0}, {x0, y0, z0}, {x1, y0, z0}};
                    face.normal = new float[]{0F, 0F, -1F};
                }
                case "south" -> {
                    corners = new float[][]{{x0, y1, z1}, {x1, y1, z1}, {x1, y0, z1}, {x0, y0, z1}};
                    face.normal = new float[]{0F, 0F, 1F};
                }
                case "west" -> {
                    corners = new float[][]{{x0, y1, z0}, {x0, y1, z1}, {x0, y0, z1}, {x0, y0, z0}};
                    face.normal = new float[]{-1F, 0F, 0F};
                }
                case "east" -> {
                    corners = new float[][]{{x1, y1, z1}, {x1, y1, z0}, {x1, y0, z0}, {x1, y0, z1}};
                    face.normal = new float[]{1F, 0F, 0F};
                }
                case "up" -> {
                    corners = new float[][]{{x0, y1, z0}, {x1, y1, z0}, {x1, y1, z1}, {x0, y1, z1}};
                    face.normal = new float[]{0F, 1F, 0F};
                }
                default -> {
                    corners = new float[][]{{x0, y0, z1}, {x1, y0, z1}, {x1, y0, z0}, {x0, y0, z0}};
                    face.normal = new float[]{0F, -1F, 0F};
                }
            }

            var uv = json.has("uv") ? floats(json.getAsJsonArray("uv")) : defaultUv(side, from, to);
            float[][] uvs = {{uv[0], uv[1]}, {uv[2], uv[1]}, {uv[2], uv[3]}, {uv[0], uv[3]}};
            var turns = json.has("rotation") ? Math.floorMod(json.get("rotation").getAsInt() / 90, 4) : 0;

            // Counter-clockwise from top-left for the Tessellator: TL, BL, BR, TR.
            int[] order = {0, 3, 2, 1};

            for (var i = 0; i < 4; i++) {
                var corner = corners[order[i]];
                var texture = uvs[(order[i] + turns) % 4];

                face.vertices[i] = new float[]{corner[0], corner[1], corner[2], texture[0] / 16F, texture[1] / 16F};
            }

            return face;
        }

        private static float[] defaultUv(String side, float[] from, float[] to) {
            return switch (side) {
                case "north", "south" -> new float[]{from[0], 16F - to[1], to[0], 16F - from[1]};
                case "west", "east" -> new float[]{from[2], 16F - to[1], to[2], 16F - from[1]};
                default -> new float[]{from[0], from[2], to[0], to[2]};
            };
        }
    }

    private static float[] floats(JsonArray array) {
        var result = new float[array.size()];

        for (var i = 0; i < result.length; i++)
            result[i] = array.get(i).getAsFloat();

        return result;
    }
}
