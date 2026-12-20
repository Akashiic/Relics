package it.hurts.sskirillss.relics.network.packets.description.ability;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.relic.abilities.ability.AbilityModeSwitchEvent;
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
public class C2SChangeAbilityMode implements CustomPacketPayload, IRelicValidator {
    private final int container;
    private final int slot;
    private final String ability;
    private final String mode;

    public static final Type<C2SChangeAbilityMode> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "description/ability/change_mode"));

    public static final StreamCodec<ByteBuf, C2SChangeAbilityMode> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SChangeAbilityMode::getContainer,
            ByteBufCodecs.INT, C2SChangeAbilityMode::getSlot,
            ByteBufCodecs.STRING_UTF8, C2SChangeAbilityMode::getAbility,
            ByteBufCodecs.STRING_UTF8, C2SChangeAbilityMode::getMode,
            C2SChangeAbilityMode::new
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

            var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(this.getAbility());

            // The mode comes from the client: only one the ability has.
            if (abilityData.getTemplate() == null || !abilityData.getTemplate().getModes().contains(this.getMode()))
                return;

            var event = new AbilityModeSwitchEvent(player, stack, this.getAbility(), abilityData.getMode(), this.getMode());

            EventUtils.post(event);

            if (!event.isCanceled())
                abilityData.setMode(event.getToMode());

            try {
                player.openContainer.getSlot(this.getSlot()).putStack(stack);
            } catch (Exception e) {
                e.printStackTrace();

                this.causeError(player);
            }
        });
    }
}
