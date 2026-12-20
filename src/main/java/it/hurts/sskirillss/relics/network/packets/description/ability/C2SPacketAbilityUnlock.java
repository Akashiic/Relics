package it.hurts.sskirillss.relics.network.packets.description.ability;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import it.hurts.sskirillss.relics.network.IPayloadContext;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.item.Item;
import net.minecraft.util.ResourceLocation;

public record C2SPacketAbilityUnlock(int container, int slot, Item item, String ability) implements CustomPacketPayload {
    public static final Type<C2SPacketAbilityUnlock> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "ability_unlock"));

    public static final StreamCodec<ByteBuf, C2SPacketAbilityUnlock> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, C2SPacketAbilityUnlock::container,
            ByteBufCodecs.VAR_INT, C2SPacketAbilityUnlock::slot,
            ByteBufCodecs.ITEM, C2SPacketAbilityUnlock::item,
            ByteBufCodecs.STRING_UTF8, C2SPacketAbilityUnlock::ability,
            C2SPacketAbilityUnlock::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = (EntityPlayerMP) ctx.player();
            var source = DescriptionUtils.getActionSlot(player, container, slot);

            if (source == null || source.getStack().getItem() != item || !(item instanceof IRelicItem relic))
                return;

            var data = relic.getRelicData(player, source.getStack()).getAbilitiesData().getAbilityData(ability);

            if (data != null && data.mayUnlock())
                data.getResearchData().setLockOpen(true);
        });
    }
}
