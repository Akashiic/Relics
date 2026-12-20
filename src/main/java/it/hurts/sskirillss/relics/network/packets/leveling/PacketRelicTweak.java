package it.hurts.sskirillss.relics.network.packets.leveling;

import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.ByIdMap;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.network.IPayloadContext;

import java.util.function.IntFunction;

@Data
@AllArgsConstructor
public class PacketRelicTweak implements CustomPacketPayload {
    private final int container;
    private final int slot;
    private final Operation operation;
    private final boolean withShift;

    public PacketRelicTweak(int container, int slot, String ability, Operation operation) {
        this(container, slot, operation, false);
    }

    public static final Type<PacketRelicTweak> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "ability_tweak"));

    public static final StreamCodec<ByteBuf, PacketRelicTweak> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PacketRelicTweak::getContainer,
            ByteBufCodecs.INT, PacketRelicTweak::getSlot,
            ByteBufCodecs.idMapper(Operation.BY_ID, Operation::getId), PacketRelicTweak::getOperation,
            ByteBufCodecs.BOOL, PacketRelicTweak::isWithShift,
            PacketRelicTweak::new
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

            if (!switch (operation) {
                case RANKUP -> relic.getRelicData(player, stack).getLevelingData().rankup();
            }) return;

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

    @Getter
    @AllArgsConstructor
    public enum Operation {
        RANKUP(0);

        public static final IntFunction<Operation> BY_ID = ByIdMap.continuous(Operation::getId, Operation.values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final int id;
    }
}