package it.hurts.sskirillss.relics.client.screen.base;

import it.hurts.sskirillss.relics.client.compat.GuiGraphics;

public interface IHoverableWidget {
    void onHovered(GuiGraphics guiGraphics, int mouseX, int mouseY);
}