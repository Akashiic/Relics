package it.hurts.sskirillss.relics.api.tooltip;

import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;

import javax.annotation.Nullable;
import java.util.List;

/**
 * Upstream's tooltip images ({@code Item#getTooltipImage}), which 1.7.10 does not have. An item lists the image's lines
 * through {@link Provider}; they go right under the name, where NeoForge puts the image. A drawn part is a marker line
 * ({@link #MARKER}, all formatting codes, so it reads as an empty line anywhere else): ChromaticTooltips turns it into
 * a component of the image's size (client {@code ChromaticTooltipsCompat}), and the tooltip Relics draws without it reserves
 * the space (client {@code RelicTooltips#drawTooltip}).
 */
public final class TooltipImages {
    /** Unknown formatting codes: nothing is drawn and the width is 0. */
    public static final String MARKER = "§z§y§z";

    private TooltipImages() {
    }

    /**
     * An item with a tooltip image. Implementations are client-only ({@code @SideOnly(Side.CLIENT)}); the defaults
     * stand in on the server.
     */
    public interface Provider {
        /**
         * The image's lines: {@link #MARKER} where the drawn part goes, text lines around it. Empty for none.
         */
        default List<String> getTooltipImageLines(ItemStack stack, @Nullable EntityPlayer player) {
            return List.of();
        }

        /** The drawn part, or null for an image that is only text. */
        @Nullable
        default Image getTooltipImage(ItemStack stack) {
            return null;
        }
    }

    /** The drawn part of a tooltip image, in GUI pixels from its top left corner. */
    public interface Image {
        int width();

        int height();

        void draw(int x, int y);
    }

    public static boolean isMarker(String line) {
        return MARKER.equals(line);
    }

    @Nullable
    public static Image getImage(@Nullable ItemStack stack) {
        return stack != null && stack.getItem() instanceof Provider provider ? provider.getTooltipImage(stack) : null;
    }

    public static class Events {
        /** Last, so the lines sit right under the name whatever else was added. */
        @SubscribeEvent(priority = EventPriority.LOWEST)
        public void onItemTooltip(ItemTooltipEvent event) {
            if (event.itemStack == null || !(event.itemStack.getItem() instanceof Provider provider) || event.toolTip.isEmpty())
                return;

            var lines = provider.getTooltipImageLines(event.itemStack, event.entityPlayer);

            if (!lines.isEmpty())
                event.toolTip.addAll(1, lines);
        }
    }
}
