package it.hurts.sskirillss.relics.octolib.particle.trail;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.Entity;
import net.minecraftforge.client.event.RenderWorldLastEvent;
import org.lwjgl.opengl.GL11;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;

/**
 * Records trail points on the client tick and draws each trail as a camera-facing ribbon at the end of the world
 * render; a trail whose entity is gone shrinks one point per tick before it disappears.
 */
public final class EntityTrailRenderer {
    private final Map<Entity, Trail> trails = new WeakHashMap<>();
    private final List<Trail> dying = new ArrayList<>();

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        var world = Minecraft.getMinecraft().theWorld;

        if (world == null || Minecraft.getMinecraft().isGamePaused()) {
            if (world == null) {
                trails.clear();
                dying.clear();
            }

            return;
        }

        if (!EntityTrailRegistry.isEmpty()) {
            for (Object object : world.loadedEntityList) {
                var entity = (Entity) object;

                if (!trails.containsKey(entity)) {
                    var provider = EntityTrailRegistry.create(entity);

                    if (provider != null)
                        trails.put(entity, new Trail(provider));
                }
            }
        }

        for (Iterator<Map.Entry<Entity, Trail>> iterator = trails.entrySet().iterator(); iterator.hasNext(); ) {
            var entry = iterator.next();
            var trail = entry.getValue();

            if (entry.getKey().isDead || !trail.provider.isTrailAlive() || entry.getKey().worldObj != world) {
                iterator.remove();
                trail.alive = false;
                dying.add(trail);

                continue;
            }

            trail.tick();
        }

        dying.removeIf(trail -> {
            trail.points.pollLast();

            return trail.points.isEmpty();
        });
    }

    @SubscribeEvent
    public void onRenderWorldLast(RenderWorldLastEvent event) {
        if (trails.isEmpty() && dying.isEmpty())
            return;

        var mc = Minecraft.getMinecraft();
        var camera = mc.renderViewEntity;

        if (camera == null)
            return;

        float partialTicks = event.partialTicks;
        var cameraPos = new Vec3(RenderManager.renderPosX, RenderManager.renderPosY, RenderManager.renderPosZ);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT | GL11.GL_LIGHTING_BIT);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glDepthMask(false);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

        for (var trail : trails.values())
            draw(trail, trail.provider.getTrailPosition(partialTicks), cameraPos);

        for (var trail : dying)
            draw(trail, null, cameraPos);

        GL11.glShadeModel(GL11.GL_FLAT);
        GL11.glDepthMask(true);
        GL11.glPopAttrib();
    }

    private static void draw(Trail trail, Vec3 head, Vec3 cameraPos) {
        var points = new ArrayList<Vec3>(trail.points.size() + 1);

        if (head != null)
            points.add(head);

        points.addAll(trail.points);

        if (points.size() < 2)
            return;

        int fadeIn = trail.provider.getTrailFadeInColor();
        int fadeOut = trail.provider.getTrailFadeOutColor();
        double scale = trail.provider.getTrailScale();
        int last = points.size() - 1;

        var tessellator = Tessellator.instance;

        tessellator.startDrawing(GL11.GL_QUAD_STRIP);

        for (int i = 0; i <= last; i++) {
            var point = points.get(i);
            var direction = (i < last ? points.get(i + 1).subtract(point) : point.subtract(points.get(i - 1)));
            var toCamera = cameraPos.subtract(point);
            var side = direction.cross(toCamera);

            if (side.lengthSqr() < 1.0E-12)
                side = new Vec3(0D, 1D, 0D);

            float progress = i / (float) last;
            double width = scale * (1D - progress);

            side = side.normalize().scale(width);

            int color = lerpColor(fadeIn, fadeOut, progress);

            tessellator.setColorRGBA(color >> 16 & 255, color >> 8 & 255, color & 255, color >>> 24);

            var relative = point.subtract(cameraPos);

            tessellator.addVertex(relative.x + side.x, relative.y + side.y, relative.z + side.z);
            tessellator.addVertex(relative.x - side.x, relative.y - side.y, relative.z - side.z);
        }

        tessellator.draw();
    }

    private static int lerpColor(int from, int to, float t) {
        int a = (int) ((from >>> 24) + ((to >>> 24) - (from >>> 24)) * t);
        int r = (int) ((from >> 16 & 255) + ((to >> 16 & 255) - (from >> 16 & 255)) * t);
        int g = (int) ((from >> 8 & 255) + ((to >> 8 & 255) - (from >> 8 & 255)) * t);
        int b = (int) ((from & 255) + ((to & 255) - (from & 255)) * t);

        return a << 24 | r << 16 | g << 8 | b;
    }

    private static final class Trail {
        final EntityTrailProvider<?> provider;
        final Deque<Vec3> points = new ArrayDeque<>();
        boolean alive = true;
        int age;

        Trail(EntityTrailProvider<?> provider) {
            this.provider = provider;
        }

        void tick() {
            age++;

            if (provider.isTrailGrowing() && age % Math.max(1, provider.getTrailUpdateFrequency()) == 0)
                points.addFirst(provider.getTrailPosition(1F));

            while (points.size() > Math.max(1, provider.getTrailMaxLength()))
                points.pollLast();
        }
    }
}
