package it.hurts.sskirillss.relics.network.packets.abilities;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.relic_containers.RelicStackResolver;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.events.relic.abilities.synergy.SynergyModeSwitchEvent;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.utils.mc.EventUtils;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class C2SSwitchSynergyMode implements CustomPacketPayload {
    private final String source;
    private final int slot;
    private final String identifier;
    private final String synergy;
    private final String mode;

    public static final Type<C2SSwitchSynergyMode> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "abilities/switch_synergy_mode"));

    public static final StreamCodec<ByteBuf, C2SSwitchSynergyMode> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, C2SSwitchSynergyMode::getSource,
            ByteBufCodecs.INT, C2SSwitchSynergyMode::getSlot,
            ByteBufCodecs.STRING_UTF8, C2SSwitchSynergyMode::getIdentifier,
            ByteBufCodecs.STRING_UTF8, C2SSwitchSynergyMode::getSynergy,
            ByteBufCodecs.STRING_UTF8, C2SSwitchSynergyMode::getMode,
            C2SSwitchSynergyMode::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var stack = this.resolveStack(player);

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic))
                return;

            var synergyData = relic.getRelicData(player, stack).getAbilitiesData().getSynergyData(this.synergy);

            if (synergyData == null || !synergyData.isUnlocked() || !synergyData.getTemplate().getModes().contains(this.mode))
                return;

            var event = new SynergyModeSwitchEvent(player, stack, this.synergy, synergyData.getMode(), this.mode);

            EventUtils.post(event);

            if (!event.isCanceled())
                synergyData.setMode(event.getToMode());
        });
    }

    private ItemStack resolveStack(net.minecraft.entity.player.EntityPlayer player) {
        return RelicStackResolver.resolve(player, this.source, this.slot);
    }
}
