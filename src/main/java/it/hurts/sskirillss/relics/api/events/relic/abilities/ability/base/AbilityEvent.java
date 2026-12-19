package it.hurts.sskirillss.relics.api.events.relic.abilities.ability.base;

import it.hurts.sskirillss.relics.api.events.relic.base.RelicEvent;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.Getter;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.item.ItemStack;

@Data
public abstract class AbilityEvent extends RelicEvent {
    private String ability;

    /** Required by the 1.7.10 Forge event bus (listener list bootstrap). */
    protected AbilityEvent() {
        this(null, null, null);
    }

    public AbilityEvent(EntityLivingBase bearer, ItemStack stack, String ability) {
        super(bearer, stack);

        this.ability = ability;
    }
}