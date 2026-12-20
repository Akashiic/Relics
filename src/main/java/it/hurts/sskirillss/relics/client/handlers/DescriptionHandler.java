package it.hurts.sskirillss.relics.client.handlers;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.client.screen.description.relic.RelicDescriptionScreen;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.utils.RenderUtils;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.inventory.Slot;
import net.minecraft.util.EnumChatFormatting;
import net.minecraftforge.event.entity.player.ItemTooltipEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

/**
 * Holding the research key over a relic in an inventory opens its description (upstream's DescriptionHandler): the
 * hold fills a bar drawn under the relic's tooltip.
 */
@EventBusSubscriber(side = Side.CLIENT)
public class DescriptionHandler {
    private static final int REQUIRED_TIME = 20;

    private static int ticksCountOld;
    private static int ticksCount;

    private static Slot slot;

    private static int slotId = -1;

    private static final int WIDTH = 200;

    @SubscribeEvent
    public static void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END)
            return;

        var mc = Minecraft.getMinecraft();
        var player = mc.thePlayer;

        if (player == null)
            return;

        ticksCountOld = ticksCount;

        var key = RelicsHotkeys.RESEARCH_RELIC.getKeyCode();

        // Mouse buttons are bound as negative codes in 1.7.10.
        if (key == 0)
            return;

        var isResearching = key > 0 ? Keyboard.isKeyDown(key) : Mouse.isButtonDown(key + 100);

        if (ticksCount > 0 && !isResearching)
            ticksCount--;

        if (!(mc.currentScreen instanceof GuiContainer screen))
            return;

        var hoveredSlot = slotUnderMouse(mc, screen);
        var menu = DescriptionUtils.getContainerMenu(player);

        // The slot's place in the container: an inventory index repeats across inventories (hotbar 0, Baubles 0).
        var oldId = slotId;
        var id = -1;

        if (hoveredSlot != null) {
            if (screen.inventorySlots == menu) {
                // The slot's place in the list, not its slotNumber: mods that add slots (Backhand) can leave them apart.
                var index = menu.inventorySlots.indexOf(hoveredSlot);

                if (index >= 0) {
                    slot = hoveredSlot;
                    id = index;
                }
            } else {
                // The creative screen shows wrappers of the player's slots: the same inventory and index.
                for (int i = 0; i < menu.inventorySlots.size(); i++) {
                    var entry = (Slot) menu.inventorySlots.get(i);

                    if (entry.inventory == hoveredSlot.inventory && entry.getSlotIndex() == hoveredSlot.getSlotIndex()) {
                        slot = entry;
                        id = i;

                        break;
                    }
                }
            }
        }

        if (slot == null || id == -1) {
            ticksCount = 0;
            ticksCountOld = 0;

            return;
        }

        var stack = slot.getStack();

        slotId = id;

        if (id != oldId) {
            ticksCount = 0;
            ticksCountOld = 0;
        }

        if (stack == null || !(stack.getItem() instanceof IRelicItem) || !isResearching)
            return;

        ticksCount++;

        if (ticksCountOld >= REQUIRED_TIME) {
            var screenStack = DescriptionUtils.gatherRelicStack(player, id);

            if (screenStack != null) {
                mc.displayGuiScreen(new RelicDescriptionScreen(player, menu.windowId, id, screen));

                ticksCount = 0;
                ticksCountOld = 0;
            }
        }
    }

    private static Slot slotUnderMouse(Minecraft mc, GuiContainer screen) {
        var mouseX = Mouse.getX() * screen.width / mc.displayWidth;
        var mouseY = screen.height - Mouse.getY() * screen.height / mc.displayHeight - 1;

        for (var object : screen.inventorySlots.inventorySlots) {
            var entry = (Slot) object;
            var x = screen.guiLeft + entry.xDisplayPosition;
            var y = screen.guiTop + entry.yDisplayPosition;

            if (entry.func_111238_b() && mouseX >= x - 1 && mouseX < x + 17 && mouseY >= y - 1 && mouseY < y + 17)
                return entry;
        }

        return null;
    }

    /**
     * Upstream's {@code ItemClientMixin#appendHoverText}: a blank line, the research hint (in an inventory) and a blank
     * line, right after the name and before the item's own lines.
     */
    @SubscribeEvent(priority = cpw.mods.fml.common.eventhandler.EventPriority.HIGHEST)
    public static void onItemTooltipHint(ItemTooltipEvent event) {
        if (event.itemStack == null || !(event.itemStack.getItem() instanceof IRelicItem) || event.toolTip.isEmpty())
            return;

        var lines = new java.util.ArrayList<String>();

        lines.add(" ");

        if (Minecraft.getMinecraft().currentScreen instanceof GuiContainer)
            lines.add(Component.translatable("relics.description.researching.info", net.minecraft.client.settings.GameSettings.getKeyDisplayString(RelicsHotkeys.RESEARCH_RELIC.getKeyCode())).withStyle(EnumChatFormatting.GRAY).getFormattedText());

        lines.add(" ");

        event.toolTip.addAll(1, lines);
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        if (event.itemStack == null || !(event.itemStack.getItem() instanceof IRelicItem))
            return;

        var filler = "|";
        var width = Math.max(1, Minecraft.getMinecraft().fontRenderer.getStringWidth(filler));

        event.toolTip.add(drawProgressBar(filler.repeat(WIDTH / width)));
    }

    /**
     * The hold bar: the filled part in upstream's gradient (0x180133 to 0x2c0863) as the pack's RGB text, else dark
     * purple; the rest dark gray.
     */
    public static String drawProgressBar(String style) {
        var percentage = Mth.lerp(RenderUtils.getPartialTick(false), ticksCountOld, ticksCount) / REQUIRED_TIME;
        var offset = (int) Math.min(style.length(), Math.floor(style.length() * percentage));
        var filled = style.substring(0, offset);
        var rest = EnumChatFormatting.DARK_GRAY + style.substring(offset);

        if (offset == 0)
            return rest;

        if (it.hurts.sskirillss.relics.client.tooltip.RelicTooltips.hasRgbText())
            return "<gradient:#180133:#2C0863>" + filled + "</gradient>" + rest;

        return EnumChatFormatting.DARK_PURPLE + filled + rest;
    }
}
