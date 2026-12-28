package it.hurts.sskirillss.relics.client.astral;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.init.RelicsHotkeys;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.mixin.client.GuiScreenAccessor;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SManageAstralSatchel;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SManageAstralSatchel.Action;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.client.gui.inventory.GuiContainer;
import net.minecraft.client.gui.inventory.GuiContainerCreative;
import net.minecraft.client.renderer.RenderHelper;
import net.minecraft.client.settings.KeyBinding;
import net.minecraft.creativetab.CreativeTabs;
import net.minecraft.inventory.Container;
import net.minecraft.inventory.Slot;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.GuiOpenEvent;
import net.minecraftforge.client.event.GuiScreenEvent;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;
import org.lwjgl.opengl.GL11;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Right-clicking an Astral Satchel in an inventory opens its storage window (upstream's {@code AstralStorageOverlay},
 * rank {@code storage_management}).
 * <p>
 * 1.7.10 has no screen input events, so {@code GuiScreenAstralStorageMixin} hands the raw LWJGL mouse and keyboard
 * events of container screens to {@link #onMouseInput} and {@link #onKey} before the screen sees them. The window is
 * drawn after the screen ({@link GuiScreenEvent.DrawScreenEvent.Post}).
 */
@EventBusSubscriber(side = Side.CLIENT)
public class AstralStorageOverlay {
    private static final Minecraft MC = Minecraft.getMinecraft();
    private static final long DOUBLE_CLICK_THRESHOLD_MS = 250L;

    private static AstralStorageOverlay active;
    private static int button = -1;

    private final GuiContainer screen;
    private final Container menu;
    private final Slot slot;
    private final AstralStorageView view;
    private final Map<Slot, Slot> dragSlots = new LinkedHashMap<>();

    private boolean overField;
    private int[] inventoryPress;
    private AstralStorageView.Icon lastClick;
    private long lastClickTime;

    private AstralStorageOverlay(GuiContainer screen, Slot slot, int x, int y) {
        this.screen = screen;
        this.menu = menuOf(screen);
        this.slot = slot;
        this.view = new AstralStorageView(screen, slot.getStack(), x, y);

        sendWindowAction(Action.OPEN);
    }

    public static boolean isMouseOver() {
        return active != null && (active.overField || active.view.getHeld() != null);
    }

    /**
     * Whether a tooltip for {@code stack} stays hidden: while the window opens or closes, under the window, and the
     * satchel's own tooltip unless the research key is held.
     */
    public static boolean hidesTooltip(ItemStack stack) {
        return active != null && MC.currentScreen == active.screen && (!active.view.isReady() || isMouseOver()
                || stack != null && stack == active.slot.getStack() && !RelicsHotkeys.isHeld(RelicsHotkeys.RESEARCH_RELIC));
    }

    /**
     * The container the server has open for this screen: the creative screen works on the player's inventory menu.
     */
    private static Container menuOf(GuiContainer screen) {
        return screen instanceof GuiContainerCreative ? MC.thePlayer.inventoryContainer : screen.inventorySlots;
    }

    /**
     * The slot of {@link #menuOf} that a slot of the screen shows (the creative screen shows wrappers and its own copies).
     */
    public static Slot resolveSlot(GuiContainer screen, Slot slot) {
        if (slot == null || !(screen instanceof GuiContainerCreative creative))
            return slot;

        // On the inventory tab a wrapper's index is its place in the player's container, not in the inventory.
        if (creative.func_147056_g() == CreativeTabs.tabInventory.getTabIndex()) {
            var slots = MC.thePlayer.inventoryContainer.inventorySlots;
            var entry = slot.getSlotIndex() < slots.size() ? (Slot) slots.get(slot.getSlotIndex()) : null;

            return entry != null && entry.inventory == slot.inventory ? entry : null;
        }

        for (var object : MC.thePlayer.inventoryContainer.inventorySlots) {
            var entry = (Slot) object;

            if (entry.inventory == slot.inventory && entry.getSlotIndex() == slot.getSlotIndex())
                return entry;
        }

        return null;
    }

    static Slot slotAt(GuiContainer screen, float mouseX, float mouseY) {
        for (var object : screen.inventorySlots.inventorySlots) {
            var entry = (Slot) object;
            var x = screen.guiLeft + entry.xDisplayPosition;
            var y = screen.guiTop + entry.yDisplayPosition;

            if (entry.func_111238_b() && mouseX >= x - 1 && mouseX < x + 17 && mouseY >= y - 1 && mouseY < y + 17)
                return entry;
        }

        return null;
    }

    private static boolean canOpen(Slot slot) {
        return AstralSatchelItem.canManage(MC.thePlayer, slot) && slot.canTakeStack(MC.thePlayer);
    }

    private int indexOf(Slot target) {
        return menu.inventorySlots.indexOf(target);
    }

    private static void close() {
        if (active == null)
            return;

        active.sendWindowAction(Action.CLOSE);
        active.view.release();

        active = null;
    }

    // ------------------------------------------------------------------------------------------ rendering

    @SubscribeEvent
    public static void onRender(GuiScreenEvent.DrawScreenEvent.Post event) {
        if (active == null)
            return;

        if (active.screen != event.gui || !canOpen(active.slot)) {
            close();

            return;
        }

        var x = event.mouseX;
        var y = event.mouseY;
        var held = active.view.getHeld();
        var distributed = 0;

        if (held != null)
            for (var target : active.dragSlots.values())
                distributed += Math.max(0, held.entry().distributionCount(target, active.dragSlots.size(), button == 1));

        var graphics = new GuiGraphics(MC);
        var hovered = resolveSlot(active.screen, slotAt(active.screen, x, y));

        active.renderDistribution(graphics);
        active.view.render(graphics, active.screen, active.slot.getStack(), x, y, distributed, hovered == active.slot);

        if (active.view.isClosed()) {
            close();

            restoreState();

            return;
        }

        active.overField = active.view.isDragging() || active.view.contains(x, y);

        // Upstream: ScreenEvent.Render.Post, the tooltip of the entry under the mouse.
        if (active.overField && active.view.isReady() && button == -1 && active.view.getHeld() == null && MC.thePlayer.inventory.getItemStack() == null) {
            var selected = active.view.getHovered();

            if (selected != null)
                AstralTooltip.render(graphics, selected.entry(), x, y);
        }

        restoreState();
    }

    /**
     * {@code GuiContainer#drawScreen} leaves item lighting on; the events after it expect that.
     */
    private static void restoreState() {
        GL11.glColor4f(1F, 1F, 1F, 1F);
        GL11.glEnable(GL11.GL_LIGHTING);
        GL11.glEnable(GL11.GL_DEPTH_TEST);
        RenderHelper.enableStandardItemLighting();
    }

    /**
     * Upstream's {@code previewDistribution}: the slots a held entry is being spread over show what they will hold.
     */
    private void renderDistribution(GuiGraphics graphics) {
        var held = view.getHeld();

        if (held == null || dragSlots.isEmpty())
            return;

        var entry = held.entry();

        for (var pair : dragSlots.entrySet()) {
            var count = entry.distributionCount(pair.getValue(), dragSlots.size(), button == 1);

            if (count <= 0)
                continue;

            var shown = pair.getKey();
            var x = screen.guiLeft + shown.xDisplayPosition;
            var y = screen.guiTop + shown.yDisplayPosition;
            var current = shown.getStack();
            var preview = entry.stack().copy();

            preview.stackSize = (current == null ? 0 : current.stackSize) + count;

            RenderHelper.disableStandardItemLighting();
            GL11.glDisable(GL11.GL_LIGHTING);

            graphics.fill(x, y, x + 16, y + 16, 100, 0x80FFFFFF);
            graphics.renderItem(preview, x, y);

            GL11.glPushMatrix();
            GL11.glTranslatef(0F, 0F, 200F);
            graphics.renderItemDecorations(null, preview, x, y);
            GL11.glPopMatrix();
        }
    }

    // ------------------------------------------------------------------------------------------ input

    /**
     * One LWJGL mouse event of a container screen. Returns true when the window took it.
     */
    public static boolean onMouseInput(GuiContainer screen) {
        if (active != null && active.screen != screen)
            close();

        var x = Mouse.getEventX() * screen.width / MC.displayWidth;
        var y = screen.height - Mouse.getEventY() * screen.height / MC.displayHeight - 1;
        var click = Mouse.getEventButton();

        if (click != -1)
            return Mouse.getEventButtonState() ? onPress(screen, x, y, click) : onRelease(screen, x, y, click);

        if (Mouse.getEventDWheel() != 0)
            return active != null && (active.view.getHeld() != null || active.view.contains(x, y));

        return onDrag(screen, x, y);
    }

    private static boolean onPress(GuiContainer screen, float x, float y, int click) {
        var carried = MC.thePlayer.inventory.getItemStack();
        var hovered = slotAt(screen, x, y);
        var source = resolveSlot(screen, hovered);

        var same = active != null && source == active.slot;
        var overWindow = active != null && active.view.contains(x, y);
        var held = active == null ? null : active.view.getHeld();
        var previous = active == null ? null : active.lastClick;

        if (active != null) {
            active.lastClick = null;
        }

        if (button == -1 && click == 1 && !GuiScreen.isShiftKeyDown() && (held == null || same)
                && (!overWindow || same && !active.view.isReady()) && canOpen(source)) {
            if (same)
                active.view.toggle(screen, source.getStack(), (int) x, (int) y);
            else {
                close();

                active = new AstralStorageOverlay(screen, source, (int) x, (int) y);
            }

            button = click;

            return true;
        }

        if (overWindow || held != null) {
            if (button != -1)
                return true;

            button = click;

            if (!active.view.isReady())
                return true;

            var selected = active.view.pick(x, y);

            if (active.shortcut(click - 100, selected) || click > 1)
                return true;

            if (!overWindow) {
                active.addDragSlot(hovered, source);

                return true;
            }

            var now = Minecraft.getSystemTime();

            if (click == 0 && !GuiScreen.isShiftKeyDown() && previous != null && previous.contains(x, y)
                    && now - active.lastClickTime < DOUBLE_CLICK_THRESHOLD_MS) {
                active.send(Action.COLLECT, previous.entry().id(), x, y);

                active.view.hold(null);

                return true;
            }

            if (held != null && click == 0 && selected == null && held.contains(x, y))
                active.view.hold(null);
            else if ((held != null || carried != null) && !active.view.isBorder(x, y))
                active.send(click == 1 ? Action.PLACE_ONE : Action.PLACE, selected == null ? null : selected.entry().id(), x, y);
            else if (selected != null) {
                var entry = selected.entry();

                if (click == 1)
                    active.send(Action.PICKUP_ONE, entry.id(), x, y);
                else if (GuiScreen.isShiftKeyDown())
                    active.send(Action.QUICK_MOVE, entry.id(), x, y);
                else {
                    active.lastClick = selected;
                    active.lastClickTime = now;

                    if (entry.amount() > entry.stack().getMaxStackSize())
                        active.view.hold(selected);
                    else
                        active.send(Action.PICKUP, entry.id(), x, y);
                }
            } else if (click == 0)
                active.view.startDrag(x, y, held == null && carried == null);

            return true;
        }

        if (active == null)
            return false;

        if (carried != null) {
            if (hovered != null)
                active.inventoryPress = new int[]{(int) x, (int) y, click};

            return false;
        }

        if (active.view.isReady() && click == 0 && GuiScreen.isShiftKeyDown() && !same && source != null
                && source.inventory == MC.thePlayer.inventory && source.getHasStack() && active.indexOf(source) >= 0) {
            var point = active.view.freePosition();

            button = click;

            active.send(Action.QUICK_MOVE, null, point.x, point.y, active.indexOf(source));

            return true;
        }

        return false;
    }

    private void addDragSlot(Slot hovered, Slot target) {
        var entry = view.getHeld().entry();

        if (hovered != null && target != null && target != slot && target.inventory == MC.thePlayer.inventory && indexOf(target) >= 0
                && screen.inventorySlots.canDragIntoSlot(hovered) && entry.amount() > dragSlots.size() && entry.distributionCount(target, 1, button == 1) > 0)
            dragSlots.put(hovered, target);
    }

    private static boolean onDrag(GuiContainer screen, int x, int y) {
        if (button == -1) {
            // Upstream cancels other buttons' drags over the window; plain moves pass.
            return active != null && active.view.contains(x, y) && (Mouse.isButtonDown(0) || Mouse.isButtonDown(1) || Mouse.isButtonDown(2));
        }

        if (active != null) {
            if (!active.dragSlots.isEmpty() && active.view.getHeld() != null && !active.view.contains(x, y)) {
                var hovered = slotAt(active.screen, x, y);

                active.addDragSlot(hovered, resolveSlot(active.screen, hovered));
            } else
                active.view.drag(x, y);
        }

        return true;
    }

    private static boolean onRelease(GuiContainer screen, int x, int y, int click) {
        if (active != null && active.inventoryPress != null && active.inventoryPress[2] == click) {
            var press = active.inventoryPress;

            active.inventoryPress = null;

            // A click on a slot that ends over the window still lands where it started.
            if (active.view.contains(x, y)) {
                var accessor = (GuiScreenAccessor) screen;

                accessor.relics$setEventButton(-1);
                accessor.relics$mouseMovedOrUp(press[0], press[1], click);

                return true;
            }

            return false;
        }

        if (button != click)
            return false;

        if (active != null) {
            if (active.view.getHeld() != null && !active.dragSlots.isEmpty())
                active.send(button == 1 ? Action.PLACE_ONE : Action.PLACE, null, 0, 0, active.dragSlots.values().stream().mapToInt(active::indexOf).toArray());

            active.dragSlots.clear();

            if (active.view.stopDrag())
                active.sendWindowAction(Action.RESIZE);
        }

        button = -1;

        return true;
    }

    private static boolean matches(KeyBinding binding, int key) {
        return binding.getKeyCode() != 0 && binding.getKeyCode() == key;
    }

    /** Et Futurum Chrono's key binding, found by its name. */
    private static boolean isOffHandKey(KeyBinding[] bindings, int key) {
        for (var binding : bindings) {
            if (binding.getKeyDescription().equals("key.etfuturum.swapOffhand"))
                return matches(binding, key);
        }

        return false;
    }

    /**
     * The inventory shortcuts over an entry: pick block clones, drop throws, the hotbar and off hand keys swap. The
     * key is a keyboard code, or a mouse button minus 100 as in 1.7.10 key bindings.
     */
    private boolean shortcut(int key, AstralStorageView.Icon icon) {
        var settings = MC.gameSettings;
        var action = Action.SWAP;
        var target = -1;

        if (matches(settings.keyBindPickBlock, key))
            action = Action.CLONE;
        else if (matches(settings.keyBindDrop, key))
            action = GuiScreen.isCtrlKeyDown() ? Action.THROW_STACK : Action.THROW_ONE;
        else {
            for (var i = 0; i < settings.keyBindsHotbar.length; i++) {
                if (matches(settings.keyBindsHotbar[i], key)) {
                    target = i;

                    break;
                }
            }

            if (target == -1 && isOffHandKey(settings.keyBindings, key) && OffHand.exists(MC.thePlayer))
                target = OffHand.SLOT;

            if (target == -1)
                return false;
        }

        if (icon == null || view.getHeld() != null || MC.thePlayer.inventory.getItemStack() != null)
            return true;

        var entry = icon.entry();

        if (action == Action.SWAP) {
            if (entry.amount() > entry.stack().getMaxStackSize() && OffHand.getCarried(MC.thePlayer, target) != null) {
                var point = view.freePosition();

                send(action, entry.id(), point.x, point.y, target);
            } else
                send(action, entry.id(), icon.x(), icon.y(), target);
        } else if (action != Action.CLONE || MC.thePlayer.capabilities.isCreativeMode)
            send(action, entry.id(), icon.x(), icon.y());

        return true;
    }

    /**
     * One pressed key of a container screen. Returns true when the window took it.
     */
    public static boolean onKey(GuiContainer screen, int key) {
        if (!isMouseOver() || active.screen != screen || key == Keyboard.KEY_ESCAPE || matches(MC.gameSettings.keyBindInventory, key))
            return false;

        return active.shortcut(key, active.view.getHovered());
    }

    // ------------------------------------------------------------------------------------------ packets

    private void sendWindowAction(Action action) {
        var scale = view.getWindowScale();

        NetworkHandler.sendToServer(new C2SManageAstralSatchel(menu.windowId, indexOf(slot), action, new int[0], null, null, scale.width(), scale.height()));
    }

    private void send(Action action, UUID id, float x, float y, int... slots) {
        var held = view.getHeld();

        NetworkHandler.sendToServer(new C2SManageAstralSatchel(menu.windowId, indexOf(slot), action, slots, id,
                held == null ? null : held.entry().id(), view.horizontal(x), view.vertical(y)));
    }

    @SubscribeEvent
    public static void onGuiOpen(GuiOpenEvent event) {
        close();

        button = -1;
    }
}
