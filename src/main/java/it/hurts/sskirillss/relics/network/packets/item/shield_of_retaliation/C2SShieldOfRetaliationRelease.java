package it.hurts.sskirillss.relics.network.packets.item.shield_of_retaliation;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.items.relics.ShieldOfRetaliationItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.item.ItemStack;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class C2SShieldOfRetaliationRelease implements CustomPacketPayload {
    private final boolean released;

    public static final CustomPacketPayload.Type<C2SShieldOfRetaliationRelease> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "shield_of_retaliation/release"));

    public static final StreamCodec<ByteBuf, C2SShieldOfRetaliationRelease> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, C2SShieldOfRetaliationRelease::isReleased,
            C2SShieldOfRetaliationRelease::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        if (!this.isReleased())
            return;

        ctx.enqueueWork(() -> {
            var player = ctx.player();

            for (var stack : player.inventory.mainInventory)
                release(stack);

            release(OffHand.getStack(player));
        });
    }

    private static void release(ItemStack stack) {
        if (stack != null && stack.getItem() instanceof ShieldOfRetaliationItem)
            ShieldOfRetaliationItem.setReleaseLocked(stack, false);
    }
}
