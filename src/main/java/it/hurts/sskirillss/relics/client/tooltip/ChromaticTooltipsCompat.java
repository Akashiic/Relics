package it.hurts.sskirillss.relics.client.tooltip;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import com.slprime.chromatictooltips.event.RenderTooltipEvent;
import com.slprime.chromatictooltips.event.TitleEnricherEvent;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.tooltip.TooltipImages;
import it.hurts.sskirillss.relics.init.RelicsRelicStyles;
import net.minecraft.client.Minecraft;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraftforge.common.MinecraftForge;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Relic tooltips when ChromaticTooltips draws the tooltips (TEOF): each relic gets a theme of its own in
 * ChromaticTooltips' theme manager (the default theme with the relic's border and background colors, filtered to the
 * relic), the title is the relic's name in its gradient, and the frame is drawn on the box ChromaticTooltips reports
 * after drawing it.
 *
 * <p>The themes are added by reflection (ChromaticTooltips has no API for themes from code) and added again whenever
 * its themes are reloaded. If its internals change, the colors fall back to its own and the frame still draws.
 */
public final class ChromaticTooltipsCompat {
    /** ChromaticTooltips' default padding between its box and the text. */
    private static final int PADDING = 4;

    private static List<Object> registeredRenderers = List.of();
    /** Each relic theme's border color arrays (live, inside ChromaticTooltips' decorators) and their resting colors. */
    private static final Map<Item, List<int[][]>> BORDERS = new java.util.HashMap<>();
    private static Object registeredOn;
    private static boolean broken;

    private ChromaticTooltipsCompat() {
    }

    public static void init() {
        com.slprime.chromatictooltips.TooltipRegistry.addLineConverter(java.util.regex.Pattern.compile(java.util.regex.Pattern.quote(TooltipImages.MARKER)), (matcher, context) -> {
            var image = TooltipImages.getImage(context == null ? null : context.getItem());

            // An empty component rather than null: ChromaticTooltips adds whatever comes back.
            return new ImageComponent(image != null ? image : EMPTY_IMAGE);
        });

        MinecraftForge.EVENT_BUS.register(new ChromaticTooltipsCompat.Events());
        cpw.mods.fml.common.FMLCommonHandler.instance().bus().register(new ChromaticTooltipsCompat.TickEvents());
    }

    private static final TooltipImages.Image EMPTY_IMAGE = new TooltipImages.Image() {
        @Override
        public int width() {
            return 0;
        }

        @Override
        public int height() {
            return 0;
        }

        @Override
        public void draw(int x, int y) {
        }
    };

    /** A tooltip image's drawn part as a ChromaticTooltips component (upstream's tooltip images). */
    private static final class ImageComponent implements com.slprime.chromatictooltips.api.ITooltipComponent {
        private final TooltipImages.Image image;

        private ImageComponent(TooltipImages.Image image) {
            this.image = image;
        }

        @Override
        public int getWidth() {
            return image.width();
        }

        @Override
        public int getHeight() {
            return image.height();
        }

        @Override
        public int getSpacing() {
            return 0;
        }

        @Override
        public void draw(int x, int y, int width, com.slprime.chromatictooltips.api.TooltipContext context) {
            org.lwjgl.opengl.GL11.glPushAttrib(org.lwjgl.opengl.GL11.GL_ENABLE_BIT | org.lwjgl.opengl.GL11.GL_COLOR_BUFFER_BIT | org.lwjgl.opengl.GL11.GL_CURRENT_BIT);

            image.draw(x, y);

            org.lwjgl.opengl.GL11.glPopAttrib();
        }
    }

    /** ChromaticTooltips picks a theme before the title event: the themes are checked every second as well. */
    public static class TickEvents {
        @SubscribeEvent
        public void onClientTick(cpw.mods.fml.common.gameevent.TickEvent.ClientTickEvent event) {
            if (event.phase == cpw.mods.fml.common.gameevent.TickEvent.Phase.END && Minecraft.getMinecraft().thePlayer != null && Minecraft.getMinecraft().thePlayer.ticksExisted % 20 == 0)
                ensureThemes();
        }
    }

    public static class Events {
        @SubscribeEvent
        public void onTitle(TitleEnricherEvent event) {
            ensureThemes();

            var stack = event.target == null ? null : event.target.getItem();

            if (stack == null || !(stack.getItem() instanceof IRelicItem) || event.displayName == null)
                return;

            var colors = RelicTooltips.getNameColors(stack);

            if (colors != null && RelicTooltips.hasRgbText())
                event.displayName = RelicTooltips.gradientMarkup(event.displayName, colors);
        }

        @SubscribeEvent
        public void onRender(RenderTooltipEvent event) {
            var stack = event.context == null ? null : event.context.getItem();

            if (stack == null || !(stack.getItem() instanceof IRelicItem))
                return;

            var colors = RelicTooltips.getColors(stack);

            breathe(stack.getItem());
            refreshNextFrame();

            RelicTooltips.drawFrame(stack, event.x + PADDING, event.y + PADDING, event.width - PADDING * 2, event.height - PADDING * 2, colors[0], colors[1]);
        }
    }

    /**
     * Adds a theme per relic to ChromaticTooltips' "item" themes, ahead of the others, unless they are there already.
     */
    @SuppressWarnings("unchecked")
    private static void ensureThemes() {
        if (broken)
            return;

        try {
            var handler = Class.forName("com.slprime.chromatictooltips.TooltipHandler");
            var managerField = handler.getDeclaredField("themeManager");

            managerField.setAccessible(true);

            var manager = managerField.get(null);
            var othersField = field(manager.getClass(), "otherTooltipRenderers");
            var others = (Map<String, List<Object>>) othersField.get(manager);
            var items = others.computeIfAbsent("item", key -> new ArrayList<>());

            if (manager == registeredOn && !registeredRenderers.isEmpty() && items.containsAll(registeredRenderers))
                return;

            var defaultRenderer = field(manager.getClass(), "defaultTooltipRenderer").get(manager);

            if (defaultRenderer == null)
                return;

            var style = defaultRenderer.getClass().getMethod("getStyle").invoke(defaultRenderer);
            var map = (JsonObject) field(style.getClass(), "map").get(style);
            var styleClass = Class.forName("com.slprime.chromatictooltips.api.TooltipStyle");
            Method create = manager.getClass().getDeclaredMethod("createRenderer", styleClass);

            create.setAccessible(true);

            var created = new ArrayList<Object>();
            var player = Minecraft.getMinecraft().thePlayer;

            for (var entry : RelicsRelicStyles.getStyles().entrySet()) {
                var relicStyle = entry.getValue();
                var stack = new ItemStack(entry.getKey());
                var json = (JsonObject) new JsonParser().parse(map.toString());

                json.addProperty("filter", String.valueOf(Item.itemRegistry.getNameForObject(entry.getKey())));

                var borderStart = relicStyle.getTopTooltipBorderColor(player, stack);
                var borderEnd = relicStyle.getBottomTooltipBorderColor(player, stack);
                var background = relicStyle.getTopTooltipBackgroundColor(player, stack);

                if (json.has("decorators") && json.get("decorators").isJsonArray()) {
                    for (var decorator : json.getAsJsonArray("decorators")) {
                        if (!decorator.isJsonObject())
                            continue;

                        var object = decorator.getAsJsonObject();
                        var type = object.has("type") ? object.get("type").getAsString() : "";

                        if (type.equals("background") && background != null)
                            object.addProperty("color", hex(background.getARGB()));

                        if (type.equals("border") && borderStart != null && borderEnd != null) {
                            var colors = new JsonArray();

                            colors.add(new JsonPrimitive(hex(borderStart.getARGB())));
                            colors.add(new JsonPrimitive(hex(borderEnd.getARGB())));

                            object.add("color", colors);
                        }
                    }
                }

                var renderer = create.invoke(manager, styleClass.getConstructor(JsonObject.class).newInstance(json));

                if (renderer != null) {
                    created.add(renderer);

                    BORDERS.put(entry.getKey(), findBorderColors(renderer));
                }
            }

            items.removeAll(registeredRenderers);
            items.addAll(0, created);

            registeredRenderers = created;
            registeredOn = manager;
        } catch (Throwable e) {
            broken = true;

            Relics.LOGGER.warn("Could not add the relic tooltip themes to ChromaticTooltips; relics keep its default colors", e);
        }
    }

    /**
     * The border decorators' color arrays of a ChromaticTooltips renderer (its {@code tooltipBox}'s decorator
     * collection), paired with a copy of their resting values; empty if its internals are not as expected.
     */
    private static List<int[][]> findBorderColors(Object renderer) {
        var result = new ArrayList<int[][]>();

        try {
            var box = field(renderer.getClass(), "tooltipBox").get(renderer);

            for (var holder : fieldsOfType(box, "TooltipDecoratorCollection")) {
                var decorators = (Object[]) field(holder.getClass(), "decorators").get(holder);

                for (var decorator : decorators) {
                    var type = String.valueOf(field(decorator.getClass(), "decoratorType").get(decorator));
                    var colors = (int[]) field(decorator.getClass(), "colors").get(decorator);

                    if (type.toUpperCase().contains("BORDER") && colors != null && colors.length > 0)
                        result.add(new int[][]{colors, colors.clone()});
                }
            }
        } catch (Throwable ignored) {
        }

        return result;
    }

    private static List<Object> fieldsOfType(Object owner, String simpleName) throws IllegalAccessException {
        var result = new ArrayList<Object>();

        for (var current = owner.getClass(); current != null; current = current.getSuperclass()) {
            for (var field : current.getDeclaredFields()) {
                if (!field.getType().getSimpleName().equals(simpleName))
                    continue;

                field.setAccessible(true);

                var value = field.get(owner);

                if (value != null)
                    result.add(value);
            }
        }

        return result;
    }

    private static Object cache;
    private static Field cacheHash;

    /**
     * Makes ChromaticTooltips rebuild the shown relic tooltip on its next frame (it keeps the old context, so its
     * animations go on): the name's colour wave and the hold bar change every frame, as upstream's tooltip, which is
     * built every frame.
     */
    private static void refreshNextFrame() {
        try {
            if (cacheHash == null) {
                var field = Class.forName("com.slprime.chromatictooltips.TooltipHandler").getDeclaredField("tooltipCache");

                field.setAccessible(true);

                cache = field.get(null);
                cacheHash = field(cache.getClass(), "hashCode");
            }

            cacheHash.setInt(cache, 0);
        } catch (Throwable ignored) {
            cacheHash = null;
        }
    }

    /** The original's border breathing, applied to the live colors of the relic's theme. */
    private static void breathe(Item item) {
        var borders = BORDERS.get(item);

        if (borders == null)
            return;

        var breath = RelicTooltips.breath();

        for (var pair : borders)
            for (var i = 0; i < pair[0].length; i++)
                pair[0][i] = RelicTooltips.breathe(pair[1][i], breath);
    }

    private static Field field(Class<?> type, String name) throws NoSuchFieldException {
        for (var current = type; current != null; current = current.getSuperclass()) {
            try {
                var field = current.getDeclaredField(name);

                field.setAccessible(true);

                return field;
            } catch (NoSuchFieldException ignored) {
            }
        }

        throw new NoSuchFieldException(name);
    }

    private static String hex(int argb) {
        return String.format("0x%08X", argb);
    }
}
