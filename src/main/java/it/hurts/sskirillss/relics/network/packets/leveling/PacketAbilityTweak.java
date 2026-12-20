package it.hurts.sskirillss.relics.network.packets.leveling;

import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.abilities.AbilityTemplate;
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
public class PacketAbilityTweak implements CustomPacketPayload {
    private final int container;
    private final int slot;
    private final String ability;
    private final Operation operation;
    private final boolean withShift;

    public PacketAbilityTweak(int container, int slot, String ability, Operation operation) {
        this(container, slot, ability, operation, false);
    }

    public static final CustomPacketPayload.Type<PacketAbilityTweak> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "relic_tweak"));

    public static final StreamCodec<ByteBuf, PacketAbilityTweak> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PacketAbilityTweak::getContainer,
            ByteBufCodecs.INT, PacketAbilityTweak::getSlot,
            ByteBufCodecs.STRING_UTF8, PacketAbilityTweak::getAbility,
            ByteBufCodecs.idMapper(Operation.BY_ID, Operation::getId), PacketAbilityTweak::getOperation,
            ByteBufCodecs.BOOL, PacketAbilityTweak::isWithShift,
            PacketAbilityTweak::new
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

            var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability);
            AbilityTemplate entry = abilityData.getTemplate();

            if (entry == null)
                return;

            // OMG why it works like this D:
            if (!switch (operation) {
                case UPGRADE -> {
                    boolean result = false;

                    if (withShift)
                        for (; ; )
                            if (abilityData.upgrade())
                                result = true;
                            else break;
                    else
                        result = abilityData.upgrade();

                    yield result;
                }
                case REROLL -> {
                    boolean result = false;

                    if (withShift)
                        while (abilityData.calculateQuality() != abilityData.getMaxQuality() && abilityData.reroll())
                            result = true;
                    else
                        result = abilityData.reroll();

                    yield result;
                }
                case RESET -> abilityData.reset();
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
        RESET(0),
        UPGRADE(1),
        REROLL(2);

        public static final IntFunction<Operation> BY_ID = ByIdMap.continuous(Operation::getId, Operation.values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final int id;
    }
}
