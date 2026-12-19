package com.slprime.chromatictooltips.api;

/** Stub of ChromaticTooltips' ITooltipComponent (only what Relics uses). */
public interface ITooltipComponent {
    int getWidth();

    int getHeight();

    int getSpacing();

    default ITooltipComponent[] paginate(TooltipContext context, int width, int height) {
        return new ITooltipComponent[]{this};
    }

    void draw(int x, int y, int width, TooltipContext context);
}
