package it.hurts.sskirillss.relics.client.renderer.sky;

import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.octolib.util.OctoColor;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.TickMemo;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.block.material.Material;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.potion.Potion;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

import static it.hurts.sskirillss.relics.client.renderer.sky.StarFieldRenderer.SKY_RADIUS;

/**
 * The Midnight Mantle's night sky: while it is worn, the sky is tinted by the moon phase, the vanilla stars give way
 * to six layers of coloured, twinkling stars ({@link StarFieldRenderer}) and the constellations of the relics'
 * researches are drawn and erased one after another ({@link ConstellationRenderer}). A visually flawless mantle
 * turns the stars golden (upstream 0.12.14).
 *
 * <p>1.7.10 adaptations: drawn at the end of {@code RenderGlobal#renderSky} ({@code RenderGlobalSkyMixin}), whose
 * modelview already holds the camera rotation, so the sky matrix starts from identity; the night comes from
 * {@code World#getSunBrightness}; the sky is hidden in water, lava and blindness.
 */
public class MidnightMantleSkyRenderer {
    private static final Minecraft MC = Minecraft.getMinecraft();

    private static final OctoColor NEW_MOON_TINT = new OctoColor(0.10F, 0.42F, 0.92F, 1F);
    private static final OctoColor FULL_MOON_TINT = new OctoColor(0.42F, 0.12F, 0.82F, 1F);
    private static final StarColors NEW_MOON_STARS = new StarColors(new OctoColor(0.30F, 0.78F, 1F, 1F), new OctoColor(0.62F, 0.90F, 1F, 1F));
    private static final StarColors FULL_MOON_STARS = new StarColors(new OctoColor(0.82F, 0.42F, 1F, 1F), new OctoColor(1F, 0.62F, 1F, 1F));

    private static final float FADE_RATE_PER_TICK = 0.21F;
    private static final float TINT_ALPHA = 0.11F;

    private static final int SKY_DOME_STACKS = 16;
    private static final int SKY_DOME_SLICES = 36;
    private static final float SKY_DOME_MIN_ELEVATION = -0.35F;

    private static final Matrix4f IDENTITY = new Matrix4f();

    private static final MidnightMantleSkyRenderer INSTANCE = new MidnightMantleSkyRenderer();

    private OctoColor currentTint = OctoColor.BLACK;
    private float currentTintAlpha;
    private float currentStarAlpha;
    private long lastFrame;

    /**
     * Called at the end of the vanilla sky.
     */
    public static void renderAfterSky(float partialTick) {
        if (MC.thePlayer == null || MC.theWorld == null)
            return;

        INSTANCE.render(partialTick, getMantle());
    }

    // The worn mantle, looked up once per tick: both sky hooks ask for it every frame.
    private static final TickMemo<EntityPlayer, RelicStacks.Entry> MANTLE = new TickMemo<>(player ->
            RelicStacks.lookup(player, RelicsItems.MIDNIGHT_MANTLE.get(), "phase").located().getController());

    private static RelicStacks.Entry getMantle() {
        return MANTLE.get(MC.thePlayer);
    }

    public static boolean shouldSuppressVanillaStars() {
        if (MC.thePlayer == null || MC.theWorld == null || !hasNormalSky())
            return false;

        return getMantle() != null || INSTANCE.currentStarAlpha > 0.003F;
    }

    private static boolean hasNormalSky() {
        return MC.theWorld != null && MC.theWorld.provider.isSurfaceWorld() && !MC.theWorld.provider.hasNoSky;
    }

    private void render(float partialTick, RelicStacks.Entry mantle) {
        var now = System.nanoTime();

        // Not worn and faded out: nothing to draw, so no GL state to push every frame.
        if (mantle == null && currentTintAlpha <= 0.003F && currentStarAlpha == 0F) {
            lastFrame = now;

            return;
        }

        var renderTime = MC.theWorld.getTotalWorldTime() + (double) partialTick;
        // Upstream fades by the real time elapsed, in ticks.
        var realtimeTicks = lastFrame == 0L ? 1F : Math.min(20F, (now - lastFrame) / 50_000_000F);

        lastFrame = now;

        var fadeSpeed = 1F - (float) Math.pow(1F - FADE_RATE_PER_TICK, realtimeTicks);

        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);
        GL11.glDepthMask(false);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glDisable(GL11.GL_FOG);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glShadeModel(GL11.GL_SMOOTH);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        var skyOcclusion = hasNormalSky() ? getSkyOcclusion() : 0F;
        var visibility = getVisibility(partialTick) * skyOcclusion;
        var equipped = mantle != null;
        var newMoon = equipped && "new_moon".equals(mantle.ability().getMode());
        var targetTint = !equipped ? currentTint : newMoon ? NEW_MOON_TINT : FULL_MOON_TINT;

        updateTint(targetTint, equipped ? visibility * TINT_ALPHA : 0F, fadeSpeed);
        updateStarAlpha(equipped ? skyOcclusion : 0F, fadeSpeed);

        if (currentTintAlpha > 0.003F)
            renderSkyDome(renderTime, currentTint, currentTintAlpha);

        if (currentStarAlpha > 0.003F && equipped && visibility > 0) {
            var matrix = StarFieldRenderer.skyMatrix(IDENTITY, MC.theWorld.getCelestialAngle(partialTick));
            var colors = mantle.relicData().isVisuallyFlawless() ? StarColors.GOLDEN : newMoon ? NEW_MOON_STARS : FULL_MOON_STARS;
            var alpha = visibility * currentStarAlpha;

            StarFieldRenderer.renderSky(matrix, renderTime, colors, alpha);
            ConstellationRenderer.render(matrix, renderTime, colors, alpha, false);
        }

        GL11.glDepthMask(true);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glPopAttrib();
    }

    private void updateTint(OctoColor target, float targetAlpha, float speed) {
        currentTint = currentTint.lerp(target, speed);
        currentTintAlpha = Mth.lerp(speed, currentTintAlpha, targetAlpha);
    }

    private void updateStarAlpha(float targetAlpha, float speed) {
        currentStarAlpha = Mth.lerp(speed, currentStarAlpha, targetAlpha);

        if (targetAlpha == 0F && currentStarAlpha < 0.003F)
            currentStarAlpha = 0F;
        else if (targetAlpha == 1F && currentStarAlpha > 0.997F)
            currentStarAlpha = 1F;
    }

    private float getVisibility(float partialTick) {
        var night = Mth.clamp((1F - MC.theWorld.getSunBrightness(partialTick)) * 1.65F, 0F, 1F);
        var weather = 1F - MC.theWorld.getRainStrength(partialTick) * 0.65F;

        return Mth.clamp((MC.theWorld.provider.hasNoSky ? 1F : night) * weather, 0F, 1F);
    }

    private float getSkyOcclusion() {
        var viewer = MC.renderViewEntity;

        if (viewer == null)
            return 1F;

        if (viewer.isInsideOfMaterial(Material.water) || viewer.isInsideOfMaterial(Material.lava))
            return 0F;

        if (viewer instanceof EntityLivingBase entity && entity.isPotionActive(Potion.blindness))
            return 0F;

        return 1F;
    }

    private void renderSkyDome(double renderTime, OctoColor tone, float alpha) {
        GL11.glDisable(GL11.GL_CULL_FACE);

        var buffer = SkyBuffer.beginColor();

        for (var stack = 0; stack < SKY_DOME_STACKS; stack++) {
            var lowerElevation = getDomeElevation(stack);
            var upperElevation = getDomeElevation(stack + 1);

            for (var slice = 0; slice < SKY_DOME_SLICES; slice++) {
                var leftAzimuth = slice * Mth.TWO_PI / SKY_DOME_SLICES;
                var rightAzimuth = (slice + 1) * Mth.TWO_PI / SKY_DOME_SLICES;

                addDomeVertex(buffer, lowerElevation, leftAzimuth, renderTime, tone, alpha);
                addDomeVertex(buffer, lowerElevation, rightAzimuth, renderTime, tone, alpha);
                addDomeVertex(buffer, upperElevation, rightAzimuth, renderTime, tone, alpha);
                addDomeVertex(buffer, upperElevation, leftAzimuth, renderTime, tone, alpha);
            }
        }

        buffer.end();

        GL11.glEnable(GL11.GL_CULL_FACE);
    }

    private float getDomeElevation(int stack) {
        return Mth.lerp(stack / (float) SKY_DOME_STACKS, SKY_DOME_MIN_ELEVATION, Mth.HALF_PI);
    }

    private void addDomeVertex(SkyBuffer buffer, float elevation, float azimuth, double renderTime, OctoColor tone, float alpha) {
        var height = Mth.sin(elevation);
        var horizontal = Mth.cos(elevation);
        var glow = (float) Math.exp(-Math.max(height, 0F) * 3.2F);
        var drift = 0.85F + 0.15F * (float) Math.sin(renderTime * 0.01F + azimuth * 3F);
        var vertexAlpha = Mth.clamp(alpha * (0.55F + 2.1F * glow) * drift, 0F, 0.6F);

        buffer.addVertex(IDENTITY, horizontal * Mth.cos(azimuth) * SKY_RADIUS, height * SKY_RADIUS, horizontal * Mth.sin(azimuth) * SKY_RADIUS)
                .setColor(
                        Mth.lerp(glow, tone.r() * 0.6F, tone.r() + (1F - tone.r()) * 0.3F),
                        Mth.lerp(glow, tone.g() * 0.6F, tone.g() + (1F - tone.g()) * 0.3F),
                        Mth.lerp(glow, tone.b() * 0.6F, tone.b() + (1F - tone.b()) * 0.3F),
                        vertexAlpha);
    }
}
