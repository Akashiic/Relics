package it.hurts.sskirillss.relics.client.gui.layers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.client.compat.RenderSystem;
import it.hurts.sskirillss.relics.client.compat.Window;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import it.hurts.sskirillss.relics.utils.data.SpriteMirror;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.client.Minecraft;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;

/**
 * Dark vignette along the top and bottom of the screen while the player is stunned (upstream's {@code stun_effect}
 * GUI layer, registered below all others).
 */
public class StunEffectLayer {
    private static final ResourceLocation VIGNETTE = new ResourceLocation(Relics.MODID, "textures/hud/layer/stun_effect/vignette.png");

    @SubscribeEvent
    public void onOverlay(RenderGameOverlayEvent.Pre event) {
        // Drawn before the HUD's other elements, as upstream's registerBelowAll.
        if (event.type != RenderGameOverlayEvent.ElementType.ALL)
            return;

        render(new GuiGraphics(Minecraft.getMinecraft()), event.partialTicks);
    }

    public void render(GuiGraphics guiGraphics, float partialTicks) {
        var MC = Minecraft.getMinecraft();

        var player = MC.thePlayer;

        if (player == null || !Effects.has(player, RelicsMobEffects.STUN))
            return;

        var effect = Effects.get(player, RelicsMobEffects.STUN);

        if (effect == null)
            return;

        var poseStack = guiGraphics.pose();

        poseStack.pushPose();

        var window = Window.get();

        var width = window.getGuiScaledWidth();
        var height = 128;

        var alpha = Math.min(effect.getDuration() * 0.01F, 1F);

        RenderSystem.enableBlend();

        GUIRenderer.begin(VIGNETTE, poseStack)
                .anchor(SpriteAnchor.TOP_LEFT)
                .patternSize(width, height)
                .texSize(1, height)
                .alpha(alpha)
                .end();

        GUIRenderer.begin(VIGNETTE, poseStack)
                .pos(0, window.getGuiScaledHeight() - height)
                .anchor(SpriteAnchor.TOP_LEFT)
                .patternSize(width, height)
                .texSize(1, height)
                .mirror(SpriteMirror.VERTICAL)
                .alpha(alpha)
                .end();

        RenderSystem.disableBlend();

        poseStack.popPose();
    }
}
