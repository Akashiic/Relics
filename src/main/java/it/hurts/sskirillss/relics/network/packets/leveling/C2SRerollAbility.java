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

public record C2SRerollAbility(int container, int slot, Item item, String ability, boolean wasMaxQuality, boolean repeat) implements CustomPacketPayload {
    public static final Type<C2SRerollAbility> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "reroll_ability"));
    public static final StreamCodec<ByteBuf, C2SRerollAbility> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, C2SRerollAbility::container,
            ByteBufCodecs.VAR_INT, C2SRerollAbility::slot,
            ByteBufCodecs.ITEM, C2SRerollAbility::item,
            ByteBufCodecs.STRING_UTF8, C2SRerollAbility::ability,
            ByteBufCodecs.BOOL, C2SRerollAbility::wasMaxQuality,
            ByteBufCodecs.BOOL, C2SRerollAbility::repeat,
            C2SRerollAbility::new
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

            var data = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability);

            if (data == null || data.isMaxQuality() != wasMaxQuality || !data.reroll())
                return;

            while (repeat && !wasMaxQuality && !data.isMaxQuality()) {
                if (!data.reroll())
                    break;
            }

            source.putStack(stack);
        });
    }
}
