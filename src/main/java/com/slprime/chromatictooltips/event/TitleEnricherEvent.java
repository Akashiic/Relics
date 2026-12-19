package com.slprime.chromatictooltips.event;

/** Stub of ChromaticTooltips' TitleEnricherEvent: posted while a tooltip's title is built. */
public class TitleEnricherEvent extends TooltipEvent {
    public String displayName;

    public TitleEnricherEvent(com.slprime.chromatictooltips.api.TooltipTarget target, String displayName) {
        super(target);

        this.displayName = displayName;
    }
}
