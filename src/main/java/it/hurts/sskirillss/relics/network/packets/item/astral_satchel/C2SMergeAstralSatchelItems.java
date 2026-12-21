package it.hurts.sskirillss.relics.network.packets.item.astral_satchel;

import cpw.mods.fml.common.network.ByteBufUtils;
import io.netty.buffer.ByteBuf;
import io.netty.handler.codec.DecoderException;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.util.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

@Data
@AllArgsConstructor
public class C2SMergeAstralSatchelItems implements CustomPacketPayload {
    public static final int MAX_PAIRS = Short.MAX_VALUE / (4 * Long.BYTES);

    private final List<AstralSatchelItem.MergePair> pairs;

    public static final Type<C2SMergeAstralSatchelItems> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/merge_items"));

    private static final StreamCodec<ByteBuf, AstralSatchelItem.MergePair> PAIR_CODEC = StreamCodec.composite(
            ByteBufCodecs.UUID, AstralSatchelItem.MergePair::first,
            ByteBufCodecs.UUID, AstralSatchelItem.MergePair::second,
            AstralSatchelItem.MergePair::new
    );

    public static final StreamCodec<ByteBuf, C2SMergeAstralSatchelItems> STREAM_CODEC = StreamCodec.of((buf, packet) -> {
        ByteBufUtils.writeVarInt(buf, packet.getPairs().size(), 5);

        for (var pair : packet.getPairs())
            PAIR_CODEC.encode(buf, pair);
    }, buf -> {
        var size = ByteBufUtils.readVarInt(buf, 5);

        if (size < 0 || size > MAX_PAIRS)
            throw new DecoderException(size + " elements exceeded max size of: " + MAX_PAIRS);

        var pairs = new ArrayList<AstralSatchelItem.MergePair>(size);

        for (var i = 0; i < size; i++)
            pairs.add(PAIR_CODEC.decode(buf));

        return new C2SMergeAstralSatchelItems(pairs);
    });

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> AstralSatchelItem.merge(ctx.player(), this.getPairs()));
    }
}
