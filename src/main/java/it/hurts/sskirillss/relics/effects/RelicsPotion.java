package it.hurts.sskirillss.relics.effects;

import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.Relics;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.Tessellator;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * Base class of Relics effects (upstream {@code MobEffect}s). Icons are the upstream 18x18
 * {@code textures/mob_effect/<name>.png} files, drawn through the Forge inventory hook.
 */
public class RelicsPotion extends Potion {
    private final ResourceLocation icon;

    public RelicsPotion(int id, String name, boolean harmful, int color) {
        super(id, harmful, color);

        this.setPotionName("effect." + Relics.MODID + "." + name);
        this.icon = new ResourceLocation(Relics.MODID, "textures/mob_effect/" + name + ".png");
    }

    @Override
    public boolean hasStatusIcon() {
        return false;
    }

    @Override
    @SideOnly(Side.CLIENT)
    public void renderInventoryEffect(int x, int y, PotionEffect effect, Minecraft mc) {
        mc.getTextureManager().bindTexture(icon);

        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_BLEND);

        var tessellator = Tessellator.instance;
        int left = x + 6;
        int top = y + 7;

        tessellator.startDrawingQuads();
        tessellator.addVertexWithUV(left, top + 18, 0, 0, 1);
        tessellator.addVertexWithUV(left + 18, top + 18, 0, 1, 1);
        tessellator.addVertexWithUV(left + 18, top, 0, 1, 0);
        tessellator.addVertexWithUV(left, top, 0, 0, 0);
        tessellator.draw();
    }
}
