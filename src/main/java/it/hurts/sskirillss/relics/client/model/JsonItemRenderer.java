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
 * <p>1.7.10 places a held item as its flat {@code item/generated} icon; the model's own display transform replaces
 * that: the generated display is undone and the model's applied, both about the icon's center.
 */
public class JsonItemRenderer implements IItemRenderer {
    /** Vanilla {@code item/generated} display transforms, which 1.7.10's held-item placement corresponds to. */
    private static final JsonItemModel.Transform GENERATED_THIRD_PERSON = new JsonItemModel.Transform(new float[]{0F, 3F, 1F}, new float[]{0F, 0F, 0F}, new float[]{0.55F, 0.55F, 0.55F});
    private static final JsonItemModel.Transform GENERATED_FIRST_PERSON = new JsonItemModel.Transform(new float[]{1.13F, 3.2F, 1.13F}, new float[]{0F, -90F, 25F}, new float[]{0.68F, 0.68F, 0.68F});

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

        // The center of the flat icon 1.7.10 would draw (0..1 square, 1/16 thick behind z = 0).
        GL11.glTranslatef(0.5F, 0.5F, -0.03125F);

        (firstPerson ? GENERATED_FIRST_PERSON : GENERATED_THIRD_PERSON).applyInverse();

        if (display != null)
            display.apply();

        GL11.glTranslatef(-0.5F, -0.5F, -0.5F);

        json.render();

        GL11.glEnable(GL11.GL_CULL_FACE);
        GL11.glDisable(GL12.GL_RESCALE_NORMAL);
        GL11.glPopMatrix();
    }
}
