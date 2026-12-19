package it.hurts.sskirillss.relics.client.compat.model;

import it.hurts.sskirillss.relics.client.compat.Axis;
import it.hurts.sskirillss.relics.client.compat.PoseStack;
import net.minecraft.client.model.ModelBiped;
import net.minecraft.entity.EntityLivingBase;

/**
 * The static helpers of Curios' {@code ICurioRenderer}, following the biped model being drawn right now.
 */
public final class ICurioRenderer {
    private static ModelBiped currentBiped;
    private static net.minecraft.entity.player.EntityPlayer futuraPlayer;

    private ICurioRenderer() {
    }

    public static void setCurrentBiped(ModelBiped biped) {
        currentBiped = biped;
    }

    public static ModelBiped currentBiped() {
        return currentBiped;
    }

    /**
     * Worn models follow this player's 3D Futura Engine model instead of a biped ({@code null} to stop).
     */
    public static void setFuturaPlayer(net.minecraft.entity.player.EntityPlayer player) {
        futuraPlayer = player;
    }

    public static boolean isOnFuturaModel() {
        return futuraPlayer != null;
    }

    @SafeVarargs
    public static void followBodyRotations(EntityLivingBase entity, HumanoidModel<? extends EntityLivingBase>... models) {
        if (futuraPlayer != null) {
            for (var model : models)
                model.anchorToFutura(futuraPlayer);

            return;
        }

        if (currentBiped == null)
            return;

        for (var model : models)
            model.copyFrom(currentBiped);
    }

    public static void translateIfSneaking(PoseStack poseStack, EntityLivingBase entity) {
        if (entity.isSneaking())
            poseStack.translate(0F, 0.2F, 0F);
    }

    public static void rotateIfSneaking(PoseStack poseStack, EntityLivingBase entity) {
        if (entity.isSneaking())
            poseStack.mulPose(Axis.XP.rotation(90F / (float) Math.PI));
    }
}
