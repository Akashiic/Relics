package it.hurts.sskirillss.relics.client.model;

import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.IItemRenderer;
import org.lwjgl.opengl.GL11;
import org.lwjgl.opengl.GL12;

import java.util.function.Function;

/**
 * Draws an item's 3D JSON model in the hand, first and third person, while the inventory, the ground and item frames
 * keep the flat icon (upstream's {@code neoforge:separate_transforms} models: the 3D model as {@code base}, the 2D one
 * for {@code gui}, {@code ground} and {@code fixed}).
 *
 * <p>The model lands exactly where modern Minecraft puts it: what 1.7.10 applied for a flat held item after the hand
 * (read from {@code RenderPlayer#renderEquippedItems}, {@code ItemRenderer#renderItemInFirstPerson} and
 * {@code ForgeHooksClient#renderEquippedItem}) is undone, then what modern applies after the same hand
 * ({@code ItemInHandLayer}, {@code ItemInHandRenderer}) and the model's display transform are applied.
 */
public class JsonItemRenderer implements IItemRenderer {
    private final Function<ItemStack, ResourceLocation> model;

    public JsonItemRenderer(Function<ItemStack, ResourceLocation> model) {
        this.model = model;
    }

    @Override
    public boolean handleRenderType(ItemStack item, ItemRenderType type) {
        return type == ItemRenderType.EQUIPPED || type == ItemRenderType.EQUIPPED_FIRST_PERSON;
    }

    @Override
    public boolean shouldUseRenderHelper(ItemRenderType type, ItemStack item, ItemRendererHelper helper) {
        return false;
    }

    @Override
    public void renderItem(ItemRenderType type, ItemStack stack, Object... data) {
        var location = model.apply(stack);

        if (location == null)
            return;

        var json = JsonItemModel.get(location);
        var firstPerson = type == ItemRenderType.EQUIPPED_FIRST_PERSON;
        var display = json.getDisplay(firstPerson ? "firstperson_righthand" : "thirdperson_righthand");

        GL11.glPushMatrix();
        GL11.glEnable(GL12.GL_RESCALE_NORMAL);
        GL11.glDisable(GL11.GL_CULL_FACE);

        undoFlatItem();

        if (firstPerson) {
            // 1.7.10: arm offset, rotate 45 Y, swing, scale 0.4, (block pose), flat item. Modern: arm offset, rotate
            // 45 Y, swing, rotate -45 Y, display. The block pose stays, on the model.
            GL11.glScalef(2.5F, 2.5F, 2.5F);
            GL11.glRotatef(-45F, 0F, 1F, 0F);
        } else {
            // 1.7.10, after the arm: translate (-1, 7, 1)/16, then a plain item's placement. Modern, after the arm:
            // rotate -90 X, 180 Y, translate (1, 2, -10)/16.
            GL11.glRotatef(-20F, 0F, 0F, 1F);
            GL11.glRotatef(90F, 1F, 0F, 0F);
            GL11.glRotatef(-60F, 0F, 0F, 1F);
            GL11.glScalef(1F / 0.375F, 1F / 0.375F, 1F / 0.375F);
            GL11.glTranslatef(-0.25F, -0.1875F, 0.1875F);
            GL11.glTranslatef(0.0625F, -0.4375F, -0.0625F);

            GL11.glRotatef(-90F, 1F, 0F, 0F);
            GL11.glRotatef(180F, 0F, 1F, 0F);
            GL11.glTranslatef(0.0625F, 0.125F, -0.625F);
        }

        if (display != null)
            display.apply();

        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        json.render();

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }

    /**
     * The inverse of what {@code ForgeHooksClient#renderEquippedItem} applies before a custom renderer: translate
     * (0, -0.3, 0), scale 1.5, rotate 50 Y and 335 Z, translate (-0.9375, -0.0625, 0).
     */
    private static void undoFlatItem() {
        GL11.glTranslatef(0.9375F, 0.0625F, 0F);
        GL11.glRotatef(-335F, 0F, 0F, 1F);
        GL11.glRotatef(-50F, 0F, 1F, 0F);
        GL11.glScalef(1F / 1.5F, 1F / 1.5F, 1F / 1.5F);
        GL11.glTranslatef(0F, 0.3F, 0F);
    }
}
