package it.hurts.sskirillss.relics.network;

import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticles;
import it.hurts.sskirillss.relics.network.packets.research.S2CSyncPlayerResearch;
import it.hurts.sskirillss.relics.network.packets.targeting.S2CSyncPlayerAbilityTargeting;

/**
 * Registration list of every Relics payload (order defines wire ids; keep it identical on both sides).
 */
public final class RelicsPayloads {
    private RelicsPayloads() {
    }

    static void register() {
        NetworkHandler.playToClient(S2CSpawnParticles.TYPE, S2CSpawnParticles.STREAM_CODEC, S2CSpawnParticles::handle);
        NetworkHandler.playToClient(S2CSyncPlayerResearch.TYPE, S2CSyncPlayerResearch.STREAM_CODEC, S2CSyncPlayerResearch::handle);
        NetworkHandler.playToClient(S2CSyncPlayerAbilityTargeting.TYPE, S2CSyncPlayerAbilityTargeting.STREAM_CODEC, S2CSyncPlayerAbilityTargeting::handle);
    }
}
