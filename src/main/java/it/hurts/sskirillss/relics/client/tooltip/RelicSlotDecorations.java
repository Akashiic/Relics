package it.hurts.sskirillss.relics.client.tooltip;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.init.RelicsRelicStyles;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import it.hurts.sskirillss.relics.utils.data.GUIRenderer;
import it.hurts.sskirillss.relics.utils.data.SpriteAnchor;
import net.minecraft.client.Minecraft;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import org.lwjgl.opengl.GL11;

/**
 * What a relic shows in an inventory slot (upstream's {@code GuiGraphicsMixin#renderItemDecorations} and
 * {@code #renderItem}): a bobbing arrow when an ability can be upgraded, a drifting magnifier when one can be
 * researched or unlocked, and turning beams behind a visually flawless relic.
 */
public final class RelicSlotDecorations {
    private static final ResourceLocation UPGRADE_TEXTURE = new ResourceLocation(Relics.MODID, "textures/gui/item_state/upgrade.png");
    private static final ResourceLocation RESEARCH_TEXTURE = new ResourceLocation(Relics.MODID, "textures/gui/item_state/research.png");

    private static final Minecraft MC = Minecraft.getMinecraft();

    private RelicSlotDecorations() {
    }

    public static void renderIcons(ItemStack stack, int x, int y) {
        var player = MC.thePlayer;

        if (player == null || stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var guiGraphics = new GuiGraphics(MC);
        var poseStack = guiGraphics.pose();
        var partialTicks = RenderUtils.getPartialTick(false);
        var time = (stack.getItem().hashCode() / 1000F) + player.ticksExisted + partialTicks;
        var color = (float) (1F + Math.sin(time * 0.45F) * 0.1F);

        var renderedUpgradeIcon = false;
        var renderedResearchIcon = false;

        var relicData = relic.getRelicData(player, stack);

        GL11.glDisable(GL11.GL_LIGHTING);
        GL11.glDisable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_BLEND);
        GL11.glBlendFunc(GL11.GL_SRC_ALPHA, GL11.GL_ONE_MINUS_SRC_ALPHA);

        for (var ability : relicData.getTemplate().getAbilities().getAbilities().values()) {
            var abilityData = relicData.getAbilitiesData().getAbilityData(ability.getId());

            if (!renderedUpgradeIcon && abilityData.mayUpgrade()) {
                poseStack.pushPose();

                poseStack.translate(x + 9, y - 2, 200);
                poseStack.translate(4.5F, 4.5F, 0);
                poseStack.mulPose(Axis.ZP.rotation((float) (Math.sin(time * 0.35F) * 0.15F)));
                poseStack.translate(-4.5F, -4.5F, 0);

                GUIRenderer.begin(UPGRADE_TEXTURE, poseStack)
                        .color(Math.min(color, 1F), Math.min(color, 1F), Math.min(color, 1F), 1F)
                        .anchor(SpriteAnchor.TOP_LEFT)
                        .end();

                poseStack.popPose();

                renderedUpgradeIcon = true;
            }

            if (!renderedResearchIcon && (abilityData.mayResearch() || abilityData.mayUnlock())) {
                poseStack.pushPose();

                poseStack.translate(x + 9, y + 9, 200);
                poseStack.translate(Math.sin(time * 0.25F) * 0.75F, Math.cos(time * 0.25F) * 0.75F, 0F);

                GUIRenderer.begin(RESEARCH_TEXTURE, poseStack)
                        .color(Math.min(color, 1F), Math.min(color, 1F), Math.min(color, 1F), 1F)
                        .anchor(SpriteAnchor.TOP_LEFT)
                        .end();

                poseStack.popPose();

                renderedResearchIcon = true;
            }
        }

        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        GL11.glEnable(GL11.GL_LIGHTING);
    }

    public static void renderFlawlessBeams(ItemStack stack, int x, int y, float zLevel) {
        var player = MC.thePlayer;

        if (player == null || stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var style = RelicsRelicStyles.getStyle(stack.getItem()).orElse(null);

        if (style == null || !relic.getRelicData(player, stack).isVisuallyFlawless())
            return;

        var startColor = style.getFlawlessStartColor(player, stack);
        var endColor = style.getFlawlessEndColor(player, stack);

        if (startColor == null || endColor == null)
            return;

        var guiGraphics = new GuiGraphics(MC);
        var poseStack = guiGraphics.pose();
        var partialTicks = RenderUtils.getPartialTick(false);
        var time = player.ticksExisted + partialTicks;

        poseStack.pushPose();
        // Just behind the icon, which RenderItem draws at its zLevel + 50 (upstream draws them on the item's plane).
        poseStack.translate(x + 8F, y + 8F, zLevel + 49F);
        poseStack.scale(16F, 16F, 16F);

        var beams = 8;

        for (var i = 0; i < beams; i++) {
            var angle = (float) (i * 2F * Math.PI / beams);

            poseStack.pushPose();

            poseStack.mulPose(Axis.ZP.rotation(angle));
            poseStack.mulPose(Axis.ZP.rotation(time * 0.025F));

            var length = 0.85F + ((i % 2 == 0 ? Math.sin(time * 0.25F) : Math.cos(time * 0.25F)) * 0.1F);

            RenderUtils.renderFlatBeam(guiGraphics, partialTicks, (float) length, 0.45F, startColor.getARGB(), endColor.getARGB());

            poseStack.popPose();
        }

        poseStack.popPose();
    }
}
