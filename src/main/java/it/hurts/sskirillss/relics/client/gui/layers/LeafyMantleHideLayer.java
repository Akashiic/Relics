package it.hurts.sskirillss.relics.client.gui.layers;

import it.hurts.sskirillss.relics.utils.mc.BlockPos;
import it.hurts.sskirillss.relics.client.compat.Window;
import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.octolib.client.animation.easing.EaseType;
import it.hurts.sskirillss.relics.octolib.client.animation.easing.TransitionType;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.init.RelicsItems;
import it.hurts.sskirillss.relics.items.relics.back.LeafyMantleItem;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import it.hurts.sskirillss.relics.utils.RelicStacks;
import it.hurts.sskirillss.relics.utils.TickMemo;
import net.minecraft.entity.player.EntityPlayer;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import it.hurts.sskirillss.relics.utils.data.SpriteMirror;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraft.util.MathHelper;
import net.minecraft.util.ResourceLocation;

import java.awt.*;

/**
 * Leaves over the screen edges while the Leafy Mantle hides its wearer (a GUI layer below all others upstream).
 */
public class LeafyMantleHideLayer {
    private static final ResourceLocation TEXTURE = new ResourceLocation(Relics.MODID, "textures/hud/leafy_mantle_hide.png");
    private static final ResourceLocation VIGNETTE = new ResourceLocation("textures/misc/vignette.png");

    // The worn mantle, looked up once per tick rather than every frame.
    private final TickMemo<EntityPlayer, RelicStacks.Entry> mantle = new TickMemo<>(player ->
            RelicStacks.lookup(player, RelicsItems.LEAFY_MANTLE.get(), "camouflage").located().withRank("disappearance").getController());

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        if (event.type != RenderGameOverlayEvent.ElementType.ALL)
            return;

        render(new GuiGraphics(Minecraft.getMinecraft()), event.partialTicks);
    }

    public void render(GuiGraphics guiGraphics, float partialTick) {
        var MC = Minecraft.getMinecraft();
        var player = MC.thePlayer;

        if (player == null)
            return;

        var mantle = this.mantle.get(player);

        if (mantle == null)
            return;

        var stack = mantle.stack();
        var relic = (LeafyMantleItem) mantle.relic();
        var progress = relic.getCurrentProgress(stack);

        if (progress <= 0)
            return;

        var maxProgress = relic.getMaxProgress();

        var progressRatio = (float) TransitionType.QUAD.apply(EaseType.EASE_IN_OUT, Math.min(1F, (progress + (partialTick * (relic.isHiding(stack) ? 1 : -1))) / maxProgress));

        var poseStack = guiGraphics.pose();

        poseStack.pushPose();

        var window = Window.get();
        var width = window.getGuiScaledWidth();
        var height = window.getGuiScaledHeight();

        var texWidth = 89;
        var texHeight = 62;

        var alpha = progressRatio * 0.75F;

        var offsetX = texWidth * (1 - progressRatio);
        var offsetY = texHeight * (1 - progressRatio);

        var color = new Color(grassColor(player)).brighter();

        RenderSystem.enableBlend();

        GUIRenderer.begin(VIGNETTE, poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .patternSize(width, height)
                .texSize(width, height)
                .color(color)
                .alpha(alpha * 0.25F)
                .end();

        GUIRenderer.begin(TEXTURE, poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .pos(-offsetX, -offsetY)
                .color(color)
                .alpha(alpha)
                .scale(2)
                .end();

        GUIRenderer.begin(TEXTURE, poseStack)
                .pos(width + offsetX, -offsetY)
                .mirror(SpriteMirror.HORIZONTAL)
                .anchor(SpriteAnchor.TOP_RIGHT)
                .color(color)
                .alpha(alpha)
                .scale(2)
                .end();

        GUIRenderer.begin(TEXTURE, poseStack)
                .pos(-offsetX, height + offsetY)
                .anchor(SpriteAnchor.BOTTOM_LEFT)
                .mirror(SpriteMirror.VERTICAL)
                .color(color)
                .alpha(alpha)
                .scale(2)
                .end();

        GUIRenderer.begin(TEXTURE, poseStack)
                .pos(width + offsetX, height + offsetY)
                .mirror(SpriteMirror.HORIZONTAL, SpriteMirror.VERTICAL)
                .anchor(SpriteAnchor.BOTTOM_RIGHT)
                .color(color)
                .alpha(alpha)
                .scale(2)
                .end();

        RenderSystem.disableBlend();

        poseStack.popPose();
    }

    private static int grassColor(net.minecraft.entity.player.EntityPlayer player) {
        int x = MathHelper.floor_double(player.posX), y = MathHelper.floor_double(player.boundingBox.minY), z = MathHelper.floor_double(player.posZ);

        return player.worldObj.getBiomeGenForCoords(x, z).getBiomeGrassColor(x, y, z);
    }
}
