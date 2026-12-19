package it.hurts.sskirillss.relics.compat.minecraft;

import it.hurts.sskirillss.relics.Relics;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingApi;
import it.hurts.sskirillss.relics.api.relics.abilities.targeting.AbilityTargetingTeamProvider;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.util.ResourceLocation;

/**
 * Vanilla scoreboard teams.
 */
public class MinecraftTargetingProvider implements AbilityTargetingTeamProvider {
    public static void register() {
        AbilityTargetingApi.registerTeamProvider(new ResourceLocation(Relics.MODID, "minecraft"), new MinecraftTargetingProvider());
    }

    @Override
    public boolean areAllied(Entity source, Entity target) {
        return source instanceof EntityLivingBase sourceLiving && target instanceof EntityLivingBase targetLiving
                && (sourceLiving.isOnSameTeam(targetLiving) || targetLiving.isOnSameTeam(sourceLiving));
    }

    @Override
    public boolean hasTeam(Entity entity) {
        return entity instanceof EntityLivingBase living && living.getTeam() != null;
    }
}
