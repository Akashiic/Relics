package it.hurts.sskirillss.relics.network.packets.item.cut_glass_boot;

import it.hurts.sskirillss.relics.compat.etfuturum.OffHand;
import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.items.relics.feet.CutGlassBootItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.fluid.Fluids;
import it.hurts.sskirillss.relics.network.IPayloadContext;


@Data
@AllArgsConstructor
public class C2SCycleFluid implements CustomPacketPayload {
    private final int delta;

    public static final Type<C2SCycleFluid> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "cut_glass_boot/cycle_fluid"));

    public static final StreamCodec<ByteBuf, C2SCycleFluid> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SCycleFluid::getDelta,
            C2SCycleFluid::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();

            for (var stack : OffHand.getHandStacks(player)) {
                if (!(stack.getItem() instanceof CutGlassBootItem item))
                    continue;

                var entries = item.getFluidEntries(player, stack);

                if (entries.isEmpty())
                    continue;

                item.setSelectedFluidIndex(player, stack, Math.floorMod(item.getSelectedFluidIndex(player, stack) + Integer.signum(this.getDelta()), entries.size()));

                var fluid = item.getSelectedFluid(player, stack);

                if (fluid != Fluids.EMPTY)
                    ChatUtils.send(player, Component.literal(CutGlassBootItem.fluidName(fluid)), true);

                break;
            }
        });
    }
}