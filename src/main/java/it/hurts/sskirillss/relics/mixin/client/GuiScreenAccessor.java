package it.hurts.sskirillss.relics.mixin.client;

import net.minecraft.client.gui.GuiScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(GuiScreen.class)
public interface GuiScreenAccessor {
    @Accessor("eventButton")
    void relics$setEventButton(int button);

    @Invoker("mouseMovedOrUp")
    void relics$mouseMovedOrUp(int mouseX, int mouseY, int button);
}
