package it.hurts.sskirillss.relics.network.packets.description.relic;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.network.packets.description.IRelicValidator;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class C2SChangeRelicOptionFlawlessVisual implements CustomPacketPayload, IRelicValidator {
    private final int container;
    private final int slot;
    private final boolean enabled;

    public static final Type<C2SChangeRelicOptionFlawlessVisual> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "description/relic/change_option_flawless_visual"));

    public static final StreamCodec<ByteBuf, C2SChangeRelicOptionFlawlessVisual> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SChangeRelicOptionFlawlessVisual::getContainer,
            ByteBufCodecs.INT, C2SChangeRelicOptionFlawlessVisual::getSlot,
            ByteBufCodecs.BOOL, C2SChangeRelicOptionFlawlessVisual::isEnabled,
            C2SChangeRelicOptionFlawlessVisual::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();

            if (player.openContainer.windowId != this.getContainer()) {
                this.causeError(player);

                return;
            }

            var stack = DescriptionUtils.gatherRelicStack(player, this.getSlot());

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic)) {
                this.causeError(player);

                return;
            }

            relic.getRelicData(player, stack).getOptionsData().setVisuallyFlawless(this.isEnabled());

            try {
                player.openContainer.getSlot(this.getSlot()).putStack(stack);
            } catch (Exception e) {
                e.printStackTrace();

                this.causeError(player);
            }
        });
    }
}
