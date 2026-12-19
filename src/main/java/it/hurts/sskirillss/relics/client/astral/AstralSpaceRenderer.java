package it.hurts.sskirillss.relics.client.astral;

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
import org.lwjgl.util.glu.Project;

import java.nio.FloatBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.UUID;

/**
 * Draws the inside of the satchel in place of the world: the nebula, the stars, the breathing wire sphere and its
 * nodes, the floating entries with their amounts, the flyers, the motes and a vignette.
 *
 * <p>1.7.10 adaptations: entries are drawn as dropped items by the vanilla item renderer (scaled to upstream's
 * 1.1-block size); they are not tinted by the distance fog, since the item renderer sets its own colors.
 */
public class AstralSpaceRenderer {
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static final float ITEM_SIZE = 1.1F;
    /** The size the 1.7.10 item renderer gives a dropped item (upstream divides by the ground model's scale). */
    private static final float GROUND_SCALE = 0.5F;
    private static final float NEAR = 0.05F;
    private static final float FAR = 300F;
    private static final int BASE_RINGS = 9;
    private static final int BASE_MERIDIANS = 16;
    private static final int BASE_SEGMENTS = 72;

    private static final Map<UUID, ItemVisual> VISUALS = new HashMap<>();
    private static final FloatBuffer MATRIX = BufferUtils.createFloatBuffer(16);

    private static float lastFrameTime;
    private static EntityItem dummy;

    private static class ItemVisual {
        float hover;
        float spin;

        ItemVisual(float spin) {
            this.spin = spin;
        }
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
        var entries = AstralSpace.getEntries();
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

        MATRIX.clear();
        view.get(MATRIX);
        GL11.glMultMatrix(MATRIX);

        GL11.glClearColor(0.015F, 0.008F, 0.05F, 1F);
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

        AstralStarField.renderDome(time, camera);

        var right = new Vector3f(view.m00(), view.m10(), view.m20());
        var up = new Vector3f(view.m01(), view.m11(), view.m21());

        GL11.glPushMatrix();
        GL11.glTranslated(-camera.x, -camera.y, -camera.z);

        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        AstralStarField.renderStars(right, up, time);

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDepthMask(true);

        var breath = 1F + 0.015F * Mth.sin(time * 0.9F);

        renderShell(time, camera, breath);

        var aimed = AstralSpace.pick(entries, partialTick);

        renderItems(entries, partialTick, time, delta, aimed, camera, projection, view, yaw, pitch);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDepthMask(false);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        renderNodes(right, up, time, camera, breath);

        AstralFX.render(right, up, partialTick, time);

        GL11.glDepthMask(true);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        GL11.glPopMatrix();

        renderOverlay();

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

    private static double density() {
        return AstralSpace.getRadius() / AstralSatchelItem.DEFAULT_RADIUS;
    }

    private static int rings() {
        return Mth.clamp((int) Math.round(BASE_RINGS * density()), 5, 41) | 1;
    }

    private static int meridians() {
        return Mth.clamp((int) Math.round(BASE_MERIDIANS * density()), 8, 64);
    }

    private static int segments() {
        return Mth.clamp((int) Math.round(BASE_SEGMENTS * density() / 2D) * 2, 36, 288);
    }

    private static Vec3 spherePoint(int ring, int meridian, float rotation, float radius) {
        var latitude = (float) Math.PI * ring / (rings() + 1) - (float) Math.PI / 2F;
        var longitude = rotation + (float) Math.PI * 2F * meridian / meridians();

        return new Vec3(Mth.cos(latitude) * Mth.cos(longitude) * radius, Mth.sin(latitude) * radius, Mth.cos(latitude) * Mth.sin(longitude) * radius);
    }

    private static float near(double x, double y, double z, Vec3 camera) {
        var dx = x - camera.x;
        var dy = y - camera.y;
        var dz = z - camera.z;
        var distance = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);

        return Mth.clamp(1.2F - distance / (float) (AstralSpace.getRadius() * 1.3D), 0.18F, 1F);
    }

    private static void renderShell(float time, Vec3 camera, float breath) {
        var radius = (float) AstralSpace.getRadius() * breath;
        var rotation = time * 0.03F;
        var builder = Tessellator.instance;

        GL11.glDisable(GL11.GL_TEXTURE_2D);

        builder.startDrawingQuads();

        for (var ring = 1; ring <= rings(); ring++) {
            var latitude = (float) Math.PI * ring / (rings() + 1) - (float) Math.PI / 2F;
            var ringRadius = Mth.cos(latitude) * radius;
            var height = Mth.sin(latitude) * radius;
            var base = ring == (rings() + 1) / 2 ? 120 : 62;

            for (var i = 0; i < segments(); i++) {
                var a1 = rotation + (float) Math.PI * 2F * i / segments();
                var a2 = rotation + (float) Math.PI * 2F * (i + 1) / segments();

                segment(builder, Mth.cos(a1) * ringRadius, height, Mth.sin(a1) * ringRadius, Mth.cos(a2) * ringRadius, height, Mth.sin(a2) * ringRadius, base, time, camera, radius);
            }
        }

        for (var meridian = 0; meridian < meridians(); meridian++) {
            var longitude = rotation + (float) Math.PI * 2F * meridian / meridians();

            for (var i = 0; i < segments() / 2; i++) {
                var l1 = (float) Math.PI * i / (segments() / 2F) - (float) Math.PI / 2F;
                var l2 = (float) Math.PI * (i + 1) / (segments() / 2F) - (float) Math.PI / 2F;

                segment(builder,
                        Mth.cos(l1) * Mth.cos(longitude) * radius, Mth.sin(l1) * radius, Mth.cos(l1) * Mth.sin(longitude) * radius,
                        Mth.cos(l2) * Mth.cos(longitude) * radius, Mth.sin(l2) * radius, Mth.cos(l2) * Mth.sin(longitude) * radius, 62, time, camera, radius);
            }
        }

        builder.draw();

        GL11.glEnable(GL11.GL_TEXTURE_2D);
    }

    private static void segment(Tessellator builder, float x1, float y1, float z1, float x2, float y2, float z2, int base, float time, Vec3 camera, float radius) {
        var direction = new Vector3f(x2 - x1, y2 - y1, z2 - z1);
        var middle = new Vector3f((x1 + x2) * 0.5F - (float) camera.x, (y1 + y2) * 0.5F - (float) camera.y, (z1 + z2) * 0.5F - (float) camera.z);
        var side = direction.cross(middle, new Vector3f());

        if (side.lengthSquared() < 1.0E-8F)
            return;

        side.normalize(0.0026F * middle.length());

        var first = shade(x1, y1, z1, base, time, camera, radius);
        var second = shade(x2, y2, z2, base, time, camera, radius);

        builder.setColorRGBA(first[0] >> 16 & 255, first[0] >> 8 & 255, first[0] & 255, first[1]);
        builder.addVertex(x1 - side.x, y1 - side.y, z1 - side.z);
        builder.addVertex(x1 + side.x, y1 + side.y, z1 + side.z);
        builder.setColorRGBA(second[0] >> 16 & 255, second[0] >> 8 & 255, second[0] & 255, second[1]);
        builder.addVertex(x2 + side.x, y2 + side.y, z2 + side.z);
        builder.addVertex(x2 - side.x, y2 - side.y, z2 - side.z);
    }

    private static int[] shade(float x, float y, float z, int base, float time, Vec3 camera, float radius) {
        var near = near(x, y, z, camera);
        var pulse = 0.6F + 0.4F * Mth.sin(time * 1.4F - y * 0.45F + x * 0.15F);
        var color = AstralSprites.mix(0x966EFF, 0x5AC8FF, Mth.clamp(y / radius * 0.5F + 0.5F, 0F, 1F));

        color = AstralSprites.mix(color, 0x3A1E80, (1F - near) * 0.75F);

        return new int[]{color, Mth.clamp((int) (base * near * pulse * 1.6F), 0, 255)};
    }

    private static void renderNodes(Vector3f right, Vector3f up, float time, Vec3 camera, float breath) {
        var builder = AstralSprites.begin(AstralSprites.SPARK);
        var rotation = time * 0.03F;
        var radius = (float) AstralSpace.getRadius() * breath;

        for (var ring = 1; ring <= rings(); ring++) {
            for (var meridian = 0; meridian < meridians(); meridian++) {
                var point = spherePoint(ring, meridian, rotation, radius);
                var pulse = 0.5F + 0.5F * Mth.sin(time * 1.8F + ring * 0.9F + meridian * 0.7F);
                var near = near(point.x, point.y, point.z, camera);
                var alpha = Mth.clamp((int) (150F * near * 1.6F * (0.5F + 0.5F * pulse)), 0, 255);

                AstralSprites.quad(builder, point.x, point.y, point.z, right, up, 0.22F + 0.2F * pulse, 0F, 0x7A68FF, alpha);
            }
        }

        AstralSprites.end(builder);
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

    /**
     * One item, the way a dropped item is drawn, at the current transform, full bright.
     */
    private static void drawItem(ItemStack stack) {
        var entity = dummy(MC.theWorld, stack);
        Render render = RenderManager.instance.getEntityRenderObject(entity);

        if (render == null)
            return;

        OpenGlHelper.setLightmapTextureCoords(OpenGlHelper.lightmapTexUnit, 240F, 240F);

        render.doRender(entity, 0D, 0D, 0D, 0F, 0F);
    }

    private static void renderItems(List<AstralSatchelItem.Entry> entries, float partialTick, float time, float delta, int aimed, Vec3 camera, Matrix4f projection, Matrix4f view, float yaw, float pitch) {
        var viewProjection = new Matrix4f(projection).mul(view);
        var cornerRight = new Vec3(view.m00(), view.m10(), view.m20()).scale(0.55D);
        var cornerUp = new Vec3(view.m01(), view.m11(), view.m21()).scale(0.55D);
        var ids = new HashSet<UUID>();
        var labelPosition = Vec3.ZERO;
        var labelRadius = 0F;

        for (var entry : entries)
            ids.add(entry.id());

        VISUALS.keySet().retainAll(ids);

        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glEnable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
        GL11.glColor4f(1F, 1F, 1F, 1F);

        RenderHelper.enableStandardItemLighting();

        for (var i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            var id = entry.id();
            var birth = AstralMotion.getBirth(entry);
            var phase = (id.hashCode() & 0xFF) * 0.1F;
            var visual = VISUALS.computeIfAbsent(id, created -> new ItemVisual(phase * 40F));

            visual.hover += ((i == aimed ? 1F : 0F) - visual.hover) * Mth.clamp(delta * 12F, 0F, 1F);
            visual.spin += Mth.lerp(visual.hover, 25F, 70F) * delta * (birth < 1F ? 3F - 2F * birth : 1F) * (1F + 8F * AstralMotion.getSlideEnergy(id));

            var position = AstralMotion.getPosition(entry, partialTick);
            var toCamera = camera.subtract(position);
            var distance = (float) toCamera.length();

            if (distance > 0.001F)
                position = position.add(toCamera.scale(Math.min(0.35F * visual.hover, distance) / distance));

            if (i == aimed)
                labelPosition = position;

            var scale = ITEM_SIZE / GROUND_SCALE * (1F + 0.2F * visual.hover) * birth * AstralMotion.getPulse(id);
            var sliding = AstralMotion.getSlideFraction(id, 0F) < 1D;

            for (var copy = AstralMotion.getCopies(entry.amount()) - 1; copy >= 0; copy--) {
                var lag = copy * AstralMotion.FLY_STAGGER;
                var shift = copy == 0 ? Vec3.ZERO : getClusterOffset(id, copy).scale(AstralMotion.getSlideFraction(id, lag));
                var spot = sliding && copy > 0 ? position.add(AstralMotion.getPosition(entry, partialTick, lag).subtract(AstralMotion.getPosition(entry, partialTick, 0F))) : position;
                var copyScale = copy == 0 ? scale : scale * 0.9F;

                GL11.glPushMatrix();
                GL11.glTranslated(spot.x + shift.x, spot.y + shift.y, spot.z + shift.z);
                GL11.glRotatef(visual.spin + copy * 57F, 0F, 1F, 0F);
                GL11.glRotatef(Mth.sin(time * 0.8F + phase + copy) * 8F, 0F, 0F, 1F);
                GL11.glScalef(copyScale, copyScale, copyScale);
                // The dropped-item renderer lifts the item by about its own height.
                GL11.glTranslatef(0F, -0.25F, 0F);

                drawItem(entry.stack());

                GL11.glPopMatrix();
            }

            if (entry.amount() > 1)
                renderAmount(entry.amount(), position.add(cornerRight).subtract(cornerUp), birth, yaw, pitch);

            var center = project(position, camera, viewProjection);
            var corner = project(position.add(cornerRight).subtract(cornerUp), camera, viewProjection);

            if (i == aimed && center != null && corner != null)
                labelRadius = Math.abs(corner[0] - center[0]);
        }

        for (var flyer : AstralMotion.getFlyers()) {
            var progress = AstralMotion.getFlyerProgress(flyer);
            var position = AstralMotion.getFlyerPosition(flyer, partialTick);
            var scale = ITEM_SIZE / GROUND_SCALE * Mth.lerp(progress, 1.2F, 0.2F);

            GL11.glPushMatrix();
            GL11.glTranslated(position.x, position.y, position.z);
            GL11.glRotatef(time * 420F, 0F, 1F, 0F);
            GL11.glScalef(scale, scale, scale);
            GL11.glTranslatef(0F, -0.25F, 0F);

            drawItem(flyer.stack());

            GL11.glPopMatrix();
        }

        RenderHelper.disableStandardItemLighting();

        GL11.glDisable(org.lwjgl.opengl.GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);

        if (aimed >= 0 && aimed < entries.size()) {
            var point = project(labelPosition, camera, viewProjection);

            if (point != null)
                AstralSpace.setLabel(entries.get(aimed).stack(), point[0], point[1], labelRadius, VISUALS.get(entries.get(aimed).id()).hover);
            else
                AstralSpace.fadeLabel(delta * 7F);
        } else {
            AstralSpace.fadeLabel(delta * 7F);
        }
    }

    /**
     * The amount at the entry's lower right corner, facing the camera and seen through everything.
     */
    private static void renderAmount(int amount, Vec3 anchor, float birth, float yaw, float pitch) {
        var font = MC.fontRenderer;
        var text = AstralTooltip.format(amount);
        var textScale = 0.035F * birth;

        GL11.glPushMatrix();
        GL11.glTranslated(anchor.x, anchor.y, anchor.z);
        // The inverse of the view rotation (upstream: the conjugate of the view quaternion).
        GL11.glRotatef(-(yaw + 180F), 0F, 1F, 0F);
        GL11.glRotatef(-pitch, 1F, 0F, 0F);
        GL11.glScalef(textScale, -textScale, textScale);

        RenderHelper.disableStandardItemLighting();
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_CULL_FACE);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        var x = -font.getStringWidth(text);
        var y = -font.FONT_HEIGHT + 1;

        font.drawString(text, x + 1, y + 1, 0xFF3F3F3F);
        font.drawString(text, x, y, 0xFFFFFFFF);

        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        RenderHelper.enableStandardItemLighting();

        GL11.glPopMatrix();
    }

    private static Vec3 getClusterOffset(UUID id, int copy) {
        var angle = copy * 2.4F + (id.hashCode() & 0xFF) * 0.05F;
        var radius = 0.22F + 0.05F * copy;

        return new Vec3(Mth.cos(angle) * radius, copy % 2 == 0 ? 0.1D : -0.1D, Mth.sin(angle) * radius);
    }

    private static float[] project(Vec3 position, Vec3 camera, Matrix4f viewProjection) {
        var point = new Vector4f((float) (position.x - camera.x), (float) (position.y - camera.y), (float) (position.z - camera.z), 1F);

        viewProjection.transform(point);

        if (point.w <= 0.01F)
            return null;

        var resolution = new ScaledResolution(MC, MC.displayWidth, MC.displayHeight);

        return new float[]{(point.x / point.w * 0.5F + 0.5F) * resolution.getScaledWidth(), (1F - (point.y / point.w * 0.5F + 0.5F)) * resolution.getScaledHeight()};
    }

    private static void renderOverlay() {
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

        vignette.startDrawingQuads();

        for (var i = 0; i < steps; i++) {
            var a1 = (float) Math.PI * 2F * i / steps;
            var a2 = (float) Math.PI * 2F * (i + 1) / steps;

            vignette.setColorRGBA(6, 2, 22, 0);
            vignette.addVertex(Mth.cos(a1) * inner, Mth.sin(a1) * inner, -0.5F);
            vignette.setColorRGBA(6, 2, 22, 185);
            vignette.addVertex(Mth.cos(a1) * outer, Mth.sin(a1) * outer, -0.5F);
            vignette.addVertex(Mth.cos(a2) * outer, Mth.sin(a2) * outer, -0.5F);
            vignette.setColorRGBA(6, 2, 22, 0);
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
