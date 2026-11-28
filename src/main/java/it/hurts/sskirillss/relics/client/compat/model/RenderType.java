package it.hurts.sskirillss.relics.client.compat.model;

import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Modern render types used by entity and worn-relic models, as 1.7.10 GL state. {@link MultiBufferSource} sets the
 * state up before the quads of a type and restores it after drawing them.
 */
public final class RenderType {
    private final String name;
    private final ResourceLocation texture;
    private final boolean cull;
    private final boolean translucent;
    private final boolean additive;
    private final boolean writeDepth;
    private final int mode;

    private RenderType(String name, ResourceLocation texture, boolean cull, boolean translucent, boolean additive, boolean writeDepth) {
        this(name, texture, cull, translucent, additive, writeDepth, GL11.GL_QUADS);
    }

    private RenderType(String name, ResourceLocation texture, boolean cull, boolean translucent, boolean additive, boolean writeDepth, int mode) {
        this.name = name;
        this.texture = texture;
        this.cull = cull;
        this.translucent = translucent;
        this.additive = additive;
        this.writeDepth = writeDepth;
        this.mode = mode;
    }

    private static final RenderType DRAGON_RAYS = new RenderType("dragon_rays", null, false, true, true, false, GL11.GL_TRIANGLES);
    private static final RenderType LIGHTNING = new RenderType("lightning", null, false, true, true, false, GL11.GL_QUADS);

    /**
     * Untextured additive triangles with vertex colors (the ender dragon's death rays).
     */
    public static RenderType dragonRays() {
        return DRAGON_RAYS;
    }

    /**
     * Untextured additive quads with vertex colors.
     */
    public static RenderType lightning() {
        return LIGHTNING;
    }

    /**
     * The Tessellator draw mode of this type (quads for the entity types).
     */
    int mode() {
        return mode;
    }

    public static RenderType entityCutout(ResourceLocation texture) {
        return new RenderType("entity_cutout", texture, true, false, false, true);
    }

    public static RenderType entityCutoutNoCull(ResourceLocation texture) {
        return new RenderType("entity_cutout_no_cull", texture, false, false, false, true);
    }

    public static RenderType entitySolid(ResourceLocation texture) {
        return new RenderType("entity_solid", texture, true, false, false, true);
    }

    public static RenderType entityTranslucent(ResourceLocation texture) {
        return new RenderType("entity_translucent", texture, false, true, false, true);
    }

    public static RenderType entityTranslucentCull(ResourceLocation texture) {
        return new RenderType("entity_translucent_cull", texture, true, true, false, true);
    }

    public static RenderType itemEntityTranslucentCull(ResourceLocation texture) {
        return new RenderType("item_entity_translucent_cull", texture, true, true, false, true);
    }

    public static RenderType entityTranslucentEmissive(ResourceLocation texture) {
        return new RenderType("entity_translucent_emissive", texture, false, true, false, false);
    }

    public static RenderType eyes(ResourceLocation texture) {
        return new RenderType("eyes", texture, false, true, true, false);
    }

    public static RenderType energySwirl(ResourceLocation texture, float u, float v) {
        return new RenderType("energy_swirl", texture, false, true, true, false);
    }

    public String name() {
        return name;
    }

    void setup() {
        GL11.glPushAttrib(GL11.GL_ENABLE_BIT | GL11.GL_COLOR_BUFFER_BIT | GL11.GL_DEPTH_BUFFER_BIT);

        if (texture != null) {
            Minecraft.getMinecraft().getTextureManager().bindTexture(texture);
            GL11.glEnable(GL11.GL_TEXTURE_2D);
        } else {
            GL11.glDisable(GL11.GL_TEXTURE_2D);
            GL11.glShadeModel(GL11.GL_SMOOTH);
        }

        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glAlphaFunc(GL11.GL_GREATER, translucent ? 0.003921569F : 0.1F);

        if (cull)
            GL11.glEnable(GL11.GL_CULL_FACE);
        else
            GL11.glDisable(GL11.GL_CULL_FACE);

        if (translucent) {
            GL11.glEnable(GL11.GL_BLEND);

            if (additive)
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE);
            else
                GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);
        } else {
            GL11.glDisable(GL11.GL_BLEND);
        }

        GL11.glDepthMask(writeDepth);
    }

    void clear() {
        if (texture == null)
            GL11.glShadeModel(GL11.GL_FLAT);

        GL11.glPopAttrib();
        GL11.glAlphaFunc(GL11.GL_GREATER, 0.1F);
    }

    @Override
    public String toString() {
        return name + "[" + texture + "]";
    }
}
