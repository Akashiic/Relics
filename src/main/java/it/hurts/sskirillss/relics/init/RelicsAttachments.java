package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.api.relics.PlayerAbilityTargetingComponent;
import it.hurts.sskirillss.relics.api.relics.PlayerResearchComponent;
import it.hurts.sskirillss.relics.utils.attachment.AttachmentType;
import it.hurts.sskirillss.relics.utils.attachment.RelicsEntityData;

import it.hurts.sskirillss.relics.misc.codec.Codec;
import net.minecraft.util.ResourceLocation;

import java.util.Map;

public class RelicsAttachments {
    public static final AttachmentType<PlayerResearchComponent> PLAYER_RESEARCH = RelicsEntityData.register(
            AttachmentType.builder("player_research", () -> PlayerResearchComponent.EMPTY)
                    .serialize(PlayerResearchComponent.CODEC)
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<PlayerAbilityTargetingComponent> PLAYER_ABILITY_TARGETING = RelicsEntityData.register(
            AttachmentType.builder("player_ability_targeting", () -> PlayerAbilityTargetingComponent.EMPTY)
                    .serialize(PlayerAbilityTargetingComponent.CODEC)
                    .copyOnDeath()
                    .build());

    public static final AttachmentType<Map<ResourceLocation, Long>> PLAYER_RANK_POINTS = RelicsEntityData.register(
            AttachmentType.<Map<ResourceLocation, Long>>builder("player_rank_points_by_relic", Map::of)
                    .serialize(Codec.unboundedMap(Codec.STRING.xmap(ResourceLocation::new, ResourceLocation::toString), Codec.LONG).optionalFieldOf("points", Map.of()).codec())
                    .copyOnDeath()
                    .build());

    // ASTRAL_SATCHEL_STATE (non-persistent) is kept by AstralSatchelItem#getState.

    public static void register() {
        // Class loading registers the attachment types above.
    }
}
