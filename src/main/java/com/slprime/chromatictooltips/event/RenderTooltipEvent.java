package com.slprime.chromatictooltips.event;

/**
 * Stub of ChromaticTooltips' RenderTooltipEvent: posted after a tooltip is drawn, with its box. The fields are set in
 * the constructor so the compiler reads them instead of inlining constants.
 */
public class RenderTooltipEvent extends cpw.mods.fml.common.eventhandler.Event {
    public final com.slprime.chromatictooltips.api.TooltipContext context;
    public final int x;
    public final int y;
    public final int width;
    public final int height;

    public RenderTooltipEvent(com.slprime.chromatictooltips.api.TooltipContext context, java.awt.Rectangle box) {
        this.context = context;
        this.x = box.x;
        this.y = box.y;
        this.width = box.width;
        this.height = box.height;
    }
}
