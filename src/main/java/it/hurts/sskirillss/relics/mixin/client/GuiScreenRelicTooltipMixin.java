package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.tooltip.RelicTooltips;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.FontRenderer;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraft.util.EnumChatFormatting;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;

/**
 * Draws a relic's tooltip in its style in place of the vanilla one, unless ChromaticTooltips draws the tooltips
 * (then {@code ChromaticTooltipsCompat} styles it). Lower priority than ChromaticTooltips' own hook, so it runs
 * after it when both are present.
 */
@Mixin(value = GuiScreen.class, priority = 1100)
public abstract class GuiScreenRelicTooltipMixin {
    @Shadow
    public int width;

    @Shadow
    public int height;

    @Shadow
    protected FontRenderer fontRendererObj;

    @Inject(method = "renderToolTip", at = @At("HEAD"), cancellable = true, require = 0)
    private void relics$renderRelicTooltip(ItemStack stack, int mouseX, int mouseY, CallbackInfo ci) {
        if (it.hurts.sskirillss.relics.client.astral.AstralStorageOverlay.hidesTooltip(stack)) {
            ci.cancel();

            return;
        }

        if (stack == null || !(stack.getItem() instanceof IRelicItem) || cpw.mods.fml.common.Loader.isModLoaded("chromatictooltips"))
            return;

        var mc = Minecraft.getMinecraft();
        @SuppressWarnings("unchecked")
        List<String> raw = stack.getTooltip(mc.thePlayer, mc.gameSettings.advancedItemTooltips);
        var lines = new ArrayList<String>();

        for (var i = 0; i < raw.size(); i++)
            lines.add(i == 0 ? stack.getRarity().rarityColor + raw.get(i) : EnumChatFormatting.GRAY + raw.get(i));

        var font = stack.getItem().getFontRenderer(stack);

        RelicTooltips.drawTooltip(stack, lines, mouseX, mouseY, width, height, font == null ? fontRendererObj : font);

        ci.cancel();
    }
}
