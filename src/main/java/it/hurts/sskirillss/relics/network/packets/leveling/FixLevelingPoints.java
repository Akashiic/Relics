package it.hurts.sskirillss.relics.network.packets.leveling;

import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
@Deprecated(forRemoval = true)
public class FixLevelingPoints implements CustomPacketPayload {
    private final int container;
    private final int slot;

    public static final Type<FixLevelingPoints> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "fix_leveling_points"));

    public static final StreamCodec<ByteBuf, FixLevelingPoints> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, FixLevelingPoints::getContainer,
            ByteBufCodecs.INT, FixLevelingPoints::getSlot,
            FixLevelingPoints::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            EntityPlayer player = ctx.player();

            if (player.openContainer.windowId != container) {
                causeError(player);

                return;
            }

            ItemStack stack = DescriptionUtils.gatherRelicStack(player, slot);

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic)) {
                causeError(player);

                return;
            }

            var relicData = relic.getRelicData(player, stack);

            if (!relicData.getLevelingData().isPointsMismatch())
                return;

            relicData.getLevelingData().setPoints(relicData.getLevelingData().getLevel());

            for (var data : relicData.getTemplate().getAbilities().getAbilities().values())
                relicData.getAbilitiesData().getAbilityData(data.getId()).setLevel(0);

            try {
                player.openContainer.getSlot(slot).putStack(stack);
            } catch (Exception e) {
                e.printStackTrace();

                causeError(player);
            }
        });
    }

    private static void causeError(EntityPlayer player) {
        ChatUtils.send(player, Component.translatable("info.relics.researching.wrong_container").withStyle(EnumChatFormatting.RED), false);

        player.closeScreen();
    }
}
