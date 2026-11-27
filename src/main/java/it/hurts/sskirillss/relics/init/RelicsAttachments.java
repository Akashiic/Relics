package it.hurts.sskirillss.relics.init;

import it.hurts.sskirillss.relics.api.relics.PlayerAbilityTargetingComponent;
import it.hurts.sskirillss.relics.api.relics.PlayerResearchComponent;
import it.hurts.sskirillss.relics.utils.attachment.AttachmentType;
import it.hurts.sskirillss.relics.utils.attachment.RelicsEntityData;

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

    // PORT-TODO: ASTRAL_SATCHEL_STATE (non-persistent) is added together with AstralSatchelItem.

    public static void register() {
        // Class loading registers the attachment types above.
    }
}
