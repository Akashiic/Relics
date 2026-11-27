package it.hurts.sskirillss.relics.network.packets.abilities;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.relic_containers.RelicStackResolver;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.IRelicItem;
import it.hurts.sskirillss.relics.api.relics.abilities.activation.AbilityActivationStage;
import lombok.AllArgsConstructor;
import lombok.Data;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.item.ItemStack;
import it.hurts.sskirillss.relics.network.IPayloadContext;

@Data
@AllArgsConstructor
public class C2SActivateAbility implements CustomPacketPayload {
    private final String source;
    private final int slot;
    private final String identifier;
    private final String ability;
    private final AbilityActivationStage stage;

    public static final Type<C2SActivateAbility> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "abilities/activate"));

    public static final StreamCodec<ByteBuf, C2SActivateAbility> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.STRING_UTF8, C2SActivateAbility::getSource,
            ByteBufCodecs.INT, C2SActivateAbility::getSlot,
            ByteBufCodecs.STRING_UTF8, C2SActivateAbility::getIdentifier,
            ByteBufCodecs.STRING_UTF8, C2SActivateAbility::getAbility,
            ByteBufCodecs.idMapper(AbilityActivationStage.BY_ID, AbilityActivationStage::getId), C2SActivateAbility::getStage,
            C2SActivateAbility::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> {
            var player = ctx.player();
            var stack = resolveStack(player);

            if (stack == null || !(stack.getItem() instanceof IRelicItem relic))
                return;

            var abilityData = relic.getRelicData(player, stack).getAbilitiesData().getAbilityData(this.ability);

            if (abilityData != null)
                abilityData.activate(player, this.stage);
        });
    }

    private ItemStack resolveStack(net.minecraft.entity.player.EntityPlayer player) {
        return RelicStackResolver.resolve(player, this.source, this.slot);
    }
}
