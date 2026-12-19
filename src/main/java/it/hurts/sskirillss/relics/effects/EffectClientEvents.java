package it.hurts.sskirillss.relics.effects;

import com.gtnewhorizon.gtnhlib.eventbus.EventBusSubscriber;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.relauncher.Side;
import it.hurts.sskirillss.relics.api.events.client.MovementInputUpdateEvent;
import it.hurts.sskirillss.relics.init.RelicsMobEffects;
import it.hurts.sskirillss.relics.utils.mc.Effects;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.DrawBlockHighlightEvent;
import net.minecraftforge.client.event.FOVUpdateEvent;
import net.minecraftforge.client.event.MouseEvent;
import net.minecraftforge.client.event.RenderHandEvent;
import net.minecraftforge.client.event.RenderLivingEvent;

/**
 * Client behaviour of the Relics effects. Pure visuals (stun stars, tremor hand shake, glitch shader)
 * are handled by the client renderers.
 */
@EventBusSubscriber(side = Side.CLIENT)
public class EffectClientEvents {
    @SubscribeEvent
    public static void onMovementInput(MovementInputUpdateEvent event) {
        var player = event.entityPlayer;
        var input = event.getInput();

        if (Effects.has(player, RelicsMobEffects.CONFUSION)) {
            input.moveStrafe *= -1;
            input.moveForward *= -1;
        }

        if (Effects.has(player, RelicsMobEffects.PARALYSIS)) {
            input.sneak = false;
            input.jump = false;
            input.moveForward = 0;
            input.moveStrafe = 0;
        }
    }

    /**
     * Stun and tremor block attacking/using with the mouse.
     */
    @SubscribeEvent
    public static void onMouse(MouseEvent event) {
        var mc = Minecraft.getMinecraft();
        var player = mc.thePlayer;

        if (player == null || mc.currentScreen != null || (event.button != 0 && event.button != 1) || !event.buttonstate)
            return;

        if (Effects.has(player, RelicsMobEffects.STUN) || Effects.has(player, RelicsMobEffects.TREMOR))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onBlockHighlight(DrawBlockHighlightEvent event) {
        if (Effects.has(event.player, RelicsMobEffects.STUN))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onFov(FOVUpdateEvent event) {
        var effect = Effects.has(event.entity, RelicsMobEffects.STUN) ? Effects.get(event.entity, RelicsMobEffects.STUN) : null;

        if (effect == null)
            return;

        var duration = effect.getDuration();
        var threshold = 80F;
        var factor = duration > threshold ? 0.5F : (1F - duration / threshold) * 0.5F + 0.5F;

        event.newfov = event.fov * Math.clamp(factor, 0.5F, 1F);
    }

    @SubscribeEvent
    public static void onEntityRender(RenderLivingEvent.Pre event) {
        if (Effects.has(event.entity, RelicsMobEffects.VANISHING))
            event.setCanceled(true);
    }

    @SubscribeEvent
    public static void onHandRender(RenderHandEvent event) {
        var player = Minecraft.getMinecraft().thePlayer;

        if (player != null && Effects.has(player, RelicsMobEffects.VANISHING) && player.getHeldItem() == null)
            event.setCanceled(true);
    }
}
