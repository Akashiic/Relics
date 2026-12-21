package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.client.renderer.sky.AstralSprites;
import it.hurts.sskirillss.relics.client.renderer.sky.ConstellationRenderer;
import it.hurts.sskirillss.relics.client.renderer.sky.ConstellationRenderer.ConstellationLine;
import it.hurts.sskirillss.relics.client.renderer.sky.StarFieldRenderer;
import it.hurts.sskirillss.relics.client.screen.description.relic.widgets.BigRelicCardWidget;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.Render;
import net.minecraft.client.renderer.entity.RenderManager;
import net.minecraft.entity.item.EntityItem;
import net.minecraft.item.ItemStack;
import net.minecraft.world.World;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.BufferUtils;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;
import org.lwjgl.util.glu.Project;

import java.nio.FloatBuffer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the inside of the satchel in place of the world: the nebula dome with its grid shell, the stars and the
 * constellations, the floating entries with their glows and merge links, the flyers, the sparks and a vignette.
 *
 * <p>1.7.10 adaptations: the camera lives on the fixed-function matrix stack (the view is loaded there and the
 * sprites are drawn under it); entries are drawn facing the camera by the dropped-item renderer, scaled to upstream's
 * 1.1-block size, and are not tinted by the distance fog, since the item renderer sets its own colors.
 */
public class AstralSpaceRenderer {
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static final float ITEM_SIZE = 1.1F;
    /** The size the 1.7.10 item renderer gives a dropped item (upstream draws the GUI model at its full size). */
    private static final float GROUND_SCALE = 0.5F;
    private static final float GLOW_TEXTURE_SIZE = 32F;
    private static final int GLOW_COLOR = 0x7596FF;
    private static final int GLOW_ALPHA = 153;
    private static final float NEAR = 0.05F;
    private static final float FAR = 300F;

    private static final Map<UUID, ItemVisual> VISUALS = new HashMap<>();
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private static float lastFrameTime;
    private static EntityItem dummy;

    private static class ItemVisual {
        boolean visible;
        Vec3 position;
        float hover;
        float matchGlow;
        float size;
        float glowSize;
        int glowColor;
        float mergeTarget;
        float mergeGlow;
        float yaw;
        float roll;
    }

    public static void render(float partialTick, boolean buffered) {
        var player = MC.thePlayer;

        if (player == null || MC.theWorld == null)
            return;

        if (buffered)
            AstralSceneBuffer.bind();

        var time = AstralSpace.getTime();
        var delta = Mth.clamp(time - lastFrameTime, 0F, 0.1F);

        lastFrameTime = time;

        var camera = AstralSpace.getCamera(partialTick);
        var palette = AstralSpace.getPalette();
        var entries = AstralMotion.getRenderEntries();
        var zoom = 1F - Mth.clamp(AstralSpace.getSpeed(partialTick) / 0.4F, 0F, 1F) * 0.13F;
        // Upstream scales the projection's m00 and m11 by the zoom: the same as widening the field of view.
        var fov = (float) Math.toDegrees(2D * Math.atan(Math.tan(Math.toRadians(MC.gameSettings.fovSetting) / 2D) / zoom));
        var aspect = (float) MC.displayWidth / Math.max(1, MC.displayHeight);
        var pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTick;
        var yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * partialTick;

        var view = new Matrix4f().rotateX((float) Math.toRadians(pitch)).rotateY((float) Math.toRadians(yaw + 180F));
        var projection = new Matrix4f().perspective((float) Math.toRadians(fov), aspect, NEAR, FAR);

        GL11.glViewport(0, 0, MC.displayWidth, MC.displayHeight);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        Project.gluPerspective(fov, aspect, NEAR, FAR);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        var clearColor = palette.clearColor();

        GL11.glClearColor(clearColor.r(), clearColor.g(), clearColor.b(), clearColor.a());
        GL11.glClear(GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(false);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        var hurtIntensity = player.hurtTime > 0 ? (player.hurtTime - partialTick) / player.maxHurtTime : 0F;

        AstralDomeRenderer.render(view, time, camera, hurtIntensity, (float) AstralSpace.getRadius(), palette);

        MATRIX.clear();
        view.get(MATRIX);
        GL11.glMultMatrix(MATRIX);

        var right = new Vector3f(view.m00(), view.m10(), view.m20());
        var up = new Vector3f(view.m01(), view.m11(), view.m21());

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        var stars = palette.stars();

        GL11.glPushMatrix();
        GL11.glTranslated(-camera.x, -camera.y, -camera.z);

        StarFieldRenderer.renderSpace(AstralSprites.IDENTITY, right, up, time, stars.background(), stars.fog());

        GL11.glPopMatrix();

        // The constellations hang at the sky's distance and turn with the time of day, like the overworld's.
        var sky = StarFieldRenderer.skyMatrix(AstralSprites.IDENTITY, MC.theWorld.getCelestialAngle(partialTick));

        ConstellationRenderer.render(sky, MC.theWorld.getTotalWorldTime() + (double) partialTick, stars.constellations(), 1F, true);

        GL11.glPushMatrix();
        GL11.glTranslated(-camera.x, -camera.y, -camera.z);

        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        var aimed = AstralSpace.updateAim(entries, camera, partialTick);

        renderItems(entries, partialTick, time, delta, aimed, camera, projection, view, right, up, yaw, pitch);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDepthMask(false);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        AstralFX.render(right, up, partialTick, time);

        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glPopMatrix();

        renderOverlay(palette);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        if (buffered)
            AstralSceneBuffer.unbind();
    }

    private static void renderItems(List<AstralSatchelItem.Entry> entries, float partialTick, float time, float delta, int aimed, Vec3 camera, Matrix4f projection, Matrix4f view, Vector3f right, Vector3f up, float yaw, float pitch) {
        var radius = (float) AstralSpace.getRadius();
        var viewProjection = new Matrix4f(projection).mul(view);
        var resolution = new ScaledResolution(MC, MC.displayWidth, MC.displayHeight);
        var halfWidth = resolution.getScaledWidth() * 0.5F;
        var halfHeight = resolution.getScaledHeight() * 0.5F;
        var flawless = AstralSpace.isVisuallyFlawless();
        var glowOffset = new Vector3f(right).add(up).div(GLOW_TEXTURE_SIZE);
        var ids = new HashSet<UUID>();

        var target = aimed < 0 ? null : entries.get(aimed);

        AstralTooltip.beginFrame(target == null ? null : target.id(), time, viewProjection, camera);

        for (var i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            var id = entry.id();
            var visual = VISUALS.computeIfAbsent(id, key -> new ItemVisual());
            var matches = target != null && i != aimed && AstralSatchelItem.isSameItemSameComponents(entry.stack(), target.stack());

            ids.add(id);

            visual.hover = Mth.lerp(Mth.clamp(delta * 14F, 0F, 1F), visual.hover, i == aimed ? 1F : 0F);
            visual.matchGlow = approach(visual.matchGlow, matches ? 1F : 0F, delta * 5F);

            var hover = visual.hover;
            var position = AstralMotion.getPosition(entry, partialTick, hover);
            var point = new Vector4f((float) (position.x - camera.x), (float) (position.y - camera.y), (float) (position.z - camera.z), 1F);

            viewProjection.transform(point);

            var birth = AstralMotion.getBirth(entry);
            var size = ITEM_SIZE * birth * (1F + AstralSpace.HOVER_GROWTH * hover) * AstralMotion.getPulse(id);

            var fog = Mth.lerp(Math.max(hover, visual.matchGlow), Mth.clamp(1.15F - (float) camera.distanceTo(position) / (radius * 1.6F), 0F, 1F), 1F);

            visual.position = position;
            visual.mergeTarget = 0F;
            visual.glowSize = size * (1.85F + 0.35F * hover) * (float) Math.sqrt(fog);
            var extent = Math.max(size, visual.glowSize);

            visual.visible = size > 0F && point.w > 0F && Math.abs(point.x) < point.w + extent * projection.m00() && Math.abs(point.y) < point.w + extent * projection.m11();

            if (!visual.visible)
                continue;

            var phase = (id.hashCode() & 0xFF) * 0.1F;
            var motion = AstralMotion.getSlideEnergy(id);

            visual.glowColor = flawless ? 0xFFB840 : getGlowColor(entry.stack());
            visual.size = size;
            visual.yaw = Mth.sin(time * 0.75F + phase) * 18F * (1F - hover) + motion * 25F;
            visual.roll = Mth.sin(time * 1.1F + phase) * 3.5F * (1F - hover) - motion * 14F;

            var x = (1F + point.x / point.w) * halfWidth;
            var y = (1F - point.y / point.w) * halfHeight;
            var labelRadius = size * projection.m11() * halfHeight / (2F * point.w);

            AstralTooltip.add(entry, x, y, labelRadius, birth * (1F - motion));
        }

        VISUALS.keySet().retainAll(ids);

        var links = new ArrayList<ConstellationLine>(AstralMotion.getAttractions().size());
        // The links are laid out in view space (upstream: the pose's matrix).
        var eye = new Matrix4f(view).translate((float) -camera.x, (float) -camera.y, (float) -camera.z);

        for (var pair : AstralMotion.getAttractions()) {
            if (!AstralMotion.isAttracting(pair))
                continue;

            var first = VISUALS.get(pair.first());
            var second = VISUALS.get(pair.second());

            if (first == null || second == null || first.position == null || second.position == null || !first.visible && !second.visible)
                continue;

            var distance = first.position.distanceTo(second.position);
            var closeness = Mth.clamp((AstralSatchelItem.MERGE_RANGE - distance) / (AstralSatchelItem.MERGE_RANGE - AstralMotion.ATTRACT_CONTACT), 0D, 1D);

            first.mergeTarget = second.mergeTarget = 0.5F + 0.5F * (float) closeness;

            ConstellationLine.addLink(links, eye.transformPosition(first.position.toVector3f()), eye.transformPosition(second.position.toVector3f()), (pair.first().hashCode() & 0xFF) * 0.1F);
        }

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glDepthMask(false);

        var glow = AstralSprites.begin(AstralSprites.STAR_GLOW);
        var matrix = AstralSprites.IDENTITY;

        for (var visual : VISUALS.values()) {
            visual.mergeGlow = approach(visual.mergeGlow, visual.mergeTarget, delta * 5F);

            if (!visual.visible)
                continue;

            var position = visual.position;
            var glowSize = visual.glowSize;

            AstralSprites.quad(glow, matrix, position.x - glowOffset.x * glowSize, position.y - glowOffset.y * glowSize,
                    position.z - glowOffset.z * glowSize, right, up, glowSize, 0F, visual.glowColor, GLOW_ALPHA);

            var highlight = Mth.lerp(visual.mergeGlow, 0.6F * visual.matchGlow, 1F);

            if (highlight > 0F) {
                var boost = glowSize * (float) Math.sqrt(highlight);

                AstralSprites.quad(glow, matrix, position.x - glowOffset.x * boost, position.y - glowOffset.y * boost,
                        position.z - glowOffset.z * boost, right, up, boost, 0F, visual.glowColor, GLOW_ALPHA);
            }
        }

        AstralSprites.end(glow);

        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        ConstellationRenderer.renderLinks(links, MC.theWorld.getTotalWorldTime() + (double) partialTick, AstralSpace.getPalette().stars().links());

        GL11.glPopMatrix();

        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        RenderHelper.enableStandardItemLighting();

        for (var entry : entries) {
            var visual = VISUALS.get(entry.id());

            if (visual == null || !visual.visible)
                continue;

            renderItem(entry.stack(), visual.position, visual.size, visual.yaw, visual.roll, yaw, pitch);
        }

        for (var flyer : AstralMotion.getFlyers()) {
            var progress = AstralMotion.getFlyerProgress(flyer);
            var position = AstralMotion.getFlyerPosition(flyer, partialTick);

            renderItem(flyer.stack(), position, ITEM_SIZE * (1F - progress), 0F, -18F * Mth.sin(progress * Mth.PI), yaw, pitch);
        }

        RenderHelper.disableStandardItemLighting();

        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
    }

    private static float approach(float value, float target, float step) {
        return value < target ? Math.min(value + step, target) : Math.max(value - step, target);
    }

    static int getGlowColor(ItemStack stack) {
        var color = multiply(BigRelicCardWidget.getItemColor(stack), stack.getItem().getColorFromItemStack(stack, 0));
        var red = color >> 16 & 255;
        var green = color >> 8 & 255;
        var blue = color & 255;
        var peak = Math.max(red, Math.max(green, blue));

        if (peak == 0)
            return GLOW_COLOR;

        return AstralSprites.mix(GLOW_COLOR, (red * 255 / peak) << 16 | (green * 255 / peak) << 8 | blue * 255 / peak, 0.75F);
    }

    private static int multiply(int a, int b) {
        var red = (a >> 16 & 255) * (b >> 16 & 255) / 255;
        var green = (a >> 8 & 255) * (b >> 8 & 255) / 255;
        var blue = (a & 255) * (b & 255) / 255;

        return red << 16 | green << 8 | blue;
    }

    /**
     * An entry facing the camera, swayed by its yaw and roll (upstream: the GUI model turned by the view's
     * conjugate).
     */
    private static void renderItem(ItemStack stack, Vec3 position, float size, float yaw, float roll, float viewYaw, float viewPitch) {
        if (size <= 0F)
            return;

        var scale = size / GROUND_SCALE;

        GL11.glPushMatrix();
        GL11.glTranslated(position.x, position.y, position.z);
        // The inverse of the view rotation (upstream: the conjugate of the view quaternion).
        GL11.glRotatef(-(viewYaw + 180F), 0F, 1F, 0F);
        GL11.glRotatef(-viewPitch, 1F, 0F, 0F);
        GL11.glRotatef(yaw, 0F, 1F, 0F);
        GL11.glRotatef(roll, 0F, 0F, 1F);
        GL11.glScalef(scale, scale, scale);
        // The dropped-item renderer lifts the item by about its own height.
        GL11.glTranslatef(0F, -0.25F, 0F);

        drawItem(stack);

        GL11.glPopMatrix();
    }

    private static void drawItem(ItemStack stack) {
        var entity = dummy(MC.theWorld, stack);
        Render render = RenderManager.instance.getEntityRenderObject(entity);

        if (render == null)
            return;

        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

        render.doRender(entity, 0D, 0D, 0D, 0F, 0F);
    }

    private static EntityItem dummy(World world, ItemStack stack) {
        if (dummy == null || dummy.worldObj != world)
            dummy = new EntityItem(world, 0D, 0D, 0D, stack);

        var copy = stack.copy();

        copy.stackSize = 1;

        dummy.setEntityItemStack(copy);
        dummy.age = 0;
        dummy.hoverStart = 0F;

        return dummy;
    }

    private static void renderOverlay(AstralPalette palette) {
        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        var vignette = Tessellator.instance;
        var steps = 40;
        var inner = 0.62F;
        var outer = 1.6F;
        var edge = palette.vignette().getARGB();
        var red = edge >> 16 & 255;
        var green = edge >> 8 & 255;
        var blue = edge & 255;
        var alpha = edge >>> 24;

        vignette.startDrawingQuads();

        for (var i = 0; i < steps; i++) {
            var a1 = (float) Math.PI * 2F * i / steps;
            var a2 = (float) Math.PI * 2F * (i + 1) / steps;

            vignette.setColorRGBA(red, green, blue, 0);
            vignette.addVertex(Mth.cos(a1) * inner, Mth.sin(a1) * inner, -0.5F);
            vignette.setColorRGBA(red, green, blue, alpha);
            vignette.addVertex(Mth.cos(a1) * outer, Mth.sin(a1) * outer, -0.5F);
            vignette.addVertex(Mth.cos(a2) * outer, Mth.sin(a2) * outer, -0.5F);
            vignette.setColorRGBA(red, green, blue, 0);
            vignette.addVertex(Mth.cos(a2) * inner, Mth.sin(a2) * inner, -0.5F);
        }

        vignette.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPopMatrix();
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPopMatrix();
    }
}
