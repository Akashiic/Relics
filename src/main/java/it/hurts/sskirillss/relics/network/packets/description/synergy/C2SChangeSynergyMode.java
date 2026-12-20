package it.hurts.sskirillss.relics.network.packets.description.synergy;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.relic.abilities.synergy.SynergyModeSwitchEvent;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.client.screen.description.misc.DescriptionUtils;
import it.hurts.sskirillss.relics.network.packets.description.IRelicValidator;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import it.hurts.sskirillss.relics.utils.mc.EventUtils;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class C2SChangeSynergyMode implements CustomPacketPayload, IRelicValidator {
    private final int container;
    private final int slot;
    private final String synergy;
    private final String mode;

    public static final Type<C2SChangeSynergyMode> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "description/synergy/change_mode"));

    public static final StreamCodec<ByteBuf, C2SChangeSynergyMode> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SChangeSynergyMode::getContainer,
            ByteBufCodecs.INT, C2SChangeSynergyMode::getSlot,
            ByteBufCodecs.STRING_UTF8, C2SChangeSynergyMode::getSynergy,
            ByteBufCodecs.STRING_UTF8, C2SChangeSynergyMode::getMode,
            C2SChangeSynergyMode::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();

            if (player.openContainer.windowId != this.getContainer()) {
                this.causeError(player);

                return;
            }

            var stack = DescriptionUtils.gatherRelicStack(player, this.getSlot());

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic)) {
                this.causeError(player);

                return;
            }

            var synergyData = relic.getRelicData(player, stack).getAbilitiesData().getSynergyData(this.getSynergy());

            if (synergyData == null || !synergyData.isUnlocked())
                return;

            var event = new SynergyModeSwitchEvent(player, stack, this.getSynergy(), synergyData.getMode(), this.getMode());

            EventUtils.post(event);

            if (!event.isCanceled())
                synergyData.setMode(event.getToMode());

            try {
                player.openContainer.getSlot(this.getSlot()).putStack(stack);
            } catch (Exception e) {
                e.printStackTrace();

                this.causeError(player);
            }
        });
    }
}
