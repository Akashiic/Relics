package it.hurts.sskirillss.relics.network;

import it.hurts.sskirillss.relics.network.packets.item.astral_satchel.*;

import it.hurts.sskirillss.relics.dev.chromatic_aberration.misc.ChromaticAberrationPacket;
import it.hurts.sskirillss.relics.dev.shake.misc.ShakePacket;
import it.hurts.sskirillss.relics.network.packets.S2CSetEntityMotion;
import it.hurts.sskirillss.relics.network.packets.description.ability.C2SPacketAbilityUnlock;
import it.hurts.sskirillss.relics.network.packets.description.ability.C2SChangeAbilityMode;
import it.hurts.sskirillss.relics.network.packets.description.ability.C2SChangeAbilityRankModifier;
import it.hurts.sskirillss.relics.network.packets.description.ability.C2SChangeAbilityEnabled;
import it.hurts.sskirillss.relics.network.packets.description.relic.C2SChangeRelicOptionFlawlessVisual;
import it.hurts.sskirillss.relics.network.packets.description.synergy.C2SChangeSynergyMode;
import it.hurts.sskirillss.relics.network.packets.description.synergy.C2SChangeSynergyRankModifier;
import it.hurts.sskirillss.relics.network.packets.research.PacketManageLink;
import it.hurts.sskirillss.relics.network.packets.research.PacketResearchHint;
import it.hurts.sskirillss.relics.network.packets.leveling.C2SDismantleRelic;
import it.hurts.sskirillss.relics.network.packets.leveling.C2SRankupRelic;
import it.hurts.sskirillss.relics.network.packets.leveling.C2SRerollAbility;
import it.hurts.sskirillss.relics.network.packets.leveling.S2CDismantleResult;
import it.hurts.sskirillss.relics.network.packets.leveling.S2CSyncRankPoints;
import it.hurts.sskirillss.relics.network.packets.targeting.C2SChangeAbilityTargetingOption;
import it.hurts.sskirillss.relics.network.packets.item.roller_skate.C2SCreateSpark;
import it.hurts.sskirillss.relics.network.packets.item.springy_boot.S2CBounceFromSurface;
import it.hurts.sskirillss.relics.network.packets.item.cut_glass_boot.C2SCycleFluid;
import it.hurts.sskirillss.relics.network.packets.item.rider_flute.C2SCycleRiderFluteSlot;
import it.hurts.sskirillss.relics.network.packets.item.shield_of_retaliation.C2SShieldOfRetaliationRelease;
import it.hurts.sskirillss.relics.network.packets.item.kinetic_belt.C2SSetActive;
import it.hurts.sskirillss.relics.network.packets.S2CSpawnParticle;
import it.hurts.sskirillss.relics.network.packets.sync.S2CSyncEntityTargetPacket;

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
        // Description screens (relic, ability, synergy, research)
        NetworkHandler.playToServer(C2SPacketAbilityUnlock.TYPE, C2SPacketAbilityUnlock.STREAM_CODEC, C2SPacketAbilityUnlock::handle);
        NetworkHandler.playToServer(C2SChangeAbilityMode.TYPE, C2SChangeAbilityMode.STREAM_CODEC, C2SChangeAbilityMode::handle);
        NetworkHandler.playToServer(C2SChangeAbilityRankModifier.TYPE, C2SChangeAbilityRankModifier.STREAM_CODEC, C2SChangeAbilityRankModifier::handle);
        NetworkHandler.playToServer(C2SChangeAbilityEnabled.TYPE, C2SChangeAbilityEnabled.STREAM_CODEC, C2SChangeAbilityEnabled::handle);
        NetworkHandler.playToServer(C2SChangeRelicOptionFlawlessVisual.TYPE, C2SChangeRelicOptionFlawlessVisual.STREAM_CODEC, C2SChangeRelicOptionFlawlessVisual::handle);
        NetworkHandler.playToServer(C2SChangeSynergyMode.TYPE, C2SChangeSynergyMode.STREAM_CODEC, C2SChangeSynergyMode::handle);
        NetworkHandler.playToServer(C2SChangeSynergyRankModifier.TYPE, C2SChangeSynergyRankModifier.STREAM_CODEC, C2SChangeSynergyRankModifier::handle);
        NetworkHandler.playToServer(PacketManageLink.TYPE, PacketManageLink.STREAM_CODEC, PacketManageLink::handle);
        NetworkHandler.playToServer(PacketResearchHint.TYPE, PacketResearchHint.STREAM_CODEC, PacketResearchHint::handle);
        NetworkHandler.playToServer(C2SRerollAbility.TYPE, C2SRerollAbility.STREAM_CODEC, C2SRerollAbility::handle);
        NetworkHandler.playToServer(C2SRankupRelic.TYPE, C2SRankupRelic.STREAM_CODEC, C2SRankupRelic::handle);
        NetworkHandler.playToServer(C2SDismantleRelic.TYPE, C2SDismantleRelic.STREAM_CODEC, C2SDismantleRelic::handle);
        NetworkHandler.playToClient(S2CDismantleResult.TYPE, S2CDismantleResult.STREAM_CODEC, S2CDismantleResult::handle);
        NetworkHandler.playToClient(S2CSyncRankPoints.TYPE, S2CSyncRankPoints.STREAM_CODEC, S2CSyncRankPoints::handle);
        NetworkHandler.playToServer(C2SChangeAbilityTargetingOption.TYPE, C2SChangeAbilityTargetingOption.STREAM_CODEC, C2SChangeAbilityTargetingOption::handle);
        NetworkHandler.playToServer(C2SActivateAbility.TYPE, C2SActivateAbility.STREAM_CODEC, C2SActivateAbility::handle);
        NetworkHandler.playToServer(C2SSwitchSynergyMode.TYPE, C2SSwitchSynergyMode.STREAM_CODEC, C2SSwitchSynergyMode::handle);
        NetworkHandler.playToClient(S2CSyncPotionIds.TYPE, S2CSyncPotionIds.STREAM_CODEC, S2CSyncPotionIds::handle);
        NetworkHandler.playToClient(S2CSpawnParticles.TYPE, S2CSpawnParticles.STREAM_CODEC, S2CSpawnParticles::handle);
        NetworkHandler.playToClient(S2CSyncPlayerResearch.TYPE, S2CSyncPlayerResearch.STREAM_CODEC, S2CSyncPlayerResearch::handle);
        NetworkHandler.playToClient(S2CSyncPlayerAbilityTargeting.TYPE, S2CSyncPlayerAbilityTargeting.STREAM_CODEC, S2CSyncPlayerAbilityTargeting::handle);
        NetworkHandler.playToClient(S2CSpawnParticle.TYPE, S2CSpawnParticle.STREAM_CODEC, S2CSpawnParticle::handle);
        NetworkHandler.playToClient(S2CSetEntityMotion.TYPE, S2CSetEntityMotion.STREAM_CODEC, S2CSetEntityMotion::handle);
        NetworkHandler.playToClient(S2CSyncEntityTargetPacket.TYPE, S2CSyncEntityTargetPacket.STREAM_CODEC, S2CSyncEntityTargetPacket::handle);
        NetworkHandler.playToClient(ShakePacket.TYPE, ShakePacket.STREAM_CODEC, ShakePacket::handle);
        NetworkHandler.playToClient(ChromaticAberrationPacket.TYPE, ChromaticAberrationPacket.STREAM_CODEC, ChromaticAberrationPacket::handle);
        NetworkHandler.playToServer(C2SCreateSpark.TYPE, C2SCreateSpark.STREAM_CODEC, C2SCreateSpark::handle);
        NetworkHandler.playToServer(C2SSetActive.TYPE, C2SSetActive.STREAM_CODEC, C2SSetActive::handle);
        NetworkHandler.playToServer(C2SShieldOfRetaliationRelease.TYPE, C2SShieldOfRetaliationRelease.STREAM_CODEC, C2SShieldOfRetaliationRelease::handle);
        NetworkHandler.playToServer(C2SCycleRiderFluteSlot.TYPE, C2SCycleRiderFluteSlot.STREAM_CODEC, C2SCycleRiderFluteSlot::handle);
        NetworkHandler.playToServer(C2SCycleFluid.TYPE, C2SCycleFluid.STREAM_CODEC, C2SCycleFluid::handle);
        // Astral Satchel
        NetworkHandler.playToServer(C2SMergeAstralSatchelItems.TYPE, C2SMergeAstralSatchelItems.STREAM_CODEC, C2SMergeAstralSatchelItems::handle);
        NetworkHandler.playToServer(C2SPushAstralSatchelItem.TYPE, C2SPushAstralSatchelItem.STREAM_CODEC, C2SPushAstralSatchelItem::handle);
        NetworkHandler.playToServer(C2SManageAstralSatchel.TYPE, C2SManageAstralSatchel.STREAM_CODEC, C2SManageAstralSatchel::handle);
        NetworkHandler.playToServer(C2SSetAstralSatchelActive.TYPE, C2SSetAstralSatchelActive.STREAM_CODEC, C2SSetAstralSatchelActive::handle);
        NetworkHandler.playToServer(C2SSetAstralSatchelAim.TYPE, C2SSetAstralSatchelAim.STREAM_CODEC, C2SSetAstralSatchelAim::handle);
        NetworkHandler.playToServer(C2SSyncAstralSatchelCamera.TYPE, C2SSyncAstralSatchelCamera.STREAM_CODEC, C2SSyncAstralSatchelCamera::handle);
        NetworkHandler.playToServer(C2SWithdrawAstralSatchelItem.TYPE, C2SWithdrawAstralSatchelItem.STREAM_CODEC, C2SWithdrawAstralSatchelItem::handle);
        NetworkHandler.playToClient(S2CAstralSatchelMotion.TYPE, S2CAstralSatchelMotion.STREAM_CODEC, S2CAstralSatchelMotion::handle);
        NetworkHandler.playToClient(S2CAstralSatchelInventoryFull.TYPE, S2CAstralSatchelInventoryFull.STREAM_CODEC, S2CAstralSatchelInventoryFull::handle);
        NetworkHandler.playToClient(S2CCloseAstralSatchel.TYPE, S2CCloseAstralSatchel.STREAM_CODEC, S2CCloseAstralSatchel::handle);
        NetworkHandler.playToClient(S2CBounceFromSurface.TYPE, S2CBounceFromSurface.STREAM_CODEC, S2CBounceFromSurface::handle);
    }
}
