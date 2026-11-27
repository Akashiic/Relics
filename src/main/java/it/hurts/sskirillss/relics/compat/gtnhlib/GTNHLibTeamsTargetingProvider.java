package it.hurts.sskirillss.relics.compat.gtnhlib;

import com.gtnewhorizon.gtnhlib.teams.TeamManager;
import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingApi;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingTeamProvider;
import it.hurts.sskirillss.relics.utils.TargetingUtils;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.util.ResourceLocation;

import java.util.Optional;
import java.util.UUID;

/**
 * GTNHLib teams (the GTNH replacement for FTB Teams in the upstream mod).
 */
public class GTNHLibTeamsTargetingProvider implements AbilityTargetingTeamProvider {
    public static void register() {
        AbilityTargetingApi.registerTeamProvider(new ResourceLocation(Relics.MODID, "gtnhlib_teams"), new GTNHLibTeamsTargetingProvider());
    }

    @Override
    public boolean areAllied(Entity source, Entity target) {
        var sourcePlayer = getPlayerOrOwnerId(source);
        var targetPlayer = getPlayerOrOwnerId(target);

        if (sourcePlayer.isEmpty() || targetPlayer.isEmpty())
            return false;

        var team = TeamManager.getTeamByPlayer(sourcePlayer.get());

        return team != null && team.isMember(targetPlayer.get());
    }

    @Override
    public boolean hasTeam(Entity entity) {
        var player = getPlayerOrOwnerId(entity);

        return player.isPresent() && TeamManager.getTeamByPlayer(player.get()) != null;
    }

    private static Optional<UUID> getPlayerOrOwnerId(Entity entity) {
        var ownerId = TargetingUtils.getOwningPlayerId(entity);

        if (ownerId.isPresent())
            return ownerId;

        return entity instanceof EntityPlayer ? Optional.of(entity.getUniqueID()) : Optional.empty();
    }
}
