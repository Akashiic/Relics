package it.hurts.sskirillss.relics.network.packets.description.ability;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.network.packets.description.IRelicValidator;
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
public class C2SPacketAbilityUnlock implements CustomPacketPayload, IRelicValidator {
    private final int container;
    private final int slot;
    private final String ability;
    private final int unlocks;

    public static final CustomPacketPayload.Type<C2SPacketAbilityUnlock> TYPE = new CustomPacketPayload.Type<>(new ResourceLocation(Relics.MODID, "ability_unlock"));

    public static final StreamCodec<ByteBuf, C2SPacketAbilityUnlock> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SPacketAbilityUnlock::getContainer,
            ByteBufCodecs.INT, C2SPacketAbilityUnlock::getSlot,
            ByteBufCodecs.STRING_UTF8, C2SPacketAbilityUnlock::getAbility,
            ByteBufCodecs.INT, C2SPacketAbilityUnlock::getUnlocks,
            C2SPacketAbilityUnlock::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();

            if (player.openContainer.windowId != container) {
                this.causeError(player);

                return;
            }

            var stack = DescriptionUtils.gatherRelicStack(player, slot);

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic)) {
                this.causeError(player);

                return;
            }

            var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(ability);

            // The client sends the count it wants: take one step only, and only while the lock may be broken (upstream set
            // the value as sent, so a crafted packet unlocked an ability below its level in one go).
            if (abilityData.getTemplate() == null || !abilityData.mayUnlock() || unlocks <= abilityData.getLockData().getUnlocks())
                return;

            abilityData.getLockData().addUnlocks(1);

            try {
                player.openContainer.getSlot(slot).putStack(stack);
            } catch (Exception e) {
                e.printStackTrace();

                this.causeError(player);
            }
        });
    }
}