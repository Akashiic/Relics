package it.hurts.sskirillss.relics.api.relics.abilities.targeting;

import net.minecraft.entity.Entity;

public interface AbilityTargetingTeamProvider {
    boolean areAllied(Entity source, Entity target);

    default boolean hasTeam(Entity entity) {
        return false;
    }
}
