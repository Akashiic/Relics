package it.hurts.sskirillss.relics.client.screen.utils.misc;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.shader.GlslProgram;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.OpenGlHelper;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.client.renderer.entity.RenderItem;
import net.minecraft.client.shader.Framebuffer;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

/**
 * The relic shattering on the relic page (upstream's FracturedRelicRenderer): the item is drawn once into a small
 * off-screen target and the relic_fracture shader cuts that picture into shards. 1.7.10 draws items as flat icons, so
 * the item is captured with RenderItem into a {@link Framebuffer} at twice its icon size. Without framebuffers or GLSL
 * 130 the shader is missing and {@link #render} answers false, so the item is drawn whole.
 */
class FracturedRelicRenderer {
    static final int CRACK_COUNT = 5;

    private static final RenderItem ITEM_RENDERER = new RenderItem();

    private static GlslProgram shader;
    private static boolean shaderLoaded;

    private final float[] cracks = new float[CRACK_COUNT * 2];
    private Framebuffer target;
    private boolean frozen;

    private static GlslProgram shader() {
        if (!shaderLoaded) {
            shaderLoaded = true;

            if (OpenGlHelper.isFramebufferEnabled())
                shader = GlslProgram.load(new ResourceLocation(Relics.MODID, "shaders/legacy/relic_fracture.vsh"), new ResourceLocation(Relics.MODID, "shaders/legacy/relic_fracture.fsh"));
        }

        return shader;
    }

    public boolean render(GuiGraphics graphics, ItemStack stack, float stress, float impact, float burst) {
        var program = shader();

        if (program == null || stack == null)
            return false;

        graphics.flush();

        if (!frozen) {
            captureItem(stack);

            frozen = burst > 0F;
        }

        GL11.glPushMatrix();
        graphics.pose().applyToGL();

        GL11.glEnable(GL11.GL_BLEND);
        OpenGlHelper.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA, GL11.GL_ONE, GL11.GL_ZERO);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_TEXTURE_2D);
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glBindTexture(GL11.GL_TEXTURE_2D, target.framebufferTexture);

        program.use();
        program.set("Sampler0", 0);
        program.set("Stress", stress);
        program.set("Impact", impact);
        program.set("Burst", burst);
        program.set("Cracks", cracks);

        var tessellator = Tessellator.instance;

        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(-32D, -32D, 0D, 0D, 0D);
        tessellator.addVertexWithUV(-32D, 32D, 0D, 0D, 1D);
        tessellator.addVertexWithUV(32D, 32D, 0D, 1D, 1D);
        tessellator.addVertexWithUV(32D, -32D, 0D, 1D, 0D);
        tessellator.draw();

        GlslProgram.release();

        GL11.glEnable(GL11.GL_ALPHA_TEST);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glDisable(GL11.GL_BLEND);
        GL11.glPopMatrix();

        return true;
    }

    private void captureItem(ItemStack stack) {
        var minecraft = Minecraft.getMinecraft();
        var icon = stack.getIconIndex();
        var width = Math.max(16, icon == null ? 16 : icon.getIconWidth()) * 2;
        var height = Math.max(16, icon == null ? 16 : icon.getIconHeight()) * 2;

        if (target == null) {
            target = new Framebuffer(width, height, true);
            target.setFramebufferColor(0F, 0F, 0F, 0F);

            var random = minecraft.thePlayer.getRNG();
            var rotation = random.nextFloat() * Mth.TWO_PI;

            for (var i = 0; i < CRACK_COUNT; i++) {
                var angle = rotation + (i + Mth.randomBetween(random, -0.25F, 0.25F)) * Mth.TWO_PI / CRACK_COUNT;
                var length = Mth.randomBetween(random, 0.74F, 1F);

                cracks[2 * i] = Mth.cos(angle) * length;
                cracks[2 * i + 1] = Mth.sin(angle) * length;
            }
        } else if (target.framebufferWidth != width || target.framebufferHeight != height)
            target.createBindFramebuffer(width, height);

        target.framebufferClear();
        target.bindFramebuffer(true);

        GL11.glMatrixMode(GL11.GL_PROJECTION);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();
        // GUI orientation (y down) over the item's 16x16 square: the item's top lands in the target's top rows,
        // where the shader reads it (it flips rows, as upstream's capture does).
        GL11.glOrtho(0D, 16D, 16D, 0D, -1000D, 1000D);
        GL11.glMatrixMode(GL11.GL_MODELVIEW);
        GL11.glPushMatrix();
        GL11.glLoadIdentity();

        try {
            GL11.glEnable(GL11.GL_DEPTH_TEST);
            GL11.glEnable(GL12.GL_RESCALE_NORMAL);
            RenderHelper.enableGUIStandardItemLighting();

            ITEM_RENDERER.renderItemAndEffectIntoGUI(minecraft.fontRenderer, minecraft.getTextureManager(), stack, 0, 0);
        } finally {
            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL12.GL_RESCALE_NORMAL);

            GL11.glMatrixMode(GL11.GL_PROJECTION);
            GL11.glPopMatrix();
            GL11.glMatrixMode(GL11.GL_MODELVIEW);
            GL11.glPopMatrix();

            minecraft.getFramebuffer().bindFramebuffer(true);
        }
    }

    public void close() {
        frozen = false;

        if (target != null) {
            target.deleteFramebuffer();

            Minecraft.getMinecraft().getFramebuffer().bindFramebuffer(true);

            target = null;
        }
    }
}
