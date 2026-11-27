package it.hurts.sskirillss.relics.client.layer;

import baubles.api.BaublesApi;
import baubles.api.expanded.BaubleExpandedSlots;
import cpw.mods.fml.common.eventhandler.SubscribeEvent;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import it.hurts.sskirillss.relics.client.compat.futura.FuturaBones;
import it.hurts.sskirillss.relics.client.compat.model.ICurioRenderer;
import it.hurts.sskirillss.relics.client.compat.model.MultiBufferSource;
import it.hurts.sskirillss.relics.client.compat.model.RenderLayerParent;
import it.hurts.sskirillss.relics.init.RelicsRelicRenderers;
import it.hurts.sskirillss.relics.utils.SlotContext;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraftforge.client.event.RenderPlayerEvent;
import org.lwjgl.opengl.GL11;

import java.util.HashSet;
import java.util.Set;

/**
 * Draws worn relics on players; stands in for the Curios render layers (head, back, belt, feet...). On the vanilla
 * body it runs at the end of the player's specials, in the biped's model space; on a 3D Futura Engine model, after the
 * model, at its bones.
 */
public class WornRelicsLayer {
    private final Set<Class<?>> failed = new HashSet<>();

    /**
     * Vanilla body: drawn with the player's specials, in the biped's model space.
     */
    @SubscribeEvent
    public void onSpecials(RenderPlayerEvent.Specials.Post event) {
        ModelBiped biped = event.renderer.modelBipedMain;

        ICurioRenderer.setCurrentBiped(biped);

        try {
            drawWornRelics(event.entityPlayer, () -> biped, event.partialRenderTick);
        } finally {
            ICurioRenderer.setCurrentBiped(null);
        }
    }

    /**
     * 3D Futura Engine model: the specials do not fire for it, so the relics are drawn after the model, at its bones.
     */
    @SubscribeEvent
    public void onPlayerDrawn(RenderPlayerEvent.Post event) {
        EntityPlayer player = event.entityPlayer;

        if (!FuturaBones.isAvailable() || !FuturaBones.drewModel(player))
            return;

        ModelBiped biped = event.renderer.modelBipedMain;

        ICurioRenderer.setFuturaPlayer(player);

        try {
            drawWornRelics(player, () -> biped, event.partialRenderTick);
        } finally {
            ICurioRenderer.setFuturaPlayer(null);
        }
    }

    private void drawWornRelics(EntityPlayer player, RenderLayerParent parent, float partialTicks) {
        var baubles = BaublesApi.getBaubles(player);

        if (baubles == null)
            return;

        float limbSwingAmount = player.prevLimbSwingAmount + (player.limbSwingAmount - player.prevLimbSwingAmount) * partialTicks;
        float limbSwing = player.limbSwing - player.limbSwingAmount * (1F - partialTicks);
        float ageInTicks = player.ticksExisted + partialTicks;
        float bodyYaw = interpolateRotation(player.prevRenderYawOffset, player.renderYawOffset, partialTicks);
        float headYaw = interpolateRotation(player.prevRotationYawHead, player.rotationYawHead, partialTicks);
        float headPitch = player.prevRotationPitch + (player.rotationPitch - player.prevRotationPitch) * partialTicks;
        int light = player.getBrightnessForRender(partialTicks);

        for (int slot = 0; slot < baubles.getSizeInventory(); slot++) {
            var stack = baubles.getStackInSlot(slot);

            if (stack == null)
                continue;

            var renderer = RelicsRelicRenderers.getRenderer(stack.getItem());

            if (!renderer.isPresent() || failed.contains(renderer.get().getClass()))
                continue;

            var context = new SlotContext(BaubleExpandedSlots.getSlotType(slot), player, slot);
            var buffers = MultiBufferSource.immediate();

            GL11.glPushMatrix();

            try {
                renderer.get().render(stack, context, new PoseStack(), parent, buffers, light,
                        limbSwing, limbSwingAmount, partialTicks, ageInTicks, headYaw - bodyYaw, headPitch);
                buffers.endBatch();
            } catch (RuntimeException e) {
                // One broken renderer must not take every player render down with it.
                failed.add(renderer.get().getClass());
                Relics.LOGGER.error("Worn relic renderer {} failed and is disabled until restart", renderer.get().getClass().getName(), e);
                buffers.endBatch();
            } finally {
                GL11.glPopMatrix();
            }
        }
    }

    private static float interpolateRotation(float previous, float current, float partialTicks) {
        float delta = current - previous;

        while (delta < -180F)
            delta += 360F;

        while (delta >= 180F)
            delta -= 360F;

        return previous + partialTicks * delta;
    }
}
