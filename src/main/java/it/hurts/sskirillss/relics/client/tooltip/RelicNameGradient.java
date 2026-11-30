package it.hurts.sskirillss.relics.client.tooltip;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

/**
 * A relic's name in its gradient (upstream's {@code ItemMixin#getName}), on the first line of its tooltip, where every
 * tooltip renderer reads it (ChromaticTooltips, NEI, vanilla). Needs the pack's RGB text
 * ({@link RelicTooltips#hasRgbText}); without it the vanilla path draws the gradient itself.
 */
@EventBusSubscriber(side = Side.CLIENT)
public final class RelicNameGradient {
    private RelicNameGradient() {
    }

    @SubscribeEvent(priority = EventPriority.LOW)
    public static void onTooltip(ItemTooltipEvent event) {
        if (event.itemStack == null || !(event.itemStack.getItem() instanceof IRelicItem) || event.toolTip.isEmpty() || !RelicTooltips.hasRgbText())
            return;

        var colors = RelicTooltips.getNameColors(event.itemStack);
        var first = event.toolTip.get(0);

        if (colors == null || first == null || first.contains("<gradient"))
            return;

        event.toolTip.set(0, RelicTooltips.gradientMarkup(first, colors));
    }
}
