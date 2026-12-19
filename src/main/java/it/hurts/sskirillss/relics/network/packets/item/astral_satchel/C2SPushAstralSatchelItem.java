package it.hurts.sskirillss.relics.network.packets.item.astral_satchel;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.utility.ClickAction;
import it.hurts.sskirillss.relics.items.AstralSatchelItem;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import it.hurts.sskirillss.relics.utils.mc.Vec3;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.util.ResourceLocation;
import org.joml.Vector3f;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Data
@AllArgsConstructor
public class C2SPushAstralSatchelItem implements CustomPacketPayload {
    private final UUID id;
    private final Vector3f direction;

    public static final Type<C2SPushAstralSatchelItem> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/push_item"));

    public static final StreamCodec<ByteBuf, C2SPushAstralSatchelItem> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.UUID, C2SPushAstralSatchelItem::getId,
            ByteBufCodecs.VECTOR3F, C2SPushAstralSatchelItem::getDirection,
            C2SPushAstralSatchelItem::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> AstralSatchelItem.push(ctx.player(), this.getId(), new Vec3(this.getDirection())));
    }
}
