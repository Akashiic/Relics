package it.hurts.sskirillss.relics.client.screen.description.base;

import it.hurts.sskirillss.relics.client.screen.base.IAutoScaledScreen;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.client.compat.Screen;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;

@SideOnly(Side.CLIENT)
public class SimpleDescriptionScreen extends Screen implements IAutoScaledScreen {
    public final net.minecraft.client.gui.GuiScreen screen;

    @Getter
    public final int container;
    @Getter
    public final int slot;
    @Getter
    public ItemStack stack;

    protected SimpleDescriptionScreen(EntityPlayer player, int container, int slot, net.minecraft.client.gui.GuiScreen screen) {
        super(Component.empty());

        this.container = container;
        this.slot = slot;
        this.screen = screen;

        this.stack = DescriptionUtils.gatherRelicStack(player, slot);
    }

    @Override
    public void tick() {
        super.tick();

        var player = Minecraft.getMinecraft().thePlayer;

        if (player != null) {
            this.stack = DescriptionUtils.gatherRelicStack(player, this.slot);

            if (this.screen instanceof DescriptionScreen subScreen)
                subScreen.stack = DescriptionUtils.gatherRelicStack(player, this.slot);

            if (this.stack == null) {
                var root = this.screen;

                while (root instanceof SimpleDescriptionScreen description)
                    root = description.screen;

                Minecraft.getMinecraft().displayGuiScreen(root);
            }
        }
    }

    @Override
    public int getAutoScale() {
        return 0;
    }
}
