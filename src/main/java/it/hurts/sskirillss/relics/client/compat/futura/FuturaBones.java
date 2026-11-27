package it.hurts.sskirillss.relics.client.compat.futura;

import it.hurts.sskirillss.relics.Relics;
import net.minecraft.entity.player.EntityPlayer;
import org.joml.Matrix4f;

import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;

/**
 * Reads 3D Futura Engine's player models (TEOF's custom player models) through its public {@code FuturaModels} API, by
 * reflection, so Relics needs no dependency on it. A modelled player skips {@code RenderPlayerEvent.Specials}; worn
 * relics are then drawn at the model's bones, from {@code RenderPlayerEvent.Post}.
 */
public final class FuturaBones {
    private static final MethodHandle DREW_MODEL;
    private static final MethodHandle LOCATOR_IN_LAST_DRAW;

    static {
        MethodHandle drewModel = null;
        MethodHandle locator = null;

        try {
            var api = Class.forName("com.akashic.futura.api.FuturaModels");
            var lookup = MethodHandles.publicLookup();

            drewModel = lookup.findStatic(api, "drewModel", MethodType.methodType(boolean.class, EntityPlayer.class));
            locator = lookup.findStatic(api, "locatorInLastDraw", MethodType.methodType(float[].class, EntityPlayer.class, String.class));
        } catch (ClassNotFoundException e) {
            // 3D Futura Engine is not installed.
        } catch (ReflectiveOperationException | RuntimeException e) {
            Relics.LOGGER.warn("3D Futura Engine found, but its FuturaModels API is not the expected one; worn relics follow the vanilla body only", e);

            drewModel = null;
            locator = null;
        }

        DREW_MODEL = drewModel;
        LOCATOR_IN_LAST_DRAW = locator;
    }

    private FuturaBones() {
    }

    public static boolean isAvailable() {
        return DREW_MODEL != null;
    }

    /**
     * For {@code RenderPlayerEvent.Post}: whether the draw that just ended drew the player's custom model.
     */
    public static boolean drewModel(EntityPlayer player) {
        if (DREW_MODEL == null)
            return false;

        try {
            return (boolean) DREW_MODEL.invokeExact(player);
        } catch (Throwable e) {
            return false;
        }
    }

    /**
     * The first shown bone among {@code names}, as a frame from bone space (blocks, y up, front towards -z) to the GL
     * space of {@code RenderPlayerEvent.Post}; {@code null} if none is shown.
     */
    public static Matrix4f bone(EntityPlayer player, String... names) {
        if (LOCATOR_IN_LAST_DRAW == null)
            return null;

        for (var name : names) {
            try {
                var frame = (float[]) LOCATOR_IN_LAST_DRAW.invokeExact(player, name);

                if (frame != null)
                    return new Matrix4f().set(frame);
            } catch (Throwable e) {
                return null;
            }
        }

        return null;
    }
}
