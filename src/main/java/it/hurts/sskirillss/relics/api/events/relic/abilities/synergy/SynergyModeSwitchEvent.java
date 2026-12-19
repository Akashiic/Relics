package it.hurts.sskirillss.relics.api.events.relic.abilities.synergy;

import cpw.mods.fml.common.eventhandler.Cancelable;
import it.hurts.sskirillss.relics.api.events.relic.abilities.synergy.base.SynergyEvent;
import lombok.Data;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Cancelable
@Data
public class SynergyModeSwitchEvent extends SynergyEvent {
    private final String fromMode;
    private final String toMode;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    public SynergyModeSwitchEvent() {
        this(null, null, null, null, null);
    }

    public SynergyModeSwitchEvent(EntityLivingBase bearer, ItemStack stack, String synergy, String fromMode, String toMode) {
        super(bearer, stack, synergy);

        this.fromMode = fromMode;
        this.toMode = toMode;
    }
}