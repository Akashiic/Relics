package it.hurts.sskirillss.relics.client.handlers;

import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import cpw.mods.fml.common.gameevent.TickEvent;
import it.hurts.sskirillss.relics.dev.chromatic_aberration.ChromaticAberrationManager;
import it.hurts.sskirillss.relics.dev.shake.ShakeManager;
import net.minecraft.client.Minecraft;
import net.minecraftforge.client.event.FOVUpdateEvent;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import org.lwjgl.opengl.GL11;

/**
 * Client side of camera shakes and chromatic aberration: ticks them, turns and moves the camera, and widens the field
 * of view (upstream does this with mixins into GameRenderer, Camera and AbstractClientPlayer).
 */
public final class CameraEffectsHandler {
    private CameraEffectsHandler() {
    }

    public static void applyShakes(float partialTicks) {
        var player = Minecraft.getMinecraft().thePlayer;

        if (player == null || ShakeManager.SHAKES.isEmpty())
            return;

        var rotation = new Vector3f();
        var offset = new Vector3f();

        for (var shake : ShakeManager.SHAKES.values()) {
            rotation.add(shake.getShakeRotation(player, partialTicks));
            offset.add(shake.getShakeOffset(player, partialTicks));
        }

        if (rotation.lengthSquared() == 0F && offset.lengthSquared() == 0F)
            return;

        // World axes to camera axes, like upstream's inverse camera rotation.
        float yaw = player.prevRotationYaw + (player.rotationYaw - player.prevRotationYaw) * partialTicks;
        float pitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
        var inverse = new Quaternionf().rotationYXZ((float) Math.PI - yaw * ((float) Math.PI / 180F), -pitch * ((float) Math.PI / 180F), 0F).conjugate();

        if (rotation.lengthSquared() > 0F) {
            rotation.rotate(inverse).mul(10F);

            GL11.glRotatef(-rotation.z, 0F, 0F, 1F);
            GL11.glRotatef(-rotation.y, 0F, 1F, 0F);
            GL11.glRotatef(-rotation.x, 1F, 0F, 0F);
        }

        if (offset.lengthSquared() > 0F) {
            offset.rotate(inverse);

            // The camera moves by the offset, so the scene moves the other way.
            GL11.glTranslatef(offset.x, -offset.y, offset.z);
        }
    }

    public static class Events {
        @SubscribeEvent
        public void onClientTick(TickEvent.ClientTickEvent event) {
            if (event.phase != TickEvent.Phase.START)
                return;

            var player = Minecraft.getMinecraft().thePlayer;

            if (player == null) {
                ShakeManager.SHAKES.clear();
                ChromaticAberrationManager.CHROMATIC_ABERRATIONS.clear();

                return;
            }

            ShakeManager.SHAKES.values().removeIf(shake -> {
                shake.update(player);

                return shake.isFinished();
            });

            ChromaticAberrationManager.CHROMATIC_ABERRATIONS.values().removeIf(effect -> {
                effect.update(player);

                return effect.isFinished();
            });
        }

        @SubscribeEvent
        public void onFov(FOVUpdateEvent event) {
            if (ShakeManager.SHAKES.isEmpty())
                return;

            var partialTicks = Minecraft.getMinecraft().timer.renderPartialTicks;
            var modifier = 0F;

            for (var shake : ShakeManager.SHAKES.values())
                modifier += shake.getShakeFOV(event.entity, partialTicks);

            event.newfov += modifier;
        }
    }
}
