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
public class S2CAstralSatchelMotion implements CustomPacketPayload {
    private final UUID id;
    private final List<Vec3> path;
    private final boolean thrown;

    public static final Type<S2CAstralSatchelMotion> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/motion"));

    public static final StreamCodec<ByteBuf, S2CAstralSatchelMotion> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.UUID, S2CAstralSatchelMotion::getId,
            ByteBufCodecs.<ByteBuf, Vec3>list().apply(ByteBufCodecs.VECTOR3F.map(Vec3::new, Vec3::toVector3f)), S2CAstralSatchelMotion::getPath,
            ByteBufCodecs.BOOL, S2CAstralSatchelMotion::isThrown,
            S2CAstralSatchelMotion::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> it.hurts.sskirillss.relics.client.astral.AstralMotion.onMotion(this.getId(), this.getPath(), this.isThrown()));
    }
}
