package it.hurts.sskirillss.relics.network;

import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticles;
import it.hurts.sskirillss.relics.network.packets.abilities.C2SActivateAbility;
import it.hurts.sskirillss.relics.network.packets.abilities.C2SSwitchSynergyMode;
import it.hurts.sskirillss.relics.network.packets.research.S2CSyncPlayerResearch;
import it.hurts.sskirillss.relics.network.packets.sync.S2CSyncPotionIds;
import it.hurts.sskirillss.relics.network.packets.targeting.S2CSyncPlayerAbilityTargeting;

/**
 * Registration list of every Relics payload (order defines wire ids; keep it identical on both sides).
 */
public final class RelicsPayloads {
    private RelicsPayloads() {
    }

    static void register() {
        NetworkHandler.playToServer(C2SActivateAbility.TYPE, C2SActivateAbility.STREAM_CODEC, C2SActivateAbility::handle);
        NetworkHandler.playToServer(C2SSwitchSynergyMode.TYPE, C2SSwitchSynergyMode.STREAM_CODEC, C2SSwitchSynergyMode::handle);
        NetworkHandler.playToClient(S2CSyncPotionIds.TYPE, S2CSyncPotionIds.STREAM_CODEC, S2CSyncPotionIds::handle);
        NetworkHandler.playToClient(S2CSpawnParticles.TYPE, S2CSpawnParticles.STREAM_CODEC, S2CSpawnParticles::handle);
        NetworkHandler.playToClient(S2CSyncPlayerResearch.TYPE, S2CSyncPlayerResearch.STREAM_CODEC, S2CSyncPlayerResearch::handle);
        NetworkHandler.playToClient(S2CSyncPlayerAbilityTargeting.TYPE, S2CSyncPlayerAbilityTargeting.STREAM_CODEC, S2CSyncPlayerAbilityTargeting::handle);
    }
}
