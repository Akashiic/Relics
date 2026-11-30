package it.hurts.sskirillss.relics.client.astral;

import it.hurts.sskirillss.relics.client.compat.Font;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;

/**
 * The aimed entry's tooltip, drawn next to it on the HUD.
 */
public class AstralTooltip {
    private static final Minecraft MC = Minecraft.getMinecraft();

    public static String format(int amount) {
        if (amount >= 1_000_000_000)
            return String.format("%.1fB", amount / 1.0E9D);

        if (amount >= 1_000_000)
            return String.format("%.1fM", amount / 1.0E6D);

        if (amount >= 10_000)
            return String.format("%.0fK", amount / 1.0E3D);

        if (amount >= 1_000)
            return String.format("%.1fK", amount / 1.0E3D);

        return String.valueOf(amount);
    }

    @SuppressWarnings("unchecked")
    public static void render(GuiGraphics graphics) {
        var strength = AstralSpace.getLabelStrength();
        var stack = AstralSpace.getLabelStack();

        if (!AstralSpace.isActive() || MC.thePlayer == null || MC.currentScreen != null || MC.gameSettings.hideGUI || stack == null || strength <= 0.02F)
            return;

        var lines = new ArrayList<Component>();

        for (var line : (java.util.List<String>) stack.getTooltip(MC.thePlayer, MC.gameSettings.advancedItemTooltips))
            lines.add(Component.literal(line));

        var ease = strength * strength * (3F - 2F * strength);
        var scale = 0.5F + 0.25F * ease;
        var x = AstralSpace.getLabelX();
        var y = AstralSpace.getLabelY();
        var width = lines.stream().mapToInt(line -> Font.get().width(line)).max().orElse(0);
        var gap = AstralSpace.getLabelRadius() / scale + 6F;
        var right = x + (gap + 12 + width) * scale < graphics.guiWidth() - 4;
        var pose = graphics.pose();

        pose.pushPose();
        pose.translate(x + (right ? gap : -(gap + 24 + width)) * scale, y, 0F);
        pose.scale(scale, scale, 1F);

        graphics.renderComponentTooltip(Font.get(), lines, 0, 0);

        pose.popPose();
    }
}
