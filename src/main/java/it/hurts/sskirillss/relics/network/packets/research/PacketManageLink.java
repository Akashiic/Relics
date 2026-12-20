package it.hurts.sskirillss.relics.network.packets.research;

import net.minecraft.network.play.server.S29PacketSoundEffect;

import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayerMP;
import it.hurts.sskirillss.relics.utils.mc.ByIdMap;
import java.util.Random;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.network.IPayloadContext;

import java.util.function.IntFunction;

@Data
@AllArgsConstructor
public class PacketManageLink implements CustomPacketPayload {
    private final int container;
    private final int slot;
    private final String ability;
    private final Operation operation;
    private final int from;
    private final int to;

    public static final Type<PacketManageLink> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "manage_link"));

    public static final StreamCodec<ByteBuf, PacketManageLink> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PacketManageLink::getContainer,
            ByteBufCodecs.INT, PacketManageLink::getSlot,
            ByteBufCodecs.STRING_UTF8, PacketManageLink::getAbility,
            ByteBufCodecs.idMapper(Operation.BY_ID, Operation::getId), PacketManageLink::getOperation,
            ByteBufCodecs.INT, PacketManageLink::getFrom,
            ByteBufCodecs.INT, PacketManageLink::getTo,
            PacketManageLink::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            if (ctx.player().worldObj.isRemote)
                return;

            EntityPlayerMP player = (EntityPlayerMP) ctx.player();

            if (player.openContainer.windowId != container) {
                causeError(player);

                return;
            }

            ItemStack stack = DescriptionUtils.gatherRelicStack(player, slot);

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic)) {
                causeError(player);

                return;
            }

            Random random = player.getRNG();

            switch (operation) {
                case ADD -> {
                    relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().addLink(from, to);

                    if (relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().isComplete()) {
                        relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().setResearched(true);

                        player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(RelicsSounds.FINISH_RESEARCH.getName(), player.posX, player.posY, player.posZ, 0.75F, 1F));
                    } else
                        player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(RelicsSounds.CONNECT_STARS.getName(), player.posX, player.posY, player.posZ, 0.75F, 0.75F + random.nextFloat() * 0.5F));
                }
                case REMOVE -> relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().removeLink(from, to);
            }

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
        ADD(0),
        REMOVE(1);

        public static final IntFunction<Operation> BY_ID = ByIdMap.continuous(Operation::getId, Operation.values(), ByIdMap.OutOfBoundsStrategy.ZERO);

        private final int id;
    }
}