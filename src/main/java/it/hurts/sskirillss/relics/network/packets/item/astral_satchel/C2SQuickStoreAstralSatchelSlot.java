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
public class C2SQuickStoreAstralSatchelSlot implements CustomPacketPayload {
    private final int slot;
    private final boolean secondary;

    public static final Type<C2SQuickStoreAstralSatchelSlot> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "astral_satchel/quick_store_slot"));

    public static final StreamCodec<ByteBuf, C2SQuickStoreAstralSatchelSlot> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SQuickStoreAstralSatchelSlot::getSlot,
            ByteBufCodecs.BOOL, C2SQuickStoreAstralSatchelSlot::isSecondary,
            C2SQuickStoreAstralSatchelSlot::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var menu = player.openContainer;

            if (this.getSlot() < 0 || this.getSlot() >= menu.inventorySlots.size())
                return;

            AstralSatchelItem.quickClick(player, menu, (net.minecraft.inventory.Slot) menu.inventorySlots.get(this.getSlot()), this.isSecondary() ? ClickAction.SECONDARY : ClickAction.PRIMARY, true);
        });
    }
}
