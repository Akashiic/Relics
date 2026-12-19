package it.hurts.sskirillss.relics.api.events.relic.abilities.synergy.base;

import it.hurts.sskirillss.relics.api.events.relic.base.RelicEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Data
public abstract class SynergyEvent extends RelicEvent {
    private String synergy;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    protected SynergyEvent() {
        this(null, null, null);
    }

    public SynergyEvent(EntityLivingBase bearer, ItemStack stack, String synergy) {
        super(bearer, stack);

        this.synergy = synergy;
    }
}