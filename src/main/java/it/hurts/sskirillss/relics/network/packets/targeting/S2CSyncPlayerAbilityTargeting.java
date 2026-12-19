package it.hurts.sskirillss.relics.network.packets.targeting;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.AbilityTargetingComponent;
import it.hurts.sskirillss.relics.api.relics.PlayerAbilityTargetingComponent;
import it.hurts.sskirillss.relics.init.RelicsAttachments;
import lombok.AllArgsConstructor;
import lombok.Data;
import net.minecraft.client.Minecraft;
import it.hurts.sskirillss.relics.misc.codec.ByteBufCodecs;
import it.hurts.sskirillss.relics.misc.codec.StreamCodec;
import it.hurts.sskirillss.relics.network.CustomPacketPayload;
import net.minecraft.util.ResourceLocation;
import net.minecraft.entity.player.EntityPlayer;
import cpw.mods.fml.relauncher.Side;
import cpw.mods.fml.relauncher.SideOnly;
import it.hurts.sskirillss.relics.network.IPayloadContext;

import java.util.HashMap;
import java.util.Map;

@Data
@AllArgsConstructor
public class S2CSyncPlayerAbilityTargeting implements CustomPacketPayload {
    private final int entityId;
    private final Map<String, AbilityTargetingComponent> abilities;

    public static final Type<S2CSyncPlayerAbilityTargeting> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "sync_player_ability_targeting"));

    private static final StreamCodec<ByteBuf, Map<String, Boolean>> TARGETING_OPTIONS_CODEC =
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.BOOL);

    private static final StreamCodec<ByteBuf, AbilityTargetingComponent> TARGETING_COMPONENT_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, TARGETING_OPTIONS_CODEC), AbilityTargetingComponent::getModes,
            AbilityTargetingComponent::new
    );

    public static final StreamCodec<ByteBuf, S2CSyncPlayerAbilityTargeting> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CSyncPlayerAbilityTargeting::getEntityId,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, TARGETING_COMPONENT_CODEC), S2CSyncPlayerAbilityTargeting::getAbilities,
            S2CSyncPlayerAbilityTargeting::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> this.doSync(this.entityId, this.abilities));
    }

    @SideOnly(Side.CLIENT)
    private void doSync(int entityId, Map<String, AbilityTargetingComponent> abilities) {
        var minecraft = Minecraft.getMinecraft();
        var level = minecraft.theWorld;
        var entity = level == null ? null : level.getEntityByID(entityId);
        var player = entity instanceof EntityPlayer foundPlayer ? foundPlayer : null;

        if (player == null && minecraft.thePlayer != null && minecraft.thePlayer.getEntityId() == entityId)
            player = minecraft.thePlayer;

        if (player == null)
            return;

        RelicsAttachments.PLAYER_ABILITY_TARGETING.set(player, PlayerAbilityTargetingComponent.builder().abilities(abilities).build());
    }
}
