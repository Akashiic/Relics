package it.hurts.sskirillss.relics.mixin.client;

import it.hurts.sskirillss.relics.api.events.client.MovementInputUpdateEvent;
import net.minecraft.client.Minecraft;
import net.minecraft.util.MovementInput;
import net.minecraft.util.MovementInputFromOptions;
import net.minecraftforge.common.MinecraftForge;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MovementInputFromOptions.class)
public abstract class MovementInputFromOptionsMixin {
    @Inject(method = "updatePlayerMoveState", at = @At("TAIL"))
    private void relics$fireMovementInputUpdate(CallbackInfo ci) {
        var player = Minecraft.getMinecraft().thePlayer;

        if (player != null)
            MinecraftForge.EVENT_BUS.post(new MovementInputUpdateEvent(player, (MovementInput) (Object) this));
    }
}
