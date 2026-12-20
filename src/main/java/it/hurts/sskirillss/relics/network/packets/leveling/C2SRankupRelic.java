package it.hurts.sskirillss.relics.network.packets.leveling;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.Item;
import it.hurts.sskirillss.relics.network.IPayloadContext;

public record C2SRankupRelic(int container, int slot, Item item, int rank, boolean repeat) implements CustomPacketPayload {
    public static final Type<C2SRankupRelic> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "rankup_relic"));
    public static final StreamCodec<ByteBuf, C2SRankupRelic> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, C2SRankupRelic::container,
            ByteBufCodecs.VAR_INT, C2SRankupRelic::slot,
            ByteBufCodecs.ITEM, C2SRankupRelic::item,
            ByteBufCodecs.VAR_INT, C2SRankupRelic::rank,
            ByteBufCodecs.BOOL, C2SRankupRelic::repeat,
            C2SRankupRelic::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var source = DescriptionUtils.getEditableRelicSlot(player, container, slot);

            if (source == null)
                return;

            var stack = source.getStack().copy();

            if (stack.getItem() != item || !(item instanceof IRelicItem relic))
                return;

            var leveling = relic.getRelicData(player, stack).getLevelingData();

            if (leveling.getRank() != rank)
                return;

            do {
                if (!leveling.rankup())
                    break;
            } while (repeat);

            if (leveling.getRank() != rank)
                source.putStack(stack);
        });
    }
}
