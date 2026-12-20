package it.hurts.sskirillss.relics.network.packets.research;

import io.netty.buffer.ByteBuf;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.PlayerResearchComponent;
import it.hurts.sskirillss.relics.api.relics.ResearchComponent;
import it.hurts.sskirillss.relics.client.screen.description.ability.AbilityDescriptionScreen;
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
public class S2CSyncPlayerResearch implements CustomPacketPayload {
    private final int entityId;
    private final Map<String, ResearchComponent> research;

    public static final Type<S2CSyncPlayerResearch> TYPE = new Type<>(new ResourceLocation(Relics.MODID, "sync_player_research"));

    private static final StreamCodec<ByteBuf, ResearchComponent> RESEARCH_COMPONENT_CODEC = StreamCodec.composite(
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, ByteBufCodecs.collection(java.util.ArrayList::new, ByteBufCodecs.INT)), ResearchComponent::getLinks,
            ByteBufCodecs.BOOL, ResearchComponent::isResearched,
            ByteBufCodecs.BOOL, ResearchComponent::isLockOpen,
            ResearchComponent::new
    );

    public static final StreamCodec<ByteBuf, S2CSyncPlayerResearch> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CSyncPlayerResearch::getEntityId,
            ByteBufCodecs.map(HashMap::new, ByteBufCodecs.STRING_UTF8, RESEARCH_COMPONENT_CODEC), S2CSyncPlayerResearch::getResearch,
            S2CSyncPlayerResearch::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public void handle(IPayloadContext ctx) {
        ctx.enqueueWork(() -> this.doSync(this.entityId, this.research));
    }

    @SideOnly(Side.CLIENT)
    private void doSync(int entityId, Map<String, ResearchComponent> research) {
        var minecraft = Minecraft.getMinecraft();
        var level = minecraft.theWorld;
        var entity = level == null ? null : level.getEntityByID(entityId);
        var player = entity instanceof EntityPlayer foundPlayer ? foundPlayer : null;

        if (player == null && minecraft.thePlayer != null && minecraft.thePlayer.getEntityId() == entityId)
            player = minecraft.thePlayer;

        if (player == null)
            return;

        RelicsAttachments.PLAYER_RESEARCH.set(player, PlayerResearchComponent.builder().research(research).build());

        if (player == minecraft.thePlayer && minecraft.currentScreen instanceof AbilityDescriptionScreen screen)
            screen.onResearchSync();
    }
}
