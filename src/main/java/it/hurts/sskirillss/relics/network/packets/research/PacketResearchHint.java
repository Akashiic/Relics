package it.hurts.sskirillss.relics.network.packets.research;

import net.minecraft.network.play.server.S29PacketSoundEffect;

import it.hurts.sskirillss.relics.utils.mc.ChatUtils;
import com.google.common.collect.Multimap;
import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.init.RelicsSounds;
import it.hurts.sskirillss.relics.utils.EntityUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.util.EnumChatFormatting;
import it.hurts.sskirillss.relics.utils.mc.Component;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayerMP;
import java.util.Random;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.network.IPayloadContext;

import java.util.Map;

@Data
@AllArgsConstructor
public class PacketResearchHint implements CustomPacketPayload {
    private final int container;
    private final int slot;
    private final String ability;
    private final int amount;

    public static final Type<PacketResearchHint> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "research_hint"));

    public static final StreamCodec<ByteBuf, PacketResearchHint> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, PacketResearchHint::getContainer,
            ByteBufCodecs.INT, PacketResearchHint::getSlot,
            ByteBufCodecs.STRING_UTF8, PacketResearchHint::getAbility,
            ByteBufCodecs.INT, PacketResearchHint::getAmount,
            PacketResearchHint::new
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

            // The amount comes from the client: a negative or huge one made the cost negative and paid the player.
            var schemaSize = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getTemplate().getResearchTemplate().getLinks().size();

            if (amount < 1 || amount > Math.max(1, schemaSize))
                return;

            int cost = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().getHintPlayerExperienceCost() * amount;

            if (EntityUtils.getPlayerTotalExperience(player) < cost)
                return;

            EntityUtils.giveExperiencePoints(player, -cost);

            research(player, stack, amount);

            if (relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().isComplete()) {
                relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability).getResearchData().setResearched(true);

                player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(RelicsSounds.FINISH_RESEARCH.getName(), player.posX, player.posY, player.posZ, 1F, 1F));
            } else
                player.playerNetServerHandler.sendPacket(new S29PacketSoundEffect(RelicsSounds.CONNECT_STARS.getName(), player.posX, player.posY, player.posZ, 0.75F, 0.75F + random.nextFloat() * 0.5F));

            try {
                player.openContainer.getSlot(slot).putStack(stack);
            } catch (Exception e) {
                e.printStackTrace();

                causeError(player);
            }
        });
    }

    public void research(EntityLivingBase entity, ItemStack stack, int amount) {
        if (stack == null || !(stack.getItem() instanceof IRelicItem relic))
            return;

        var abilityData = relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData(ability);
        var template = abilityData.getTemplate();

        if (template == null)
            return;

        Multimap<Integer, Integer> pattern = template.getResearchTemplate().getLinks();
        Multimap<Integer, Integer> links = abilityData.getResearchData().getLinks();

        int iteration = 0;

        for (Map.Entry<Integer, Integer> entry : links.entries()) {
            Integer start = entry.getKey();
            Integer end = entry.getValue();

            if (!(pattern.containsEntry(start, end) || pattern.containsEntry(end, start))) {
                abilityData.getResearchData().removeLink(start, end);

                if (++iteration >= amount)
                    break;
            }
        }

        iteration = 0;

        for (Map.Entry<Integer, Integer> entry : pattern.entries()) {
            Integer start = entry.getKey();
            Integer end = entry.getValue();

            if (!(links.containsEntry(start, end) || links.containsEntry(end, start))) {
                relic.getRelicData(entity, stack).getAbilitiesData().getAbilityData(ability).getResearchData().addLink(start, end);

                if (++iteration >= amount)
                    break;
            }
        }
    }

    private static void causeError(EntityPlayer player) {
        ChatUtils.send(player, Component.translatable("info.relics.researching.wrong_container").withStyle(EnumChatFormatting.RED), false);

        player.closeScreen();
    }
}
