package it.hurts.sskirillss.relics.octolib.client.particle;

import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.util.ResourceLocation;
import org.joml.Vector2f;
import org.lwjgl.opengl.GL11;

import java.util.ArrayList;
import java.util.List;

/**
 * 2D particle drawn over GUIs (OctoLib {@code UIParticle}): moves along a direction with speed, gravity, friction
 * and roll, fades through a color gradient over its lifetime and dies with its screen.
 */
public class UIParticle {
    private static final List<UIParticle> ACTIVE = new ArrayList<>();

    protected final Texture2D texture;
    protected final float maxSpeed;
    protected final int maxLifetime;
    protected final Layer layer;
    protected final float zOffset;
    @Getter
    protected final Transform transform = new Transform();

    protected float x;
    protected float y;
    protected float prevX;
    protected float prevY;
    protected float directionX;
    protected float directionY = -1F;
    protected float speed;
    protected float gravity;
    protected float gravityX;
    protected float gravityY = 1F;
    protected float velocityX;
    protected float velocityY;
    protected float friction = 1F;
    protected float roll;
    protected float prevRoll;
    protected float rollVelocity;
    protected int lifetime;
    protected OctoColor[] colors = {OctoColor.WHITE};
    protected boolean blend = true;
    protected int blendSrc = GL11.GL_SRC_ALPHA;
    protected int blendDst = GL11.GL_ONE_MINUS_SRC_ALPHA;
    protected GuiScreen screen;
    private boolean started;

    public UIParticle(Texture2D texture, float maxSpeed, int maxLifetime, float x, float y, Layer layer, float zOffset) {
        this.texture = texture;
        this.maxSpeed = maxSpeed;
        this.maxLifetime = Math.max(1, maxLifetime);
        this.layer = layer;
        this.zOffset = zOffset;
        this.x = this.prevX = x;
        this.y = this.prevY = y;
        this.speed = maxSpeed;
        this.transform.setSize(new Vector2f(texture.width(), texture.height()));
    }

    public void setColors(OctoColor... colors) {
        if (colors != null && colors.length > 0)
            this.colors = colors;
    }

    public void setDirection(float x, float y) {
        this.directionX = x;
        this.directionY = y;
    }

    public void setSpeed(float speed) {
        this.speed = Math.min(speed, maxSpeed);
    }

    public void setGravity(float gravity) {
        this.gravity = gravity;
    }

    public void setGravityDirection(float x, float y) {
        this.gravityX = x;
        this.gravityY = y;
    }

    public void setFriction(float friction) {
        this.friction = friction;
    }

    public void setRollVelocity(float velocity) {
        this.rollVelocity = velocity;
    }

    public void setAngularVelocity(float velocity) {
        this.rollVelocity = velocity;
    }

    public void enableBlend(boolean blend) {
        this.blend = blend;
    }

    public void setBlendFunc(int src, int dst) {
        this.blendSrc = src;
        this.blendDst = dst;
    }

    public void setScreen(Object screen) {
        this.screen = screen instanceof GuiScreen guiScreen ? guiScreen : null;
    }

    public int getLifetime() {
        return lifetime;
    }

    public int getMaxLifetime() {
        return maxLifetime;
    }

    public void instantiate() {
        if (screen == null)
            screen = Minecraft.getMinecraft().currentScreen;

        ACTIVE.add(this);
    }

    public void remove() {
        lifetime = maxLifetime;
    }

    public boolean isAlive() {
        return lifetime < maxLifetime && (screen == null || Minecraft.getMinecraft().currentScreen == screen);
    }

    protected void tick() {
        prevX = x;
        prevY = y;
        prevRoll = roll;

        if (!started) {
            started = true;

            float length = (float) Math.sqrt(directionX * directionX + directionY * directionY);

            if (length > 0F) {
                velocityX = directionX / length * speed;
                velocityY = directionY / length * speed;
            }
        }

        velocityX += gravityX * gravity;
        velocityY += gravityY * gravity;
        velocityX *= friction;
        velocityY *= friction;

        x += velocityX;
        y += velocityY;
        roll += rollVelocity;

        lifetime++;
    }

    protected void render(GuiGraphics guiGraphics, float partialTick) {
        float px = prevX + (x - prevX) * partialTick;
        float py = prevY + (y - prevY) * partialTick;
        float angle = prevRoll + (roll - prevRoll) * partialTick;
        var color = OctoColor.gradient(colors, (lifetime + partialTick) / maxLifetime);
        var size = transform.getSize();
        float w = size.x * transform.getScale();
        float h = size.y * transform.getScale();

        var pose = guiGraphics.pose();

        pose.pushPose();
        pose.translate(px, py, zOffset);
        pose.mulPose(new org.joml.Quaternionf().rotationZ((float) Math.toRadians(angle)));

        GL11.glPushMatrix();
        pose.applyToGL();

        Minecraft.getMinecraft().getTextureManager().bindTexture(texture.texture());

        if (blend) {
            GL11.glEnable(GL11.GL_BLEND);
            GL11.glBlendFunc(blendSrc, blendDst);
        }

        GL11.glColor4f(color.r(), color.g(), color.b(), color.a());

        float u1 = (float) texture.u() / texture.textureWidth();
        float v1 = (float) texture.v() / texture.textureHeight();
        float u2 = (float) (texture.u() + texture.width()) / texture.textureWidth();
        float v2 = (float) (texture.v() + texture.height()) / texture.textureHeight();

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(-w / 2F, h / 2F, 0, u1, v2);
        tessellator.addVertexWithUV(w / 2F, h / 2F, 0, u2, v2);
        tessellator.addVertexWithUV(w / 2F, -h / 2F, 0, u2, v1);
        tessellator.addVertexWithUV(-w / 2F, -h / 2F, 0, u1, v1);
        tessellator.draw();

        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glPopMatrix();

        pose.popPose();
    }

    /**
     * Ticks every live particle (client tick).
     */
    public static void tickAll() {
        ACTIVE.removeIf(particle -> {
            if (!particle.isAlive())
                return true;

            particle.tick();

            return false;
        });
    }

    /**
     * Draws the particles of {@code screen} (called after the screen rendered its widgets).
     */
    public static void renderFor(Object screen, GuiGraphics guiGraphics, float partialTick) {
        for (var particle : new ArrayList<>(ACTIVE))
            if (particle.screen == screen && particle.isAlive())
                particle.render(guiGraphics, partialTick);
    }

    public enum Layer {
        SCREEN,
        HUD
    }

    public record Texture2D(ResourceLocation texture, int u, int v, int width, int height, int textureWidth, int textureHeight) {
    }

    public static final class Transform {
        private Vector2f size = new Vector2f(1F, 1F);
        private float scale = 1F;

        public Vector2f getSize() {
            return size;
        }

        public void setSize(Vector2f size) {
            this.size = size;
        }

        public float getScale() {
            return scale;
        }

        public void setScale(float scale) {
            this.scale = scale;
        }
    }
}
