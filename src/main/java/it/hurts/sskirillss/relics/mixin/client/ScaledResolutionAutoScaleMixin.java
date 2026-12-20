package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.client.screen.base.IAutoScaledScreen;
import it.hurts.sskirillss.relics.init.RelicsConfigs;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.ScaledResolution;
import net.minecraft.util.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Port of upstream's {@code WindowMixin}: while a Relics description screen is open, the GUI scale is the screen's
 * own (0: the largest that fits), made even, instead of the one in the video settings. Every GUI size in 1.7.10 comes
 * from a {@link ScaledResolution}, so the screen's size, the mouse and the projection all follow.
 */
@Mixin(ScaledResolution.class)
public abstract class ScaledResolutionAutoScaleMixin {
    @Shadow
    private int scaledWidth;

    @Shadow
    private int scaledHeight;

    @Shadow
    private double scaledWidthD;

    @Shadow
    private double scaledHeightD;

    @Shadow
    private int scaleFactor;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void relics$autoScale(Minecraft minecraft, int width, int height, CallbackInfo ci) {
        if (!RelicsConfigs.RELICS_CONFIG.isEnabledAutoScale() || !(minecraft.currentScreen instanceof IAutoScaledScreen screen))
            return;

        var limit = screen.getAutoScale();

        if (limit == 0)
            limit = 1000;

        var scale = 1;

        // Window#calculateScale, as vanilla's ScaledResolution does it.
        while (scale < limit && width / (scale + 1) >= 320 && height / (scale + 1) >= 240)
            scale++;

        if (minecraft.func_152349_b() && scale % 2 != 0 && scale != 1)
            scale--;

        // Upstream keeps the scale even, so the screen's pixel art stays sharp.
        if (scale > 1 && scale % 2 != 0)
            scale--;

        this.scaleFactor = scale;
        this.scaledWidthD = (double) width / scale;
        this.scaledHeightD = (double) height / scale;
        this.scaledWidth = MathHelper.ceiling_double_int(this.scaledWidthD);
        this.scaledHeight = MathHelper.ceiling_double_int(this.scaledHeightD);
    }
}
