package com.slprime.chromatictooltips.event;

/** Stub of ChromaticTooltips' TooltipEvent. */
public class TooltipEvent extends cpw.mods.fml.common.eventhandler.Event {
    public final com.slprime.chromatictooltips.api.TooltipTarget target;

    protected TooltipEvent(com.slprime.chromatictooltips.api.TooltipTarget target) {
        this.target = target;
    }
}
