package it.hurts.sskirillss.relics.client.compat;

import it.hurts.sskirillss.relics.client.screen.base.ITickingWidget;
import it.hurts.sskirillss.relics.client.screen.utils.ParticleStorage;
import it.hurts.sskirillss.relics.utils.mc.Component;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import org.lwjgl.input.Keyboard;
import org.lwjgl.input.Mouse;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Modern {@code Screen} on top of {@link GuiScreen}: {@code init}/{@code render}/{@code tick}, widget lists, mouse
 * events with drag and scroll, and GLFW key codes for {@code keyPressed}.
 */
public abstract class Screen extends GuiScreen {
    protected final Component title;
    public Minecraft minecraft;
    protected Font font;

    protected final List<Renderable> renderables = new ArrayList<>();
    private final List<GuiEventListener> children = new ArrayList<>();
    private GuiEventListener focused;
    private GuiEventListener dragging;
    private int lastMouseX;
    private int lastMouseY;

    protected Screen(Component title) {
        this.title = title;
        this.minecraft = Minecraft.getMinecraft();
        this.font = Font.get();
    }

    public static boolean hasShiftDown() {
        return GuiScreen.isShiftKeyDown();
    }

    public static boolean hasControlDown() {
        return GuiScreen.isCtrlKeyDown();
    }

    public static boolean hasAltDown() {
        return Keyboard.isKeyDown(Keyboard.KEY_LMENU) || Keyboard.isKeyDown(Keyboard.KEY_RMENU);
    }

    public Component getTitle() {
        return title;
    }

    // ------------------------------------------------------------------------------------------ lifecycle

    protected void init() {
    }

    public void tick() {
        tickRelicsWidgets();
    }

    /**
     * Port of upstream's {@code ScreenMixin#tick} (injected at the head of {@code Screen#tick}): ages the screen's
     * particles and ticks every {@link ITickingWidget}. Without it the bookmark hover/transition, the scrollbars'
     * velocity and lerp, and the plates' animations never advanced.
     */
    private void tickRelicsWidgets() {
        var particles = ParticleStorage.getParticlesData().get(this.getClass());

        if (particles != null) {
            for (var data : new ArrayList<>(particles)) {
                data.tick(this);

                if (data.getLifeTime() <= 0)
                    particles.remove(data);
                else
                    data.setLifeTime(data.getLifeTime() - 1);
            }
        }

        for (var listener : new ArrayList<>(children))
            if (listener instanceof AbstractButton && listener instanceof ITickingWidget widget)
                widget.onTick();
    }

    public void onClose() {
        minecraft.displayGuiScreen(null);
    }

    public void removed() {
    }

    public boolean isPauseScreen() {
        return true;
    }

    public boolean shouldCloseOnEsc() {
        return true;
    }

    public void rebuildWidgets() {
        clearWidgets();
        init();
    }

    @Override
    public final void initGui() {
        this.minecraft = mc;
        this.font = Font.get();

        Keyboard.enableRepeatEvents(true);

        clearWidgets();
        init();
    }

    @Override
    public final void updateScreen() {
        tick();
    }

    @Override
    public final void onGuiClosed() {
        Keyboard.enableRepeatEvents(false);

        removed();
    }

    @Override
    public final boolean doesGuiPauseGame() {
        return isPauseScreen();
    }

    // ------------------------------------------------------------------------------------------ widgets

    protected <T extends GuiEventListener & Renderable> T addRenderableWidget(T widget) {
        renderables.add(widget);
        children.add(widget);

        return widget;
    }

    protected <T extends Renderable> T addRenderableOnly(T renderable) {
        renderables.add(renderable);

        return renderable;
    }

    protected <T extends GuiEventListener> T addWidget(T widget) {
        children.add(widget);

        return widget;
    }

    protected void removeWidget(GuiEventListener widget) {
        if (widget instanceof Renderable renderable)
            renderables.remove(renderable);

        children.remove(widget);
    }

    /**
     * Removes every widget matching the filter from the children and the renderables. {@link #children()} is an
     * unmodifiable view (as upstream's), so callers must not {@code removeIf} on it: that threw from the client tick.
     */
    public void removeWidgetsIf(java.util.function.Predicate<? super GuiEventListener> filter) {
        children.removeIf(child -> {
            if (!filter.test(child))
                return false;

            if (child instanceof Renderable renderable)
                renderables.remove(renderable);

            if (focused == child)
                focused = null;

            if (dragging == child)
                dragging = null;

            return true;
        });
    }

    protected void clearWidgets() {
        renderables.clear();
        children.clear();
        focused = null;
        dragging = null;
    }

    public List<? extends GuiEventListener> children() {
        return Collections.unmodifiableList(children);
    }

    public List<Renderable> getRenderables() {
        return Collections.unmodifiableList(renderables);
    }

    public GuiEventListener getFocused() {
        return focused;
    }

    public void setFocused(GuiEventListener listener) {
        if (focused != null && focused != listener)
            focused.setFocused(false);

        focused = listener;

        if (listener != null)
            listener.setFocused(true);
    }

    // ------------------------------------------------------------------------------------------ rendering

    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);

        for (var renderable : new ArrayList<>(renderables))
            renderable.render(guiGraphics, mouseX, mouseY, partialTick);

        // Upstream's ScreenMixin#render (tail of Screen#render): the screen's particles over its widgets.
        var particles = ParticleStorage.getParticlesData().get(this.getClass());

        if (particles != null)
            for (var data : new ArrayList<>(particles))
                data.render(this, guiGraphics, mouseX, mouseY, partialTick);
    }

    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (minecraft.theWorld != null)
            guiGraphics.fillGradient(0, 0, this.width, this.height, 0xC0101010, 0xD0101010);
        else
            drawBackground(0);
    }

    @Override
    public final void drawScreen(int mouseX, int mouseY, float partialTick) {
        if (mouseX != lastMouseX || mouseY != lastMouseY) {
            lastMouseX = mouseX;
            lastMouseY = mouseY;

            mouseMoved(mouseX, mouseY);
        }

        var guiGraphics = new GuiGraphics(minecraft);

        render(guiGraphics, mouseX, mouseY, partialTick);

        it.hurts.sskirillss.relics.octolib.client.particle.UIParticle.renderFor(this, guiGraphics, partialTick);
    }

    // ------------------------------------------------------------------------------------------ input

    public void mouseMoved(double mouseX, double mouseY) {
        for (var child : children)
            child.mouseMoved(mouseX, mouseY);
    }

    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        for (var child : new ArrayList<>(children)) {
            if (child.mouseClicked(mouseX, mouseY, button)) {
                setFocused(child);

                if (button == 0)
                    dragging = child;

                return true;
            }
        }

        return false;
    }

    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        var target = dragging;

        dragging = null;

        if (target != null)
            return target.mouseReleased(mouseX, mouseY, button);

        for (var child : new ArrayList<>(children))
            if (child.mouseReleased(mouseX, mouseY, button))
                return true;

        return false;
    }

    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        return dragging != null && dragging.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        for (var child : new ArrayList<>(children))
            if (child.isMouseOver(mouseX, mouseY) && child.mouseScrolled(mouseX, mouseY, scrollX, scrollY))
                return true;

        return false;
    }

    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == InputConstants.KEY_ESCAPE && shouldCloseOnEsc()) {
            onClose();

            return true;
        }

        return focused != null && focused.keyPressed(keyCode, scanCode, modifiers);
    }

    public boolean charTyped(char codePoint, int modifiers) {
        return focused != null && focused.charTyped(codePoint, modifiers);
    }

    @Override
    protected final void mouseClicked(int mouseX, int mouseY, int button) {
        mouseClicked((double) mouseX, mouseY, button);
    }

    @Override
    protected final void mouseMovedOrUp(int mouseX, int mouseY, int state) {
        if (state >= 0)
            mouseReleased(mouseX, mouseY, state);
    }

    @Override
    protected final void mouseClickMove(int mouseX, int mouseY, int button, long timeSinceClick) {
        double dx = Mouse.getEventDX() * (double) this.width / this.mc.displayWidth;
        double dy = -Mouse.getEventDY() * (double) this.height / this.mc.displayHeight;

        mouseDragged(mouseX, mouseY, button, dx, dy);
    }

    @Override
    public void handleMouseInput() {
        super.handleMouseInput();

        int wheel = Mouse.getEventDWheel();

        if (wheel != 0) {
            int mouseX = Mouse.getEventX() * this.width / this.mc.displayWidth;
            int mouseY = this.height - Mouse.getEventY() * this.height / this.mc.displayHeight - 1;

            mouseScrolled(mouseX, mouseY, 0, Integer.signum(wheel));
        }
    }

    @Override
    protected final void keyTyped(char typedChar, int keyCode) {
        int glfw = InputConstants.toGlfw(keyCode);
        int modifiers = InputConstants.currentModifiers();

        if (glfw >= 0 && keyPressed(glfw, keyCode, modifiers))
            return;

        if (typedChar >= ' ' && typedChar != 127)
            charTyped(typedChar, modifiers);
    }
}
