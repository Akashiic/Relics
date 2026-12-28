package it.hurts.sskirillss.relics.client.astral;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.EventPriority;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import cpw.mods.fml.relauncher.Side;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.api.events.client.MovementInputUpdateEvent;
import it.hurts.sskirillss.relics.client.compat.GuiGraphics;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberration;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberrationManager;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.network.NetworkHandler;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SPushAstralSatchelItem;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SSetAstralSatchelActive;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SSetAstralSatchelAim;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SSyncAstralSatchelCamera;
import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.C2SWithdrawAstralSatchelItem;
import it.hurts.sskirillss.relics.utils.mc.Mth;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import lombok.Getter;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiScreen;
import net.minecraft.item.ItemStack;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.event.world.WorldEvent;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

/**
 * The client side of being inside the satchel: the enter and exit transitions, the free flight of the camera among
 * the entries, aiming, pushing and withdrawing.
 *
 * <p>1.7.10 adaptations: the attack and use keys are read from {@link MouseEvent} (there is no
 * {@code InteractionKeyMappingTriggered}); a dimension change or a disconnect is seen as the client world unloading.
 */
public class AstralSpace {
    public static final float HIT_RADIUS = 0.65F;
    public static final float HOVER_GROWTH = 0.08F;
    public static final float TRANSITION_DURATION = 1.6F;
    public static final int WITHDRAW_ALL = -1;
    public static final int WITHDRAW_STACK = 0;

    private static final Minecraft MC = Minecraft.getMinecraft();
    private static final long CLOCK_START = System.nanoTime();

    private static Phase phase = Phase.NONE;
    private static boolean scene;
    private static boolean released;
    private static long phaseStart;
    private static long lastUseAt;
    private static Vec3 camera = Vec3.ZERO;
    private static Vec3 previousCamera = Vec3.ZERO;
    private static Vec3 velocity = Vec3.ZERO;
    private static Vec3 previousVelocity = Vec3.ZERO;
    private static Vec3 sentCamera = Vec3.ZERO;
    private static UUID aimedId;
    private static UUID sentAim;

    @Getter
    private static double radius = AstralSatchelItem.DEFAULT_RADIUS;
    @Getter
    private static boolean visuallyFlawless;

    private enum Phase {
        NONE, ENTER, EXIT
    }

    public static boolean isRendering() {
        return scene && phase == Phase.NONE;
    }

    public static boolean isTransitioning() {
        return scene && phase != Phase.NONE;
    }

    public static boolean isActive() {
        return scene && phase != Phase.EXIT;
    }

    public static boolean isLocked() {
        return (scene || phase != Phase.NONE) && !released;
    }

    public static boolean isEngaged() {
        return scene || phase != Phase.NONE;
    }

    public static void enter(int slot) {
        var player = MC.thePlayer;

        if (player == null || isEngaged())
            return;

        AstralSatchelItem.setSlot(player, slot);

        beginScene();

        setPhase(Phase.ENTER);

        lastUseAt = phaseStart;

        echo();

        NetworkHandler.sendToServer(new C2SSetAstralSatchelActive(true, slot));
    }

    public static void exit() {
        if (!scene || phase != Phase.NONE)
            return;

        beginExit();
        syncCamera();

        NetworkHandler.sendToServer(new C2SSetAstralSatchelActive(false, -1));
    }

    public static void beginExit() {
        if (!isActive())
            return;

        setPhase(Phase.EXIT);

        released = true;

        echo();
    }

    private static void hardExit() {
        if (MC.thePlayer != null && isEngaged() && !released)
            NetworkHandler.sendToServer(new C2SSetAstralSatchelActive(false, -1));

        endScene();

        phase = Phase.NONE;
    }

    private static void echo() {
        if (MC.thePlayer == null || MC.theWorld == null)
            return;

        ChromaticAberrationManager.add(MC.theWorld, ChromaticAberration.builder(MC.thePlayer)
                .radius(Integer.MAX_VALUE)
                .strength(0.045F)
                .duration(32)
                .fadeInTime(8)
                .fadeOutTime(20)
                .build());
    }

    private static void setPhase(Phase value) {
        var now = System.nanoTime();

        if (phase == Phase.ENTER && value == Phase.EXIT) {
            var remaining = (long) (TRANSITION_DURATION * 1.0E9F) - (now - phaseStart);

            phaseStart = now - Math.max(0L, remaining);
        } else
            phaseStart = now;

        phase = value;
    }

    private static void beginScene() {
        var stack = AstralSatchelItem.find(MC.thePlayer);

        updateSatchel(stack);

        scene = true;
        released = false;
        camera = AstralSatchelItem.getReturnPosition(stack, radius);
        previousCamera = camera;
        velocity = Vec3.ZERO;
        previousVelocity = Vec3.ZERO;
        sentCamera = camera;
        sentAim = null;

        AstralMotion.begin(getEntries());
        AstralFX.init();
    }

    private static void updateSatchel(ItemStack stack) {
        var satchel = (AstralSatchelItem) stack.getItem();

        radius = satchel.getRadius(MC.thePlayer, stack);
        visuallyFlawless = satchel.getRelicData(MC.thePlayer, stack).isVisuallyFlawless();
    }

    private static void endScene() {
        scene = false;
        visuallyFlawless = false;
        aimedId = null;

        if (MC.thePlayer != null)
            AstralSatchelItem.setSlot(MC.thePlayer, -1);

        AstralTooltip.reset();
        AstralMotion.reset();
        AstralFX.reset();
        AstralSceneBuffer.release();
    }

    public static int getWithdrawAmount() {
        return GuiScreen.isShiftKeyDown() ? WITHDRAW_ALL : WITHDRAW_STACK;
    }

    public static void markUse() {
        lastUseAt = System.nanoTime();
    }

    public static boolean canExit() {
        return System.nanoTime() - lastUseAt > 450_000_000L;
    }

    public static void reset() {
        phase = Phase.NONE;

        endScene();
    }

    public static float getTime() {
        return (System.nanoTime() - CLOCK_START) / 1.0E9F;
    }

    public static AstralPalette getPalette() {
        return visuallyFlawless ? AstralPalette.GOLDEN : AstralPalette.DEFAULT;
    }

    public static float getCoverage() {
        var progress = ease(Mth.clamp((System.nanoTime() - phaseStart) / 1.0E9F / TRANSITION_DURATION, 0F, 1F));

        return switch (phase) {
            case NONE -> 0F;
            case ENTER -> progress;
            case EXIT -> 1F - progress;
        };
    }

    static float ease(float t) {
        return t * 0.5F + (t * t * (3F - 2F * t)) * 0.5F;
    }

    public static float getSpeed(float partialTick) {
        return Mth.lerp(partialTick, (float) previousVelocity.length(), (float) velocity.length());
    }

    public static Vec3 getCamera(float partialTick) {
        return previousCamera.lerp(camera, partialTick);
    }

    public static List<AstralSatchelItem.Entry> getEntries() {
        var player = MC.thePlayer;

        if (player == null)
            return List.of();

        return AstralSatchelItem.getEntries(AstralSatchelItem.find(player));
    }

    public static Vec3 look() {
        return Vec3.of(MC.thePlayer.getLook(1F));
    }

    public static void tick() {
        var player = MC.thePlayer;
        var stack = player == null ? null : AstralSatchelItem.find(player);

        if (stack == null) {
            hardExit();

            return;
        }

        updateSatchel(stack);

        var elapsed = (System.nanoTime() - phaseStart) / 1.0E9F;

        if (phase == Phase.ENTER && elapsed >= TRANSITION_DURATION) {
            setPhase(Phase.NONE);
        } else if (phase == Phase.EXIT && elapsed >= TRANSITION_DURATION) {
            endScene();

            setPhase(Phase.NONE);
        }

        if (!scene)
            return;

        previousCamera = AstralSatchelItem.clamp(camera, radius);

        var look = look();
        var yaw = Math.toRadians(player.rotationYaw);
        var right = new Vec3(-Math.cos(yaw), 0D, -Math.sin(yaw));
        var options = MC.gameSettings;
        var wish = Vec3.ZERO;

        // The movement keys are read from the key bindings: the player's own movement input is zeroed while inside.
        if (MC.currentScreen == null && phase != Phase.EXIT) {
            if (options.keyBindForward.getIsKeyPressed())
                wish = wish.add(look);

            if (options.keyBindBack.getIsKeyPressed())
                wish = wish.subtract(look);

            if (options.keyBindRight.getIsKeyPressed())
                wish = wish.add(right);

            if (options.keyBindLeft.getIsKeyPressed())
                wish = wish.subtract(right);

            if (options.keyBindJump.getIsKeyPressed())
                wish = wish.add(0D, 1D, 0D);

            if (options.keyBindSneak.getIsKeyPressed())
                wish = wish.subtract(0D, 1D, 0D);
        }

        var speed = options.keyBindSprint.getIsKeyPressed() ? 0.09D : 0.045D;

        previousVelocity = velocity;
        velocity = velocity.scale(0.82D);

        if (wish.lengthSqr() > 1.0E-6D)
            velocity = velocity.add(wish.normalize().scale(speed));
        else if (velocity.lengthSqr() < Mth.square(0.003D))
            velocity = Vec3.ZERO;

        camera = AstralSatchelItem.clamp(previousCamera.add(velocity), radius);

        AstralMotion.tick(getEntries());
        AstralFX.tick();

        if (phase == Phase.EXIT)
            return;

        if (player.ticksExisted % 2 == 0)
            syncCamera();
    }

    private static void syncCamera() {
        if (!camera.equals(sentCamera)) {
            sentCamera = camera;

            NetworkHandler.sendToServer(new C2SSyncAstralSatchelCamera(camera.toVector3f()));
        }
    }

    private static void push() {
        if (aimedId == null)
            return;

        markUse();

        NetworkHandler.sendToServer(new C2SPushAstralSatchelItem(aimedId, look().toVector3f()));
    }

    static int updateAim(List<AstralSatchelItem.Entry> entries, Vec3 origin, float partialTick) {
        var look = look();
        var reach = AstralSatchelItem.INTERACTION_RANGE * AstralSatchelItem.REACH_MULTIPLIER;
        var best = -1;
        var bestScore = Double.MAX_VALUE;
        var bestDistance = Double.MAX_VALUE;

        for (var i = 0; i < entries.size(); i++) {
            var entry = entries.get(i);
            var offset = AstralMotion.getPosition(entry, partialTick, 1F).subtract(origin);
            var along = offset.dot(look);

            if (along <= 0.2D || along > reach)
                continue;

            var miss = offset.cross(look).length();

            if (miss > HIT_RADIUS)
                continue;

            var score = miss / along;

            if (entry.id().equals(aimedId))
                score /= 1F + HOVER_GROWTH;

            if (score < bestScore || score == bestScore && along < bestDistance) {
                best = i;
                bestScore = score;
                bestDistance = along;
            }
        }

        aimedId = best < 0 ? null : entries.get(best).id();

        return best;
    }

    /**
     * The use key inside the space: withdraw the aimed entry, or leave when aiming at nothing with the satchel in
     * either hand. Answers whether the click was taken.
     */
    private static boolean use() {
        var player = MC.thePlayer;
        var holdsSatchel = OffHand.getHandStacks(player).stream().anyMatch(stack -> stack.getItem() instanceof AstralSatchelItem);

        if (aimedId == null && !holdsSatchel)
            return false;

        if (aimedId != null) {
            markUse();

            NetworkHandler.sendToServer(new C2SWithdrawAstralSatchelItem(aimedId, getWithdrawAmount()));
        } else if (canExit() && (AstralSatchelItem.isLocked(player, player.inventory.currentItem) || AstralSatchelItem.isLocked(player, OffHand.SLOT))) {
            exit();
        }

        return true;
    }

    @EventBusSubscriber(side = Side.CLIENT)
    public static class Events {
        private static final int USE_REPEAT_TICKS = 4;

        private static int useRepeat;

        @SubscribeEvent
        public static void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase == TickEvent.Phase.START) {
                if (AstralSpace.isActive() && !Objects.equals(aimedId, sentAim)) {
                    sentAim = aimedId;

                    NetworkHandler.sendToServer(new C2SSetAstralSatchelAim(Optional.ofNullable(aimedId)));
                }

                return;
            }

            if (AstralSpace.isEngaged())
                AstralSpace.tick();

            if (event.phase == TickEvent.Phase.END)
                repeatUse();
        }

        /**
         * Upstream withdraws on every use of the key, and holding it repeats that every 4 ticks (vanilla's right-click
         * delay). The mouse event is cancelled here, so vanilla never sees the hold: it is read off the device. A key
         * bound to the keyboard gets its first use here too.
         */
        private static void repeatUse() {
            if (!AstralSpace.isLocked() || !AstralSpace.isActive() || MC.thePlayer == null || MC.currentScreen != null) {
                useRepeat = 0;

                return;
            }

            var code = MC.gameSettings.keyBindUseItem.getKeyCode();
            var held = code < 0 ? org.lwjgl.input.Mouse.isButtonDown(code + 100) : code > 0 && org.lwjgl.input.Keyboard.isKeyDown(code);

            if (!held) {
                useRepeat = 0;

                return;
            }

            if (useRepeat > 0 && --useRepeat > 0)
                return;

            AstralSpace.use();

            useRepeat = USE_REPEAT_TICKS;
        }

        @SubscribeEvent(priority = EventPriority.LOWEST)
        public static void onMovementInput(MovementInputUpdateEvent event) {
            if (!AstralSpace.isLocked())
                return;

            var input = event.getInput();

            input.moveStrafe = 0F;
            input.moveForward = 0F;
            input.jump = false;
            input.sneak = false;
        }

        @SubscribeEvent
        public static void onMouse(MouseEvent event) {
            if (!AstralSpace.isLocked() || MC.thePlayer == null || MC.currentScreen != null)
                return;

            var attack = event.button == MC.gameSettings.keyBindAttack.getKeyCode() + 100;
            var useItem = event.button == MC.gameSettings.keyBindUseItem.getKeyCode() + 100;

            if (!attack && !useItem)
                return;

            event.setCanceled(true);

            if (!event.buttonstate || !AstralSpace.isActive())
                return;

            if (useItem) {
                AstralSpace.use();

                useRepeat = USE_REPEAT_TICKS;

                return;
            }

            MC.thePlayer.swingItem();

            AstralSpace.push();
        }

        @SubscribeEvent
        public static void onWorldUnload(WorldEvent.Unload event) {
            if (event.world.isRemote && AstralSpace.isEngaged())
                AstralSpace.reset();
        }

        @SubscribeEvent
        public static void onRenderOverlayPre(RenderGameOverlayEvent.Pre event) {
            if (event.type == RenderGameOverlayEvent.ElementType.ALL)
                AstralTooltip.renderCounts(new GuiGraphics(MC));
        }

        @SubscribeEvent
        public static void onRenderOverlay(RenderGameOverlayEvent.Post event) {
            if (event.type == RenderGameOverlayEvent.ElementType.ALL)
                AstralTooltip.render(new GuiGraphics(MC));
        }
    }
}
